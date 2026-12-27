package com.northfield.cineslate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.cineslate.R
import com.northfield.cineslate.data.local.ScriptDocumentEntity
import com.northfield.cineslate.domain.TeleprompterEngine
import com.northfield.cineslate.ui.theme.CinePalette
import kotlinx.coroutines.launch

@Composable
fun TeleprompterPane(
    scriptDoc: ScriptDocumentEntity?,
    isPipActive: Boolean,
    onEnterPipClick: () -> Unit,
    onSaveScript: (
        title: String,
        bodyText: String,
        wpm: Int,
        fontSizeSp: Int,
        mirrorH: Boolean,
        mirrorV: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageScrollState = rememberScrollState()
    val state = rememberTeleprompterUiState(scriptDoc)

    TeleprompterScrollEffect(
        isPlaying = state.isPlaying,
        wpm = state.wpm,
        bodyText = state.bodyText,
        stageScrollState = stageScrollState,
        onScrollFracChange = { state.scrollFrac = it },
        onFinished = { state.isPlaying = false },
    )

    if (isPipActive) {
        TeleprompterPipView(
            bodyText = state.bodyText,
            fontSizeSp = state.fontSizeSp,
            mirrorH = state.mirrorH,
            mirrorV = state.mirrorV,
            scrollState = stageScrollState,
            modifier = modifier,
        )
        return
    }

    TeleprompterFullView(
        state = state,
        stageScrollState = stageScrollState,
        onEnterPipClick = onEnterPipClick,
        onSaveScript = onSaveScript,
        modifier = modifier,
    )
}

private class TeleprompterUiState(
    scriptDoc: ScriptDocumentEntity?,
) {
    var title by mutableStateOf(scriptDoc?.title ?: "Scene Script")
    var bodyText by mutableStateOf(
        scriptDoc?.bodyText
            ?: "INT. STUDIO STAGE - DAY\n\nTALENT\nTap Play to start the calibrated teleprompter scroll.",
    )
    var wpm by mutableIntStateOf(scriptDoc?.defaultWpm ?: 140)
    var fontSizeSp by mutableIntStateOf(scriptDoc?.fontSizeSp ?: 30)
    var mirrorH by mutableStateOf(scriptDoc?.mirrorHorizontal ?: false)
    var mirrorV by mutableStateOf(scriptDoc?.mirrorVertical ?: false)
    var isEditing by mutableStateOf(false)
    var isPlaying by mutableStateOf(false)
    var scrollFrac by mutableFloatStateOf(0f)
}

@Composable
private fun rememberTeleprompterUiState(scriptDoc: ScriptDocumentEntity?): TeleprompterUiState {
    return remember(scriptDoc?.id) { TeleprompterUiState(scriptDoc) }
}

@Composable
private fun TeleprompterFullView(
    state: TeleprompterUiState,
    stageScrollState: androidx.compose.foundation.ScrollState,
    onEnterPipClick: () -> Unit,
    onSaveScript: (
        title: String,
        bodyText: String,
        wpm: Int,
        fontSizeSp: Int,
        mirrorH: Boolean,
        mirrorV: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val words = TeleprompterEngine.countWords(state.bodyText)
    val durationSec = TeleprompterEngine.estimateReadDurationSeconds(state.bodyText, state.wpm)
    val commit = {
        onSaveScript(state.title, state.bodyText, state.wpm, state.fontSizeSp, state.mirrorH, state.mirrorV)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TeleprompterControlsCard(
            words = words,
            durationSec = durationSec,
            wpm = state.wpm,
            fontSizeSp = state.fontSizeSp,
            isEditing = state.isEditing,
            isPlaying = state.isPlaying,
            mirrorH = state.mirrorH,
            mirrorV = state.mirrorV,
            onToggleEdit = {
                if (state.isEditing) commit()
                state.isEditing = !state.isEditing
            },
            onTogglePlay = { state.isPlaying = !state.isPlaying },
            onCueTop = {
                state.isPlaying = false
                scope.launch {
                    stageScrollState.scrollTo(0)
                    state.scrollFrac = 0f
                }
            },
            onToggleMirrorH = {
                state.mirrorH = !state.mirrorH
                commit()
            },
            onToggleMirrorV = {
                state.mirrorV = !state.mirrorV
                commit()
            },
            onEnterPipClick = {
                state.isPlaying = true
                onEnterPipClick()
            },
            onWpmChange = { state.wpm = it },
            onFontSizeChange = { state.fontSizeSp = it },
            onCommitSettings = commit,
        )

        if (state.isEditing) {
            TeleprompterEditorView(
                title = state.title,
                bodyText = state.bodyText,
                onTitleChange = { state.title = it },
                onBodyChange = { state.bodyText = it },
                modifier = Modifier.weight(1f),
            )
        } else {
            TeleprompterStageView(
                bodyText = state.bodyText,
                fontSizeSp = state.fontSizeSp,
                mirrorH = state.mirrorH,
                mirrorV = state.mirrorV,
                scrollState = stageScrollState,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TeleprompterScrollEffect(
    isPlaying: Boolean,
    wpm: Int,
    bodyText: String,
    stageScrollState: androidx.compose.foundation.ScrollState,
    onScrollFracChange: (Float) -> Unit,
    onFinished: () -> Unit,
) {
    LaunchedEffect(isPlaying, wpm, bodyText) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isPlaying) {
            val now = withFrameNanos { it }
            val deltaSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
            lastNanos = now

            val maxVal = stageScrollState.maxValue.toFloat()
            if (maxVal > 0f) {
                val pxPerSec = TeleprompterEngine.computeScrollPixelsPerSecond(
                    scrollableRangePx = maxVal,
                    scriptText = bodyText,
                    wordsPerMinute = wpm,
                ).coerceAtLeast(18f)
                val nextPx = (stageScrollState.value + pxPerSec * deltaSec).coerceAtMost(maxVal)
                stageScrollState.scrollTo(nextPx.toInt())
                onScrollFracChange(nextPx / maxVal)
                if (nextPx >= maxVal) {
                    onFinished()
                }
            }
        }
    }
}

@Composable
private fun TeleprompterPipView(
    bodyText: String,
    fontSizeSp: Int,
    mirrorH: Boolean,
    mirrorV: Boolean,
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090A0C))
            .padding(10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .graphicsLayer {
                    scaleX = if (mirrorH) -1f else 1f
                    scaleY = if (mirrorV) -1f else 1f
                },
        ) {
            Text(
                text = bodyText,
                fontSize = (fontSizeSp * 0.72f).sp,
                lineHeight = (fontSizeSp * 0.96f).sp,
                color = Color(0xFFF3F4F6),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeleprompterControlsCard(
    words: Int,
    durationSec: Int,
    wpm: Int,
    fontSizeSp: Int,
    isEditing: Boolean,
    isPlaying: Boolean,
    mirrorH: Boolean,
    mirrorV: Boolean,
    onToggleEdit: () -> Unit,
    onTogglePlay: () -> Unit,
    onCueTop: () -> Unit,
    onToggleMirrorH: () -> Unit,
    onToggleMirrorV: () -> Unit,
    onEnterPipClick: () -> Unit,
    onWpmChange: (Int) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onCommitSettings: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$words words · ${TeleprompterEngine.formatDurationMmSs(durationSec)} @ $wpm WPM",
                    style = MaterialTheme.typography.labelLarge,
                )
                FilterChip(
                    selected = isEditing,
                    onClick = onToggleEdit,
                    label = {
                        Text(
                            stringResource(
                                if (isEditing) R.string.prompter_save_stage else R.string.prompter_edit_script,
                            ),
                        )
                    },
                )
            }

            TeleprompterActionButtons(
                isPlaying = isPlaying,
                mirrorH = mirrorH,
                mirrorV = mirrorV,
                onTogglePlay = onTogglePlay,
                onCueTop = onCueTop,
                onToggleMirrorH = onToggleMirrorH,
                onToggleMirrorV = onToggleMirrorV,
                onEnterPipClick = onEnterPipClick,
            )

            Text("Scroll Speed: $wpm WPM · Text Size: ${fontSizeSp}sp", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = wpm.toFloat(),
                onValueChange = { onWpmChange(it.toInt()) },
                onValueChangeFinished = onCommitSettings,
                valueRange = 60f..260f,
            )
            Slider(
                value = fontSizeSp.toFloat(),
                onValueChange = { onFontSizeChange(it.toInt()) },
                onValueChangeFinished = onCommitSettings,
                valueRange = 18f..48f,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeleprompterActionButtons(
    isPlaying: Boolean,
    mirrorH: Boolean,
    mirrorV: Boolean,
    onTogglePlay: () -> Unit,
    onCueTop: () -> Unit,
    onToggleMirrorH: () -> Unit,
    onToggleMirrorV: () -> Unit,
    onEnterPipClick: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onTogglePlay,
            modifier = Modifier.testTag("prompter_play_button"),
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = null,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                stringResource(
                    if (isPlaying) R.string.action_pause_prompt else R.string.action_roll_prompt,
                ),
            )
        }

        OutlinedButton(onClick = onCueTop) {
            Icon(Icons.Outlined.Replay, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_cue_top))
        }

        FilterChip(
            selected = mirrorH,
            onClick = onToggleMirrorH,
            leadingIcon = { Icon(Icons.Outlined.Flip, contentDescription = null) },
            label = { Text(stringResource(R.string.chip_mirror_x)) },
        )

        FilterChip(
            selected = mirrorV,
            onClick = onToggleMirrorV,
            label = { Text(stringResource(R.string.chip_flip_y)) },
        )

        OutlinedButton(
            onClick = onEnterPipClick,
            modifier = Modifier.testTag("prompter_pip_button"),
        ) {
            Icon(Icons.Outlined.PictureInPictureAlt, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_pip_hud))
        }
    }
}

@Composable
private fun TeleprompterEditorView(
    title: String,
    bodyText: String,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.field_script_title)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = bodyText,
            onValueChange = onBodyChange,
            label = { Text(stringResource(R.string.field_script_body)) },
            minLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TeleprompterStageView(
    bodyText: String,
    fontSizeSp: Int,
    mirrorH: Boolean,
    mirrorV: Boolean,
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF090A0C))
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(6.dp)
                .height(36.dp)
                .background(CinePalette.TallyLedRed, RoundedCornerShape(3.dp)),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp)
                .verticalScroll(scrollState)
                .graphicsLayer {
                    scaleX = if (mirrorH) -1f else 1f
                    scaleY = if (mirrorV) -1f else 1f
                },
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                text = bodyText,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.38f).sp,
                color = Color(0xFFF3F4F6),
                modifier = Modifier.testTag("prompter_stage_text"),
            )
            Spacer(Modifier.height(180.dp))
        }
    }
}
