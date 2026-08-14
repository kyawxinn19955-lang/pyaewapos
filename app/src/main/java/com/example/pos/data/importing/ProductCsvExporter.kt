package com.example.pos.data.importing

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.pos.data.entity.Product
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProductCsvExporter {

    fun exportProductsToCsv(context: Context, products: List<Product>): File? {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) {
                exportDir.mkdirs()
            }
            val file = File(exportDir, "inventory_export_$timestamp.csv")
            val writer = FileWriter(file)

            // Header
            writer.append("ID,Name,Barcode,CostPrice,SellPrice,StockQuantity,MinStockLevel,Unit,Description\n")

            // Data
            for (p in products) {
                val escapedName = p.name.replace("\"", "\"\"")
                val escapedDesc = p.description.replace("\"", "\"\"")
                writer.append("${p.id},\"$escapedName\",${p.barcode},${p.costPrice},${p.sellPrice},${p.stockQuantity},${p.minStockLevel},${p.unit},\"$escapedDesc\"\n")
            }

            writer.flush()
            writer.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareOrOpenFile(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share Inventory CSV")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
