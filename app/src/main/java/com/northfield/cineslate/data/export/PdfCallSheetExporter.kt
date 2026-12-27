package com.northfield.cineslate.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.cineslate.data.local.ProductionEntity
import com.northfield.cineslate.data.local.ShotEntity
import com.northfield.cineslate.data.local.SlateTakeEntity
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PdfCallSheetExporter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    suspend fun writeCallSheetPdf(
        context: Context,
        production: ProductionEntity,
        shots: List<ShotEntity>,
        takes: List<SlateTakeEntity>,
    ): Uri = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = production.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
        val outFile = File(exportDir, "${safeName}_callsheet.pdf")

        val document = PdfDocument()
        val titlePaint = Paint().apply {
            color = Color.rgb(17, 19, 24)
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val accentPaint = Paint().apply {
            color = Color.rgb(198, 40, 40)
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(31, 41, 55)
            textSize = 10f
            isAntiAlias = true
        }
        val rulePaint = Paint().apply {
            color = Color.rgb(209, 213, 219)
            strokeWidth = 1f
        }

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = 48f

        canvas.drawText("CINESLATE — PRODUCTION CALL & SHOT SHEET", MARGIN, y, accentPaint)
        y += 22f
        canvas.drawText(production.title, MARGIN, y, titlePaint)
        y += 18f
        canvas.drawText(
            "DIR: ${production.director.ifBlank { "TBD" }}   DP: ${production.dp.ifBlank { "TBD" }}   CAM: ${production.cameraBody}   FPS: ${production.defaultFps}",
            MARGIN,
            y,
            bodyPaint,
        )
        y += 12f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, rulePaint)
        y += 20f

        canvas.drawText("SHOT LIST (${shots.size} SETUPS)", MARGIN, y, accentPaint)
        y += 16f

        for (shot in shots) {
            if (y > PAGE_HEIGHT - 64f) {
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
            val check = if (shot.isCompleted) "[DONE]" else "[    ]"
            val line = "$check ${shot.sceneCode}  #${shot.shotNumber}  ${shot.shotSize} ${shot.lensMm}mm  ${shot.movement}  (${shot.estMinutes}m) — ${shot.title}"
            canvas.drawText(line.take(92), MARGIN, y, bodyPaint)
            y += 15f
        }

        y += 14f
        if (y > PAGE_HEIGHT - 80f) {
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            y = 48f
        }
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, rulePaint)
        y += 18f
        canvas.drawText("CIRCLED & RECENT SLATE TAKES (${takes.size})", MARGIN, y, accentPaint)
        y += 16f

        for (take in takes.take(25)) {
            if (y > PAGE_HEIGHT - 48f) break
            val circleTag = if (take.isCircled) "*PRINT*" else ""
            val mosTag = if (take.isMos) "MOS" else "SYNC"
            val row = "${take.roll} Sc:${take.scene} Tk:${take.takeNumber}  TC ${take.timecodeStart}  [$mosTag] $circleTag  ${take.notes}"
            canvas.drawText(row.take(92), MARGIN, y, bodyPaint)
            y += 14f
        }

        document.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    suspend fun writeTextExport(
        context: Context,
        fileName: String,
        content: String,
    ): Uri = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, fileName)
        outFile.writeText(content, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}
