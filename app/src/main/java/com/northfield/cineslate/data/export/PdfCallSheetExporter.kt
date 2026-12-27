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
        val paints = CallSheetPaints()
        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var y = drawCallSheetHeader(page.canvas, production, shots.size, paints)

        for (shot in shots) {
            if (y > PAGE_HEIGHT - 64f) {
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                y = 48f
            }
            val check = if (shot.isCompleted) "[DONE]" else "[    ]"
            val line = "$check ${shot.sceneCode}  #${shot.shotNumber}  ${shot.shotSize} " +
                "${shot.lensMm}mm  ${shot.movement}  (${shot.estMinutes}m) — ${shot.title}"
            page.canvas.drawText(line.take(92), MARGIN, y, paints.body)
            y += 15f
        }

        y += 14f
        if (y > PAGE_HEIGHT - 80f) {
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            y = 48f
        }
        drawCallSheetTakes(page.canvas, takes, y, paints)

        document.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    private fun drawCallSheetHeader(
        canvas: android.graphics.Canvas,
        production: ProductionEntity,
        shotCount: Int,
        paints: CallSheetPaints,
    ): Float {
        var y = 48f
        canvas.drawText("CINESLATE — PRODUCTION CALL & SHOT SHEET", MARGIN, y, paints.accent)
        y += 22f
        canvas.drawText(production.title, MARGIN, y, paints.title)
        y += 18f
        val crew = "DIR: ${production.director.ifBlank { "TBD" }}   DP: ${production.dp.ifBlank { "TBD" }}   " +
            "CAM: ${production.cameraBody}   FPS: ${production.defaultFps}"
        canvas.drawText(crew, MARGIN, y, paints.body)
        y += 12f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paints.rule)
        y += 20f
        canvas.drawText("SHOT LIST ($shotCount SETUPS)", MARGIN, y, paints.accent)
        return y + 16f
    }

    private fun drawCallSheetTakes(
        canvas: android.graphics.Canvas,
        takes: List<SlateTakeEntity>,
        startY: Float,
        paints: CallSheetPaints,
    ) {
        var y = startY
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paints.rule)
        y += 18f
        canvas.drawText("CIRCLED & RECENT SLATE TAKES (${takes.size})", MARGIN, y, paints.accent)
        y += 16f
        for (take in takes.take(25)) {
            if (y > PAGE_HEIGHT - 48f) break
            val circleTag = if (take.isCircled) "*PRINT*" else ""
            val mosTag = if (take.isMos) "MOS" else "SYNC"
            val row = "${take.roll} Sc:${take.scene} Tk:${take.takeNumber}  " +
                "TC ${take.timecodeStart}  [$mosTag] $circleTag  ${take.notes}"
            canvas.drawText(row.take(92), MARGIN, y, paints.body)
            y += 14f
        }
    }

    private class CallSheetPaints {
        val title = Paint().apply {
            color = Color.rgb(17, 19, 24)
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val accent = Paint().apply {
            color = Color.rgb(198, 40, 40)
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val body = Paint().apply {
            color = Color.rgb(31, 41, 55)
            textSize = 10f
            isAntiAlias = true
        }
        val rule = Paint().apply {
            color = Color.rgb(209, 213, 219)
            strokeWidth = 1f
        }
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
