package com.example.miammiam7.repository

import com.example.miammiam7.data.ItemEntity
import com.example.miammiam7.data.dao.ItemDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class InventoryRepository @Inject constructor(
  private val dao: ItemDao
) {
  fun all(): Flow<List<ItemEntity>> = dao.all()

  suspend fun add(name: String, unit: String, qty: Double, location: String) {
    dao.insert(ItemEntity(name = name, unit = unit, quantity = qty, location = location))
  }

  /** Décrémente par nom (case-insensitive) en répartissant sur plusieurs lignes si besoin. */
  suspend fun consumeByName(name: String, qty: Double) {
    var remaining = qty
    val lines = dao.findByName(name)
    for (line in lines) {
      if (remaining <= 1e-9) break
      val take = minOf(remaining, line.quantity)
      val updated = line.copy(quantity = max(0.0, line.quantity - take))
      dao.update(updated)
      remaining -= take
    }
  }
}
