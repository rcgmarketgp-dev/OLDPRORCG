package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
  @Query("SELECT * FROM devices ORDER BY id DESC")
  fun getAllDevices(): Flow<List<DeviceEntity>>

  @Query("SELECT * FROM devices WHERE id = :id")
  suspend fun getDeviceById(id: Long): DeviceEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDevice(device: DeviceEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(devices: List<DeviceEntity>)

  @Update
  suspend fun updateDevice(device: DeviceEntity)

  @Delete
  suspend fun deleteDevice(device: DeviceEntity)

  @Query("DELETE FROM devices")
  suspend fun deleteAll()
}
