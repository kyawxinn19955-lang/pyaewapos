package com.example.pos.data.importing

import android.content.Context
import android.net.Uri
import com.example.pos.data.entity.Category
import com.example.pos.data.entity.Product
import java.io.BufferedReader
import java.io.InputStreamReader

data class ImportError(
    val line: Int,
    val reason: String
)

data class ImportResult(
    val totalProcessed: Int,
    val successCount: Int,
    val failureCount: Int,
    val errors: List<ImportError> = emptyList(),
    val importedProducts: List<Product> = emptyList()
)

object ExcelCsvParser {

    fun parseCsvFromUri(
        context: Context,
        uri: Uri,
        categories: List<Category>
    ): ImportResult {
        val imported = mutableListOf<Product>()
        val errors = mutableListOf<ImportError>()
        var lineNum = 0
        var successCount = 0
        var failureCount = 0

        try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return ImportResult(0, 0, 0, listOf(ImportError(0, "Unable to read file")))
            val reader = BufferedReader(InputStreamReader(inputStream))

            var line: String? = reader.readLine()
            lineNum++

            // Check if first line is header
            if (line != null && (line.contains("name", ignoreCase = true) || line.contains("barcode", ignoreCase = true) || line.contains("price", ignoreCase = true))) {
                line = reader.readLine()
                lineNum++
            }

            while (line != null) {
                if (line.isNotBlank()) {
                    val tokens = parseCsvLine(line)
                    if (tokens.isNotEmpty()) {
                        try {
                            val name = tokens.getOrNull(0)?.trim() ?: ""
                            if (name.isBlank()) {
                                errors.add(ImportError(lineNum, "Product name cannot be empty"))
                                failureCount++
                            } else {
                                val barcode = tokens.getOrNull(1)?.trim() ?: ""
                                val costPrice = tokens.getOrNull(2)?.trim()?.toDoubleOrNull() ?: 0.0
                                val sellPrice = tokens.getOrNull(3)?.trim()?.toDoubleOrNull() ?: 0.0
                                val stock = tokens.getOrNull(4)?.trim()?.toIntOrNull() ?: 0
                                val categoryName = tokens.getOrNull(5)?.trim() ?: ""
                                val unit = tokens.getOrNull(6)?.trim()?.ifBlank { "pcs" } ?: "pcs"

                                val catId = categories.firstOrNull { it.name.equals(categoryName, ignoreCase = true) }?.id ?: (categories.firstOrNull()?.id ?: 1L)

                                val product = Product(
                                    name = name,
                                    barcode = barcode,
                                    categoryId = catId,
                                    costPrice = costPrice,
                                    sellPrice = sellPrice,
                                    stockQuantity = stock,
                                    unit = unit
                                )
                                imported.add(product)
                                successCount++
                            }
                        } catch (e: Exception) {
                            errors.add(ImportError(lineNum, e.message ?: "Parsing error"))
                            failureCount++
                        }
                    }
                }
                line = reader.readLine()
                lineNum++
            }
            reader.close()
            inputStream.close()
        } catch (e: Exception) {
            errors.add(ImportError(0, "Fatal reading error: ${e.message}"))
        }

        return ImportResult(
            totalProcessed = successCount + failureCount,
            successCount = successCount,
            failureCount = failureCount,
            errors = errors,
            importedProducts = imported
        )
    }

    private fun parseCsvLine(line: String): List<String> {
        val tokens = mutableListOf<String>()
        val sb = java.lang.StringBuilder()
        var inQuotes = false

        for (i in line.indices) {
            val c = line[i]
            if (c == '\"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().trim())
                sb.setLength(0)
            } else {
                sb.append(c)
            }
        }
        tokens.add(sb.toString().trim())
        return tokens
    }
}
