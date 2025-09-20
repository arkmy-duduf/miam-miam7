package com.example.miammiam6.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miammiam6.data.ItemEntity
import com.example.miammiam6.repository.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
  private val repo: InventoryRepository
) : ViewModel() {
  val items: StateFlow<List<ItemEntity>> =
    repo.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun add(name: String, unit: String, qty: Double, location: String) {
    viewModelScope.launch { repo.add(name, unit, qty, location) }
  }

  fun consume(id: Long, delta: Double) {
    viewModelScope.launch { repo.consume(id, delta) }
  }
}
