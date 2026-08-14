package com.example.pos.data.repository

import androidx.room.withTransaction
import com.example.pos.data.backup.DatabaseBackupData
import com.example.pos.data.backup.RestoreMode
import com.example.pos.data.dao.CategoryDao
import com.example.pos.data.dao.ProductDao
import com.example.pos.data.dao.SaleDao
import com.example.pos.data.database.PosDatabase
import com.example.pos.data.entity.Category
import com.example.pos.data.entity.Product
import com.example.pos.data.entity.Sale
import com.example.pos.data.entity.SaleItem
import kotlinx.coroutines.flow.Flow

data class CartItem(
    val product: Product,
    val quantity: Int = 1
) {
    val subtotal: Double get() = product.sellPrice * quantity
}

class PosRepository(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val saleDao: SaleDao,
    private val database: PosDatabase? = null
) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    val allSales: Flow<List<Sale>> = saleDao.getAllSales()
    val allSaleItems: Flow<List<SaleItem>> = saleDao.getAllSaleItems()

    suspend fun getProductById(id: Long) = productDao.getProductById(id)
    suspend fun getProductByBarcode(barcode: String) = productDao.getProductByBarcode(barcode)
    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)
    suspend fun insertProducts(products: List<Product>) = productDao.insertProducts(products)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    suspend fun insertCategory(category: Category) = categoryDao.insertCategory(category)
    suspend fun updateCategory(category: Category) = categoryDao.updateCategory(category)
    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    fun getSaleItemsBySaleId(saleId: Long) = saleDao.getSaleItemsBySaleId(saleId)

    suspend fun completeSale(
        sale: Sale,
        cartItems: List<CartItem>
    ): Long {
        val saleId = saleDao.insertSale(sale)
        val saleItems = cartItems.map { item ->
            SaleItem(
                saleId = saleId,
                productId = item.product.id,
                productName = item.product.name,
                quantity = item.quantity,
                unitPrice = item.product.sellPrice,
                costPrice = item.product.costPrice,
                subtotal = item.subtotal
            )
        }
        saleDao.insertSaleItems(saleItems)

        // Decrease stock
        for (item in cartItems) {
            productDao.decreaseStock(item.product.id, item.quantity)
        }

        return saleId
    }

    suspend fun getFullDatabaseBackup(storeName: String = "", storePhone: String = "", receiptFooter: String = ""): DatabaseBackupData {
        val categories = categoryDao.getAllCategoriesList()
        val products = productDao.getAllProductsList()
        val sales = saleDao.getAllSalesList()
        val saleItems = saleDao.getAllSaleItemsList()

        return DatabaseBackupData(
            version = 1,
            appName = "PyaeWaMobile",
            backupDate = System.currentTimeMillis(),
            storeName = storeName,
            storePhone = storePhone,
            receiptFooter = receiptFooter,
            categories = categories,
            products = products,
            sales = sales,
            saleItems = saleItems
        )
    }

    suspend fun restoreDatabase(backupData: DatabaseBackupData, mode: RestoreMode) {
        if (database != null) {
            database.withTransaction {
                executeRestore(backupData, mode)
            }
        } else {
            executeRestore(backupData, mode)
        }
    }

    private suspend fun executeRestore(backupData: DatabaseBackupData, mode: RestoreMode) {
        if (mode == RestoreMode.REPLACE_ALL) {
            // Delete all existing records
            saleDao.deleteAllSaleItems()
            saleDao.deleteAllSales()
            productDao.deleteAllProducts()
            categoryDao.deleteAllCategories()

            // Restore from backup
            if (backupData.categories.isNotEmpty()) {
                categoryDao.insertCategories(backupData.categories)
            }
            if (backupData.products.isNotEmpty()) {
                productDao.insertProducts(backupData.products)
            }
            if (backupData.sales.isNotEmpty()) {
                saleDao.insertSales(backupData.sales)
            }
            if (backupData.saleItems.isNotEmpty()) {
                saleDao.insertSaleItems(backupData.saleItems)
            }
        } else {
            // MERGE mode: Upsert categories, products, sales, and items
            if (backupData.categories.isNotEmpty()) {
                categoryDao.insertCategories(backupData.categories)
            }
            if (backupData.products.isNotEmpty()) {
                productDao.insertProducts(backupData.products)
            }
            if (backupData.sales.isNotEmpty()) {
                saleDao.insertSales(backupData.sales)
            }
            if (backupData.saleItems.isNotEmpty()) {
                saleDao.insertSaleItems(backupData.saleItems)
            }
        }
    }
}

