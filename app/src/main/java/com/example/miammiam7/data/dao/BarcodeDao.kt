package com.example.miammiam7.data.dao

import androidx.room.*
import com.example.miammiam7.data.BarcodeMapEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BarcodeDao {
  @Query("SELECT * FROM barcode_map WHERE barcode = :code LIMIT 1")
  suspend fun get(code: String): BarcodeMapEntity?

  @Query("SELECT * FROM barcode_map ORDER BY name ASC")
  fun all(): Flow<List<BarcodeMapEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entry: BarcodeMapEntity)

  @Query("DELETE FROM barcode_map WHERE barcode = :code")
  suspend fun delete(code: String)
}
