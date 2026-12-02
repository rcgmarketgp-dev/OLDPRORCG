package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Formatters {
  fun toPersianDigits(text: String): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder()
    for (char in text) {
      if (char in '0'..'9') {
        sb.append(persianDigits[char - '0'])
      } else {
        sb.append(char)
      }
    }
    return sb.toString()
  }

  fun formatPrice(amount: Long): String {
    if (amount <= 0) return "توافقی"
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount)
    return "${toPersianDigits(formatted)} تومان"
  }

  fun formatWarranty(months: Int): String {
    return when {
      months <= 0 -> "بدون گارانتی"
      months == 12 -> "۱ سال گارانتی کامل"
      else -> "${toPersianDigits(months.toString())} ماه گارانتی تعویض"
    }
  }

  fun formatPaymentTerms(cashPercent: Int, installmentPercent: Int, installmentCount: Int): String {
    if (cashPercent >= 100 || installmentPercent <= 0) {
      return "۱۰۰٪ نقد"
    }
    if (cashPercent <= 0) {
      return "۱۰۰٪ اقساطی (${toPersianDigits(installmentCount.toString())} ماهه)"
    }
    val countStr = if (installmentCount > 0) " (${toPersianDigits(installmentCount.toString())} ماهه)" else ""
    return "${toPersianDigits(cashPercent.toString())}٪ نقد + ${toPersianDigits(installmentPercent.toString())}٪ اقساط$countStr"
  }
}
