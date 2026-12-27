package com.northfield.cineslate.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.cineslate.domain.AnamorphicSqueeze
import com.northfield.cineslate.domain.AspectFrameGuide
import com.northfield.cineslate.domain.CameraSensorPreset
import com.northfield.cineslate.ui.theme.CinePalette
import kotlin.math.min

@Composable
fun OpticsFovComparatorCanvas(
    sensor: CameraSensorPreset,
    focalLengthMm: Double,
    comparisonFocalMm: Double,
    aspectGuide: AspectFrameGuide,
    squeeze: AnamorphicSqueeze,
    horizontalFovDeg: Double,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF090A0C))
            .border(1.dp, Color(0xFF2D323B), RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Optical framing comparator for ${sensor.name} at ${focalLengthMm.toInt()}mm"
            }
            .testTag("optics_fov_canvas"),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
        ) {
            val effectiveSensorRatio = ((sensor.widthMm * squeeze.factor) / sensor.heightMm)
                .toFloat()
                .coerceIn(0.5f, 3.6f)

            val maxW = size.width
            val maxH = size.height
            val gateW: Float
            val gateH: Float
            if (maxW / maxH > effectiveSensorRatio) {
                gateH = maxH
                gateW = gateH * effectiveSensorRatio
            } else {
                gateW = maxW
                gateH = gateW / effectiveSensorRatio
            }

            val gateLeft = (maxW - gateW) / 2f
            val gateTop = (maxH - gateH) / 2f

            // Outer sensor gate rectangle
            drawRect(
                color = Color(0xFF171A1F),
                topLeft = Offset(gateLeft, gateTop),
                size = Size(gateW, gateH),
            )
            drawRect(
                color = Color(0xFF4B5563),
                topLeft = Offset(gateLeft, gateTop),
                size = Size(gateW, gateH),
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Aspect guide overlay inside sensor gate
            val guideRatio = aspectGuide.ratio.toFloat()
            val guideW: Float
            val guideH: Float
            if (gateW / gateH > guideRatio) {
                guideH = gateH
                guideW = guideH * guideRatio
            } else {
                guideW = gateW
                guideH = guideW / guideRatio
            }
            val guideLeft = (maxW - guideW) / 2f
            val guideTop = (maxH - guideH) / 2f

            drawRect(
                color = CinePalette.DarkAmber,
                topLeft = Offset(guideLeft, guideTop),
                size = Size(guideW, guideH),
                style = Stroke(
                    width = 2.dp.toPx(),
                ),
            )

            // Rule of thirds lines inside active aspect guide
            val thirdStroke = 0.8.dp.toPx()
            val thirdColor = Color(0x44F3F4F6)
            for (i in 1..2) {
                val x = guideLeft + guideW * (i / 3f)
                val y = guideTop + guideH * (i / 3f)
                drawLine(thirdColor, Offset(x, guideTop), Offset(x, guideTop + guideH), thirdStroke)
                drawLine(thirdColor, Offset(guideLeft, y), Offset(guideLeft + guideW, y), thirdStroke)
            }

            // Comparison focal-length nested crop frame (when comparing a tighter lens)
            val ratioScale = (focalLengthMm / comparisonFocalMm).toFloat().coerceIn(0.25f, 1.0f)
            val compW = guideW * ratioScale
            val compH = guideH * ratioScale
            val compLeft = (maxW - compW) / 2f
            val compTop = (maxH - compH) / 2f

            drawRect(
                color = CinePalette.TallyLedRed,
                topLeft = Offset(compLeft, compTop),
                size = Size(compW, compH),
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                ),
            )

            // Center crosshair reticle
            val cx = maxW / 2f
            val cy = maxH / 2f
            val cross = min(gateW, gateH) * 0.06f
            drawLine(CinePalette.DarkAmber, Offset(cx - cross, cy), Offset(cx + cross, cy), 1.5.dp.toPx())
            drawLine(CinePalette.DarkAmber, Offset(cx, cy - cross), Offset(cx, cy + cross), 1.5.dp.toPx())
        }

        Text(
            text = "${sensor.name} · ${aspectGuide.label} · ${"%.1f".format(horizontalFovDeg)}° HFoV",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFD1D5DB),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
        Text(
            text = "A:${focalLengthMm.toInt()}mm  vs  B:${comparisonFocalMm.toInt()}mm",
            style = MaterialTheme.typography.labelSmall,
            color = CinePalette.DarkAmber,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
