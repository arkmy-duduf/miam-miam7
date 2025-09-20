package com.example.miammiam7.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miammiam7.data.ShoppingItemEntity
import com.example.miammiam7.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingViewModel @Inject constructor(
  private val repo: ShoppingRepository
): ViewModel() {
  val items: StateFlow<List<ShoppingItemEntity>> =
    repo.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun add(name: String, unit: String, qty: Double, barcode: String? = null) {
    viewModelScope.launch { repo.add(name, unit, qty, barcode) }
  }

  fun setChecked(id: Long, checked: Boolean) {
    viewModelScope.launch { repo.setChecked(id, checked) }
  }

  fun deleteChecked() { viewModelScope.launch { repo.deleteChecked() } }
  fun update(item: ShoppingItemEntity) { viewModelScope.launch { repo.update(item) } }
}
