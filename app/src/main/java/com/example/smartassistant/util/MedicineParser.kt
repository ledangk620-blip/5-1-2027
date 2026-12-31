package com.example.smartassistant.util

data class ParsedMedicine(
    val name: String,
    val dosageTime: String?,
    val instructions: String,
    val aiAdvice: String?
)

object MedicineParser {

    fun parse(title: String, content: String, aiSummary: String?): ParsedMedicine {
        var medName = title.trim()
        var dosageTime: String? = null
        var instructions = content.trim()

        if (title.contains("-") || title.contains("(") || title.contains(":")) {
            val parts = title.split("-", "(", ":")
            if (parts.size >= 2) {
                medName = parts[0].trim().removeSuffix(")").trim()
                dosageTime = parts.subList(1, parts.size).joinToString(" | ") { it.trim().removeSuffix(")").trim() }
            }
        }

        val lines = content.lines()
        val descLines = mutableListOf<String>()
        for (line in lines) {
            val lower = line.lowercase()
            if (lower.contains("liều") || lower.contains("giờ") || lower.contains("lần")) {
                if (dosageTime == null) {
                    dosageTime = line.substringAfter(":").trim()
                } else {
                    descLines.add(line)
                }
            } else {
                descLines.add(line)
            }
        }

        if (descLines.isNotEmpty()) {
            instructions = descLines.joinToString("\n").trim()
        }

        return ParsedMedicine(
            name = if (medName.isNotBlank()) medName else "Thuốc chưa đặt tên",
            dosageTime = dosageTime,
            instructions = if (instructions.isNotBlank()) instructions else "Uống theo chỉ định của bác sĩ.",
            aiAdvice = aiSummary
        )
    }
}
