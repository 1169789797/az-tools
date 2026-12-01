package com.qyan.aznews.hardware

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * 把 assets/hardware 下的 Markdown 转成适合手机阅读的 HTML（含表格）。
 * 不做完整 CommonMark；够用即可。
 */
object HardwareMarkdown {
    fun loadAsset(context: Context, relativePath: String): String =
        loadAssetFromRoot(context, "hardware", relativePath)

    fun loadAssetFromRoot(context: Context, assetsRoot: String, relativePath: String): String {
        val path = "${assetsRoot}/${relativePath.replace('\\', '/')}"
        return context.assets.open(path).use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
        }
    }

    fun toHtmlDocument(title: String, markdown: String): String {
        val body = renderBody(markdown)
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />
              <title>${escapeHtml(title)}</title>
              <style>
                :root { color-scheme: light; }
                body {
                  margin: 0;
                  padding: 12px 14px 28px;
                  font-family: -apple-system, "PingFang SC", "Noto Sans SC", sans-serif;
                  font-size: 15px;
                  line-height: 1.65;
                  color: #1d1b19;
                  background: #fffcf8;
                }
                h1 { font-size: 22px; margin: 0 0 12px; line-height: 1.35; }
                h2 { font-size: 18px; margin: 22px 0 10px; }
                h3 { font-size: 16px; margin: 18px 0 8px; }
                p, ul, ol, blockquote, pre, table { margin: 0 0 12px; }
                ul, ol { padding-left: 1.3em; }
                li { margin: 4px 0; }
                blockquote {
                  margin-left: 0;
                  padding: 8px 12px;
                  border-left: 3px solid #e2231a;
                  background: #fff4f2;
                  color: #5a5550;
                }
                code {
                  font-family: ui-monospace, Consolas, monospace;
                  font-size: 0.92em;
                  background: #f0ebe4;
                  padding: 1px 5px;
                  border-radius: 4px;
                }
                pre {
                  overflow-x: auto;
                  padding: 10px 12px;
                  background: #f0ebe4;
                  border-radius: 8px;
                  font-size: 13px;
                }
                pre code { background: transparent; padding: 0; }
                a { color: #c41612; }
                hr { border: none; border-top: 1px solid #e8dfd6; margin: 18px 0; }
                .table-wrap { overflow-x: auto; -webkit-overflow-scrolling: touch; margin-bottom: 12px; }
                table {
                  border-collapse: collapse;
                  min-width: 100%;
                  font-size: 13px;
                  line-height: 1.45;
                }
                th, td {
                  border: 1px solid #e8dfd6;
                  padding: 7px 8px;
                  text-align: left;
                  vertical-align: top;
                  white-space: nowrap;
                }
                th { background: #f6f1ea; font-weight: 600; }
                tr:nth-child(even) td { background: #fffaf5; }
              </style>
            </head>
            <body>$body</body>
            </html>
        """.trimIndent()
    }

    private fun renderBody(markdown: String): String {
        val lines = markdown.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val out = StringBuilder()
        var i = 0
        var inCode = false
        val code = StringBuilder()
        val para = StringBuilder()

        fun flushPara() {
            if (para.isNotEmpty()) {
                out.append("<p>").append(inline(para.toString().trim())).append("</p>")
                para.clear()
            }
        }

        while (i < lines.size) {
            val line = lines[i]
            if (line.trimStart().startsWith("```")) {
                flushPara()
                if (inCode) {
                    out.append("<pre><code>").append(escapeHtml(code.toString())).append("</code></pre>")
                    code.clear()
                    inCode = false
                } else {
                    inCode = true
                }
                i++
                continue
            }
            if (inCode) {
                if (code.isNotEmpty()) code.append('\n')
                code.append(line)
                i++
                continue
            }

            if (line.isBlank()) {
                flushPara()
                i++
                continue
            }

            if (line.trim() == "---" || line.trim() == "***") {
                flushPara()
                out.append("<hr/>")
                i++
                continue
            }

            val heading = Regex("""^(#{1,3})\s+(.*)$""").find(line)
            if (heading != null) {
                flushPara()
                val level = heading.groupValues[1].length
                out.append("<h$level>").append(inline(heading.groupValues[2])).append("</h$level>")
                i++
                continue
            }

            if (line.trimStart().startsWith("|") && i + 1 < lines.size && isTableSeparator(lines[i + 1])) {
                flushPara()
                val tableLines = mutableListOf<String>()
                while (i < lines.size && lines[i].trimStart().startsWith("|")) {
                    tableLines += lines[i]
                    i++
                }
                out.append(renderTable(tableLines))
                continue
            }

            if (line.trimStart().startsWith(">")) {
                flushPara()
                val quote = StringBuilder()
                while (i < lines.size && lines[i].trimStart().startsWith(">")) {
                    val body = lines[i].trimStart().removePrefix(">").trimStart()
                    if (quote.isNotEmpty()) quote.append("<br/>")
                    quote.append(inline(body))
                    i++
                }
                out.append("<blockquote>").append(quote).append("</blockquote>")
                continue
            }

            val listMatch = Regex("""^(\s*)([-*+]|\d+\.)\s+(.*)$""").find(line)
            if (listMatch != null) {
                flushPara()
                val ordered = listMatch.groupValues[2].first().isDigit()
                val tag = if (ordered) "ol" else "ul"
                out.append("<$tag>")
                while (i < lines.size) {
                    val m = Regex("""^(\s*)([-*+]|\d+\.)\s+(.*)$""").find(lines[i]) ?: break
                    out.append("<li>").append(inline(m.groupValues[3])).append("</li>")
                    i++
                }
                out.append("</$tag>")
                continue
            }

            if (para.isNotEmpty()) para.append(' ')
            para.append(line.trim())
            i++
        }
        flushPara()
        if (inCode && code.isNotEmpty()) {
            out.append("<pre><code>").append(escapeHtml(code.toString())).append("</code></pre>")
        }
        return out.toString()
    }

    private fun isTableSeparator(line: String): Boolean {
        val t = line.trim()
        if (!t.startsWith("|")) return false
        return t.split('|').filter { it.isNotBlank() }.all { cell ->
            cell.trim().matches(Regex(""":?-{3,}:?"""))
        }
    }

    private fun renderTable(lines: List<String>): String {
        if (lines.isEmpty()) return ""
        val rows = lines
            .filterIndexed { index, _ -> index != 1 }
            .map { splitRow(it) }
        if (rows.isEmpty()) return ""
        val sb = StringBuilder()
        sb.append("""<div class="table-wrap"><table>""")
        sb.append("<thead><tr>")
        rows.first().forEach { sb.append("<th>").append(inline(it)).append("</th>") }
        sb.append("</tr></thead><tbody>")
        rows.drop(1).forEach { row ->
            sb.append("<tr>")
            row.forEach { sb.append("<td>").append(inline(it)).append("</td>") }
            sb.append("</tr>")
        }
        sb.append("</tbody></table></div>")
        return sb.toString()
    }

    private fun splitRow(line: String): List<String> {
        var s = line.trim()
        if (s.startsWith("|")) s = s.drop(1)
        if (s.endsWith("|")) s = s.dropLast(1)
        return s.split('|').map { it.trim() }
    }

    private fun inline(text: String): String {
        var s = escapeHtml(text)
        s = Regex("""\[([^\]]+)\]\(([^)]+)\)""").replace(s) { m ->
            val label = m.groupValues[1]
            val href = m.groupValues[2]
            """<a href="${escapeAttr(href)}">$label</a>"""
        }
        s = Regex("""\*\*([^*]+)\*\*""").replace(s, "<strong>$1</strong>")
        s = Regex("""`([^`]+)`""").replace(s, "<code>$1</code>")
        return s
    }

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

    private fun escapeAttr(text: String): String =
        escapeHtml(text).replace("\"", "&quot;")
}
