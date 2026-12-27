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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.R
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.local.SlateTakeEntity
import com.northfield.cineslate.domain.SmpteFrameRate
import com.northfield.cineslate.domain.TimecodeEngine
import com.northfield.cineslate.ui.canvas.HingedClapperboardCanvas
import com.northfield.cineslate.ui.state.SlateUiState
import com.northfield.cineslate.ui.theme.monoMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalSlatePane(
    production: ProductionEntity?,
    slateState: SlateUiState,
    takes: List<SlateTakeEntity>,
    hapticClapEnabled: Boolean,
    isPro: Boolean,
    onClapClick: () -> Unit,
    onUpdateMeta: (
        roll: String?,
        scene: String?,
        takeNumber: Int?,
        cameraTag: String?,
        isMos: Boolean?,
        isCircledNext: Boolean?,
        takeNotes: String?,
        fps: SmpteFrameRate?,
    ) -> Unit,
    onToggleTakeCircled: (SlateTakeEntity) -> Unit,
    onDeleteTake: (Long) -> Unit,
    onExportAleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val triggerClap = {
        if (hapticClapEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        onClapClick()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("slate_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "clapper_canvas") {
            HingedClapperboardCanvas(
                productionTitle = production?.title ?: stringResource(R.string.app_name),
                director = production?.director.orEmpty(),
                dp = production?.dp.orEmpty(),
                roll = slateState.roll,
                scene = slateState.scene,
                takeNumber = slateState.takeNumber,
                timecodeFormatted = slateState.formattedTimecode,
                fpsLabel = slateState.fps.label,
                cameraTag = slateState.cameraTag,
                isMos = slateState.isMos,
                isRolling = slateState.isRolling,
                isFlashing = slateState.isFlashing,
                sticksClosed = slateState.sticksClosed,
                onClapClick = triggerClap,
            )
        }

        item(key = "slate_controls") {
            SlateControlsCard(
                slateState = slateState,
                onTriggerClap = triggerClap,
                onUpdateMeta = onUpdateMeta,
            )
        }

        item(key = "take_log_header") {
            SlateTakeLogHeader(
                takeCount = takes.size,
                isPro = isPro,
                onExportAleClick = onExportAleClick,
            )
        }

        if (takes.isEmpty()) {
            item(key = "empty_takes") {
                Text(
                    text = stringResource(R.string.slate_empty_takes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(items = takes, key = { it.id }) { take ->
                SlateTakeCard(
                    take = take,
                    onToggleTakeCircled = { onToggleTakeCircled(take) },
                    onDeleteTake = { onDeleteTake(take.id) },
                )
            }
        }
    }
}

@Composable
private fun SlateTakeLogHeader(
    takeCount: Int,
    isPro: Boolean,
    onExportAleClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "SLATE TAKE LOG ($takeCount)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("slate_take_log_header"),
        )
        OutlinedButton(
            onClick = onExportAleClick,
            modifier = Modifier.testTag("export_ale_button"),
        ) {
            Text(
                stringResource(
                    if (isPro) R.string.action_export_ale else R.string.action_export_ale_locked,
                ),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SlateControlsCard(
    slateState: SlateUiState,
    onTriggerClap: () -> Unit,
    onUpdateMeta: (
        roll: String?,
        scene: String?,
        takeNumber: Int?,
        cameraTag: String?,
        isMos: Boolean?,
        isCircledNext: Boolean?,
        takeNotes: String?,
        fps: SmpteFrameRate?,
    ) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SlateActionButtonsRow(
                slateState = slateState,
                onTriggerClap = onTriggerClap,
                onUpdateMeta = onUpdateMeta,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = slateState.roll,
                    onValueChange = { onUpdateMeta(it, null, null, null, null, null, null, null) },
                    label = { Text(stringResource(R.string.field_roll)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = slateState.scene,
                    onValueChange = { onUpdateMeta(null, it, null, null, null, null, null, null) },
                    label = { Text(stringResource(R.string.field_scene)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = slateState.cameraTag,
                    onValueChange = { onUpdateMeta(null, null, null, it, null, null, null, null) },
                    label = { Text(stringResource(R.string.field_cam)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            SlateOptionChipsRow(slateState = slateState, onUpdateMeta = onUpdateMeta)

            OutlinedTextField(
                value = slateState.takeNotes,
                onValueChange = { onUpdateMeta(null, null, null, null, null, null, it, null) },
                label = { Text(stringResource(R.string.field_take_note)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SlateActionButtonsRow(
    slateState: SlateUiState,
    onTriggerClap: () -> Unit,
    onUpdateMeta: (
        roll: String?,
        scene: String?,
        takeNumber: Int?,
        cameraTag: String?,
        isMos: Boolean?,
        isCircledNext: Boolean?,
        takeNotes: String?,
        fps: SmpteFrameRate?,
    ) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onTriggerClap,
            colors = if (slateState.isRolling) {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.buttonColors()
            },
            modifier = Modifier.testTag("slate_clap_button"),
        ) {
            Text(
                stringResource(
                    if (slateState.isRolling) R.string.action_cut_log else R.string.action_clap_roll,
                ),
            )
        }

        OutlinedButton(
            onClick = {
                onUpdateMeta(null, null, slateState.takeNumber + 1, null, null, null, null, null)
            },
            modifier = Modifier.testTag("slate_take_inc"),
        ) {
            Text(stringResource(R.string.action_take_inc))
        }

        OutlinedButton(
            onClick = {
                val nextScene = TimecodeEngine.nextSceneCode(slateState.scene)
                onUpdateMeta(null, nextScene, 1, null, null, null, null, null)
            },
            modifier = Modifier.testTag("slate_scene_next"),
        ) {
            Text(stringResource(R.string.action_next_scene))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SlateOptionChipsRow(
    slateState: SlateUiState,
    onUpdateMeta: (
        roll: String?,
        scene: String?,
        takeNumber: Int?,
        cameraTag: String?,
        isMos: Boolean?,
        isCircledNext: Boolean?,
        takeNotes: String?,
        fps: SmpteFrameRate?,
    ) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilterChip(
            selected = slateState.isMos,
            onClick = { onUpdateMeta(null, null, null, null, !slateState.isMos, null, null, null) },
            label = {
                Text(stringResource(if (slateState.isMos) R.string.chip_mos else R.string.chip_sync))
            },
        )
        FilterChip(
            selected = slateState.isCircledNext,
            onClick = {
                onUpdateMeta(null, null, null, null, null, !slateState.isCircledNext, null, null)
            },
            label = { Text(stringResource(R.string.chip_circle_print)) },
        )
        SmpteFrameRate.entries.forEach { rate ->
            FilterChip(
                selected = slateState.fps == rate,
                onClick = { onUpdateMeta(null, null, null, null, null, null, null, rate) },
                label = { Text("${rate.label} fps") },
            )
        }
    }
}

@Composable
private fun SlateTakeCard(
    take: SlateTakeEntity,
    onToggleTakeCircled: () -> Unit,
    onDeleteTake: () -> Unit,
) {
    val durationBrief = TimecodeEngine.formatDurationBrief(take.timecodeDurationMs)
    val audioTag = if (take.isMos) "MOS" else "SYNC"
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${take.roll} · Sc ${take.scene} · Tk ${take.takeNumber}",
                    style = monoMetricStyle(sizeSp = 15, bold = true),
                )
                Text(
                    text = "${take.timecodeStart} ($durationBrief) · ${take.fps} · $audioTag",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                if (take.notes.isNotBlank()) {
                    Text(
                        text = take.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = onToggleTakeCircled) {
                Icon(
                    imageVector = if (take.isCircled) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Toggle circle print take",
                    tint = if (take.isCircled) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            IconButton(onClick = onDeleteTake) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete take")
            }
        }
    }
}
