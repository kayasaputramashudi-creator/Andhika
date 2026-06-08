package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val price: Double,
    val unit: String
) : Serializable

@Entity(tableName = "visits")
data class Visit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val location: String,
    val contact: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "visit_items")
data class VisitItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val visitId: Int,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val priceAtTime: Double,
    val type: String // "HISTORY" or "ORDER"
) : Serializable
