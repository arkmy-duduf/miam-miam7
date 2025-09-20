package com.example.miammiam7.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.miammiam7.data.dao.*

@Database(
  entities = [ItemEntity::class, ShoppingItemEntity::class, BarcodeMapEntity::class],
  version = 1,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun itemDao(): ItemDao
  abstract fun shoppingDao(): ShoppingDao
  abstract fun barcodeDao(): BarcodeDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun get(ctx: Context): AppDatabase =
      INSTANCE ?: synchronized(this) {
        Room.databaseBuilder(ctx, AppDatabase::class.java, "miam7.db")
          .fallbackToDestructiveMigration()
          .build()
          .also { INSTANCE = it }
      }
  }
}
