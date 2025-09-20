package com.example.miammiam7.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class ItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val unit: String,
  val quantity: Double,
  val location: String // FRIDGE / FREEZER / PANTRY
)
