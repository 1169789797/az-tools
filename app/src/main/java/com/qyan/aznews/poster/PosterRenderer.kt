package com.qyan.aznews.poster

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.qyan.aznews.section.Cell
import com.qyan.aznews.section.CellRow
import com.qyan.aznews.section.LineRow
import com.qyan.aznews.section.Tone

/**
 * 把一张海报画成位图。版式靠近「每日 60 秒」那种红字长图：
 * 顶区：上行英文星期与公历，下行中文星期、左右横线夹标题、农历，下面是正文和今日一句。
 */
object PosterRenderer {
    private const val WIDTH = 980
    /** 双边框：外圈相对画布四边向内偏移（px）。 */
    private const val INNER_BORDER_INSET = 12f
    private const val DOUBLE_BORDER_OUTER_WIDTH = 1f
    private const val DOUBLE_BORDER_GAP = 3f
    private const val DOUBLE_BORDER_INNER_WIDTH = 2f
    /** 正文相对内层 #dedede 边框内侧的左右留白。 */
    private const val PAD_AFTER_BORDER = 32f
    /** 正文左/右 x：内层边框内缘 + [PAD_AFTER_BORDER]。 */
    private val PAD =
        INNER_BORDER_INSET +
            DOUBLE_BORDER_OUTER_WIDTH +
            DOUBLE_BORDER_GAP +
            DOUBLE_BORDER_INNER_WIDTH +
            PAD_AFTER_BORDER
    private val outerBorderColor = Color.parseColor("#EDEDED")
    private val innerBorderColor = Color.parseColor("#DEDEDE")

    private var fontDelta = 0f
    private var activePalette: PosterPalette = PosterPalettes.forToday()
    private var activeHeaderStyle: PosterHeaderStyle = PosterHeaderStyle.Band

    private val ink = Color.parseColor("#1C1C1C")
    private val mute = Color.parseColor("#8E8A86")
    private val down = Color.parseColor("#0E8A43")
    private val quoteBlue = Color.parseColor("#3964FE")
    private val leaf = Color.parseColor("#246B3A")
    private val leafSoft = Color.parseColor("#E7F3E4")
    private val leafCard = Color.parseColor("#F4F8F3")
    private val leafLine = Color.parseColor("#D3E6D2")
    private val tipPaper = Color.parseColor("#FFF6E8")
    private val tipInk = Color.parseColor("#8A5A20")

    private class Command(val height: Int, val draw: (Canvas, Int) -> Unit)

    fun render(
        poster: Poster,
        fontScale: PosterFontScale = PosterFontScale.Small,
        toolIcon: Bitmap? = null,
        palette: PosterPalette = PosterPalettes.forToday(),
        headerStyle: PosterHeaderStyle = PosterHeaderStyle.Band,
    ): Bitmap {
        fontDelta = fontScale.delta
        activePalette = palette
        activeHeaderStyle = headerStyle
        try {
            return renderInner(poster, toolIcon)
        } finally {
            fontDelta = 0f
        }
    }

    private fun renderInner(poster: Poster, toolIcon: Bitmap?): Bitmap {
        val commands = mutableListOf<Command>()
        fun add(height: Float, draw: (Canvas, Int) -> Unit) {
            commands += Command(height.toInt().coerceAtLeast(0), draw)
        }
        fun gap(height: Float) = add(height) { _, _ -> }

        gap(44f)
        drawHeader(poster, activeHeaderStyle, ::add)
        gap(28f)
        poster.kicker?.takeIf { it.isNotBlank() }?.let { kicker ->
            drawKicker(kicker, ::add)
            gap(28f)
        }

        poster.blocks.forEachIndexed { index, block ->
            if (index > 0) gap(12f)
            drawBlock(block, ::add)
        }

        gap(36f)
        drawQuoteRow(poster, toolIcon, ::add)
        poster.disclaimer?.let { drawDisclaimer(it, ::add) }
        gap(56f)

        val height = commands.sumOf { it.height }.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(activePalette.paper)
        var y = 0
        commands.forEach { command ->
            command.draw(canvas, y)
            y += command.height
        }
        drawInnerBorder(canvas, height.toFloat())
        return bitmap
    }

    /** 双边框：外 #ededed 1px、间距 3px、内 #dedede 2px；不扩大导出尺寸。 */
    private fun drawInnerBorder(canvas: Canvas, height: Float) {
        val inset = INNER_BORDER_INSET
        val outerHalf = DOUBLE_BORDER_OUTER_WIDTH / 2f
        val innerHalf = DOUBLE_BORDER_INNER_WIDTH / 2f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        stroke.color = outerBorderColor
        stroke.strokeWidth = DOUBLE_BORDER_OUTER_WIDTH
        canvas.drawRect(
            inset + outerHalf,
            inset + outerHalf,
            WIDTH - inset - outerHalf,
            height - inset - outerHalf,
            stroke,
        )
        val innerPath = inset + DOUBLE_BORDER_OUTER_WIDTH + DOUBLE_BORDER_GAP + innerHalf
        stroke.color = innerBorderColor
        stroke.strokeWidth = DOUBLE_BORDER_INNER_WIDTH
        canvas.drawRect(
            innerPath,
            innerPath,
            WIDTH - innerPath,
            height - innerPath,
            stroke,
        )
    }

    private fun drawHeader(
        poster: Poster,
        style: PosterHeaderStyle,
        add: (Float, (Canvas, Int) -> Unit) -> Unit,
    ) {
        when (style) {
            PosterHeaderStyle.Band -> drawHeaderBand(poster, add)
            PosterHeaderStyle.Calendar -> drawHeaderCalendar(poster, add)
        }
    }

    /** 报头带：浅底居中品牌、短横线、星期，底行公历与农历。 */
    private fun drawHeaderBand(poster: Poster, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val accent = activePalette.accent
        val brand = paint(46f, accent, bold = true, scale = false)
        val en = paint(22f, accent, medium = true, scale = false).apply { letterSpacing = 0.08f }
        val zh = paint(42f, accent, bold = true, scale = false)
        val solarPaint = paint(24f, ink, medium = true, scale = false)
        val lunarPaint = paint(22f, mute, scale = false)

        val solarText = poster.solarTop + poster.solarBottom
        val lunarText = poster.lunarTop + poster.lunarBottom

        val padTop = 28f
        val padBottom = 22f
        val gapAfterBrand = 14f
        val barGap = 14f
        val gapAfterWeek = 16f
        val metaH = lineHeight(solarPaint)
        val blockH = lineHeight(brand) + gapAfterBrand + 2f + barGap +
            lineHeight(en) + 6f + lineHeight(zh) + gapAfterWeek + metaH
        val headerH = padTop + blockH + padBottom + 8f
        val corner = 16f

        fit(brand, poster.banner, WIDTH * 0.72f, 46f)

        add(headerH) { canvas, topInt ->
            val top = topInt.toFloat()
            val leftX = PAD
            val rightX = WIDTH - PAD
            val centerX = WIDTH / 2f
            val bandBottom = top + padTop + blockH + padBottom

            val bandRect = RectF(leftX, top, rightX, bandBottom)
            canvas.drawRoundRect(bandRect, corner, corner, fill(activePalette.previewSurface))

            var cy = top + padTop
            drawCentered(canvas, poster.banner, centerX, cy, brand)
            cy += lineHeight(brand) + gapAfterBrand

            val barW = 168f
            val barY = cy + 1f
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                strokeWidth = 2.5f
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(centerX - barW / 2f, barY, centerX + barW / 2f, barY, barPaint)
            cy += 2f + barGap

            drawCentered(canvas, poster.weekdayEn, centerX, cy, en)
            cy += lineHeight(en) + 6f
            drawCentered(canvas, poster.weekdayZh, centerX, cy, zh)
            cy += lineHeight(zh) + gapAfterWeek

            drawTop(canvas, solarText, leftX + 20f, cy, solarPaint)
            val lunarW = lunarPaint.measureText(lunarText)
            drawTop(canvas, lunarText, rightX - 20f - lunarW, cy, lunarPaint)

            drawHeaderRule(canvas, leftX, rightX, top + headerH - 1.5f)
        }
    }

    /** 居中版：品牌与日期居中叠放，星期一行带渐变线，无特大日号。 */
    private fun drawHeaderCalendar(poster: Poster, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val accent = activePalette.accent
        val brand = paint(44f, accent, bold = true, scale = false)
        val solarPaint = paint(28f, ink, medium = true, scale = false)
        val weekPaint = paint(26f, accent, bold = true, scale = false)
        val lunarPaint = paint(22f, mute, scale = false)

        val solarText = poster.solarTop + poster.solarBottom
        val lunarText = poster.lunarTop + poster.lunarBottom
        val weekLine = "${poster.weekdayEn} · ${poster.weekdayZh}"

        val padV = 32f
        val g1 = 14f
        val g2 = 16f
        val g3 = 10f
        val blockH = lineHeight(brand) + g1 + lineHeight(solarPaint) + g2 +
            lineHeight(weekPaint) + g3 + lineHeight(lunarPaint)
        val headerH = padV + blockH + padV

        fit(brand, poster.banner, WIDTH * 0.72f, 44f)

        add(headerH) { canvas, topInt ->
            val top = topInt.toFloat()
            val leftX = PAD
            val rightX = WIDTH - PAD
            val centerX = WIDTH / 2f

            var cy = top + padV
            drawCentered(canvas, poster.banner, centerX, cy, brand)
            cy += lineHeight(brand) + g1
            drawCentered(canvas, solarText, centerX, cy, solarPaint)
            cy += lineHeight(solarPaint) + g2

            val weekW = weekPaint.measureText(weekLine)
            val fadeLen = 36f
            val centerGap = 12f
            val lineY = cy + lineHeight(weekPaint) / 2f
            drawFadeRule(
                canvas,
                centerX - weekW / 2f - centerGap - fadeLen,
                centerX - weekW / 2f - centerGap,
                lineY,
                fadeInAtEnd = true,
            )
            drawFadeRule(
                canvas,
                centerX + weekW / 2f + centerGap,
                centerX + weekW / 2f + centerGap + fadeLen,
                lineY,
                fadeInAtEnd = false,
            )
            drawCentered(canvas, weekLine, centerX, cy, weekPaint)
            cy += lineHeight(weekPaint) + g3
            drawCentered(canvas, lunarText, centerX, cy, lunarPaint)

            drawHeaderRule(canvas, leftX, rightX, top + headerH - 1.5f)
        }
    }

    private fun drawHeaderRule(canvas: Canvas, leftX: Float, rightX: Float, y: Float) {
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = activePalette.line
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
        }
        canvas.drawLine(leftX, y, rightX, y, rulePaint)
    }

    /** 约 10px 横线，一端实色、一端透明。 */
    private fun drawFadeRule(
        canvas: Canvas,
        xStart: Float,
        xEnd: Float,
        y: Float,
        fadeInAtEnd: Boolean,
    ) {
        val ruleColor = activePalette.line
        val startColor = if (fadeInAtEnd) Color.TRANSPARENT else ruleColor
        val endColor = if (fadeInAtEnd) ruleColor else Color.TRANSPARENT
        val rule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
            shader = LinearGradient(xStart, y, xEnd, y, startColor, endColor, Shader.TileMode.CLAMP)
        }
        canvas.drawLine(xStart, y, xEnd, y, rule)
    }

    private fun drawKicker(text: String, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val label = paint(32f, leaf, bold = true, scale = false)
        val barH = 72f
        add(barH) { canvas, topInt ->
            val top = topInt.toFloat()
            val rect = RectF(PAD, top, WIDTH - PAD, top + barH)
            canvas.drawRoundRect(rect, 18f, 18f, fill(leafSoft))
            val dotR = 7f
            val gap = 14f
            val textW = label.measureText(text)
            val total = dotR * 2 + gap + textW
            val start = (WIDTH - total) / 2f
            val cy = top + barH / 2f
            canvas.drawCircle(start + dotR, cy, dotR, fill(leaf))
            val textTop = top + (barH - lineHeight(label)) / 2f
            drawTop(canvas, text, start + dotR * 2 + gap, textTop, label)
        }
    }

    private fun drawBlock(block: PosterBlock, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        if (block is PosterBlock.Wellness) {
            drawWellness(block, add)
            return
        }
        // 先把板块内部内容攒进 inner buffer
        val inner = mutableListOf<Command>()
        val innerAdd: (Float, (Canvas, Int) -> Unit) -> Unit = { height, draw ->
            inner += Command(height.toInt().coerceAtLeast(0), draw)
        }
        block.heading?.let { heading ->
            val head = paint(32f, activePalette.accent, bold = true)
            innerAdd(52f) { canvas, top ->
                drawTop(canvas, heading, PAD, top + 8f, head)
            }
            innerAdd(8f) { _, _ -> }
        }
        when (block) {
            is PosterBlock.News -> drawNews(block.items, innerAdd)
            is PosterBlock.Lines -> drawLines(block.rows, innerAdd)
            is PosterBlock.Cells -> if (block.columns.isNotEmpty()) {
                drawTable(block.columns, block.rows, innerAdd)
            } else {
                drawCells(block.rows, innerAdd)
            }
            is PosterBlock.Wellness -> Unit
        }
        block.note?.takeIf { it.isNotBlank() }?.let { note ->
            val notePaint = paint(22f, mute)
            val text = layout(note, notePaint, (WIDTH - PAD * 2 - 36f).toInt(), spacing = 4f)
            innerAdd(10f + text.height) { canvas, top ->
                canvas.save()
                canvas.translate(PAD + 24f, top + 10f)
                text.draw(canvas)
                canvas.restore()
            }
        }
        innerAdd(18f) { _, _ -> }

        // 卡片参数
        val cardPadX = 18f
        val cardPadTop = 14f
        val cardPadBottom = 6f
        val innerHeight = inner.sumOf { it.height }.toFloat()
        val totalHeight = innerHeight + cardPadTop + cardPadBottom

        // 外层卡片 + 内部内容
        add(totalHeight + 16f) { canvas, topInt ->
            val top = topInt.toFloat()
            val rect = RectF(
                PAD - cardPadX,
                top,
                WIDTH - PAD + cardPadX,
                top + totalHeight,
            )
            canvas.drawRoundRect(rect, 22f, 22f, fill(Color.WHITE))
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1f
                color = activePalette.line
            }
            canvas.drawRoundRect(rect, 22f, 22f, stroke)
            var y = top + cardPadTop
            inner.forEach { cmd ->
                cmd.draw(canvas, y.toInt())
                y += cmd.height
            }
        }
    }

    private fun drawWellness(block: PosterBlock.Wellness, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val cardLeft = PAD
        val cardRight = WIDTH - PAD
        val inner = 40f
        val textWidth = (cardRight - cardLeft - inner * 2).toInt()
        val titlePaint = paint(40f, leaf, bold = true)
        fit(titlePaint, block.title, textWidth.toFloat(), titlePaint.textSize)
        val body = paint(34f, ink)
        val tipPaint = paint(30f, tipInk)
        val lineLayouts = block.lines.map { line ->
            layout("${line.label}：${line.text}", body, textWidth, spacing = 10f)
        }
        val tipLayout = layout(block.tip, tipPaint, (textWidth - 48).toInt().coerceAtLeast(1), spacing = 8f)
        val titleH = lineHeight(titlePaint)
        val lineGap = 22f
        val tipPad = 24f
        val tipBoxH = tipLayout.height + tipPad * 2
        val linesH = lineLayouts.sumOf { it.height } + lineGap * (lineLayouts.size - 1).coerceAtLeast(0)
        val cardH = inner + titleH + 32f + linesH + 28f + tipBoxH + inner

        add(cardH) { canvas, topInt ->
            val top = topInt.toFloat()
            val rect = RectF(cardLeft, top, cardRight, top + cardH)
            canvas.drawRoundRect(rect, 28f, 28f, fill(leafCard))
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = leafLine
            }
            canvas.drawRoundRect(rect, 28f, 28f, stroke)
            drawTop(canvas, block.title, cardLeft + inner, top + inner, titlePaint)
            var y = top + inner + titleH + 32f
            lineLayouts.forEachIndexed { index, text ->
                canvas.save()
                canvas.translate(cardLeft + inner, y)
                text.draw(canvas)
                canvas.restore()
                y += text.height
                if (index < lineLayouts.lastIndex) y += lineGap
            }
            y += 28f
            val tipRect = RectF(cardLeft + inner, y, cardRight - inner, y + tipBoxH)
            canvas.drawRoundRect(tipRect, 16f, 16f, fill(tipPaper))
            canvas.save()
            canvas.translate(tipRect.left + tipPad, tipRect.top + tipPad)
            tipLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawNews(items: List<String>, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val body = paint(32f, ink)
        val number = paint(32f, activePalette.accent, bold = true)
        val numberGap = 12f
        val contentWidth = WIDTH - PAD * 2
        items.forEachIndexed { index, item ->
            val prefix = "${index + 1}."
            val prefixWidth = number.measureText(prefix)
            val text = layout(item, body, (contentWidth - prefixWidth - numberGap).toInt(), spacing = 14f)
            val gap = if (index == items.lastIndex) 0f else 26f
            add(text.height + gap) { canvas, top ->
                val baseline = top - number.fontMetrics.ascent
                canvas.drawText(prefix, PAD, baseline, number)
                canvas.save()
                canvas.translate(PAD + prefixWidth + numberGap, top.toFloat())
                text.draw(canvas)
                canvas.restore()
            }
        }
    }

    private fun drawLines(rows: List<LineRow>, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val namePaint = paint(32f, ink, bold = true)
        val valuePaint = paint(32f, ink, medium = true)
        val rowHeight = 78f
        rows.forEachIndexed { index, row ->
            add(rowHeight) { canvas, top ->
                val baseTop = top + (rowHeight - lineHeight(namePaint)) / 2f
                val trail = paint(30f, toneColor(row.tone), medium = true)
                val trailWidth = trail.measureText(row.trailing)
                val valueWidth = valuePaint.measureText(row.value)
                val right = WIDTH - PAD
                drawTop(canvas, row.name, PAD, baseTop, namePaint)
                drawTop(canvas, row.trailing, right - trailWidth, baseTop, trail)
                val valueX = right - trailWidth - 36f - valueWidth
                drawTop(canvas, row.value, valueX, baseTop, valuePaint)
                if (index < rows.lastIndex) {
                    val y = top + rowHeight - 1f
                    canvas.drawLine(PAD, y, right, y, fill(activePalette.line))
                }
            }
        }
    }

    private fun drawTable(columns: List<String>, rows: List<CellRow>, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val namePaint = paint(30f, ink, bold = true)
        val headPaint = paint(24f, mute)
        val valuePaint = paint(28f, ink, medium = true)
        val nameWidth = 176f
        val colWidth = (WIDTH - PAD * 2 - nameWidth) / columns.size.coerceAtLeast(1)
        val hasStackedDelta = rows.any { row -> row.cells.any { !it.inlineDelta && it.delta.isNotBlank() } }
        val rowHeight = if (hasStackedDelta) 96f else 72f
        add(50f) { canvas, top ->
            columns.forEachIndexed { index, label ->
                val center = PAD + nameWidth + colWidth * index + colWidth / 2f
                drawCentered(canvas, label, center, top + 8f, headPaint)
            }
            val y = top + 46f
            canvas.drawLine(PAD, y, WIDTH - PAD, y, fill(activePalette.line))
        }
        rows.forEachIndexed { index, row ->
            add(rowHeight) { canvas, top ->
                val nameTop = top + 14f
                drawTop(canvas, row.name, PAD, nameTop, namePaint)
                row.cells.forEachIndexed { column, cell ->
                    val center = PAD + nameWidth + colWidth * column + colWidth / 2f
                    val colored = cell.tone != Tone.Flat
                    val isInline = cell.inlineDelta && cell.delta.isNotBlank()
                    if (isInline) {
                        val vp = when {
                            cell.value == "—" -> paint(28f, mute, medium = true)
                            colored -> paint(28f, toneColor(cell.tone), medium = true)
                            else -> valuePaint
                        }
                        val dp = paint(22f, toneColor(cell.tone), medium = true)
                        val vw: Float = vp.measureText(cell.value)
                        val dw: Float = dp.measureText(cell.delta)
                        val gap = 4f
                        val total: Float = vw + gap + dw
                        val lx: Float = center - total / 2f
                        drawTop(canvas, cell.value, lx, top + 22f, vp)
                        drawTop(canvas, cell.delta, lx + vw + gap, top + 24f, dp)
                    } else {
                        val pricePaint = when {
                            cell.value == "—" -> paint(28f, mute, medium = true)
                            colored -> paint(28f, toneColor(cell.tone), medium = true)
                            else -> valuePaint
                        }
                        drawCentered(canvas, cell.value, center, top + 12f, pricePaint)
                        if (cell.delta.isNotBlank()) {
                            val deltaPaint = paint(22f, toneColor(cell.tone), medium = true)
                            drawCentered(canvas, cell.delta, center, top + 12f + lineHeight(pricePaint) + 2f, deltaPaint)
                        }
                    }
                }
                if (index < rows.lastIndex) {
                    val y = top + rowHeight - 1f
                    canvas.drawLine(PAD, y, WIDTH - PAD, y, fill(activePalette.line))
                }
            }
        }
    }

    private fun drawCells(rows: List<CellRow>, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val namePaint = paint(32f, ink, bold = true)
        val valuePaint = paint(28f, ink, medium = true)
        val labelPaint = paint(28f, mute)
        rows.forEachIndexed { index, row ->
            val pieces = measureCells(row, labelPaint, valuePaint)
            val nameWidth = namePaint.measureText(row.name).coerceAtLeast(96f)
            val textHeight = lineHeight(valuePaint)
            val startX = PAD + nameWidth + 24f
            val placed = placeCells(pieces, startX)
            val lineCount = (placed.maxOfOrNull { it.line } ?: 0) + 1
            val height = 18f + lineCount * (textHeight + 14f)
            add(height) { canvas, top ->
                val firstTop = top + 18f + (textHeight - lineHeight(namePaint)) / 2f
                drawTop(canvas, row.name, PAD, firstTop.coerceAtLeast(top + 8f), namePaint)
                placed.forEach { spot ->
                    val cellTop = top + 18f + spot.line * (textHeight + 14f)
                    drawCell(canvas, spot.piece, spot.x, cellTop, labelPaint, valuePaint)
                }
                if (index < rows.lastIndex) {
                    val y = top + height - 1f
                    canvas.drawLine(PAD, y, WIDTH - PAD, y, fill(activePalette.line))
                }
            }
        }
    }

    private class Spot(val piece: Piece, val x: Float, val line: Int)

    private fun placeCells(pieces: List<Piece>, startX: Float): List<Spot> {
        val spots = mutableListOf<Spot>()
        var x = startX
        var lineIndex = 0
        pieces.forEach { piece ->
            if (x > PAD && x + piece.width > WIDTH - PAD) {
                lineIndex++
                x = PAD
            }
            spots += Spot(piece, x, lineIndex)
            x += piece.width
        }
        return spots
    }

    private class Piece(val cell: Cell, val width: Float)

    private fun measureCells(row: CellRow, labelPaint: TextPaint, valuePaint: TextPaint): List<Piece> {
        return row.cells.map { cell ->
            val label = "${cell.label} "
            val delta = if (cell.delta.isBlank()) "" else " ${cell.delta}"
            val width = labelPaint.measureText(label) + valuePaint.measureText(cell.value) +
                paint(26f, toneColor(cell.tone), medium = true).measureText(delta) + 26f
            Piece(cell, width)
        }
    }

    private fun drawCell(canvas: Canvas, piece: Piece, x: Float, top: Float, labelPaint: TextPaint, valuePaint: TextPaint) {
        val cell = piece.cell
        val label = "${cell.label} "
        drawTop(canvas, label, x, top, labelPaint)
        val valueX = x + labelPaint.measureText(label)
        drawTop(canvas, cell.value, valueX, top, valuePaint)
        if (cell.delta.isNotBlank()) {
            val deltaPaint = paint(26f, toneColor(cell.tone), medium = true)
            val deltaX = valueX + valuePaint.measureText(cell.value) + 8f
            val deltaTop = top + (lineHeight(valuePaint) - lineHeight(deltaPaint)) / 2f
            drawTop(canvas, cell.delta, deltaX, deltaTop, deltaPaint)
        }
    }

    private fun drawQuoteRow(
        poster: Poster,
        toolIcon: Bitmap?,
        add: (Float, (Canvas, Int) -> Unit) -> Unit,
    ) {
        val quote = paint(30f, quoteBlue, bold = true)
        val lineSpacing = 12f
        val hasIcon = toolIcon != null
        val iconSize = if (hasIcon) 104f else 0f
        val iconGap = if (hasIcon) 24f else 0f
        val textWidth = (WIDTH - PAD * 2 - iconSize - iconGap).toInt().coerceAtLeast(1)
        val body = layout(poster.quote, quote, textWidth, spacing = lineSpacing)
        val rowH = maxOf(iconSize, body.height.toFloat())

        add(28f) { canvas, top ->
            canvas.drawLine(PAD, top + 8f, WIDTH - PAD, top + 8f, fill(activePalette.line))
        }
        add(rowH) { canvas, topInt ->
            val top = topInt.toFloat()
            val textTop = top + (rowH - body.height) / 2f
            canvas.save()
            canvas.translate(PAD, textTop)
            body.draw(canvas)
            canvas.restore()
            toolIcon?.let { icon ->
                val iconLeft = WIDTH - PAD - iconSize
                val iconTop = top + rowH - iconSize
                val dst = RectF(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
                val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                val corner = 24f
                canvas.save()
                canvas.clipPath(
                    Path().apply { addRoundRect(dst, corner, corner, Path.Direction.CW) },
                )
                canvas.drawBitmap(icon, null, dst, bitmapPaint)
                canvas.restore()
            }
        }
    }

    private fun drawDisclaimer(text: String, add: (Float, (Canvas, Int) -> Unit) -> Unit) {
        val body = paint(20f, mute, scale = false)
        val layout = layout(text, body, (WIDTH - PAD * 2).toInt(), Layout.Alignment.ALIGN_CENTER, spacing = 5f)
        add(16f) { _, _ -> }
        add(12f + layout.height) { canvas, top ->
            canvas.drawLine(PAD, top + 4f, WIDTH - PAD, top + 4f, fill(activePalette.line))
            canvas.save()
            canvas.translate(PAD, top + 12f)
            layout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawCentered(canvas: Canvas, text: String, cx: Float, top: Float, paint: TextPaint) {
        val width = paint.measureText(text)
        drawTop(canvas, text, cx - width / 2f, top, paint)
    }

    private fun drawTop(canvas: Canvas, text: String, x: Float, top: Float, paint: TextPaint) {
        canvas.drawText(text, x, top - paint.fontMetrics.ascent, paint)
    }

    private fun lineHeight(paint: TextPaint): Float {
        val metrics = paint.fontMetrics
        return metrics.descent - metrics.ascent
    }

    private fun fit(paint: TextPaint, text: String, maxWidth: Float, preferred: Float) {
        var size = preferred
        paint.textSize = size
        while (size > 22f && paint.measureText(text) > maxWidth) {
            size -= 1f
            paint.textSize = size
        }
    }

    private fun layout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        spacing: Float = 0f,
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(align)
            .setIncludePad(false)
            .setLineSpacing(spacing, 1f)
            .build()
    }

    private fun paint(
        size: Float,
        color: Int,
        bold: Boolean = false,
        medium: Boolean = false,
        scale: Boolean = true,
    ): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size + if (scale) fontDelta else 0f
            this.color = color
            typeface = when {
                bold -> Typeface.create("sans-serif", Typeface.BOLD)
                medium -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
                else -> Typeface.create("sans-serif", Typeface.NORMAL)
            }
            isSubpixelText = true
        }
    }

    private fun fill(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    private fun toneColor(tone: Tone): Int = when (tone) {
        Tone.Up -> activePalette.accent
        Tone.Down -> down
        Tone.Flat -> ink
    }
}
