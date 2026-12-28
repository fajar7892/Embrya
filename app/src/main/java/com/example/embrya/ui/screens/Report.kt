package com.example.embrya.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

internal fun shareReport(context: Context, lines: List<String>) {
    runCatching {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "Embrya-${UUID.randomUUID()}.pdf")
        val pdf = PdfDocument()
        try {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            var number = 0
            fun next(): PdfDocument.Page {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,++number).create())
                paint.color = 0xff39511c.toInt()
                paint.textSize = 18f
                page.canvas.drawText("Embrya   /   Ringkasan aktivitas",40f,52f,paint)
                paint.textSize = 11f
                page.canvas.drawText("Halaman $number",480f,52f,paint)
                paint.textSize = 13f
                paint.color = 0xff26301e.toInt()
                return page
            }
            var page = next()
            var y = 90f
            for (line in lines.flatMap { it.lines() }) {
                var rest = line
                while (rest.isNotEmpty()) {
                    if (y > 795f) { pdf.finishPage(page); page = next(); y = 90f }
                    val length = paint.breakText(rest,true,510f,null).coerceAtLeast(1)
                    val cut = if (length == rest.length) length else rest.lastIndexOf(' ',length).takeIf { it > 0 } ?: length
                    page.canvas.drawText(rest.take(cut),40f,y,paint)
                    rest = rest.drop(cut).trimStart()
                    y += 19f
                }
                y += 7f
            }
            pdf.finishPage(page)
            file.outputStream().use { pdf.writeTo(it) }
        }
        finally { pdf.close() }
        val uri = FileProvider.getUriForFile(context,context.packageName + ".fileprovider",file)
        val send = Intent(Intent.ACTION_SEND).setType("application/pdf")
            .putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send,"Bagikan PDF"))
    }.onFailure { Toast.makeText(context,"PDF tidak dapat dibagikan",Toast.LENGTH_SHORT).show() }
}
