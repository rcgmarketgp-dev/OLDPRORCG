package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DeviceCategory
import com.example.data.model.DeviceEntity
import com.example.data.model.DeviceStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [DeviceEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
  abstract fun deviceDao(): DeviceDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "devicehub_database"
        )
          .addCallback(object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
              super.onCreate(db)
              CoroutineScope(Dispatchers.IO).launch {
                populateInitialData(getDatabase(context).deviceDao())
              }
            }
          })
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        instance
      }
    }

    suspend fun populateInitialData(dao: DeviceDao) {
      val initialDevices = listOf(
        DeviceEntity(
          name = "لپ‌تاپ لنوو ThinkPad",
          model = "T480 Core i7 / 16GB / 512 SSD",
          category = DeviceCategory.LAPTOP,
          price = 28500000,
          cashPercentage = 50,
          installmentPercentage = 50,
          installmentCount = 4,
          warrantyMonths = 6,
          status = DeviceStatus.READY,
          specs = "پردازنده Intel Core i7 8650U | رم 16 گیگ DDR4 | حافظه 512GB SSD NVMe | صفحه نمایش 14 اینچ FHD مات | باتری دوبل اورجینال سلامت 92% | دارای پورت Thunderbolt و تایپ C",
          imageUrisJson = "[\"res://drawable/device_sample_laptop_1792243966796\"]",
          notes = "دستگاه فوق‌العاده تمیز گرید A++ مناسب امور برنامه‌نویسی و اداری"
        ),
        DeviceEntity(
          name = "گوشی موبایل سامسونگ",
          model = "Galaxy S24 Ultra 256GB / 12GB",
          category = DeviceCategory.MOBILE,
          price = 68000000,
          cashPercentage = 60,
          installmentPercentage = 40,
          installmentCount = 6,
          warrantyMonths = 9,
          status = DeviceStatus.READY,
          specs = "پردازنده اسنپ‌دراگون 8 نسل 3 | صفحه نمایش 6.8 اینچ Dynamic AMOLED 2X | دوربین 200 مگاپیکسل با زوم 100 برابری | فریم تیتانیومی مقاوم | قلم S-Pen اختصاصی",
          imageUrisJson = "[\"res://drawable/device_sample_phone_1792243981225\"]",
          notes = "رجیستر شده همراه با کد فعالسازی و گارانتی معتبر شرکتی"
        ),
        DeviceEntity(
          name = "دستگاه پوز سیار PAX",
          model = "PAX S910 4G + WiFi",
          category = DeviceCategory.POS,
          price = 4200000,
          cashPercentage = 100,
          installmentPercentage = 0,
          installmentCount = 0,
          warrantyMonths = 12,
          status = DeviceStatus.READY,
          specs = "پشتیبانی از سیم‌کارت 4G و وای‌فای | سرعت تراکنش زیر ۲ ثانیه | پرینتر حرارتی پرسرعت | باتری پرقدرت با دوام ۲ روز کاری مداوم | متصل به کلیه بانک‌های عضو شتاب",
          imageUrisJson = "[]",
          notes = "بدون نیاز به جواز کسب، تحویل و فعالسازی فوری ۲۴ ساعته"
        ),
        DeviceEntity(
          name = "سرور رکمونت HP",
          model = "ProLiant DL380 G9 2U",
          category = DeviceCategory.SERVER,
          price = 54000000,
          cashPercentage = 40,
          installmentPercentage = 60,
          installmentCount = 6,
          warrantyMonths = 3,
          status = DeviceStatus.OVERHAUL,
          specs = "دو پردازنده Intel Xeon E5-2680 v4 (مجموع ۲۸ هسته) | رم 64GB DDR4 ECC | ۴ عدد هارد 600GB SAS 10K | کنترلر P440ar 2GB FBWC | پاور دوگانه ریداندنت 800W",
          imageUrisJson = "[]",
          notes = "در حال تست سلامت فن‌ها و سرویس خمیر سیلیکون و به‌روزرسانی فریمور iLO"
        ),
        DeviceEntity(
          name = "پرینتر لیزری چندکاره HP",
          model = "LaserJet Pro MFP M428fdw",
          category = DeviceCategory.PRINTER,
          price = 23900000,
          cashPercentage = 70,
          installmentPercentage = 30,
          installmentCount = 3,
          warrantyMonths = 6,
          status = DeviceStatus.SOLD,
          specs = "چهار کاره: پرینت، اسکن، کپی، فکس | چاپ دورو خودکار Duplex | مجهز به شبکه بی‌سیم WiFi و اترنت | سرعت ۳۸ برگ در دقیقه | کارتریج شارژ کامل 59A",
          imageUrisJson = "[]",
          notes = "به خریدار محترم تحویل داده شد (شماره فاکتور: 140308-41)"
        )
      )
      dao.insertAll(initialDevices)
    }
  }
}
