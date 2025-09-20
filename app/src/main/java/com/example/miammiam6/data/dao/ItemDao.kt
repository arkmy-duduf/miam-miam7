package com.example.miammiam6.data.dao

import androidx.room.*
import com.example.miammiam6.data.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
  @Query("SELECT * FROM items ORDER BY name ASC")
  fun all(): Flow<List<ItemEntity>>

  @Insert
  suspend fun insert(item: ItemEntity): Long

  @Update
  suspend fun update(item: ItemEntity)

  @Query("DELETE FROM items WHERE id = :id")
  suspend fun delete(id: Long)

  @Query("UPDATE items SET quantity = quantity - :delta WHERE id = :id")
  suspend fun consume(id: Long, delta: Double)
}
