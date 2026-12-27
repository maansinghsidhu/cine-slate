package com.northfield.cineslate.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.cineslate.MainActivity
import com.northfield.cineslate.data.local.CineSlateDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class CineSlateGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = withContext(Dispatchers.IO) {
            runCatching {
                val dao = CineSlateDatabase.getInstance(context).dao()
                val prods = dao.observeProductions().first()
                val active = prods.firstOrNull()
                if (active != null) {
                    val shots = dao.getShotsOnce(active.id)
                    val done = shots.count { it.isCompleted }
                    val next = shots.firstOrNull { !it.isCompleted }
                    Triple(active.title, "$done/${shots.size} shots", next?.let { "${it.sceneCode} ${it.lensMm}mm" } ?: "All Wrapped")
                } else {
                    Triple("CineSlate", "Ready on Set", "Tap Slate to Roll")
                }
            }.getOrDefault(Triple("CineSlate", "Offline Set Ready", "Tap to Open"))
        }

        provideContent {
            WidgetContent(
                context = context,
                productionTitle = summary.first,
                progressLabel = summary.second,
                nextShotLabel = summary.third,
            )
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        productionTitle: String,
        progressLabel: String,
        nextShotLabel: String,
    ) {
        val slateIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_LAUNCH_SLATE
        }
        val shotsIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_LAUNCH_SHOTS
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF0E1013))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CINESLATE · $progressLabel",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFB300)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = productionTitle,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFF3F4F6)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Text(
                text = "Next: $nextShotLabel",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF9CA3AF)),
                    fontSize = 12.sp,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(8.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = "CLAP SLATE",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFFFFFFF)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = GlanceModifier
                        .background(Color(0xFFC62828))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .clickable(actionStartActivity(slateIntent)),
                )
                Spacer(GlanceModifier.width(8.dp))
                Text(
                    text = "SHOT LIST",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFF3F4F6)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = GlanceModifier
                        .background(Color(0xFF21252C))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .clickable(actionStartActivity(shotsIntent)),
                )
            }
        }
    }
}

class CineSlateGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CineSlateGlanceWidget()
}
