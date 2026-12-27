package com.northfield.cineslate.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.R
import com.northfield.cineslate.domain.AnamorphicSqueeze
import com.northfield.cineslate.domain.AspectFrameGuide
import com.northfield.cineslate.domain.CameraSensorPreset
import com.northfield.cineslate.domain.DofCalculation
import com.northfield.cineslate.domain.FovCalculation
import com.northfield.cineslate.ui.canvas.OpticsFovComparatorCanvas
import com.northfield.cineslate.ui.state.OpticsUiState
import com.northfield.cineslate.ui.theme.monoMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun OpticsHudPane(
    opticsState: OpticsUiState,
    sensors: List<CameraSensorPreset>,
    activeSensor: CameraSensorPreset,
    fov: FovCalculation,
    dof: DofCalculation,
    isPro: Boolean,
    onUpdateOptics: (
        sensorId: String?,
        focalLengthMm: Double?,
        comparisonFocalMm: Double?,
        apertureTStop: Double?,
        subjectDistanceMeters: Double?,
        aspectGuide: AspectFrameGuide?,
        squeeze: AnamorphicSqueeze?,
    ) -> Unit,
    onAddCustomSensor: (name: String, widthMm: Double, heightMm: Double, cocMm: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomSensorDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("optics_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "fov_canvas") {
            OpticsFovComparatorCanvas(
                sensor = activeSensor,
                focalLengthMm = opticsState.focalLengthMm,
                comparisonFocalMm = opticsState.comparisonFocalMm,
                aspectGuide = opticsState.aspectGuide,
                squeeze = opticsState.squeeze,
                horizontalFovDeg = fov.horizontalDeg,
            )
        }

        item(key = "telemetry_grid") {
            OpticsTelemetryCard(
                fov = fov,
                dof = dof,
                subjectDistanceMeters = opticsState.subjectDistanceMeters,
            )
        }

        item(key = "sensor_chips") {
            OpticsSensorSelector(
                sensors = sensors,
                activeSensor = activeSensor,
                isPro = isPro,
                onSelectSensor = { presetId ->
                    onUpdateOptics(presetId, null, null, null, null, null, null)
                },
                onOpenCustomDialog = { showCustomSensorDialog = true },
            )
        }

        item(key = "lens_controls") {
            OpticsLensControlsCard(
                opticsState = opticsState,
                isPro = isPro,
                onUpdateOptics = onUpdateOptics,
            )
        }
    }

    if (showCustomSensorDialog) {
        CustomSensorDialog(
            onDismiss = { showCustomSensorDialog = false },
            onSave = { name, w, h, coc ->
                onAddCustomSensor(name, w, h, coc)
                showCustomSensorDialog = false
            },
        )
    }
}

@Composable
private fun OpticsTelemetryCard(
    fov: FovCalculation,
    dof: DofCalculation,
    subjectDistanceMeters: Double,
) {
    val focusSummary = if (dof.isInfinityFar) {
        val nearStr = String.format(Locale.US, "%.2fm", dof.nearLimitMeters)
        "Near Focus: $nearStr · Far Focus: Infinity"
    } else {
        val nearStr = String.format(Locale.US, "%.2fm", dof.nearLimitMeters)
        val farStr = String.format(Locale.US, "%.2fm", dof.farLimitMeters)
        "Near: $nearStr · Far: $farStr (${dof.inFrontPct}% / ${dof.behindPct}%)"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryStat(
                    label = "H-FoV",
                    value = String.format(Locale.US, "%.1f°", fov.horizontalDeg),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("optics_hfov_value"),
                )
                TelemetryStat(
                    label = "V-FoV",
                    value = String.format(Locale.US, "%.1f°", fov.verticalDeg),
                    modifier = Modifier.weight(1f),
                )
                TelemetryStat(
                    label = "35mm EQ",
                    value = "${fov.equivalent35mmFocalLengthMm.toInt()}mm",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("optics_eq_value"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryStat(
                    label = "FRAME @ ${String.format(Locale.US, "%.1fm", subjectDistanceMeters)}",
                    value = String.format(Locale.US, "%.2f × %.2fm", fov.sceneWidthMeters, fov.sceneHeightMeters),
                    modifier = Modifier.weight(1f),
                )
                TelemetryStat(
                    label = "HYPERFOCAL",
                    value = String.format(Locale.US, "%.2fm", dof.hyperfocalMeters),
                    modifier = Modifier.weight(1f),
                )
                TelemetryStat(
                    label = "TOTAL DoF",
                    value = if (dof.isInfinityFar) "∞" else String.format(Locale.US, "%.2fm", dof.totalDofMeters),
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = focusSummary,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun OpticsSensorSelector(
    sensors: List<CameraSensorPreset>,
    activeSensor: CameraSensorPreset,
    isPro: Boolean,
    onSelectSensor: (String) -> Unit,
    onOpenCustomDialog: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.optics_sensor_gate), style = MaterialTheme.typography.titleSmall)
            OutlinedButton(onClick = onOpenCustomDialog) {
                Text(
                    stringResource(
                        if (isPro) R.string.optics_custom_sensor_pro else R.string.optics_custom_sensor_locked,
                    ),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sensors.forEach { preset ->
                FilterChip(
                    selected = preset.id == activeSensor.id,
                    onClick = { onSelectSensor(preset.id) },
                    label = { Text(preset.name) },
                    modifier = Modifier.testTag("sensor_chip_${preset.id}"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpticsLensControlsCard(
    opticsState: OpticsUiState,
    isPro: Boolean,
    onUpdateOptics: (
        sensorId: String?,
        focalLengthMm: Double?,
        comparisonFocalMm: Double?,
        apertureTStop: Double?,
        subjectDistanceMeters: Double?,
        aspectGuide: AspectFrameGuide?,
        squeeze: AnamorphicSqueeze?,
    ) -> Unit,
) {
    val tStopStr = String.format(Locale.US, "%.1f", opticsState.apertureTStop)
    val distStr = String.format(Locale.US, "%.1fm", opticsState.subjectDistanceMeters)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Prime Focal Length: ${opticsState.focalLengthMm.toInt()} mm", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(18, 24, 35, 50, 85, 135).forEach { mm ->
                    FilterChip(
                        selected = opticsState.focalLengthMm.toInt() == mm,
                        onClick = { onUpdateOptics(null, mm.toDouble(), null, null, null, null, null) },
                        label = { Text("${mm}mm") },
                        modifier = Modifier.testTag("lens_chip_$mm"),
                    )
                }
            }
            Slider(
                value = opticsState.focalLengthMm.toFloat(),
                onValueChange = { onUpdateOptics(null, it.toDouble(), null, null, null, null, null) },
                valueRange = 12f..200f,
                modifier = Modifier.testTag("optics_focal_slider"),
            )

            Text("Compare Lens B: ${opticsState.comparisonFocalMm.toInt()} mm", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = opticsState.comparisonFocalMm.toFloat(),
                onValueChange = { onUpdateOptics(null, null, it.toDouble(), null, null, null, null) },
                valueRange = 14f..200f,
            )

            Text(
                text = "Aperture: T$tStopStr   ·   Subject Dist: $distStr",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = opticsState.apertureTStop.toFloat(),
                onValueChange = { onUpdateOptics(null, null, null, it.toDouble(), null, null, null) },
                valueRange = 1.4f..22f,
            )
            Slider(
                value = opticsState.subjectDistanceMeters.toFloat(),
                onValueChange = { onUpdateOptics(null, null, null, null, it.toDouble(), null, null) },
                valueRange = 0.5f..25f,
            )

            OpticsFormatChips(
                aspectGuide = opticsState.aspectGuide,
                squeeze = opticsState.squeeze,
                isPro = isPro,
                onSelectGuide = { onUpdateOptics(null, null, null, null, null, it, null) },
                onSelectSqueeze = { onUpdateOptics(null, null, null, null, null, null, it) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpticsFormatChips(
    aspectGuide: AspectFrameGuide,
    squeeze: AnamorphicSqueeze,
    isPro: Boolean,
    onSelectGuide: (AspectFrameGuide) -> Unit,
    onSelectSqueeze: (AnamorphicSqueeze) -> Unit,
) {
    Text(stringResource(R.string.optics_aspect_guide), style = MaterialTheme.typography.labelMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AspectFrameGuide.entries.forEach { guide ->
            FilterChip(
                selected = aspectGuide == guide,
                onClick = { onSelectGuide(guide) },
                label = { Text(guide.label) },
            )
        }
    }

    Text(stringResource(R.string.optics_anamorphic), style = MaterialTheme.typography.labelMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AnamorphicSqueeze.entries.forEach { sq ->
            FilterChip(
                selected = squeeze == sq,
                onClick = { onSelectSqueeze(sq) },
                label = {
                    Text(if (sq != AnamorphicSqueeze.SPHERICAL_1X && !isPro) "${sq.label} (Pro)" else sq.label)
                },
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CustomSensorDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, widthMm: Double, heightMm: Double, cocMm: Double) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var wText by remember { mutableStateOf("28.0") }
    var hText by remember { mutableStateOf("18.7") }
    var cocText by remember { mutableStateOf("0.022") }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_custom_sensor_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_sensor_name)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = wText,
                    onValueChange = { wText = it },
                    label = { Text(stringResource(R.string.field_sensor_width)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = hText,
                    onValueChange = { hText = it },
                    label = { Text(stringResource(R.string.field_sensor_height)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = cocText,
                    onValueChange = { cocText = it },
                    label = { Text(stringResource(R.string.field_sensor_coc)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { "Custom Gate" },
                        wText.toDoubleOrNull() ?: 28.0,
                        hText.toDoubleOrNull() ?: 18.7,
                        cocText.toDoubleOrNull() ?: 0.022,
                    )
                },
            ) {
                Text(stringResource(R.string.action_save_sensor))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = monoMetricStyle(sizeSp = 17, bold = true),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
