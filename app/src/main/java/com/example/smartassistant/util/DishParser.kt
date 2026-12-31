package com.example.smartassistant.util

data class ParsedDish(
    val vietnameseName: String,
    val foreignName: String?,
    val priceVnd: String?,
    val shortDescription: String,
    val ingredients: String?,
    val aiRecommendation: String?
)

object DishParser {

    fun parse(title: String, content: String, aiSummary: String?): ParsedDish {
        var vietName = title.trim()
        var foreignName: String? = null
        var price: String? = null
        var description = content.trim()
        var ingredients: String? = null

        val priceRegex = Regex("""(\d{1,3}(?:[.,]\d{3})*\s*(?:k|K|VNĐ|vnd|đ|Đ))""")
        val priceMatch = priceRegex.find(title) ?: priceRegex.find(content)
        if (priceMatch != null) {
            price = priceMatch.value
        }

        if (title.contains("/") || title.contains("(") || title.contains("-")) {
            val parts = title.split("/", "-", "(")
            if (parts.size >= 2) {
                vietName = parts[0].trim().removeSuffix(")").trim()
                foreignName = parts.subList(1, parts.size).joinToString(" | ") { it.trim().removeSuffix(")").trim() }
            }
        }

        val lines = content.lines()
        val descLines = mutableListOf<String>()
        for (line in lines) {
            val lower = line.lowercase()
            if (lower.contains("thành phần:") || lower.contains("nguyên liệu:")) {
                ingredients = line.substringAfter(":").trim()
            } else if (lower.contains("giá:") || lower.contains("giá tiền:")) {
                if (price == null) {
                    price = line.substringAfter(":").trim()
                }
            } else {
                descLines.add(line)
            }
        }

        if (descLines.isNotEmpty()) {
            description = descLines.joinToString("\n").trim()
        }

        return ParsedDish(
            vietnameseName = if (vietName.isNotBlank()) vietName else "Món ăn chưa đặt tên",
            foreignName = foreignName,
            priceVnd = price,
            shortDescription = if (description.isNotBlank()) description else "Chưa có mô tả chi tiết.",
            ingredients = ingredients,
            aiRecommendation = aiSummary
        )
    }
}
