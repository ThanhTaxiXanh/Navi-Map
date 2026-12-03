package vn.navimap.app

import java.text.Normalizer
import java.util.Locale

/**
 * Chuẩn hóa truy vấn tiếng Việt giống `normalize_vi` của
 * data-pipeline/scripts/build-places-db.py: chữ thường, đ→d, bỏ dấu, gộp khoảng trắng.
 * Nhờ vậy "Hà Nội", "ha noi", "HA NOI" đều khớp cùng một chỉ mục FTS5.
 */
object PlacesQuery {
    private val WHITESPACE = Regex("\\s+")

    fun normalize(text: String): String {
        if (text.isEmpty()) return ""
        val lowered = text.lowercase(Locale.ROOT).replace('\u0111', 'd') // đ
        val decomposed = Normalizer.normalize(lowered, Normalizer.Form.NFD)
        val builder = StringBuilder(decomposed.length)
        for (character in decomposed) {
            if (!isCombiningMark(character)) builder.append(character)
        }
        return WHITESPACE.replace(builder, " ").trim()
    }

    /** Mẫu LIKE trên cột search_terms đã chuẩn hóa (% và _ được escape bằng \). */
    fun buildLikePattern(text: String): String? {
        val normalized = normalize(text)
        if (normalized.isEmpty()) return null
        val escaped = normalized
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
        return "%" + escaped + "%"
    }

    /** Biểu thức MATCH an toàn cho FTS5: một cụm từ đã chuẩn hóa, không lỗi cú pháp. */
    fun buildMatchQuery(text: String): String? {
        val normalized = normalize(text)
        if (normalized.isEmpty()) return null
        val tokens = normalized.split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return null
        return "\"" + tokens.joinToString(" ") { token -> token.replace("\"", "") } + "\""
    }

    private fun isCombiningMark(character: Char): Boolean {
        return when (Character.getType(character)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt() -> true
            else -> false
        }
    }
}
