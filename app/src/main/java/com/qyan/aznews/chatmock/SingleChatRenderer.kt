package com.qyan.aznews.chatmock

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlin.math.max

/**
 * 单聊假截图：Canvas 绘制，与 [com.qyan.aznews.poster.PosterRenderer] 同宽 980。
 */
object SingleChatRenderer {
    private const val WIDTH = 980

    private val bgChat = Color.parseColor("#EDEDED")
    private val barWhite = Color.WHITE
    private val ink = Color.parseColor("#1A1A1A")
    private val mute = Color.parseColor("#999999")
    private val bubblePeer = Color.WHITE
    private val bubbleSelf = Color.parseColor("#95EC69")
    private val inputBg = Color.WHITE
    private val inputField = Color.parseColor("#F5F5F5")
    private val divider = Color.parseColor("#E0E0E0")

    private const val PAD_H = 36f
    private const val STATUS_H = 72f
    private const val HEADER_H = 112f
    private const val FOOTER_H = 132f
    private const val AVATAR = 84f
    private const val GAP_AVATAR = 20f
    private const val BUBBLE_PAD_H = 28f
    private const val BUBBLE_PAD_V = 22f
    private const val BUBBLE_RADIUS = 18f
    private const val MSG_GAP = 28f
    private const val TIME_H = 56f
    private const val MIN_BODY_H = 720f

    private class Command(val height: Int, val draw: (Canvas, Int) -> Unit)

    fun render(scene: SingleChatScene): Bitmap {
        val commands = mutableListOf<Command>()
        fun add(height: Float, draw: (Canvas, Int) -> Unit) {
            commands += Command(height.toInt().coerceAtLeast(0), draw)
        }
        fun gap(height: Float) = add(height) { _, _ -> }

        add(STATUS_H) { canvas, y -> drawStatusBar(canvas, y) }
        add(HEADER_H) { canvas, y -> drawHeader(canvas, y, scene.peerName) }

        var bodyContent = 0f
        scene.messages.forEach { message ->
            if (!message.timeDivider.isNullOrBlank()) {
                bodyContent += TIME_H
            }
            bodyContent += measureMessageRow(message.text) + MSG_GAP
        }
        if (scene.messages.isNotEmpty()) bodyContent -= MSG_GAP
        val bodyH = max(MIN_BODY_H, bodyContent)

        add(bodyH) { canvas, y -> drawMessages(canvas, y, bodyH, scene) }
        add(FOOTER_H) { canvas, y -> drawFooter(canvas, y) }
        gap(24f)

        val height = commands.sumOf { it.height }.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgChat)
        var y = 0
        commands.forEach { command ->
            command.draw(canvas, y)
            y += command.height
        }
        return bitmap
    }

    private fun drawStatusBar(canvas: Canvas, top: Int) {
        canvas.drawRect(0f, top.toFloat(), WIDTH.toFloat(), top + STATUS_H, fill(barWhite))
        val clock = textPaint(36f, ink, medium = true)
        canvas.drawText("9:41", PAD_H, top + STATUS_H * 0.62f, clock)
    }

    private fun drawHeader(canvas: Canvas, top: Int, title: String) {
        val bottom = top + HEADER_H
        canvas.drawRect(0f, top.toFloat(), WIDTH.toFloat(), bottom.toFloat(), fill(barWhite))
        canvas.drawRect(0f, bottom - 1f, WIDTH.toFloat(), bottom.toFloat(), fill(divider))

        val arrow = textPaint(52f, ink)
        canvas.drawText("‹", PAD_H - 8f, top + HEADER_H * 0.68f, arrow)

        val titlePaint = textPaint(40f, ink, medium = true)
        val tw = titlePaint.measureText(title)
        canvas.drawText(title, (WIDTH - tw) / 2f, top + HEADER_H * 0.68f, titlePaint)

        val more = textPaint(44f, ink, bold = true)
        canvas.drawText("⋯", WIDTH - PAD_H - more.measureText("⋯"), top + HEADER_H * 0.62f, more)
    }

    private fun drawFooter(canvas: Canvas, top: Int) {
        canvas.drawRect(0f, top.toFloat(), WIDTH.toFloat(), top + FOOTER_H, fill(inputBg))
        canvas.drawRect(0f, top.toFloat(), WIDTH.toFloat(), top + 1f, fill(divider))
        val field = RectF(PAD_H, top + 24f, WIDTH - PAD_H, top + FOOTER_H - 24f)
        canvas.drawRoundRect(field, 12f, 12f, fill(inputField))
        val hint = textPaint(36f, mute)
        canvas.drawText("输入消息…", field.left + 28f, field.centerY() + hint.textSize * 0.35f, hint)
    }

    private fun drawMessages(canvas: Canvas, top: Int, bodyH: Float, scene: SingleChatScene) {
        canvas.drawRect(0f, top.toFloat(), WIDTH.toFloat(), top + bodyH, fill(bgChat))
        var y = top + 32f
        val maxBubbleW = (WIDTH * 0.62f).toInt()
        scene.messages.forEach { message ->
            message.timeDivider?.takeIf { it.isNotBlank() }?.let { label ->
                val tp = textPaint(32f, mute)
                val tw = tp.measureText(label)
                canvas.drawText(label, (WIDTH - tw) / 2f, y + TIME_H * 0.55f, tp)
                y += TIME_H
            }
            val rowH = measureMessageRow(message.text)
            if (message.fromSelf) {
                drawSelfRow(canvas, y, rowH, maxBubbleW, message.text, scene.self)
            } else {
                drawPeerRow(canvas, y, rowH, maxBubbleW, message.text, scene.peer)
            }
            y += rowH + MSG_GAP
        }
    }

    private fun drawPeerRow(
        canvas: Canvas,
        y: Float,
        rowH: Float,
        maxBubbleW: Int,
        text: String,
        person: ChatPerson,
    ) {
        val avatarLeft = PAD_H
        drawAvatar(canvas, avatarLeft, y, person)
        val bubbleLeft = avatarLeft + AVATAR + GAP_AVATAR
        drawBubble(canvas, bubbleLeft, y, maxBubbleW, rowH, text, bubblePeer, alignEnd = false)
    }

    private fun drawSelfRow(
        canvas: Canvas,
        y: Float,
        rowH: Float,
        maxBubbleW: Int,
        text: String,
        person: ChatPerson,
    ) {
        val avatarLeft = WIDTH - PAD_H - AVATAR
        drawAvatar(canvas, avatarLeft, y, person)
        val zoneLeft = WIDTH - PAD_H - AVATAR - GAP_AVATAR - maxBubbleW
        drawBubble(canvas, zoneLeft, y, maxBubbleW, rowH, text, bubbleSelf, alignEnd = true)
    }

    private fun drawAvatar(canvas: Canvas, left: Float, top: Float, person: ChatPerson) {
        val cx = left + AVATAR / 2f
        val cy = top + AVATAR / 2f
        canvas.drawCircle(cx, cy, AVATAR / 2f, fill(person.avatarColor))
        val letter = textPaint(38f, Color.WHITE, medium = true)
        val lw = letter.measureText(person.avatarLetter)
        canvas.drawText(
            person.avatarLetter,
            cx - lw / 2f,
            cy + letter.textSize * 0.35f,
            letter,
        )
    }

    private fun drawBubble(
        canvas: Canvas,
        left: Float,
        top: Float,
        maxWidth: Int,
        rowH: Float,
        text: String,
        color: Int,
        alignEnd: Boolean,
    ) {
        val msgPaint = textPaint(42f, ink)
        val layout = layout(text, maxWidth - (BUBBLE_PAD_H * 2).toInt(), msgPaint)
        val contentW = (0 until layout.lineCount).maxOf { layout.getLineWidth(it) }
        val bubbleW = contentW + BUBBLE_PAD_H * 2
        val bubbleH = rowH
        val bubbleLeft = if (alignEnd) left + (maxWidth - bubbleW) else left
        val rect = RectF(bubbleLeft, top, bubbleLeft + bubbleW, top + bubbleH)
        canvas.drawRoundRect(rect, BUBBLE_RADIUS, BUBBLE_RADIUS, fill(color))
        canvas.save()
        canvas.translate(bubbleLeft + BUBBLE_PAD_H, top + BUBBLE_PAD_V)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun measureMessageRow(text: String): Float {
        val maxBubbleW = (WIDTH * 0.62f).toInt()
        val msgPaint = textPaint(42f, ink)
        val layout = layout(text.ifBlank { " " }, maxBubbleW - (BUBBLE_PAD_H * 2).toInt(), msgPaint)
        return layout.height + BUBBLE_PAD_V * 2
    }

    private fun layout(text: String, width: Int, paint: TextPaint): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setLineSpacing(0f, 1f)
            .build()
    }

    private fun textPaint(
        size: Float,
        color: Int,
        bold: Boolean = false,
        medium: Boolean = false,
    ): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = when {
                bold -> Typeface.create("sans-serif", Typeface.BOLD)
                medium -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
                else -> Typeface.create("sans-serif", Typeface.NORMAL)
            }
        }
    }

    private fun fill(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }
}
