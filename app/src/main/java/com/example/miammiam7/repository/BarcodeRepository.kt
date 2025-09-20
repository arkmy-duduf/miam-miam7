package com.example.miammiam7.repository

import com.example.miammiam7.data.BarcodeMapEntity
import com.example.miammiam7.data.dao.BarcodeDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BarcodeRepository @Inject constructor(
  private val dao: BarcodeDao
) {
  fun all(): Flow<List<BarcodeMapEntity>> = dao.all()
  suspend fun get(code: String) = dao.get(code)
  suspend fun upsert(code: String, name: String, unit: String, defaultQty: Double) =
    dao.upsert(BarcodeMapEntity(code, name, unit, defaultQty))
  suspend fun delete(code: String) = dao.delete(code)
}
