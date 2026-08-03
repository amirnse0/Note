package com.abbas.notes.export

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.abbas.note.core.model.NoteExport
import com.abbas.note.core.model.settings.AppFontFamily
import com.abbas.note.core.model.settings.PersianFont
import com.abbas.notes.R
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a note into an A4 PDF (title, pictures with their captions, and the body text), using the
 * user's selected app font. Persian text uses the selected Persian font.
 */
object NotePdfExporter {

    private const val PAGE_WIDTH = 595 // A4 at 72 dpi, in PDF points
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    private val contentWidth: Int get() = (PAGE_WIDTH - 2 * MARGIN).toInt()

    /**
     * Builds the PDF and returns the created file (under filesDir/exports), or null if the note is
     * empty or an error occurs.
     */
    fun export(context: Context, data: NoteExport, typeface: Typeface): File? {
        val hasContent = data.title.isNotBlank() || data.body.isNotBlank() || data.images.isNotEmpty()
        if (!hasContent) return null

        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(pageInfo(pageNumber))
        var canvas: Canvas = page.canvas
        var y = MARGIN

        fun newPage() {
            document.finishPage(page)
            pageNumber += 1
            page = document.startPage(pageInfo(pageNumber))
            canvas = page.canvas
            y = MARGIN
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - MARGIN && y > MARGIN) newPage()
        }

        // Title
        if (data.title.isNotBlank()) {
            val titlePaint = TextPaint().apply {
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = 22f
                isAntiAlias = true
                color = 0xFF000000.toInt()
            }
            val layout = buildLayout(data.title, titlePaint)
            ensureSpace(layout.height.toFloat())
            drawLayout(canvas, layout, y)
            y += layout.height + 16f
        }

        // Body, paragraph by paragraph so it can flow across pages
        if (data.body.isNotBlank()) {
            val bodyPaint = TextPaint().apply {
                this.typeface = typeface
                textSize = 13f
                isAntiAlias = true
                color = 0xFF222222.toInt()
            }
            data.body.split("\n").forEach { paragraph ->
                val layout = buildLayout(if (paragraph.isEmpty()) " " else paragraph, bodyPaint)
                ensureSpace(layout.height.toFloat())
                drawLayout(canvas, layout, y)
                y += layout.height + 6f
            }
            y += 10f
        }

        // Pictures, each followed by its caption
        data.images.forEach { image ->
            val bitmap = try {
                BitmapFactory.decodeFile(image.path)
            } catch (e: Exception) {
                null
            }
            if (bitmap != null && bitmap.width > 0 && bitmap.height > 0) {
                val maxH = PAGE_HEIGHT - 2 * MARGIN
                val widthScale = contentWidth.toFloat() / bitmap.width
                var drawW = contentWidth.toFloat()
                var drawH = bitmap.height * widthScale
                if (drawH > maxH) {
                    val heightScale = maxH / bitmap.height
                    drawH = maxH
                    drawW = bitmap.width * heightScale
                }

                ensureSpace(drawH + 8f)
                val dst = Rect(
                    MARGIN.toInt(),
                    y.toInt(),
                    (MARGIN + drawW).toInt(),
                    (y + drawH).toInt(),
                )
                canvas.drawBitmap(bitmap, null, dst, null)
                y += drawH + 6f
                bitmap.recycle()

                if (image.caption.isNotBlank()) {
                    val captionPaint = TextPaint().apply {
                        this.typeface = Typeface.create(typeface, Typeface.ITALIC)
                        textSize = 11f
                        isAntiAlias = true
                        color = 0xFF555555.toInt()
                    }
                    val layout = buildLayout(image.caption, captionPaint)
                    ensureSpace(layout.height.toFloat())
                    drawLayout(canvas, layout, y)
                    y += layout.height + 14f
                } else {
                    y += 8f
                }
            }
        }

        document.finishPage(page)

        return try {
            val dir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(dir, "note_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            file
        } catch (e: Exception) {
            null
        } finally {
            document.close()
        }
    }

    private fun pageInfo(number: Int) =
        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, number).create()

    private fun buildLayout(text: String, paint: TextPaint): StaticLayout =
        StaticLayout.Builder
            .obtain(text, 0, text.length, paint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, top: Float) {
        canvas.save()
        canvas.translate(MARGIN, top)
        layout.draw(canvas)
        canvas.restore()
    }

    // --- Typeface resolution ---

    /** Resolves the PDF typeface from the app's font settings; Persian uses the Persian font. */
    fun resolveTypeface(
        context: Context,
        latinFont: AppFontFamily,
        persianFont: PersianFont,
        isPersian: Boolean,
    ): Typeface =
        if (isPersian) persianTypeface(context, persianFont) else latinTypeface(context, latinFont)

    /**
     * Maps a font to its `res/font` resource. Each downloadable font needs an entry here (and a
     * matching XML) so the exported PDF uses the same typeface the user sees in the app; anything
     * unmapped degrades gracefully to a generic family rather than failing the export.
     */
    private fun latinTypeface(context: Context, font: AppFontFamily): Typeface = when (font) {
        AppFontFamily.SYSTEM -> Typeface.DEFAULT
        AppFontFamily.SERIF -> Typeface.SERIF
        AppFontFamily.SANS_SERIF -> Typeface.SANS_SERIF
        AppFontFamily.MONOSPACE -> Typeface.MONOSPACE
        AppFontFamily.CURSIVE -> Typeface.DEFAULT
        AppFontFamily.ROBOTO -> fontOrDefault(context, R.font.roboto, Typeface.SANS_SERIF)
        AppFontFamily.LORA -> fontOrDefault(context, R.font.lora, Typeface.SERIF)
        AppFontFamily.MONTSERRAT -> fontOrDefault(context, R.font.montserrat, Typeface.SANS_SERIF)
        AppFontFamily.OPEN_SANS -> fontOrDefault(context, R.font.open_sans, Typeface.SANS_SERIF)
        AppFontFamily.NOTO_SERIF -> fontOrDefault(context, R.font.noto_serif, Typeface.SERIF)
        AppFontFamily.PT_SANS -> fontOrDefault(context, R.font.pt_sans, Typeface.SANS_SERIF)
        AppFontFamily.PT_SERIF -> fontOrDefault(context, R.font.pt_serif, Typeface.SERIF)
        AppFontFamily.NUNITO -> fontOrDefault(context, R.font.nunito, Typeface.SANS_SERIF)
        AppFontFamily.INTER -> fontOrDefault(context, R.font.inter, Typeface.SANS_SERIF)
        AppFontFamily.RUBIK -> fontOrDefault(context, R.font.rubik, Typeface.SANS_SERIF)
        AppFontFamily.MERRIWEATHER -> fontOrDefault(context, R.font.merriweather, Typeface.SERIF)
        AppFontFamily.FIRA_SANS -> fontOrDefault(context, R.font.fira_sans, Typeface.SANS_SERIF)
        AppFontFamily.JETBRAINS_MONO -> fontOrDefault(context, R.font.jetbrains_mono, Typeface.MONOSPACE)
        AppFontFamily.PLAYFAIR_DISPLAY -> fontOrDefault(context, R.font.playfair_display, Typeface.SERIF)
    }

    private fun persianTypeface(context: Context, font: PersianFont): Typeface = when (font) {
        PersianFont.SYSTEM -> Typeface.DEFAULT
        PersianFont.VAZIRMATN -> fontOrDefault(context, R.font.vazirmatn, Typeface.DEFAULT)
        PersianFont.NOTO_NASKH_ARABIC -> fontOrDefault(context, R.font.noto_naskh_arabic, Typeface.DEFAULT)
        PersianFont.NOTO_SANS_ARABIC -> fontOrDefault(context, R.font.noto_sans_arabic, Typeface.DEFAULT)
        PersianFont.MARKAZI_TEXT -> fontOrDefault(context, R.font.markazi_text, Typeface.DEFAULT)
        PersianFont.AMIRI -> fontOrDefault(context, R.font.amiri, Typeface.DEFAULT)
        PersianFont.SCHEHERAZADE_NEW -> fontOrDefault(context, R.font.scheherazade_new, Typeface.DEFAULT)
        PersianFont.CAIRO -> fontOrDefault(context, R.font.cairo, Typeface.DEFAULT)
        PersianFont.TAJAWAL -> fontOrDefault(context, R.font.tajawal, Typeface.DEFAULT)
        PersianFont.ALMARAI -> fontOrDefault(context, R.font.almarai, Typeface.DEFAULT)
        PersianFont.GULZAR -> fontOrDefault(context, R.font.gulzar, Typeface.DEFAULT)
        PersianFont.NOTO_KUFI_ARABIC -> fontOrDefault(context, R.font.noto_kufi_arabic, Typeface.DEFAULT)
        PersianFont.NOTO_NASTALIQ_URDU -> fontOrDefault(context, R.font.noto_nastaliq_urdu, Typeface.DEFAULT)
        PersianFont.LALEZAR -> fontOrDefault(context, R.font.lalezar, Typeface.DEFAULT)
        PersianFont.MIRZA -> fontOrDefault(context, R.font.mirza, Typeface.DEFAULT)
        PersianFont.REEM_KUFI -> fontOrDefault(context, R.font.reem_kufi, Typeface.DEFAULT)
        PersianFont.EL_MESSIRI -> fontOrDefault(context, R.font.el_messiri, Typeface.DEFAULT)
    }

    private fun fontOrDefault(context: Context, fontRes: Int, fallback: Typeface): Typeface =
        try {
            ResourcesCompat.getFont(context, fontRes) ?: fallback
        } catch (e: Exception) {
            fallback
        }
}
