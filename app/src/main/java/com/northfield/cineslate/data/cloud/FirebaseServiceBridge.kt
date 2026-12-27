package com.northfield.cineslate.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.cineslate.BuildConfig
import com.northfield.cineslate.data.local.CustomSensorEntity
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.local.ScriptDocumentEntity
import com.northfield.cineslate.data.local.ShotEntity
import com.northfield.cineslate.data.local.SlateTakeEntity
import com.northfield.cineslate.domain.BreakdownShotSuggestion
import com.northfield.cineslate.domain.ScriptBreakdownParser
import com.northfield.cineslate.domain.ScriptBreakdownResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseProvisioned: Boolean = false,
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val tenantId: String = BuildConfig.FIREBASE_TENANT_ID,
    val databaseId: String = BuildConfig.FIRESTORE_DATABASE_ID,
)

data class CloudSyncOutcome(
    val success: Boolean,
    val message: String,
    val syncedRecords: Int = 0,
)

class FirebaseServiceBridge(private val context: Context) {
    private val appContext = context.applicationContext

    fun isFirebaseAvailable(): Boolean {
        val existing = runCatching { FirebaseApp.getApps(appContext) }.getOrDefault(emptyList())
        if (existing.isNotEmpty()) return true

        val googleAppIdRes = appContext.resources.getIdentifier(
            "google_app_id",
            "string",
            appContext.packageName,
        )
        if (googleAppIdRes == 0) return false

        return runCatching { FirebaseApp.initializeApp(appContext) != null }.getOrDefault(false)
    }

    private fun getTenantAuth(): FirebaseAuth? {
        if (!isFirebaseAvailable()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseAvailable()) return null
        return runCatching {
            val app = FirebaseApp.getInstance()
            FirebaseFirestore.getInstance(app, BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }

    fun currentAuthState(): CloudAuthState {
        val provisioned = isFirebaseAvailable()
        val auth = getTenantAuth()
        val user = auth?.currentUser
        return CloudAuthState(
            isFirebaseProvisioned = provisioned,
            isSignedIn = user != null,
            uid = user?.uid,
            displayName = user?.displayName,
            email = user?.email,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<CloudAuthState> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
            ?: return@withContext Result.failure(
                IllegalStateException("Cloud sync is unavailable in offline or unprovisioned preview builds."),
            )

        val clientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val webClientId = if (clientIdRes != 0) appContext.getString(clientIdRes) else ""
        if (webClientId.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Missing Google OAuth web client ID in build configuration."),
            )
        }

        return@withContext runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            currentAuthState()
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
    }

    suspend fun generateScriptBreakdown(
        scriptText: String,
        cameraBody: String,
        isPro: Boolean,
    ): ScriptBreakdownResult = withContext(Dispatchers.IO) {
        val trimmed = scriptText.trim()
        if (trimmed.isEmpty()) {
            return@withContext ScriptBreakdownResult(
                shots = emptyList(),
                usedCloudGemini = false,
                summaryNote = "Paste a Fountain or plain-text scene excerpt first.",
            )
        }

        if (isPro && isFirebaseAvailable()) {
            val cloudResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel("gemini-2.5-flash")
                val prompt = buildString {
                    appendLine("You are an experienced 1st Assistant Director & Director of Photography.")
                    appendLine("Break down the following script scene for camera '$cameraBody' into a JSON array ONLY.")
                    appendLine(
                        "Each item must match: {\"sceneCode\":\"1A\",\"title\":\"...\"," +
                            "\"shotSize\":\"WS|MS|MCU|CU|ECU|OTS\",\"lensMm\":35," +
                            "\"movement\":\"STATIC|DOLLY|HANDHELD|STEADICAM|PAN|TILT\"," +
                            "\"estMinutes\":20,\"framingNote\":\"...\"}",
                    )
                    appendLine("Output valid JSON array only, max 16 shots.")
                    appendLine("SCRIPT:")
                    appendLine(trimmed.take(12_000))
                }
                val response = model.generateContent(prompt)
                val parsed = ScriptBreakdownParser.parseGeminiJsonResponse(response.text.orEmpty())
                if (parsed.isNotEmpty()) {
                    recordAiHistoryIfSignedIn(trimmed.take(240), parsed)
                }
                parsed
            }.getOrNull()

            if (!cloudResult.isNullOrEmpty()) {
                return@withContext ScriptBreakdownResult(
                    shots = cloudResult,
                    usedCloudGemini = true,
                    summaryNote = "Gemini 2.5 Flash parsed ${cloudResult.size} shots.",
                )
            }
        }

        val offlineShots = ScriptBreakdownParser.parseOfflineFountain(trimmed)
        val note = if (isPro) {
            "Offline deterministic breakdown parsed ${offlineShots.size} shots (cloud fallback)."
        } else {
            "Offline Fountain breakdown parsed ${offlineShots.size} shots."
        }
        ScriptBreakdownResult(
            shots = offlineShots,
            usedCloudGemini = false,
            summaryNote = note,
        )
    }

    private suspend fun recordAiHistoryIfSignedIn(
        excerpt: String,
        shots: List<BreakdownShotSuggestion>,
    ) {
        val db = getNamedFirestore() ?: return
        val uid = getTenantAuth()?.currentUser?.uid ?: return
        val docId = "breakdown_${System.currentTimeMillis()}"
        runCatching {
            db.collection("users").document(uid)
                .collection("ai_history").document(docId)
                .set(
                    mapOf(
                        "excerpt" to excerpt,
                        "shotCount" to shots.size,
                        "model" to "gemini-2.5-flash",
                        "createdAt" to System.currentTimeMillis(),
                    ),
                )
                .await()
        }
    }

    suspend fun syncProductionToCloud(
        production: ProductionEntity,
        shots: List<ShotEntity>,
        takes: List<SlateTakeEntity>,
        script: ScriptDocumentEntity?,
        customSensors: List<CustomSensorEntity>,
    ): CloudSyncOutcome = withContext(Dispatchers.IO) {
        val db = getNamedFirestore()
            ?: return@withContext CloudSyncOutcome(
                success = false,
                message = "Firebase cloud sync is unprovisioned in this build. Local Room DB remains authoritative.",
            )
        val uid = getTenantAuth()?.currentUser?.uid
            ?: return@withContext CloudSyncOutcome(
                success = false,
                message = "Sign in with Google in Studio Sync to push shoot data to Cloud Firestore.",
            )

        return@withContext runCatching {
            val userDoc = db.collection("users").document(uid)
            syncProductionHeader(userDoc, production)
            var synced = 1
            synced += syncShots(userDoc, shots)
            synced += syncTakes(userDoc, takes)
            if (script != null) {
                syncScript(userDoc, script)
                synced++
            }
            synced += syncCustomSensors(userDoc, customSensors)
            userDoc.collection("preferences").document("device_sync").set(
                mapOf(
                    "lastSyncAt" to System.currentTimeMillis(),
                    "activeProductionId" to production.id,
                    "databaseId" to BuildConfig.FIRESTORE_DATABASE_ID,
                ),
                SetOptions.merge(),
            ).await()

            CloudSyncOutcome(
                success = true,
                message = "Synced $synced records to Firestore (${BuildConfig.FIRESTORE_DATABASE_ID}).",
                syncedRecords = synced,
            )
        }.getOrElse { err ->
            CloudSyncOutcome(
                success = false,
                message = "Cloud sync paused offline: ${err.localizedMessage ?: "network unavailable"}",
            )
        }
    }

    private suspend fun syncProductionHeader(
        userDoc: com.google.firebase.firestore.DocumentReference,
        production: ProductionEntity,
    ) {
        userDoc.collection("records").document("productions").collection("items")
            .document("prod_${production.id}")
            .set(
                mapOf(
                    "id" to production.id,
                    "title" to production.title,
                    "director" to production.director,
                    "dp" to production.dp,
                    "cameraBody" to production.cameraBody,
                    "defaultFps" to production.defaultFps,
                    "defaultSensorId" to production.defaultSensorId,
                    "updatedAt" to production.updatedAt,
                ),
                SetOptions.merge(),
            ).await()
    }

    private suspend fun syncShots(
        userDoc: com.google.firebase.firestore.DocumentReference,
        shots: List<ShotEntity>,
    ): Int {
        for (shot in shots) {
            userDoc.collection("records").document("shots").collection("items")
                .document("shot_${shot.id}")
                .set(
                    mapOf(
                        "productionId" to shot.productionId,
                        "sortOrder" to shot.sortOrder,
                        "sceneCode" to shot.sceneCode,
                        "shotNumber" to shot.shotNumber,
                        "title" to shot.title,
                        "shotSize" to shot.shotSize,
                        "lensMm" to shot.lensMm,
                        "movement" to shot.movement,
                        "estMinutes" to shot.estMinutes,
                        "status" to shot.status,
                        "isCompleted" to shot.isCompleted,
                        "updatedAt" to shot.updatedAt,
                    ),
                    SetOptions.merge(),
                ).await()
        }
        return shots.size
    }

    private suspend fun syncTakes(
        userDoc: com.google.firebase.firestore.DocumentReference,
        takes: List<SlateTakeEntity>,
    ): Int {
        for (take in takes) {
            userDoc.collection("records").document("slate_takes").collection("items")
                .document("take_${take.id}")
                .set(
                    mapOf(
                        "productionId" to take.productionId,
                        "roll" to take.roll,
                        "scene" to take.scene,
                        "takeNumber" to take.takeNumber,
                        "timecodeStart" to take.timecodeStart,
                        "durationMs" to take.timecodeDurationMs,
                        "fps" to take.fps,
                        "cameraTag" to take.cameraTag,
                        "isMos" to take.isMos,
                        "isCircled" to take.isCircled,
                        "notes" to take.notes,
                        "createdAt" to take.createdAt,
                    ),
                    SetOptions.merge(),
                ).await()
        }
        return takes.size
    }

    private suspend fun syncScript(
        userDoc: com.google.firebase.firestore.DocumentReference,
        script: ScriptDocumentEntity,
    ) {
        userDoc.collection("records").document("scripts").collection("items")
            .document("script_${script.id}")
            .set(
                mapOf(
                    "productionId" to script.productionId,
                    "title" to script.title,
                    "bodyText" to script.bodyText,
                    "defaultWpm" to script.defaultWpm,
                    "updatedAt" to script.updatedAt,
                ),
                SetOptions.merge(),
            ).await()
    }

    private suspend fun syncCustomSensors(
        userDoc: com.google.firebase.firestore.DocumentReference,
        customSensors: List<CustomSensorEntity>,
    ): Int {
        for (sensor in customSensors) {
            userDoc.collection("records").document("camera_presets").collection("items")
                .document("sensor_${sensor.id}")
                .set(
                    mapOf(
                        "name" to sensor.name,
                        "widthMm" to sensor.widthMm,
                        "heightMm" to sensor.heightMm,
                        "cocMm" to sensor.cocMm,
                        "createdAt" to sensor.createdAt,
                    ),
                    SetOptions.merge(),
                ).await()
        }
        return customSensors.size
    }
}
