package com.example.miammiam7.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miammiam7.data.BarcodeMapEntity
import com.example.miammiam7.repository.BarcodeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BarcodeViewModel @Inject constructor(
  private val repo: BarcodeRepository
): ViewModel() {
  val mappings: StateFlow<List<BarcodeMapEntity>> =
    repo.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun upsert(code: String, name: String, unit: String, qty: Double) {
    viewModelScope.launch { repo.upsert(code, name, unit, qty) }
  }

  suspend fun get(code: String) = repo.get(code)
  fun delete(code: String) { viewModelScope.launch { repo.delete(code) } }
}
