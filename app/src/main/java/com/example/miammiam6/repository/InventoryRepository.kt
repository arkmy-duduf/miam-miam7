package com.example.miammiam6.repository

import com.example.miammiam6.data.ItemEntity
import com.example.miammiam6.data.dao.ItemDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepository @Inject constructor(
  private val dao: ItemDao
) {
  fun all(): Flow<List<ItemEntity>> = dao.all()
  suspend fun add(name: String, unit: String, qty: Double, location: String) {
    dao.insert(ItemEntity(name = name, unit = unit, quantity = qty, location = location))
  }
  suspend fun consume(id: Long, delta: Double = 1.0) { dao.consume(id, delta) }
}
