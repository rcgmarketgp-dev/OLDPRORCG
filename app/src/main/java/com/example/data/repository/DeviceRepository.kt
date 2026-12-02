package com.example.data.repository

import com.example.data.db.DeviceDao
import com.example.data.model.DeviceEntity
import kotlinx.coroutines.flow.Flow

class DeviceRepository(private val deviceDao: DeviceDao) {
  val allDevices: Flow<List<DeviceEntity>> = deviceDao.getAllDevices()

  suspend fun getDeviceById(id: Long): DeviceEntity? = deviceDao.getDeviceById(id)

  suspend fun insertDevice(device: DeviceEntity): Long = deviceDao.insertDevice(device)

  suspend fun updateDevice(device: DeviceEntity) = deviceDao.updateDevice(device)

  suspend fun deleteDevice(device: DeviceEntity) = deviceDao.deleteDevice(device)

  suspend fun insertAll(devices: List<DeviceEntity>) = deviceDao.insertAll(devices)

  suspend fun resetWithDefaultSamples() {
    deviceDao.deleteAll()
    com.example.data.db.AppDatabase.populateInitialData(deviceDao)
  }
}
