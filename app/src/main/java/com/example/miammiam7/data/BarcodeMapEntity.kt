package com.example.miammiam7.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barcode_map")
data class BarcodeMapEntity(
  @PrimaryKey val barcode: String,
  val name: String,
  val unit: String = "piece",
  val defaultQty: Double = 1.0
)
