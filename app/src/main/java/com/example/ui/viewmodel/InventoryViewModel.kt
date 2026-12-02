package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiCaptionGenerator
import com.example.ai.CaptionTone
import com.example.ai.SocialPlatform
import com.example.data.db.AppDatabase
import com.example.data.model.DefaultColumns
import com.example.data.model.DeviceEntity
import com.example.data.model.TableColumn
import com.example.data.repository.DeviceRepository
import com.example.util.ExcelCsvParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: DeviceRepository

  init {
    val database = AppDatabase.getDatabase(application)
    repository = DeviceRepository(database.deviceDao())
  }

  val allDevices: StateFlow<List<DeviceEntity>> = repository.allDevices.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList()
  )

  // Search and Filter states
  val searchQuery = MutableStateFlow("")
  val selectedCategoryFilter = MutableStateFlow<String?>(null)
  val selectedStatusFilter = MutableStateFlow<String?>(null)
  val selectedWarrantyFilter = MutableStateFlow<Int?>(null)

  val filteredDevices: StateFlow<List<DeviceEntity>> = combine(
    allDevices,
    searchQuery,
    selectedCategoryFilter,
    selectedStatusFilter,
    selectedWarrantyFilter
  ) { devices, query, category, status, warranty ->
    devices.filter { device ->
      val matchesQuery = if (query.isBlank()) true else {
        device.name.contains(query, ignoreCase = true) ||
          device.model.contains(query, ignoreCase = true) ||
          device.specs.contains(query, ignoreCase = true) ||
          device.category.contains(query, ignoreCase = true)
      }
      val matchesCategory = category == null || device.category == category
      val matchesStatus = status == null || device.status == status
      val matchesWarranty = warranty == null || device.warrantyMonths == warranty
      matchesQuery && matchesCategory && matchesStatus && matchesWarranty
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList()
  )

  // Column configuration
  val tableColumns = MutableStateFlow<List<TableColumn>>(DefaultColumns.defaultList)

  fun toggleColumnVisibility(columnId: String) {
    val updated = tableColumns.value.map { col ->
      if (col.id == columnId) col.copy(isVisible = !col.isVisible) else col
    }
    tableColumns.value = updated
  }

  fun moveColumn(fromIndex: Int, toIndex: Int) {
    val list = tableColumns.value.toMutableList()
    if (fromIndex in list.indices && toIndex in list.indices) {
      val item = list.removeAt(fromIndex)
      list.add(toIndex, item)
      tableColumns.value = list
    }
  }

  // Selected device for modal / profile
  val selectedDevice = MutableStateFlow<DeviceEntity?>(null)
  val isEditingDevice = MutableStateFlow(false)
  val isAddingDevice = MutableStateFlow(false)

  // Caption Studio States
  val captionTargetDevice = MutableStateFlow<DeviceEntity?>(null)
  val captionPlatform = MutableStateFlow(SocialPlatform.TELEGRAM)
  val captionTone = MutableStateFlow(CaptionTone.ATTRACTIVE)
  val sellerContact = MutableStateFlow("۰۹۱۲۳۴۵۶۷۸۹")
  val channelId = MutableStateFlow("@DeviceHub_Shop")
  val generatedCaption = MutableStateFlow("")
  val attachedImages = MutableStateFlow<List<Uri>>(emptyList())
  val isGeneratingAi = MutableStateFlow(false)

  fun selectDeviceForCaption(device: DeviceEntity) {
    captionTargetDevice.value = device
    generateCaptionForCurrentDevice()
  }

  fun generateCaptionForCurrentDevice() {
    val device = captionTargetDevice.value ?: return
    viewModelScope.launch {
      isGeneratingAi.value = true
      // Small simulated smooth AI generation delay
      val caption = AiCaptionGenerator.generateCaption(
        device = device,
        platform = captionPlatform.value,
        tone = captionTone.value,
        sellerContact = sellerContact.value,
        channelId = channelId.value
      )
      generatedCaption.value = caption
      isGeneratingAi.value = false
    }
  }

  fun refineCurrentCaption(instruction: String) {
    if (generatedCaption.value.isEmpty()) return
    isGeneratingAi.value = true
    val refined = AiCaptionGenerator.aiRefineCaption(generatedCaption.value, instruction)
    generatedCaption.value = refined
    isGeneratingAi.value = false
  }

  fun updateCaptionText(newText: String) {
    generatedCaption.value = newText
  }

  // CRUD Actions
  fun saveDevice(device: DeviceEntity) {
    viewModelScope.launch {
      if (device.id == 0L) {
        repository.insertDevice(device)
      } else {
        repository.updateDevice(device)
      }
      isAddingDevice.value = false
      isEditingDevice.value = false
      selectedDevice.value = null
    }
  }

  fun deleteDevice(device: DeviceEntity) {
    viewModelScope.launch {
      repository.deleteDevice(device)
      if (selectedDevice.value?.id == device.id) {
        selectedDevice.value = null
      }
      if (captionTargetDevice.value?.id == device.id) {
        captionTargetDevice.value = null
      }
    }
  }

  fun updateDeviceStatus(device: DeviceEntity, newStatus: String) {
    viewModelScope.launch {
      repository.updateDevice(device.copy(status = newStatus))
    }
  }

  // CSV Import
  fun importDevicesFromText(rawText: String, mapping: Map<String, Int>) {
    viewModelScope.launch {
      val parsed = ExcelCsvParser.parseDelimitedText(rawText)
      val devices = ExcelCsvParser.mapRowsToDevices(parsed.rows, mapping)
      if (devices.isNotEmpty()) {
        repository.insertAll(devices)
      }
    }
  }

  fun exportCsv(): String {
    return ExcelCsvParser.exportToCsv(allDevices.value)
  }

  fun resetToSampleData() {
    viewModelScope.launch {
      repository.resetWithDefaultSamples()
    }
  }
}
