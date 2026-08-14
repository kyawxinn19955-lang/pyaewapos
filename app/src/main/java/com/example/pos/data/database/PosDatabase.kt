package com.example.pos.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pos.data.dao.CategoryDao
import com.example.pos.data.dao.ProductDao
import com.example.pos.data.dao.SaleDao
import com.example.pos.data.entity.Category
import com.example.pos.data.entity.Product
import com.example.pos.data.entity.Sale
import com.example.pos.data.entity.SaleItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Product::class, Category::class, Sale::class, SaleItem::class],
    version = 1,
    exportSchema = false
)
abstract class PosDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun saleDao(): SaleDao

    companion object {
        @Volatile
        private var INSTANCE: PosDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): PosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PosDatabase::class.java,
                    "pos_database"
                )
                    .addCallback(PosDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class PosDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.categoryDao(), database.productDao())
                    }
                }
            }

            suspend fun populateInitialData(categoryDao: CategoryDao, productDao: ProductDao) {
                val catPhones = categoryDao.insertCategory(Category(name = "Phones", colorHex = "#1565C0"))
                val catAccessories = categoryDao.insertCategory(Category(name = "Accessories", colorHex = "#00897B"))
                val catChargers = categoryDao.insertCategory(Category(name = "Chargers & Cables", colorHex = "#FFA000"))
                val catAudio = categoryDao.insertCategory(Category(name = "Audio & Earphones", colorHex = "#7B1FA2"))
                val catCovers = categoryDao.insertCategory(Category(name = "Cases & Screen Protectors", colorHex = "#E53935"))

                val sampleProducts = listOf(
                    Product(
                        name = "iPhone 15 Pro 128GB",
                        barcode = "195949038234",
                        categoryId = catPhones,
                        costPrice = 3200000.0,
                        sellPrice = 3450000.0,
                        stockQuantity = 8,
                        minStockLevel = 3,
                        unit = "unit"
                    ),
                    Product(
                        name = "Samsung Galaxy S24 Ultra",
                        barcode = "880609538392",
                        categoryId = catPhones,
                        costPrice = 3500000.0,
                        sellPrice = 3800000.0,
                        stockQuantity = 5,
                        minStockLevel = 2,
                        unit = "unit"
                    ),
                    Product(
                        name = "Xiaomi Redmi Note 13",
                        barcode = "694181275931",
                        categoryId = catPhones,
                        costPrice = 650000.0,
                        sellPrice = 720000.0,
                        stockQuantity = 15,
                        minStockLevel = 5,
                        unit = "unit"
                    ),
                    Product(
                        name = "20W USB-C Fast Adapter",
                        barcode = "885909938210",
                        categoryId = catChargers,
                        costPrice = 22000.0,
                        sellPrice = 35000.0,
                        stockQuantity = 45,
                        minStockLevel = 10,
                        unit = "pcs"
                    ),
                    Product(
                        name = "Type-C to Lightning Cable 1m",
                        barcode = "885909938227",
                        categoryId = catChargers,
                        costPrice = 12000.0,
                        sellPrice = 20000.0,
                        stockQuantity = 60,
                        minStockLevel = 15,
                        unit = "pcs"
                    ),
                    Product(
                        name = "67W GaN Fast Charger",
                        barcode = "693417772891",
                        categoryId = catChargers,
                        costPrice = 45000.0,
                        sellPrice = 65000.0,
                        stockQuantity = 20,
                        minStockLevel = 5,
                        unit = "pcs"
                    ),
                    Product(
                        name = "AirPods Pro 2 (USB-C)",
                        barcode = "195949052605",
                        categoryId = catAudio,
                        costPrice = 680000.0,
                        sellPrice = 760000.0,
                        stockQuantity = 10,
                        minStockLevel = 3,
                        unit = "unit"
                    ),
                    Product(
                        name = "Baseus Wireless Earbuds W04",
                        barcode = "695315622158",
                        categoryId = catAudio,
                        costPrice = 45000.0,
                        sellPrice = 68000.0,
                        stockQuantity = 25,
                        minStockLevel = 8,
                        unit = "pcs"
                    ),
                    Product(
                        name = "Remax 20000mAh Power Bank",
                        barcode = "695485123984",
                        categoryId = catAccessories,
                        costPrice = 48000.0,
                        sellPrice = 72000.0,
                        stockQuantity = 18,
                        minStockLevel = 5,
                        unit = "pcs"
                    ),
                    Product(
                        name = "Magnetic MagSafe Clear Case",
                        barcode = "885909939101",
                        categoryId = catCovers,
                        costPrice = 8000.0,
                        sellPrice = 18000.0,
                        stockQuantity = 50,
                        minStockLevel = 10,
                        unit = "pcs"
                    ),
                    Product(
                        name = "9D Privacy Glass Screen Protector",
                        barcode = "885909939202",
                        categoryId = catCovers,
                        costPrice = 3500.0,
                        sellPrice = 10000.0,
                        stockQuantity = 80,
                        minStockLevel = 20,
                        unit = "pcs"
                    ),
                    Product(
                        name = "Car Mount Magnetic Holder",
                        barcode = "695315623091",
                        categoryId = catAccessories,
                        costPrice = 14000.0,
                        sellPrice = 25000.0,
                        stockQuantity = 22,
                        minStockLevel = 5,
                        unit = "pcs"
                    )
                )
                productDao.insertProducts(sampleProducts)
            }
        }
    }
}
