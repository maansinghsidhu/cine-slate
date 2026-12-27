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
import androidx.compose.ui.unit.dp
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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "clapper_canvas") {
            HingedClapperboardCanvas(
                productionTitle = production?.title ?: "CineSlate",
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = triggerClap,
                            colors = if (slateState.isRolling) {
                                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            modifier = Modifier.testTag("slate_clap_button"),
                        ) {
                            Text(if (slateState.isRolling) "CUT & LOG TAKE" else "CLAP & ROLL")
                        }

                        OutlinedButton(
                            onClick = {
                                onUpdateMeta(null, null, slateState.takeNumber + 1, null, null, null, null, null)
                            },
                            modifier = Modifier.testTag("slate_take_inc"),
                        ) {
                            Text("Take +1")
                        }

                        OutlinedButton(
                            onClick = {
                                val nextScene = TimecodeEngine.nextSceneCode(slateState.scene)
                                onUpdateMeta(null, nextScene, 1, null, null, null, null, null)
                            },
                            modifier = Modifier.testTag("slate_scene_next"),
                        ) {
                            Text("Next Scene")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = slateState.roll,
                            onValueChange = { onUpdateMeta(it, null, null, null, null, null, null, null) },
                            label = { Text("Roll") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = slateState.scene,
                            onValueChange = { onUpdateMeta(null, it, null, null, null, null, null, null) },
                            label = { Text("Scene") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = slateState.cameraTag,
                            onValueChange = { onUpdateMeta(null, null, null, it, null, null, null, null) },
                            label = { Text("Cam") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = slateState.isMos,
                            onClick = { onUpdateMeta(null, null, null, null, !slateState.isMos, null, null, null) },
                            label = { Text(if (slateState.isMos) "MOS (No Sound)" else "SYNC Sound") },
                        )
                        FilterChip(
                            selected = slateState.isCircledNext,
                            onClick = {
                                onUpdateMeta(null, null, null, null, null, !slateState.isCircledNext, null, null)
                            },
                            label = { Text("Circle Print") },
                        )
                        SmpteFrameRate.entries.forEach { rate ->
                            FilterChip(
                                selected = slateState.fps == rate,
                                onClick = { onUpdateMeta(null, null, null, null, null, null, null, rate) },
                                label = { Text("${rate.label} fps") },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = slateState.takeNotes,
                        onValueChange = { onUpdateMeta(null, null, null, null, null, null, it, null) },
                        label = { Text("Take Note (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item(key = "take_log_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SLATE TAKE LOG (${takes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.testTag("slate_take_log_header"),
                )
                OutlinedButton(
                    onClick = onExportAleClick,
                    modifier = Modifier.testTag("export_ale_button"),
                ) {
                    Text(if (isPro) "Export ALE" else "ALE (Pro)")
                }
            }
        }

        if (takes.isEmpty()) {
            item(key = "empty_takes") {
                Text(
                    text = "Clap and Cut a take above to stamp SMPTE timecode into your roll log.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(items = takes, key = { it.id }) { take ->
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
                                text = "${take.timecodeStart} (${TimecodeEngine.formatDurationBrief(take.timecodeDurationMs)}) · ${take.fps} · ${if (take.isMos) "MOS" else "SYNC"}",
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
                        IconButton(onClick = { onToggleTakeCircled(take) }) {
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
                        IconButton(onClick = { onDeleteTake(take.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete take")
                        }
                    }
                }
            }
        }
    }
}
