package com.example.miammiam7.data.dao

import androidx.room.*
import com.example.miammiam7.data.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
  @Query("SELECT * FROM items ORDER BY name ASC")
  fun all(): Flow<List<ItemEntity>>

  @Query("SELECT * FROM items WHERE LOWER(name) = LOWER(:name) ORDER BY quantity DESC")
  suspend fun findByName(name: String): List<ItemEntity>

  @Insert suspend fun insert(item: ItemEntity): Long
  @Update suspend fun update(item: ItemEntity)
  @Query("DELETE FROM items WHERE id = :id") suspend fun delete(id: Long)
}
