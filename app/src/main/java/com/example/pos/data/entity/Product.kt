package com.example.pos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val barcode: String = "",
    val categoryId: Long = 0,
    val costPrice: Double = 0.0,
    val sellPrice: Double = 0.0,
    val stockQuantity: Int = 0,
    val minStockLevel: Int = 5,
    val imageUrl: String = "",
    val unit: String = "pcs",
    val description: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
