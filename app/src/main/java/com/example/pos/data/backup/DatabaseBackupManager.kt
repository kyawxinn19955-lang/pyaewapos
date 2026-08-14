package com.example.pos.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.pos.data.entity.Category
import com.example.pos.data.entity.Product
import com.example.pos.data.entity.Sale
import com.example.pos.data.entity.SaleItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileWriter
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DatabaseBackupData(
    val version: Int = 1,
    val appName: String = "PyaeWaMobile",
    val backupDate: Long = System.currentTimeMillis(),
    val storeName: String = "PyaeWaMobile",
    val storePhone: String = "",
    val receiptFooter: String = "",
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val saleItems: List<SaleItem> = emptyList()
) {
    val totalRecords: Int get() = categories.size + products.size + sales.size + saleItems.size
}

data class BackupFileInfo(
    val file: File,
    val fileName: String,
    val fileSizeBytes: Long,
    val lastModified: Long,
    val categoriesCount: Int = 0,
    val productsCount: Int = 0,
    val salesCount: Int = 0,
    val saleItemsCount: Int = 0,
    val backupDate: Long = lastModified
)

enum class RestoreMode {
    REPLACE_ALL,
    MERGE
}

object DatabaseBackupManager {

    private fun getBackupsDir(context: Context): File {
        val dir = File(context.filesDir, "backups")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun exportDatabaseToJsonFile(
        context: Context,
        backupData: DatabaseBackupData
    ): File? {
        return try {
            val rootObj = JSONObject()
            rootObj.put("version", backupData.version)
            rootObj.put("appName", backupData.appName)
            rootObj.put("backupDate", backupData.backupDate)
            rootObj.put("backupDateFormatted", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(backupData.backupDate)))
            rootObj.put("storeName", backupData.storeName)
            rootObj.put("storePhone", backupData.storePhone)
            rootObj.put("receiptFooter", backupData.receiptFooter)

            // Categories
            val categoriesArray = JSONArray()
            for (cat in backupData.categories) {
                val catObj = JSONObject()
                catObj.put("id", cat.id)
                catObj.put("name", cat.name)
                catObj.put("colorHex", cat.colorHex)
                catObj.put("iconName", cat.iconName)
                categoriesArray.put(catObj)
            }
            rootObj.put("categories", categoriesArray)

            // Products
            val productsArray = JSONArray()
            for (prod in backupData.products) {
                val prodObj = JSONObject()
                prodObj.put("id", prod.id)
                prodObj.put("name", prod.name)
                prodObj.put("barcode", prod.barcode)
                prodObj.put("categoryId", prod.categoryId)
                prodObj.put("costPrice", prod.costPrice)
                prodObj.put("sellPrice", prod.sellPrice)
                prodObj.put("stockQuantity", prod.stockQuantity)
                prodObj.put("minStockLevel", prod.minStockLevel)
                prodObj.put("imageUrl", prod.imageUrl)
                prodObj.put("unit", prod.unit)
                prodObj.put("description", prod.description)
                prodObj.put("updatedAt", prod.updatedAt)
                productsArray.put(prodObj)
            }
            rootObj.put("products", productsArray)

            // Sales
            val salesArray = JSONArray()
            for (sale in backupData.sales) {
                val saleObj = JSONObject()
                saleObj.put("id", sale.id)
                saleObj.put("invoiceNumber", sale.invoiceNumber)
                saleObj.put("timestamp", sale.timestamp)
                saleObj.put("subtotal", sale.subtotal)
                saleObj.put("taxAmount", sale.taxAmount)
                saleObj.put("discountAmount", sale.discountAmount)
                saleObj.put("grandTotal", sale.grandTotal)
                saleObj.put("paymentMethod", sale.paymentMethod)
                saleObj.put("customerName", sale.customerName)
                saleObj.put("notes", sale.notes)
                salesArray.put(saleObj)
            }
            rootObj.put("sales", salesArray)

            // Sale Items
            val saleItemsArray = JSONArray()
            for (item in backupData.saleItems) {
                val itemObj = JSONObject()
                itemObj.put("id", item.id)
                itemObj.put("saleId", item.saleId)
                itemObj.put("productId", item.productId)
                itemObj.put("productName", item.productName)
                itemObj.put("quantity", item.quantity)
                itemObj.put("unitPrice", item.unitPrice)
                itemObj.put("costPrice", item.costPrice)
                itemObj.put("subtotal", item.subtotal)
                saleItemsArray.put(itemObj)
            }
            rootObj.put("sale_items", saleItemsArray)

            // Counts metadata
            val countsObj = JSONObject()
            countsObj.put("categoriesCount", backupData.categories.size)
            countsObj.put("productsCount", backupData.products.size)
            countsObj.put("salesCount", backupData.sales.size)
            countsObj.put("saleItemsCount", backupData.saleItems.size)
            rootObj.put("summary", countsObj)

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(backupData.backupDate))
            val backupDir = getBackupsDir(context)
            val file = File(backupDir, "PyaeWaMobile_Backup_$timestamp.json")

            val writer = FileWriter(file)
            writer.write(rootObj.toString(2))
            writer.flush()
            writer.close()

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun parseBackupJsonString(jsonString: String): DatabaseBackupData? {
        return try {
            val rootObj = JSONObject(jsonString)
            val version = rootObj.optInt("version", 1)
            val appName = rootObj.optString("appName", "PyaeWaMobile")
            val backupDate = rootObj.optLong("backupDate", System.currentTimeMillis())
            val storeName = rootObj.optString("storeName", "PyaeWaMobile")
            val storePhone = rootObj.optString("storePhone", "")
            val receiptFooter = rootObj.optString("receiptFooter", "")

            // Parse Categories
            val categories = mutableListOf<Category>()
            val categoriesArray = rootObj.optJSONArray("categories")
            if (categoriesArray != null) {
                for (i in 0 until categoriesArray.length()) {
                    val cObj = categoriesArray.getJSONObject(i)
                    categories.add(
                        Category(
                            id = cObj.optLong("id", 0),
                            name = cObj.optString("name", "Category"),
                            colorHex = cObj.optString("colorHex", "#1565C0"),
                            iconName = cObj.optString("iconName", "Category")
                        )
                    )
                }
            }

            // Parse Products
            val products = mutableListOf<Product>()
            val productsArray = rootObj.optJSONArray("products")
            if (productsArray != null) {
                for (i in 0 until productsArray.length()) {
                    val pObj = productsArray.getJSONObject(i)
                    products.add(
                        Product(
                            id = pObj.optLong("id", 0),
                            name = pObj.optString("name", "Unnamed Product"),
                            barcode = pObj.optString("barcode", ""),
                            categoryId = pObj.optLong("categoryId", 1),
                            costPrice = pObj.optDouble("costPrice", 0.0),
                            sellPrice = pObj.optDouble("sellPrice", 0.0),
                            stockQuantity = pObj.optInt("stockQuantity", 0),
                            minStockLevel = pObj.optInt("minStockLevel", 5),
                            imageUrl = pObj.optString("imageUrl", ""),
                            unit = pObj.optString("unit", "pcs"),
                            description = pObj.optString("description", ""),
                            updatedAt = pObj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            // Parse Sales
            val sales = mutableListOf<Sale>()
            val salesArray = rootObj.optJSONArray("sales")
            if (salesArray != null) {
                for (i in 0 until salesArray.length()) {
                    val sObj = salesArray.getJSONObject(i)
                    sales.add(
                        Sale(
                            id = sObj.optLong("id", 0),
                            invoiceNumber = sObj.optString("invoiceNumber", "INV-${sObj.optLong("id", i.toLong())}"),
                            timestamp = sObj.optLong("timestamp", System.currentTimeMillis()),
                            subtotal = sObj.optDouble("subtotal", 0.0),
                            taxAmount = sObj.optDouble("taxAmount", 0.0),
                            discountAmount = sObj.optDouble("discountAmount", 0.0),
                            grandTotal = sObj.optDouble("grandTotal", 0.0),
                            paymentMethod = sObj.optString("paymentMethod", "Cash"),
                            customerName = sObj.optString("customerName", ""),
                            notes = sObj.optString("notes", "")
                        )
                    )
                }
            }

            // Parse Sale Items
            val saleItems = mutableListOf<SaleItem>()
            val saleItemsArray = rootObj.optJSONArray("sale_items")
            if (saleItemsArray != null) {
                for (i in 0 until saleItemsArray.length()) {
                    val siObj = saleItemsArray.getJSONObject(i)
                    saleItems.add(
                        SaleItem(
                            id = siObj.optLong("id", 0),
                            saleId = siObj.optLong("saleId", 0),
                            productId = siObj.optLong("productId", 0),
                            productName = siObj.optString("productName", ""),
                            quantity = siObj.optInt("quantity", 1),
                            unitPrice = siObj.optDouble("unitPrice", 0.0),
                            costPrice = siObj.optDouble("costPrice", 0.0),
                            subtotal = siObj.optDouble("subtotal", 0.0)
                        )
                    )
                }
            }

            DatabaseBackupData(
                version = version,
                appName = appName,
                backupDate = backupDate,
                storeName = storeName,
                storePhone = storePhone,
                receiptFooter = receiptFooter,
                categories = categories,
                products = products,
                sales = sales,
                saleItems = saleItems
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun readBackupFromUri(context: Context, uri: Uri): DatabaseBackupData? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val reader = BufferedReader(InputStreamReader(inputStream))
            val sb = java.lang.StringBuilder()
            var line: String? = reader.readLine()
            while (line != null) {
                sb.append(line)
                line = reader.readLine()
            }
            reader.close()
            inputStream.close()
            parseBackupJsonString(sb.toString())
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun readBackupFromFile(file: File): DatabaseBackupData? {
        return try {
            if (!file.exists()) return null
            val jsonString = file.readText()
            parseBackupJsonString(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun listLocalBackups(context: Context): List<BackupFileInfo> {
        return try {
            val dir = getBackupsDir(context)
            val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray()
            files.sortedByDescending { it.lastModified() }.map { file ->
                val data = readBackupFromFile(file)
                BackupFileInfo(
                    file = file,
                    fileName = file.name,
                    fileSizeBytes = file.length(),
                    lastModified = file.lastModified(),
                    categoriesCount = data?.categories?.size ?: 0,
                    productsCount = data?.products?.size ?: 0,
                    salesCount = data?.sales?.size ?: 0,
                    saleItemsCount = data?.saleItems?.size ?: 0,
                    backupDate = data?.backupDate ?: file.lastModified()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun deleteLocalBackup(file: File): Boolean {
        return try {
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun shareBackupFile(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "PyaeWaMobile Database Backup (${file.name})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share Database Backup")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
