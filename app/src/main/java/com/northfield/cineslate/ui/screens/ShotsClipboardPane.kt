package com.northfield.cineslate.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.R
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.local.ShotEntity
import com.northfield.cineslate.domain.ScheduleVarianceSummary
import com.northfield.cineslate.ui.state.BreakdownSheetState
import com.northfield.cineslate.ui.theme.monoMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShotsClipboardPane(
    production: ProductionEntity?,
    shots: List<ShotEntity>,
    scheduleSummary: ScheduleVarianceSummary,
    isPro: Boolean,
    onAddShotClick: () -> Unit,
    onNewProductionClick: () -> Unit,
    onOpenBreakdownClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onExportPdfClick: () -> Unit,
    onToggleShotCompleted: (ShotEntity) -> Unit,
    onMoveShot: (Long, Int) -> Unit,
    onDeleteShot: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteShot by remember { mutableStateOf<ShotEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("shots_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header_summary") {
            ClipboardSummaryCard(
                production = production,
                scheduleSummary = scheduleSummary,
                isPro = isPro,
                onAddShotClick = onAddShotClick,
                onNewProductionClick = onNewProductionClick,
                onOpenBreakdownClick = onOpenBreakdownClick,
                onExportCsvClick = onExportCsvClick,
                onExportPdfClick = onExportPdfClick,
            )
        }

        if (shots.isEmpty()) {
            item(key = "empty_shots") {
                EmptyShotsCard(
                    onAddShotClick = onAddShotClick,
                    onOpenBreakdownClick = onOpenBreakdownClick,
                )
            }
        } else {
            itemsIndexed(
                items = shots,
                key = { _, item -> item.id },
            ) { index, shot ->
                ShotClipboardCard(
                    shot = shot,
                    canMoveUp = index > 0,
                    canMoveDown = index < shots.lastIndex,
                    onToggleComplete = { onToggleShotCompleted(shot) },
                    onMoveUp = { onMoveShot(shot.id, -1) },
                    onMoveDown = { onMoveShot(shot.id, 1) },
                    onDeleteRequest = { pendingDeleteShot = shot },
                )
            }
        }
    }

    val toDelete = pendingDeleteShot
    if (toDelete != null) {
        DeleteShotConfirmDialog(
            shot = toDelete,
            onDismiss = { pendingDeleteShot = null },
            onConfirm = {
                onDeleteShot(toDelete.id)
                pendingDeleteShot = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyShotsCard(
    onAddShotClick: () -> Unit,
    onOpenBreakdownClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Movie,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = stringResource(R.string.shots_empty_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.shots_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onAddShotClick) {
                    Text(stringResource(R.string.shots_add_first))
                }
                OutlinedButton(onClick = onOpenBreakdownClick) {
                    Text(stringResource(R.string.shots_parse_script))
                }
            }
        }
    }
}

@Composable
private fun DeleteShotConfirmDialog(
    shot: ShotEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_delete_shot_title, shot.sceneCode)) },
        text = {
            Text(
                stringResource(
                    R.string.dialog_delete_shot_body,
                    shot.title,
                    shot.shotSize,
                    shot.lensMm,
                ),
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClipboardSummaryCard(
    production: ProductionEntity?,
    scheduleSummary: ScheduleVarianceSummary,
    isPro: Boolean,
    onAddShotClick: () -> Unit,
    onNewProductionClick: () -> Unit,
    onOpenBreakdownClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onExportPdfClick: () -> Unit,
) {
    val progress = if (scheduleSummary.totalShots == 0) {
        0f
    } else {
        scheduleSummary.completedShots.toFloat() / scheduleSummary.totalShots.toFloat()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ClipboardSummaryHeader(
                production = production,
                isPro = isPro,
                onNewProductionClick = onNewProductionClick,
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${scheduleSummary.completedShots}/${scheduleSummary.totalShots} SHOTS",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.testTag("shots_progress_label"),
                )
                Text(
                    text = "${scheduleSummary.remainingPlannedMinutes}m LEFT · ${scheduleSummary.paceLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            ClipboardSummaryActionsRow(
                isPro = isPro,
                onAddShotClick = onAddShotClick,
                onOpenBreakdownClick = onOpenBreakdownClick,
                onExportCsvClick = onExportCsvClick,
                onExportPdfClick = onExportPdfClick,
            )
        }
    }
}

@Composable
private fun ClipboardSummaryHeader(
    production: ProductionEntity?,
    isPro: Boolean,
    onNewProductionClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = production?.title ?: stringResource(R.string.shots_loading),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${production?.cameraBody ?: "Cinema"} · Dir: ${production?.director?.ifBlank { "—" } ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = onNewProductionClick,
            modifier = Modifier.testTag("new_shoot_button"),
        ) {
            Text(stringResource(if (isPro) R.string.shots_new_shoot_pro else R.string.shots_new_shoot))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClipboardSummaryActionsRow(
    isPro: Boolean,
    onAddShotClick: () -> Unit,
    onOpenBreakdownClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onExportPdfClick: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onAddShotClick,
            modifier = Modifier.testTag("add_shot_button"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_add_shot))
        }
        FilledTonalButton(
            onClick = onOpenBreakdownClick,
            modifier = Modifier.testTag("ai_breakdown_button"),
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                stringResource(
                    if (isPro) R.string.action_gemini_breakdown else R.string.action_parse_script,
                ),
            )
        }
        OutlinedButton(
            onClick = onExportCsvClick,
            modifier = Modifier.testTag("export_csv_button"),
        ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_export_csv))
        }
        OutlinedButton(
            onClick = onExportPdfClick,
            modifier = Modifier.testTag("export_pdf_button"),
        ) {
            Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                stringResource(
                    if (isPro) R.string.action_export_pdf_pro else R.string.action_export_pdf_locked,
                ),
            )
        }
    }
}

@Composable
private fun ShotClipboardCard(
    shot: ShotEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleComplete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shot_card_${shot.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (shot.isCompleted) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (shot.isCompleted) {
                MaterialTheme.colorScheme.outlineVariant
            } else {
                MaterialTheme.colorScheme.outline
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShotClipboardCardHeader(shot = shot, onToggleComplete = onToggleComplete)
            ShotClipboardCardFooter(
                shot = shot,
                canMoveUp = canMoveUp,
                canMoveDown = canMoveDown,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onDeleteRequest = onDeleteRequest,
            )
        }
    }
}

@Composable
private fun ShotClipboardCardHeader(
    shot: ShotEntity,
    onToggleComplete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onToggleComplete,
            modifier = Modifier.testTag("shot_toggle_${shot.id}"),
        ) {
            Icon(
                imageVector = if (shot.isCompleted) {
                    Icons.Outlined.CheckCircle
                } else {
                    Icons.Outlined.RadioButtonUnchecked
                },
                contentDescription = if (shot.isCompleted) "Mark shot incomplete" else "Mark shot completed",
                tint = if (shot.isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = shot.sceneCode,
                style = monoMetricStyle(sizeSp = 13, bold = true),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = shot.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = if (shot.isCompleted) TextDecoration.LineThrough else null,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (shot.framingNote.isNotBlank()) {
                Text(
                    text = shot.framingNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShotClipboardCardFooter(
    shot: ShotEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AssistChip(onClick = {}, label = { Text(shot.shotSize, style = MaterialTheme.typography.labelMedium) })
            AssistChip(onClick = {}, label = { Text("${shot.lensMm}mm", style = MaterialTheme.typography.labelMedium) })
            AssistChip(onClick = {}, label = { Text(shot.movement, style = MaterialTheme.typography.labelMedium) })
            AssistChip(onClick = {}, label = { Text("${shot.estMinutes}m", style = MaterialTheme.typography.labelMedium) })
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier.testTag("shot_move_up_${shot.id}"),
            ) {
                Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move shot up")
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier.testTag("shot_move_down_${shot.id}"),
            ) {
                Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move shot down")
            }
            IconButton(
                onClick = onDeleteRequest,
                modifier = Modifier.testTag("shot_delete_${shot.id}"),
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete shot")
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AddShotDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        sceneCode: String,
        title: String,
        shotSize: String,
        lensMm: Int,
        movement: String,
        estMinutes: Int,
        framingNote: String,
    ) -> Unit,
) {
    var sceneCode by remember { mutableStateOf("2B") }
    var title by remember { mutableStateOf("") }
    var shotSize by remember { mutableStateOf("MCU") }
    var lensText by remember { mutableStateOf("35") }
    var movement by remember { mutableStateOf("STATIC") }
    var minutesText by remember { mutableStateOf("20") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_add_shot_title)) },
        text = {
            AddShotDialogFields(
                sceneCode = sceneCode,
                lensText = lensText,
                minutesText = minutesText,
                title = title,
                shotSize = shotSize,
                movement = movement,
                note = note,
                onSceneChange = { sceneCode = it },
                onLensChange = { lensText = it.filter { ch -> ch.isDigit() } },
                onMinutesChange = { minutesText = it.filter { ch -> ch.isDigit() } },
                onTitleChange = { title = it },
                onShotSizeChange = { shotSize = it },
                onMovementChange = { movement = it },
                onNoteChange = { note = it },
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        sceneCode,
                        title.ifBlank { "Scene $sceneCode Setup" },
                        shotSize,
                        lensText.toIntOrNull() ?: 35,
                        movement,
                        minutesText.toIntOrNull() ?: 20,
                        note,
                    )
                },
                modifier = Modifier.testTag("dialog_shot_save"),
            ) {
                Text(stringResource(R.string.action_add_shot))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AddShotDialogFields(
    sceneCode: String,
    lensText: String,
    minutesText: String,
    title: String,
    shotSize: String,
    movement: String,
    note: String,
    onSceneChange: (String) -> Unit,
    onLensChange: (String) -> Unit,
    onMinutesChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onShotSizeChange: (String) -> Unit,
    onMovementChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .semantics { testTagsAsResourceId = true },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = sceneCode,
                onValueChange = onSceneChange,
                label = { Text(stringResource(R.string.field_scene)) },
                singleLine = true,
                modifier = Modifier
                    .weight(0.4f)
                    .testTag("dialog_shot_scene"),
            )
            OutlinedTextField(
                value = lensText,
                onValueChange = onLensChange,
                label = { Text(stringResource(R.string.field_lens_mm)) },
                singleLine = true,
                modifier = Modifier
                    .weight(0.3f)
                    .testTag("dialog_shot_lens"),
            )
            OutlinedTextField(
                value = minutesText,
                onValueChange = onMinutesChange,
                label = { Text(stringResource(R.string.field_est_min)) },
                singleLine = true,
                modifier = Modifier.weight(0.3f),
            )
        }
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.field_shot_description)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dialog_shot_title"),
        )
        Text(stringResource(R.string.label_shot_size), style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("EWS", "WS", "MS", "MCU", "CU", "ECU", "OTS").forEach { size ->
                FilterChip(selected = shotSize == size, onClick = { onShotSizeChange(size) }, label = { Text(size) })
            }
        }
        Text(stringResource(R.string.label_movement), style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("STATIC", "DOLLY", "STEADICAM", "HANDHELD", "PAN", "TILT").forEach { mv ->
                FilterChip(selected = movement == mv, onClick = { onMovementChange(mv) }, label = { Text(mv) })
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.field_framing_note)) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NewProductionDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, director: String, dp: String, cameraBody: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var dp by remember { mutableStateOf("") }
    var camera by remember { mutableStateOf("ARRI Alexa 35") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_new_prod_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.field_prod_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = director,
                    onValueChange = { director = it },
                    label = { Text(stringResource(R.string.field_director)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dp,
                    onValueChange = { dp = it },
                    label = { Text(stringResource(R.string.field_dp)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = camera,
                    onValueChange = { camera = it },
                    label = { Text(stringResource(R.string.field_camera_body)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title.ifBlank { "Indie Shoot" }, director, dp, camera) }) {
                Text(stringResource(R.string.action_create_shoot))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ScriptBreakdownModalSheet(
    state: BreakdownSheetState,
    isPro: Boolean,
    onDismiss: () -> Unit,
    onScriptChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onCommitClick: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(if (isPro) R.string.breakdown_title_pro else R.string.breakdown_title_free),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(if (isPro) R.string.breakdown_desc_pro else R.string.breakdown_desc_free),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = state.scriptInput,
                onValueChange = onScriptChange,
                label = { Text(stringResource(R.string.field_breakdown_input)) },
                minLines = 5,
                maxLines = 9,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("breakdown_script_input"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onAnalyzeClick,
                    enabled = !state.isRunning,
                    modifier = Modifier.testTag("breakdown_analyze_button"),
                ) {
                    Text(
                        stringResource(
                            if (state.isRunning) R.string.action_analyzing else R.string.action_analyze_scene,
                        ),
                    )
                }
                if (state.suggestions.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = onCommitClick,
                        modifier = Modifier.testTag("breakdown_commit_button"),
                    ) {
                        Text(stringResource(R.string.action_append_shots, state.suggestions.size))
                    }
                }
            }
            if (state.statusNote.isNotBlank()) {
                Text(
                    text = state.statusNote,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            state.suggestions.forEach { item ->
                BreakdownSuggestionCard(item = item)
            }
        }
    }
}

@Composable
private fun BreakdownSuggestionCard(
    item: com.northfield.cineslate.ui.state.BreakdownShotSuggestion,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = "${item.sceneCode} · ${item.shotSize} ${item.lensMm}mm · ${item.movement} (${item.estMinutes}m)",
                style = MaterialTheme.typography.labelLarge,
            )
            Text(text = item.title, style = MaterialTheme.typography.titleSmall)
            if (item.framingNote.isNotBlank()) {
                Text(
                    text = item.framingNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
