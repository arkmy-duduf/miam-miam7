package com.example.miammiam6.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.miammiam6.data.dao.ItemDao
import com.example.miammiam6.data.dao.ShoppingDao

@Database(entities = [ItemEntity::class, ShoppingItemEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
  abstract fun itemDao(): ItemDao
  abstract fun shoppingDao(): ShoppingDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun get(ctx: Context): AppDatabase =
      INSTANCE ?: synchronized(this) {
        Room.databaseBuilder(ctx, AppDatabase::class.java, "miam6.db")
          .fallbackToDestructiveMigration()
          .build()
          .also { INSTANCE = it }
      }
  }
}
