package app.rork.xoa18lsfhdwhqm45gr0ar.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import app.rork.xoa18lsfhdwhqm45gr0ar.R
import app.rork.xoa18lsfhdwhqm45gr0ar.data.AppLanguage
import app.rork.xoa18lsfhdwhqm45gr0ar.data.Question
import app.rork.xoa18lsfhdwhqm45gr0ar.data.StoryCategory
import java.io.File
import java.text.DateFormat
import java.util.Date

/**
 * Draws the Legacy Book as a real, multi-page PDF: a walnut-and-gold cover,
 * then every answered question grouped by chapter, with photos inline.
 * A faithful port of the iOS LegacyBookRenderer.
 */
class LegacyBookRenderer(
    private val context: Context,
    private val personName: String,
    private val language: AppLanguage,
    private val answers: Map<Int, String>,
    private val photos: Map<Int, File>,
) {
    private val t = language.strings

    private val pageW = 612f
    private val pageH = 792f
    private val margin = 60f
    private val headerSpace = 46f
    private val footerSpace = 50f

    private companion object {
        val walnut = Color.rgb(0x5C, 0x43, 0x32)
        val walnutLight = Color.rgb(0x7A, 0x5C, 0x42)
        val gold = Color.rgb(0xC9, 0xA2, 0x27)
        val goldDeep = Color.rgb(0x9A, 0x7B, 0x3F)
        val ink = Color.rgb(0x3D, 0x2F, 0x24)
        val paper = Color.rgb(0xFF, 0xFD, 0xF7)
        val cream = Color.rgb(0xFF, 0xF8, 0xEC)
        val rule = Color.rgb(0xE8, 0xDB, 0xC2)

        fun withAlpha(color: Int, alpha: Float) = Color.argb((alpha * 255).toInt(), Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun serif(bold: Boolean = false, italic: Boolean = false): Typeface {
        val style = when {
            bold && italic -> Typeface.BOLD_ITALIC
            bold -> Typeface.BOLD
            italic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        return Typeface.create(Typeface.SERIF, style)
    }

    private fun textPaint(size: Float, color: Int, typeface: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        this.typeface = typeface
    }

    fun fileName(): String {
        val safeName = personName.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }.joinToString("-")
        val base = when (language) {
            AppLanguage.ES -> "Libro-del-Legado"
            AppLanguage.EN -> "Legacy-Book"
            AppLanguage.PT -> "Livro-do-Legado"
        }
        return base + (if (safeName.isEmpty()) "" else "-$safeName") + ".pdf"
    }

    /** Renders the book into the app's cache folder and returns the file. */
    fun render(): File {
        val dir = File(context.cacheDir, "books").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val out = File(dir, fileName())

        val doc = PdfDocument()
        try {
            drawCover(doc)
            val cursor = PageCursor(doc)
            cursor.newPage()
            for (category in StoryCategory.entries) {
                val answered = category.questions.filter { !answers[it.id].isNullOrBlank() }
                if (answered.isEmpty()) continue
                cursor.drawChapterHeader(category)
                for (question in answered) {
                    cursor.drawQuestion(question, answers[question.id].orEmpty(), photos[question.id])
                }
                cursor.y += 14
            }
            cursor.drawClosingQuote()
            cursor.finish()
            out.outputStream().use { doc.writeTo(it) }
        } finally {
            doc.close()
        }
        return out
    }

    // region Cover

    private fun drawCover(doc: PdfDocument) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(pageW.toInt(), pageH.toInt(), 1).create())
        val c = page.canvas

        c.drawRect(0f, 0f, pageW, pageH, Paint().apply {
            shader = LinearGradient(0f, 0f, pageW, pageH, walnut, walnutLight, Shader.TileMode.CLAMP)
        })

        // Double gold frame
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = gold }
        stroke.strokeWidth = 2f
        c.drawRect(32f, 32f, pageW - 32f, pageH - 32f, stroke)
        stroke.strokeWidth = 0.75f
        c.drawRect(40f, 40f, pageW - 40f, pageH - 40f, stroke)

        // Corner diamonds
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        for ((px, py) in listOf(32f to 32f, pageW - 32f to 32f, 32f to pageH - 32f, pageW - 32f to pageH - 32f)) {
            val d = Path().apply {
                moveTo(px, py - 7); lineTo(px + 7, py); lineTo(px, py + 7); lineTo(px - 7, py); close()
            }
            c.drawPath(d, fill)
        }

        // The logo mark, tinted cream, crowns the cover.
        BitmapFactory.decodeResource(context.resources, R.drawable.logo_mark)?.let { mark ->
            val markW = 96f
            val markH = markW * mark.height / mark.width
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = PorterDuffColorFilter(cream, PorterDuff.Mode.SRC_IN)
            }
            c.drawBitmap(mark, null, RectF(pageW / 2 - markW / 2, 128f, pageW / 2 + markW / 2, 128f + markH), paint)
            mark.recycle()
        }

        val width = (pageW - 160).toInt()
        var y = 230f
        fun drawCentered(text: String, paint: TextPaint, spacingAfter: Float) {
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(4f, 1f)
                .build()
            c.save()
            c.translate(80f, y)
            layout.draw(c)
            c.restore()
            y += layout.height + spacingAfter
        }

        drawCentered("❦", textPaint(30f, gold, serif()), 24f)
        drawCentered(t.title, textPaint(40f, cream, serif(bold = true)), 18f)
        drawCentered(t.pdfSubtitle, textPaint(15f, withAlpha(cream, 0.85f), serif(italic = true)), 34f)

        c.drawLine(pageW / 2 - 60, y, pageW / 2 + 60, y, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; strokeWidth = 1.5f })
        y += 34

        if (personName.isNotBlank()) {
            drawCentered(t.namePrompt, textPaint(13f, withAlpha(cream, 0.75f), serif()), 10f)
            drawCentered(personName, textPaint(30f, gold, serif(italic = true)), 30f)
        }

        val date = DateFormat.getDateInstance(DateFormat.LONG, language.locale).format(Date())
        y = pageH - 150
        drawCentered(date, textPaint(13f, withAlpha(cream, 0.8f), serif()), 0f)

        doc.finishPage(page)
    }

    // endregion

    // region Flowing content

    private inner class PageCursor(private val doc: PdfDocument) {
        var y = 0f
        private var pageNumber = 1
        private var page: PdfDocument.Page? = null
        private val canvas: Canvas get() = page!!.canvas

        private val top = margin + headerSpace
        private val bottom = pageH - margin - footerSpace + 30
        private val left = margin
        private val width = pageW - margin * 2

        fun newPage() {
            page?.let { doc.finishPage(it) }
            pageNumber += 1
            val p = doc.startPage(PdfDocument.PageInfo.Builder(pageW.toInt(), pageH.toInt(), pageNumber).create())
            page = p
            val c = p.canvas
            c.drawRect(0f, 0f, pageW, pageH, Paint().apply { color = paper })

            val headerPaint = textPaint(9f, goldDeep, serif(italic = true))
            val header = t.title + (if (personName.isBlank()) "" else "  ·  $personName")
            c.drawText(header, left, margin - 18 - headerPaint.ascent(), headerPaint)

            c.drawLine(left, margin - 2, left + width, margin - 2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rule; strokeWidth = 0.75f })

            val numberPaint = textPaint(10f, walnutLight, serif()).apply { textAlign = Paint.Align.CENTER }
            c.drawText("— $pageNumber —", left + width / 2, pageH - margin + 6 - numberPaint.ascent(), numberPaint)

            y = top
        }

        fun finish() {
            page?.let { doc.finishPage(it) }
            page = null
        }

        private fun ensureSpace(height: Float) {
            if (y + height > bottom) newPage()
        }

        fun drawChapterHeader(category: StoryCategory) {
            ensureSpace(130f)
            val title = category.name(language)
            val paint = textPaint(24f, walnut, serif(bold = true))
            val layout = StaticLayout.Builder.obtain(title, 0, title.length, paint, width.toInt()).build()
            canvas.save()
            canvas.translate(left, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 8

            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
            line.strokeWidth = 2f
            canvas.drawLine(left, y, left + 70, y, line)
            line.strokeWidth = 0.5f
            canvas.drawLine(left + 76, y, left + width, y, line)
            y += 26
        }

        fun drawQuestion(question: Question, answer: String, photo: File?) {
            ensureSpace(110f)

            val labelPaint = textPaint(9f, goldDeep, Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)).apply { letterSpacing = 1.4f / 9f }
            val label = t.fill(t.questionLabel, "number" to question.id).uppercase(language.locale)
            canvas.drawText(label, left, y - labelPaint.ascent(), labelPaint)
            y += 16

            drawFlowing(question.text(language), textPaint(15f, ink, serif(bold = true)), indent = 0f, lineSpacing = 3f)
            y += 8

            // Paragraphs are separated by a little extra space, as on iOS.
            val paragraphs = answer.trim().split(Regex("\n+")).map { it.trim() }.filter { it.isNotEmpty() }
            paragraphs.forEachIndexed { i, paragraph ->
                drawFlowing(paragraph, textPaint(12.5f, walnut, serif()), indent = 14f, withRule = true, lineSpacing = 6f)
                if (i < paragraphs.lastIndex) y += 8
            }

            if (photo != null) {
                decodePhoto(photo)?.let { bmp ->
                    y += 12
                    val maxW = minOf(width - 14, 340f)
                    val maxH = 250f
                    val scale = minOf(maxW / bmp.width, maxH / bmp.height)
                    val w = bmp.width * scale
                    val h = bmp.height * scale
                    ensureSpace(h + 16)
                    val frame = RectF(left + 14, y, left + 14 + w, y + h)
                    val border = RectF(frame.left - 5, frame.top - 5, frame.right + 5, frame.bottom + 5)
                    canvas.drawRect(border, Paint().apply { color = Color.WHITE })
                    canvas.drawRect(border, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = rule; strokeWidth = 1f })
                    canvas.drawBitmap(bmp, null, frame, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
                    bmp.recycle()
                    y += h + 10
                }
            }

            y += 22
        }

        fun drawClosingQuote() {
            ensureSpace(120f)
            y += 20
            val ornament = textPaint(22f, gold, serif()).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText("❦", left + width / 2, y - ornament.ascent(), ornament)
            y += 38
            drawFlowing(t.footerQuote, textPaint(14f, walnutLight, serif(italic = true)), indent = 30f, align = Layout.Alignment.ALIGN_CENTER)
        }

        /** Draws text that can span several pages, splitting it between lines. */
        private fun drawFlowing(
            text: String,
            paint: TextPaint,
            indent: Float,
            withRule: Boolean = false,
            lineSpacing: Float = 0f,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        ) {
            if (text.isEmpty()) return
            val textWidth = width - indent * (if (withRule) 1 else 2)
            val x = left + indent
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, textWidth.toInt())
                .setAlignment(align)
                .setLineSpacing(lineSpacing, 1f)
                .setIncludePad(false)
                .build()

            var line = 0
            var emptyAttempts = 0
            while (line < layout.lineCount) {
                val available = bottom - y
                if (available < 30) { newPage(); continue }

                val startTop = layout.getLineTop(line)
                var end = line - 1
                while (end + 1 < layout.lineCount && layout.getLineBottom(end + 1) - startTop <= available) end++
                if (end < line) {
                    emptyAttempts++
                    if (emptyAttempts > 2) break
                    newPage()
                    continue
                }
                emptyAttempts = 0

                val chunkBottom = layout.getLineBottom(end)
                val height = (chunkBottom - startTop).toFloat()
                canvas.save()
                canvas.translate(x, y - startTop)
                canvas.clipRect(0f, startTop.toFloat(), textWidth, chunkBottom.toFloat())
                layout.draw(canvas)
                canvas.restore()

                if (withRule) {
                    canvas.drawLine(left + 2, y + 2, left + 2, y + height, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = withAlpha(gold, 0.7f); strokeWidth = 2f
                    })
                }

                y += height
                line = end + 1
                if (line < layout.lineCount) newPage()
            }
        }
    }

    /** Loads a photo at a size that prints sharply without bloating the PDF. */
    private fun decodePhoto(file: File): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 900) sample *= 2
        BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }.getOrNull()

    // endregion
}
