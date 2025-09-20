package com.example.miammiam6.data.dao

import androidx.room.*
import com.example.miammiam6.data.ShoppingItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {
  @Query("SELECT * FROM shopping_items ORDER BY checked ASC, name ASC")
  fun all(): Flow<List<ShoppingItemEntity>>

  @Insert
  suspend fun insert(item: ShoppingItemEntity): Long

  @Update
  suspend fun update(item: ShoppingItemEntity)

  @Query("DELETE FROM shopping_items WHERE id = :id")
  suspend fun delete(id: Long)

  @Query("DELETE FROM shopping_items WHERE checked = 1")
  suspend fun deleteChecked()

  @Query("UPDATE shopping_items SET checked = :checked WHERE id = :id")
  suspend fun setChecked(id: Long, checked: Boolean)
}
