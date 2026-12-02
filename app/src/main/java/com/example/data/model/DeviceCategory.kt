package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CatLaptop
import com.example.ui.theme.CatLaptopBg
import com.example.ui.theme.CatMobile
import com.example.ui.theme.CatMobileBg
import com.example.ui.theme.CatOther
import com.example.ui.theme.CatOtherBg
import com.example.ui.theme.CatPos
import com.example.ui.theme.CatPosBg
import com.example.ui.theme.CatPrinter
import com.example.ui.theme.CatPrinterBg
import com.example.ui.theme.CatServer
import com.example.ui.theme.CatServerBg

object DeviceCategory {
  const val LAPTOP = "لپ‌تاپ و کامپیوتر"
  const val MOBILE = "موبایل و تبلت"
  const val POS = "دستگاه پوز و صندوق"
  const val SERVER = "سرور و تجهیزات شبکه"
  const val PRINTER = "پرینتر و ماشین اداری"
  const val OTHER = "سایر تجهیزات"

  val all = listOf(LAPTOP, MOBILE, POS, SERVER, PRINTER, OTHER)

  fun getColor(category: String): Color {
    return when {
      category.contains("لپ‌تاپ") || category.contains("کامپیوتر") -> CatLaptop
      category.contains("موبایل") || category.contains("تبلت") -> CatMobile
      category.contains("پوز") || category.contains("صندوق") -> CatPos
      category.contains("سرور") || category.contains("شبکه") -> CatServer
      category.contains("پرینتر") || category.contains("اداری") -> CatPrinter
      else -> CatOther
    }
  }

  fun getBackground(category: String): Color {
    return when {
      category.contains("لپ‌تاپ") || category.contains("کامپیوتر") -> CatLaptopBg
      category.contains("موبایل") || category.contains("تبلت") -> CatMobileBg
      category.contains("پوز") || category.contains("صندوق") -> CatPosBg
      category.contains("سرور") || category.contains("شبکه") -> CatServerBg
      category.contains("پرینتر") || category.contains("اداری") -> CatPrinterBg
      else -> CatOtherBg
    }
  }
}
