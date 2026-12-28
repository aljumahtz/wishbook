package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.ChapterEntity
import com.example.data.MessageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class ExportEngine(private val context: Context) {

    private val exportsDir: File
        get() = File(context.filesDir, "exports").apply { mkdirs() }

    private val photosDir: File
        get() = File(context.filesDir, "photos").apply { mkdirs() }

    private fun serifTypeface(): Typeface =
        ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF

    private fun scriptTypeface(): Typeface =
        ResourcesCompat.getFont(context, R.font.great_vibes) ?: Typeface.SERIF

    private fun bodyTypeface(): Typeface =
        ResourcesCompat.getFont(context, R.font.lora) ?: Typeface.SERIF

    private fun arabicTypeface(): Typeface =
        ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF

    /** Securely copies a photo from zero-permission Android Photo Picker into internal storage. */
    suspend fun importPhoto(uri: Uri, qualityPercent: Int = 85): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Could not read selected image.")
            val original = input.use { BitmapFactory.decodeStream(it) }
                ?: throw IllegalStateException("Selected file is not a valid image.")

            // Downscale sensibly if huge to preserve smooth memory performance
            val maxDim = 1440
            val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height).coerceAtLeast(1))
            val scaled = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else original

            val dest = File(photosDir, "memory_${System.currentTimeMillis()}.jpg")
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, qualityPercent.coerceIn(50, 98), out)
            }
            if (scaled !== original) original.recycle()
            dest.absolutePath
        }
    }

    /** Renders a luxury high-resolution PNG bitmap of a single book page. */
    fun renderPageBitmap(
        message: MessageEntity,
        chapterTitle: String,
        width: Int = 1080,
        height: Int = 1440
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawStyledPage(canvas, message, chapterTitle, width, height)
        return bmp
    }

    private fun drawStyledPage(
        canvas: Canvas,
        message: MessageEntity,
        chapterTitle: String,
        w: Int,
        h: Int
    ) {
        val isIslamic = message.bgTheme == "EMERALD_PEACE" || message.arabicText.isNotBlank()
        val topColor = when (message.bgTheme) {
            "BLUSH" -> Color.parseColor("#FFFBF5")
            "GOLD_MIST" -> Color.parseColor("#FFFDF7")
            "EMERALD_PEACE" -> Color.parseColor("#F4FAF6")
            "ROSE_VELLUM" -> Color.parseColor("#FCF0F4")
            else -> Color.parseColor("#FFFBF5")
        }
        val bottomColor = when (message.bgTheme) {
            "BLUSH" -> Color.parseColor("#F6D4DE")
            "GOLD_MIST" -> Color.parseColor("#F5E7C1")
            "EMERALD_PEACE" -> Color.parseColor("#E3EFE8")
            "ROSE_VELLUM" -> Color.parseColor("#F1D7DF")
            else -> Color.parseColor("#F7EBDC")
        }

        val bgPaint = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(), topColor, bottomColor, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val borderColor = if (isIslamic) Color.parseColor("#C8A032") else Color.parseColor("#D4AF37")
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = (w * 0.005f).coerceAtLeast(3f)
        }
        val pad = w * 0.055f
        canvas.drawRoundRect(RectF(pad, pad, w - pad, h - pad), 24f, 24f, borderPaint)
        borderPaint.strokeWidth = (w * 0.002f).coerceAtLeast(1.5f)
        canvas.drawRoundRect(RectF(pad + 14f, pad + 14f, w - pad - 14f, h - pad - 14f), 18f, 18f, borderPaint)

        val titleAccent = if (isIslamic) Color.parseColor("#1F5D4E") else Color.parseColor("#6D1F3E")
        val inkColor = Color.parseColor("#2D1C22")
        val mutedColor = Color.parseColor("#7B5A65")

        // Header chapter label
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textAlign = Paint.Align.CENTER
            textSize = w * 0.025f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        var curY = h * 0.115f
        canvas.drawText(chapterTitle.uppercase(), w / 2f, curY, headerPaint)
        curY += h * 0.055f

        // Title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleAccent
            textSize = if (message.isFinalPage) w * 0.085f else w * 0.052f
            typeface = if (message.isFinalPage) scriptTypeface() else serifTypeface()
        }
        val contentWidth = (w * 0.78f).toInt()
        val titleLayout = StaticLayout.Builder.obtain(
            message.title, 0, message.title.length, titlePaint, contentWidth
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        canvas.save()
        canvas.translate((w - contentWidth) / 2f, curY)
        titleLayout.draw(canvas)
        canvas.restore()
        curY += titleLayout.height + h * 0.025f

        // Gold divider line
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 3f
        }
        canvas.drawLine(w * 0.28f, curY, w * 0.72f, curY, divPaint)
        curY += h * 0.032f

        // Optional photo portrait
        if (message.photoPath.isNotBlank()) {
            val photoBmp = loadPhotoBitmap(message.photoPath)
            if (photoBmp != null) {
                val diameter = w * 0.30f
                val cx = w / 2f
                val cy = curY + diameter / 2f
                val circlePath = Path().apply { addCircle(cx, cy, diameter / 2f, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(circlePath)
                val src = Rect(0, 0, photoBmp.width, photoBmp.height)
                val dst = RectF(cx - diameter / 2f, cy - diameter / 2f, cx + diameter / 2f, cy + diameter / 2f)
                canvas.drawBitmap(photoBmp, src, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
                val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    color = borderColor
                }
                canvas.drawCircle(cx, cy, diameter / 2f + 4f, ring)
                curY += diameter + h * 0.035f
            }
        }

        // Arabic dua text
        if (message.arabicText.isNotBlank()) {
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = titleAccent
                textSize = w * 0.052f
                typeface = arabicTypeface()
            }
            val arLayout = StaticLayout.Builder.obtain(
                message.arabicText, 0, message.arabicText.length, arabicPaint, contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            canvas.save()
            canvas.translate((w - contentWidth) / 2f, curY)
            arLayout.draw(canvas)
            canvas.restore()
            curY += arLayout.height + h * 0.02f

            if (message.transliteration.isNotBlank()) {
                val trPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = w * 0.029f
                    typeface = Typeface.create(bodyTypeface(), Typeface.ITALIC)
                }
                val trLayout = StaticLayout.Builder.obtain(
                    "\"${message.transliteration}\"", 0, message.transliteration.length + 2, trPaint, contentWidth
                ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
                canvas.save()
                canvas.translate((w - contentWidth) / 2f, curY)
                trLayout.draw(canvas)
                canvas.restore()
                curY += trLayout.height + h * 0.015f
            }
            if (message.englishTranslation.isNotBlank()) {
                val enPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = w * 0.027f
                    typeface = Typeface.SANS_SERIF
                }
                val txt = "EN: ${message.englishTranslation}\nSW: ${message.swahiliTranslation}\n(${message.referenceSource})"
                val enLayout = StaticLayout.Builder.obtain(txt, 0, txt.length, enPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(6f, 1.15f).build()
                canvas.save()
                canvas.translate((w - contentWidth) / 2f, curY)
                enLayout.draw(canvas)
                canvas.restore()
                curY += enLayout.height + h * 0.025f
            }
        }

        // Body message
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = if (message.arabicText.isNotBlank()) w * 0.028f else if (message.fontStyle == "HANDWRITTEN") w * 0.048f else w * 0.032f
            typeface = if (message.arabicText.isNotBlank()) bodyTypeface() else if (message.fontStyle == "HANDWRITTEN") scriptTypeface() else bodyTypeface()
        }
        val bodyLayout = StaticLayout.Builder.obtain(
            message.body, 0, message.body.length, bodyPaint, contentWidth
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(8f, 1.25f).build()
        canvas.save()
        canvas.translate((w - contentWidth) / 2f, curY)
        bodyLayout.draw(canvas)
        canvas.restore()

        // Signature at bottom (wrapped cleanly for longer personal signatures)
        val sigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleAccent
            textSize = w * 0.044f
            typeface = scriptTypeface()
        }
        val sigLayout = StaticLayout.Builder.obtain(
            message.signature, 0, message.signature.length, sigPaint, (w * 0.80f).toInt()
        ).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(4f, 1.1f).build()
        canvas.save()
        canvas.translate(w * 0.10f, h * 0.835f)
        sigLayout.draw(canvas)
        canvas.restore()

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textAlign = Paint.Align.CENTER
            textSize = w * 0.021f
        }
        canvas.drawText("A Special Book for Neema", w / 2f, h * 0.92f, footPaint)
    }

    private fun loadPhotoBitmap(path: String): Bitmap? {
        return runCatching {
            val resId = when (path) {
                "drawable:img_neema_portrait" -> R.drawable.img_neema_portrait
                "drawable:img_aljumahtz_portrait" -> R.drawable.img_aljumahtz_portrait
                "drawable:img_neema_cake" -> R.drawable.img_neema_cake
                "drawable:img_neema_graduation" -> R.drawable.img_neema_graduation
                "drawable:img_jesus_holding_neema" -> R.drawable.img_jesus_holding_neema
                else -> null
            }
            if (resId != null) {
                BitmapFactory.decodeResource(context.resources, resId)
            } else if (path.isNotBlank()) {
                BitmapFactory.decodeFile(path)
            } else null
        }.getOrNull()
    }

    suspend fun exportPagePng(message: MessageEntity, chapterTitle: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bmp = renderPageBitmap(message, chapterTitle, 1080, 1440)
                val out = File(exportsDir, "neema_page_${System.currentTimeMillis()}.png")
                FileOutputStream(out).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                bmp.recycle()
                out
            }
        }

    suspend fun exportBookPdf(
        chapters: List<ChapterEntity>,
        messages: List<MessageEntity>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val chapterMap = chapters.associateBy { it.id }
            val pdf = PdfDocument()
            val pageW = 595 // A4 points
            val pageH = 842

            // Cover page
            val coverInfo = PdfDocument.PageInfo.Builder(pageW, pageH, 1).create()
            val coverPage = pdf.startPage(coverInfo)
            val coverMsg = MessageEntity(
                chapterId = 0,
                title = "A Special Book for Neema",
                body = "A keepsake collection of love, Masomo Mema wishes, verified Islamic duas, encouragement, and memories crafted just for you.",
                signature = "From aljumahtz, the one who adores you the most ❤️",
                bgTheme = "ROSE_VELLUM",
                fontStyle = "SERIF",
                photoPath = "drawable:img_neema_portrait"
            )
            drawStyledPage(coverPage.canvas, coverMsg, "Luxury Keepsake Edition", pageW, pageH)
            pdf.finishPage(coverPage)

            messages.forEachIndexed { idx, msg ->
                val info = PdfDocument.PageInfo.Builder(pageW, pageH, idx + 2).create()
                val page = pdf.startPage(info)
                val chTitle = chapterMap[msg.chapterId]?.title ?: "Special Wishes"
                drawStyledPage(page.canvas, msg, chTitle, pageW, pageH)
                pdf.finishPage(page)
            }

            val out = File(exportsDir, "A_Special_Book_for_Neema_${System.currentTimeMillis()}.pdf")
            FileOutputStream(out).use { pdf.writeTo(it) }
            pdf.close()
            out
        }
    }

    /**
     * Renders actual animated video frames into a real H.264 MP4 file using MediaCodec + MediaMuxer:
     * book cover opening rotation, glowing gold particles, falling rose petals, animated portrait,
     * page-turn curl wipes between featured pages, and "With Love" closing signature.
     */
    suspend fun exportAnimatedMp4(
        featuredMessages: List<MessageEntity>,
        chapterMap: Map<Long, String>,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val width = 720
            val height = 960
            val fps = 15
            val bitRate = 2_000_000
            val outFile = File(exportsDir, "Neema_Animated_Book_${System.currentTimeMillis()}.mp4")

            val pagesToShow = featuredMessages.take(6).ifEmpty {
                listOf(
                    MessageEntity(
                        chapterId = 0,
                        title = "With Love",
                        body = "Neema, may your dreams take flight and your journey be filled with blessings.",
                        signature = "From aljumahtz, the one who adores you the most ❤️",
                        photoPath = "drawable:img_neema_portrait",
                        isFinalPage = true
                    )
                )
            }

            // Pre-render high quality page bitmaps once so frame encoding stays super fast
            val renderedPages = pagesToShow.map { msg ->
                renderPageBitmap(msg, chapterMap[msg.chapterId] ?: "A Special Book", width, height)
            }
            val coverBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bmp ->
                val c = Canvas(bmp)
                drawStyledPage(
                    c,
                    MessageEntity(
                        chapterId = 0,
                        title = "A Special Book for Neema",
                        body = "Love • Masomo Mema • Verified Duas",
                        signature = "From aljumahtz, the one who adores you the most ❤️",
                        bgTheme = "BLUSH",
                        photoPath = "drawable:img_neema_portrait"
                    ),
                    "Keepsake Storybook",
                    width,
                    height
                )
            }

            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
                setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()

            val frameBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val frameCanvas = Canvas(frameBmp)
            val argbPixels = IntArray(width * height)
            val yuvBytes = ByteArray(width * height * 3 / 2)

            val coverFrames = fps * 2
            val framesPerPage = fps * 2 + (fps / 2)
            val totalFrames = coverFrames + renderedPages.size * framesPerPage

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) codec.signalEndOfInputStream()
                while (true) {
                    val outIdx = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (muxerStarted) error("Format changed twice")
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                        outIdx >= 0 -> {
                            val encoded = codec.getOutputBuffer(outIdx) ?: break
                            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerStarted) {
                                encoded.position(bufferInfo.offset)
                                encoded.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encoded, bufferInfo)
                            }
                            codec.releaseOutputBuffer(outIdx, false)
                            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                        }
                    }
                }
            }

            try {
                for (f in 0 until totalFrames) {
                    val t = f.toFloat() / fps
                    frameCanvas.drawColor(Color.parseColor("#6D1F3E"))

                    if (f < coverFrames) {
                        val p = f.toFloat() / coverFrames
                        val openFactor = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        frameCanvas.drawBitmap(renderedPages.first(), 0f, 0f, null)
                        // Realistic hinged cover swinging horizontally away
                        val cw = width * (1f - openFactor)
                        if (cw > 2f) {
                            frameCanvas.drawBitmap(
                                coverBmp,
                                Rect(0, 0, width, height),
                                RectF(0f, 0f, cw, height.toFloat()),
                                null
                            )
                            val shadow = Paint().apply { color = Color.argb((110 * openFactor).toInt(), 0, 0, 0) }
                            frameCanvas.drawRect(cw, 0f, (cw + 28f).coerceAtMost(width.toFloat()), height.toFloat(), shadow)
                        }
                    } else {
                        val idx = ((f - coverFrames) / framesPerPage).coerceIn(0, renderedPages.lastIndex)
                        val localF = (f - coverFrames) % framesPerPage
                        val nextIdx = (idx + 1).coerceAtMost(renderedPages.lastIndex)
                        val cur = renderedPages[idx]
                        val next = renderedPages[nextIdx]
                        val zoom = 1f + 0.03f * sin(localF.toFloat() / framesPerPage * PI).toFloat()
                        val dx = (width * (zoom - 1f)) / 2f
                        val dy = (height * (zoom - 1f)) / 2f

                        val wipeStart = (framesPerPage * 0.72f).toInt()
                        if (localF >= wipeStart && idx < renderedPages.lastIndex) {
                            val wp = (localF - wipeStart).toFloat() / (framesPerPage - wipeStart)
                            val foldX = width * (1f - wp)
                            frameCanvas.drawBitmap(next, 0f, 0f, null)
                            frameCanvas.save()
                            frameCanvas.clipRect(0f, 0f, foldX, height.toFloat())
                            frameCanvas.drawBitmap(cur, Rect(0, 0, width, height), RectF(-dx, -dy, width + dx, height + dy), null)
                            frameCanvas.restore()
                            // Curved paper sheen highlight along page fold
                            val curlPaint = Paint().apply {
                                shader = LinearGradient(
                                    (foldX - 24f).coerceAtLeast(0f), 0f,
                                    (foldX + 26f).coerceAtMost(width.toFloat()), 0f,
                                    intArrayOf(Color.TRANSPARENT, Color.argb(170, 255, 251, 245), Color.argb(95, 0, 0, 0)),
                                    null, Shader.TileMode.CLAMP
                                )
                            }
                            frameCanvas.drawRect(foldX - 24f, 0f, foldX + 26f, height.toFloat(), curlPaint)
                        } else {
                            frameCanvas.drawBitmap(cur, Rect(0, 0, width, height), RectF(-dx, -dy, width + dx, height + dy), null)
                        }
                    }

                    // Animated golden sparkles & floating rose petals on every frame!
                    val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                    for (pIdx in 0..9) {
                        val px = ((pIdx * 83f + sin(t * 1.4f + pIdx) * 32f) % width + width) % width
                        val py = ((t * (42f + pIdx * 6f) + pIdx * 95f) % height)
                        petalPaint.color = if (pIdx % 2 == 0) Color.argb(150, 243, 182, 200) else Color.argb(190, 212, 175, 55)
                        frameCanvas.drawCircle(px, py, if (pIdx % 2 == 0) 7f else 3.5f, petalPaint)
                    }

                    // Encode ARGB frame -> NV12/I420 YUV buffer
                    frameBmp.getPixels(argbPixels, 0, width, 0, 0, width, height)
                    encodeYuv420(yuvBytes, argbPixels, width, height)

                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            val bytesToWrite = yuvBytes.size.coerceAtMost(inBuf.remaining())
                            inBuf.put(yuvBytes, 0, bytesToWrite)
                            val ptsUs = (f * 1_000_000L) / fps
                            val flags = if (f == totalFrames - 1) MediaCodec.BUFFER_FLAG_END_OF_STREAM else 0
                            codec.queueInputBuffer(inIdx, 0, bytesToWrite, ptsUs, flags)
                        }
                    }
                    drainEncoder(endOfStream = (f == totalFrames - 1))
                    onProgress((f + 1).toFloat() / totalFrames)
                }
            } finally {
                renderedPages.forEach { it.recycle() }
                coverBmp.recycle()
                frameBmp.recycle()
                runCatching { codec.stop() }
                runCatching { codec.release() }
                if (muxerStarted) {
                    runCatching { muxer.stop() }
                }
                runCatching { muxer.release() }
            }

            if (!outFile.exists() || outFile.length() == 0L) {
                throw IllegalStateException("Video encoder did not produce output on this device.")
            }
            outFile
        }
    }

    private fun encodeYuv420(yuv: ByteArray, argb: IntArray, width: Int, height: Int) {
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize
        var index = 0
        for (j in 0 until height) {
            for (i in 0 until width) {
                val c = argb[index++]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                yuv[yIndex++] = y.coerceIn(0, 255).toByte()
                if (j % 2 == 0 && i % 2 == 0 && uvIndex + 1 < yuv.size) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    yuv[uvIndex++] = u.coerceIn(0, 255).toByte()
                    yuv[uvIndex++] = v.coerceIn(0, 255).toByte()
                }
            }
        }
    }

    fun shareText(text: String, subject: String = "A Special Book for Neema") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share Wish with Neema").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun shareFile(file: File, mimeType: String, title: String, preferWhatsApp: Boolean = false) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "A Special Book for Neema ❤️")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (preferWhatsApp) {
                setPackage("com.whatsapp")
            }
        }
        val safeIntent = if (preferWhatsApp && intent.resolveActivity(context.packageManager) == null) {
            intent.setPackage(null)
            Intent.createChooser(intent, title)
        } else if (!preferWhatsApp) {
            Intent.createChooser(intent, title)
        } else {
            intent
        }
        safeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(safeIntent) }
    }

    private fun drawableToDataUri(resId: Int, maxDim: Int = 240): String {
        return runCatching {
            val raw = BitmapFactory.decodeResource(context.resources, resId) ?: return ""
            val scale = minOf(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
            val scaled = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else raw
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 78, baos)
            if (scaled !== raw) raw.recycle()
            raw.recycle()
            val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrDefault("")
    }

    /**
     * Exports a complete, self-contained interactive HTML5 website edition of Neema's book
     * that can be opened directly in any mobile or desktop web browser or shared as a web page.
     */
    suspend fun exportBookHtml(
        chapters: List<ChapterEntity>,
        messages: List<MessageEntity>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val neemaDataUri = drawableToDataUri(R.drawable.img_neema_portrait, 260)
            val aljumahtzDataUri = drawableToDataUri(R.drawable.img_aljumahtz_portrait, 220)
            val chapterMap = chapters.associateBy { it.id }

            val pagesJson = JSONArray()
            messages.forEach { msg ->
                val ch = chapterMap[msg.chapterId]
                pagesJson.put(
                    JSONObject().apply {
                        put("id", msg.id)
                        put("chapterId", msg.chapterId)
                        put("chapterTitle", ch?.title ?: "Special Wishes")
                        put("title", msg.title)
                        put("body", msg.body)
                        put("arabicText", msg.arabicText)
                        put("transliteration", msg.transliteration)
                        put("englishTranslation", msg.englishTranslation)
                        put("swahiliTranslation", msg.swahiliTranslation)
                        put("referenceSource", msg.referenceSource)
                        put("signature", msg.signature)
                        put("category", msg.category)
                        put("isIslamic", msg.bgTheme == "EMERALD_PEACE" || msg.arabicText.isNotBlank())
                        put("isFinal", msg.isFinalPage)
                    }
                )
            }

            val chaptersJson = JSONArray()
            chapters.forEach { ch ->
                chaptersJson.put(
                    JSONObject().apply {
                        put("id", ch.id)
                        put("title", ch.title)
                    }
                )
            }

            val payload = JSONObject().apply {
                put("neemaImg", neemaDataUri)
                put("aljumahtzImg", aljumahtzDataUri)
                put("chapters", chaptersJson)
                put("pages", pagesJson)
            }.toString().replace("</", "<\\/")

            val html = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>A Special Book for Neema</title>
  <style>
    :root {
      --rose: #8F2E52;
      --rose-deep: #6D1F3E;
      --blush: #FCE8EE;
      --ivory: #FFFBF5;
      --gold: #D4AF37;
      --ink: #2D1C22;
      --muted: #7B5A65;
      --emerald: #1F5D4E;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0;
      min-height: 100vh;
      font-family: Georgia, "Times New Roman", serif;
      color: var(--ink);
      background: radial-gradient(circle at top, #fff6f9 0%, #f8dce6 48%, #eed0dc 100%);
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px 14px 40px;
    }
    .shell { width: 100%; max-width: 720px; }
    .cover, .reader {
      background: linear-gradient(180deg, var(--ivory) 0%, #fff4f7 100%);
      border: 2px solid rgba(212, 175, 55, 0.72);
      border-radius: 26px;
      padding: 28px 22px;
      box-shadow: 0 22px 60px rgba(109, 31, 62, 0.22);
      position: relative;
      overflow: hidden;
    }
    .cover {
      background: linear-gradient(160deg, var(--rose-deep), var(--rose), #a83c63);
      color: #fff8eb;
      text-align: center;
    }
    .portraits { display: flex; justify-content: center; gap: 14px; margin-bottom: 16px; }
    .portrait {
      width: 96px; height: 96px; border-radius: 50%; object-fit: cover;
      border: 3px solid var(--gold); box-shadow: 0 8px 20px rgba(0,0,0,0.28);
      background: var(--blush);
    }
    h1 { margin: 8px 0 6px; font-size: clamp(1.9rem, 4.5vw, 2.7rem); color: #ffe7a8; }
    .subtitle { margin: 0 auto 18px; max-width: 480px; line-height: 1.55; opacity: 0.94; font-size: 1rem; }
    .sig-cover { color: #ffe7a8; font-style: italic; font-size: 1.05rem; margin-bottom: 20px; }
    .btn {
      appearance: none; border: 1.5px solid var(--gold); border-radius: 999px;
      background: linear-gradient(135deg, #a3365e, var(--rose-deep));
      color: #fffaf0; padding: 12px 24px; font-size: 1rem; font-weight: 600;
      cursor: pointer; transition: transform .15s ease, box-shadow .15s ease;
      font-family: inherit;
    }
    .btn:hover { transform: translateY(-1px); box-shadow: 0 8px 18px rgba(109,31,62,.25); }
    .btn.secondary { background: var(--ivory); color: var(--rose-deep); }
    .btn:disabled { opacity: 0.4; cursor: not-allowed; transform: none; }
    .chips { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; margin: 14px 0 18px; }
    .chip {
      border: 1px solid rgba(143, 46, 82, 0.25); background: rgba(255,251,245,0.88);
      color: var(--rose-deep); border-radius: 999px; padding: 6px 12px;
      font-size: 0.85rem; cursor: pointer; font-family: system-ui, sans-serif;
    }
    .chip.active { background: var(--rose); color: #fff; border-color: var(--rose); }
    .hidden { display: none; }
    .chapter-tag {
      text-align: center; text-transform: uppercase; letter-spacing: 0.14em;
      font-size: 0.78rem; color: var(--muted); font-family: system-ui, sans-serif; font-weight: 700;
    }
    .page-title { text-align: center; color: var(--rose-deep); font-size: clamp(1.45rem, 3.8vw, 2rem); margin: 10px 0 8px; }
    .page-title.islamic { color: var(--emerald); }
    .divider { height: 2px; width: 120px; margin: 12px auto 18px; background: linear-gradient(90deg, transparent, var(--gold), transparent); }
    .arabic { direction: rtl; text-align: center; font-size: 1.55rem; line-height: 1.9; color: var(--emerald); margin: 10px 0; }
    .translit { text-align: center; font-style: italic; color: var(--muted); margin: 6px 0 12px; }
    .translations {
      background: rgba(31, 93, 78, 0.06); border-left: 3px solid var(--gold);
      border-radius: 10px; padding: 12px 14px; margin: 10px 0 16px; font-size: 0.95rem; line-height: 1.5;
    }
    .body-text { font-size: 1.12rem; line-height: 1.75; text-align: center; white-space: pre-line; margin: 12px 0 22px; }
    .signature { text-align: center; font-style: italic; font-weight: 600; color: var(--rose); font-size: 1.05rem; margin-top: 12px; }
    .controls { display: flex; align-items: center; justify-content: space-between; gap: 10px; margin-top: 22px; flex-wrap: wrap; }
    .counter { font-family: system-ui, sans-serif; font-size: 0.9rem; color: var(--muted); font-weight: 600; }
  </style>
</head>
<body>
  <div class="shell">
    <section id="cover-view" class="cover">
      <div class="portraits">
        <img id="cover-neema" class="portrait" alt="Neema" />
        <img id="cover-aljumahtz" class="portrait" alt="aljumahtz" />
      </div>
      <h1>A Special Book for Neema</h1>
      <p class="subtitle">A luxury interactive keepsake of love, Masomo Mema wishes, encouragement, and verified Islamic duas.</p>
      <p class="sig-cover">From aljumahtz, the one who adores you the most ❤️</p>
      <button id="open-btn" class="btn">Open My Book</button>
    </section>

    <div id="chapter-bar" class="chips hidden"></div>

    <section id="reader-view" class="reader hidden">
      <div id="chapter-tag" class="chapter-tag"></div>
      <h2 id="page-title" class="page-title"></h2>
      <div class="divider"></div>
      <div id="dua-block" class="hidden">
        <div id="arabic-text" class="arabic"></div>
        <div id="translit-text" class="translit"></div>
        <div id="trans-box" class="translations"></div>
      </div>
      <p id="body-text" class="body-text"></p>
      <p id="sig-text" class="signature"></p>
      <div class="controls">
        <button id="prev-btn" class="btn secondary">← Previous</button>
        <span id="counter" class="counter"></span>
        <button id="next-btn" class="btn">Next →</button>
      </div>
      <div style="text-align:center;margin-top:14px;">
        <button id="close-btn" class="chip">Back to Book Cover</button>
      </div>
    </section>
  </div>
  <script id="book-data" type="application/json">$payload</script>
  <script>
    (function() {
      var data = JSON.parse(document.getElementById('book-data').textContent);
      var pages = data.pages || [];
      var chapters = data.chapters || [];
      var index = 0;

      var neemaEl = document.getElementById('cover-neema');
      var aljEl = document.getElementById('cover-aljumahtz');
      if (data.neemaImg) neemaEl.src = data.neemaImg; else neemaEl.style.display = 'none';
      if (data.aljumahtzImg) aljEl.src = data.aljumahtzImg; else aljEl.style.display = 'none';

      var coverView = document.getElementById('cover-view');
      var readerView = document.getElementById('reader-view');
      var chapterBar = document.getElementById('chapter-bar');

      function renderChapters() {
        chapterBar.textContent = '';
        chapters.forEach(function(ch) {
          var firstIdx = pages.findIndex(function(p) { return p.chapterId === ch.id; });
          if (firstIdx < 0) return;
          var btn = document.createElement('button');
          btn.className = 'chip';
          btn.textContent = ch.title;
          btn.dataset.chapterId = String(ch.id);
          btn.onclick = function() { index = firstIdx; renderPage(); };
          chapterBar.appendChild(btn);
        });
      }

      function renderPage() {
        if (!pages.length) return;
        if (index < 0) index = 0;
        if (index >= pages.length) index = pages.length - 1;
        var p = pages[index];

        document.getElementById('chapter-tag').textContent = p.chapterTitle || 'Special Wishes';
        var titleEl = document.getElementById('page-title');
        titleEl.textContent = p.title || '';
        titleEl.className = 'page-title' + (p.isIslamic ? ' islamic' : '');

        var duaBlock = document.getElementById('dua-block');
        if (p.arabicText) {
          duaBlock.classList.remove('hidden');
          document.getElementById('arabic-text').textContent = p.arabicText;
          document.getElementById('translit-text').textContent = p.transliteration ? ('"' + p.transliteration + '"') : '';
          var transBox = document.getElementById('trans-box');
          transBox.textContent =
            (p.englishTranslation ? ('EN: ' + p.englishTranslation + '\n') : '') +
            (p.swahiliTranslation ? ('SW: ' + p.swahiliTranslation + '\n') : '') +
            (p.referenceSource ? ('(' + p.referenceSource + ')') : '');
          transBox.style.whiteSpace = 'pre-line';
        } else {
          duaBlock.classList.add('hidden');
        }

        document.getElementById('body-text').textContent = p.body || '';
        document.getElementById('sig-text').textContent = p.signature || '';
        document.getElementById('counter').textContent = 'Page ' + (index + 1) + ' of ' + pages.length;
        document.getElementById('prev-btn').disabled = index === 0;
        document.getElementById('next-btn').disabled = index >= pages.length - 1;

        Array.prototype.forEach.call(chapterBar.children, function(chip) {
          chip.classList.toggle('active', chip.dataset.chapterId === String(p.chapterId));
        });
      }

      document.getElementById('open-btn').onclick = function() {
        coverView.classList.add('hidden');
        chapterBar.classList.remove('hidden');
        readerView.classList.remove('hidden');
        renderChapters();
        renderPage();
      };
      document.getElementById('close-btn').onclick = function() {
        readerView.classList.add('hidden');
        chapterBar.classList.add('hidden');
        coverView.classList.remove('hidden');
      };
      document.getElementById('prev-btn').onclick = function() { index--; renderPage(); };
      document.getElementById('next-btn').onclick = function() { index++; renderPage(); };
      document.addEventListener('keydown', function(e) {
        if (readerView.classList.contains('hidden')) return;
        if (e.key === 'ArrowRight' && index < pages.length - 1) { index++; renderPage(); }
        if (e.key === 'ArrowLeft' && index > 0) { index--; renderPage(); }
      });
    })();
  </script>
</body>
</html>
            """.trimIndent()

            val out = File(exportsDir, "A_Special_Book_for_Neema_Website_${System.currentTimeMillis()}.html")
            out.writeText(html, Charsets.UTF_8)
            out
        }
    }

    fun openHtmlInBrowser(file: File): Boolean {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "text/html")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "Open Book as Website").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
