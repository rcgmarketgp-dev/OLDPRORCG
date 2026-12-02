package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val name: String,
  val model: String,
  val category: String, // لپ‌تاپ، موبایل، دستگاه پوز، سرور، پرینتر، سایر
  val price: Long, // به تومان
  val cashPercentage: Int = 50, // درصد نقد، مثلا ۵۰٪
  val installmentPercentage: Int = 50, // درصد اقساط، مثلا ۵۰٪
  val installmentCount: Int = 4, // تعداد ماه یا قسط
  val warrantyMonths: Int = 6, // ۳، ۶، ۹، ۱۲ ماه
  val status: String = DeviceStatus.READY, // آماده فروش، اورهال، فروخته شده
  val specs: String = "", // مشخصات فنی، رم، پردازنده، هارد، صفحه نمایش و غیره
  val imageUrisJson: String = "[]", // آرایه جیسون از تصاویر
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis()
)
