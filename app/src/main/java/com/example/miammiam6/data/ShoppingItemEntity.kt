package com.example.miammiam6.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val unit: String,
  val quantity: Double,
  val checked: Boolean = false,
  val barcode: String? = null
)
