package com.northfield.cineslate.ui.canvas

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.R
import com.northfield.cineslate.ui.theme.CinePalette
import com.northfield.cineslate.ui.theme.monoMetricStyle

@Composable
fun HingedClapperboardCanvas(
    productionTitle: String,
    director: String,
    dp: String,
    roll: String,
    scene: String,
    takeNumber: Int,
    timecodeFormatted: String,
    fpsLabel: String,
    cameraTag: String,
    isMos: Boolean,
    isRolling: Boolean,
    isFlashing: Boolean,
    sticksClosed: Boolean,
    onClapClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stickAngleDeg by animateFloatAsState(
        targetValue = if (sticksClosed) 0f else -24f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "clapper_stick_angle",
    )

    val slateBg = if (isFlashing) Color.White else Color(0xFF0E1013)
    val slateInk = if (isFlashing) Color(0xFF0E1013) else Color(0xFFF3F4F6)
    val borderCol = if (isRolling) CinePalette.TallyLedRed else Color(0xFF343A46)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(slateBg)
            .border(width = 2.dp, color = borderCol, shape = RoundedCornerShape(14.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.slate_tap_to_clap),
                onClick = onClapClick,
            )
            .semantics {
                contentDescription = "Digital Clapperboard Roll $roll Scene $scene Take $takeNumber"
            }
            .testTag("clapperboard_canvas"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ClapperSticksCanvas(stickAngleDeg = stickAngleDeg)
            ClapperBoardBody(
                productionTitle = productionTitle,
                director = director,
                dp = dp,
                roll = roll,
                scene = scene,
                takeNumber = takeNumber,
                timecodeFormatted = timecodeFormatted,
                fpsLabel = fpsLabel,
                cameraTag = cameraTag,
                isMos = isMos,
                isRolling = isRolling,
                isFlashing = isFlashing,
                slateInk = slateInk,
            )
        }
    }
}

@Composable
private fun ClapperSticksCanvas(stickAngleDeg: Float) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        val barHeight = size.height * 0.36f
        val lowerTop = size.height * 0.56f
        val stripeW = 28.dp.toPx()

        drawSlateChevronBar(
            topY = lowerTop,
            height = barHeight,
            width = size.width,
            stripeWidth = stripeW,
            darkColor = Color(0xFF171A1F),
            lightColor = Color(0xFFF3F4F6),
            accentColor = CinePalette.DarkAmber,
        )

        rotate(
            degrees = stickAngleDeg,
            pivot = Offset(x = 18.dp.toPx(), y = lowerTop),
        ) {
            drawSlateChevronBar(
                topY = lowerTop - barHeight - 3.dp.toPx(),
                height = barHeight,
                width = size.width,
                stripeWidth = stripeW,
                darkColor = Color(0xFF171A1F),
                lightColor = Color(0xFFF3F4F6),
                accentColor = CinePalette.TallyLedRed,
                reverseSlant = true,
            )
        }

        drawCircle(
            color = CinePalette.DarkAmber,
            radius = 7.dp.toPx(),
            center = Offset(18.dp.toPx(), lowerTop),
        )
    }
}

@Composable
private fun ClapperBoardBody(
    productionTitle: String,
    director: String,
    dp: String,
    roll: String,
    scene: String,
    takeNumber: Int,
    timecodeFormatted: String,
    fpsLabel: String,
    cameraTag: String,
    isMos: Boolean,
    isRolling: Boolean,
    isFlashing: Boolean,
    slateInk: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = productionTitle.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = slateInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (isRolling) "● ROLLING $fpsLabel" else "STANDBY $fpsLabel",
                style = MaterialTheme.typography.labelMedium,
                color = if (isRolling) CinePalette.TallyLedRed else CinePalette.DarkAmber,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isFlashing) Color(0xFFE5E7EB) else Color(0xFF171A1F))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = timecodeFormatted,
                style = monoMetricStyle(sizeSp = 30, bold = true),
                color = if (isFlashing) Color(0xFF111318) else CinePalette.DarkAmber,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag("slate_timecode_text"),
            )
        }

        ClapperReadoutRow(
            roll = roll,
            scene = scene,
            takeNumber = takeNumber,
            slateInk = slateInk,
            isFlashing = isFlashing,
        )

        ClapperFooterRow(
            director = director,
            dp = dp,
            cameraTag = cameraTag,
            isMos = isMos,
            isFlashing = isFlashing,
            slateInk = slateInk,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun ClapperReadoutRow(
    roll: String,
    scene: String,
    takeNumber: Int,
    slateInk: Color,
    isFlashing: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SlateCell(
            label = stringResource(R.string.slate_label_roll),
            value = roll,
            ink = slateInk,
            isFlashing = isFlashing,
            modifier = Modifier.weight(1f),
        )
        SlateCell(
            label = stringResource(R.string.slate_label_scene),
            value = scene,
            ink = slateInk,
            isFlashing = isFlashing,
            modifier = Modifier.weight(1f),
        )
        SlateCell(
            label = stringResource(R.string.slate_label_take),
            value = takeNumber.toString().padStart(2, '0'),
            ink = if (isFlashing) Color(0xFF111318) else CinePalette.DarkRecRed,
            isFlashing = isFlashing,
            valueTestTag = "slate_take_value",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ClapperFooterRow(
    director: String,
    dp: String,
    cameraTag: String,
    isMos: Boolean,
    isFlashing: Boolean,
    slateInk: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "DIR ${director.ifBlank { "—" }} · DP ${dp.ifBlank { "—" }}",
            style = MaterialTheme.typography.bodySmall,
            color = if (isFlashing) Color(0xFF374151) else Color(0xFF9CA3AF),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "$cameraTag · ${if (isMos) "MOS" else "SYNC"}",
            style = MaterialTheme.typography.labelMedium,
            color = slateInk,
        )
    }
    Text(
        text = stringResource(R.string.slate_tap_to_clap),
        style = MaterialTheme.typography.labelSmall,
        color = if (isFlashing) Color(0xFF111318) else Color(0xFF9CA3AF),
        modifier = modifier,
    )
}

@Composable
private fun SlateCell(
    label: String,
    value: String,
    ink: Color,
    isFlashing: Boolean,
    modifier: Modifier = Modifier,
    valueTestTag: String? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFlashing) Color(0xFFE5E7EB) else Color(0xFF171A1F))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isFlashing) Color(0xFF4B5563) else Color(0xFF9CA3AF),
        )
        Text(
            text = value,
            style = monoMetricStyle(sizeSp = 22, bold = true).copy(fontWeight = FontWeight.Bold),
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = if (valueTestTag != null) Modifier.testTag(valueTestTag) else Modifier,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSlateChevronBar(
    topY: Float,
    height: Float,
    width: Float,
    stripeWidth: Float,
    darkColor: Color,
    lightColor: Color,
    accentColor: Color,
    reverseSlant: Boolean = false,
) {
    val slant = if (reverseSlant) -height * 0.65f else height * 0.65f
    var x = -height
    var idx = 0
    while (x < width + height) {
        val color = when {
            idx == 0 -> accentColor
            idx % 2 == 0 -> darkColor
            else -> lightColor
        }
        val path = Path().apply {
            moveTo(x, topY)
            lineTo(x + stripeWidth, topY)
            lineTo(x + stripeWidth + slant, topY + height)
            lineTo(x + slant, topY + height)
            close()
        }
        drawPath(path = path, color = color)
        x += stripeWidth
        idx++
    }
}
