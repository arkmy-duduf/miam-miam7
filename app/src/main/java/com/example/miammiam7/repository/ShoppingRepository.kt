package com.example.miammiam7.repository

import com.example.miammiam7.data.ShoppingItemEntity
import com.example.miammiam7.data.dao.ShoppingDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingRepository @Inject constructor(
  private val dao: ShoppingDao
) {
  fun all(): Flow<List<ShoppingItemEntity>> = dao.all()
  suspend fun add(name: String, unit: String, qty: Double, barcode: String? = null) {
    dao.insert(ShoppingItemEntity(name = name, unit = unit, quantity = qty, barcode = barcode))
  }
  suspend fun setChecked(id: Long, checked: Boolean) = dao.setChecked(id, checked)
  suspend fun deleteChecked() = dao.deleteChecked()
  suspend fun update(item: ShoppingItemEntity) = dao.update(item)
}
