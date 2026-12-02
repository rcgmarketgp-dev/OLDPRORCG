package com.example.util

import com.example.data.model.DeviceCategory
import com.example.data.model.DeviceEntity
import com.example.data.model.DeviceStatus

data class ParsedTable(
  val headers: List<String>,
  val rows: List<List<String>>
)

object ExcelCsvParser {

  fun parseDelimitedText(rawText: String): ParsedTable {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) return ParsedTable(emptyList(), emptyList())

    // Detect delimiter: tab, comma, semicolon, or pipe
    val firstLine = lines.first()
    val delimiter = when {
      firstLine.contains('\t') -> '\t'
      firstLine.contains(';') -> ';'
      firstLine.contains('|') -> '|'
      else -> ','
    }

    val parsedRows = lines.map { line ->
      parseLine(line, delimiter)
    }

    val headers = parsedRows.firstOrNull() ?: emptyList()
    val dataRows = if (parsedRows.size > 1) parsedRows.drop(1) else emptyList()

    return ParsedTable(headers = headers, rows = dataRows)
  }

  private fun parseLine(line: String, delimiter: Char): List<String> {
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false

    for (c in line) {
      if (c == '"') {
        inQuotes = !inQuotes
      } else if (c == delimiter && !inQuotes) {
        result.add(current.toString().trim())
        current.clear()
      } else {
        current.append(c)
      }
    }
    result.add(current.toString().trim())
    return result
  }

  fun mapRowsToDevices(
    rows: List<List<String>>,
    mapping: Map<String, Int> // Target field name -> column index
  ): List<DeviceEntity> {
    val devices = mutableListOf<DeviceEntity>()

    for (row in rows) {
      fun getVal(key: String): String {
        val idx = mapping[key] ?: return ""
        return if (idx in row.indices) row[idx] else ""
      }

      val name = getVal("name").ifEmpty { "دستگاه بدون نام" }
      val model = getVal("model")
      val category = getVal("category").ifEmpty { DeviceCategory.OTHER }
      val priceClean = getVal("price").replace(",", "").replace("،", "").replace("تومان", "").trim()
      val price = priceClean.toLongOrNull() ?: 0L
      val cashPercent = getVal("cash").replace("%", "").replace("٪", "").trim().toIntOrNull() ?: 50
      val installmentPercent = getVal("installment").replace("%", "").replace("٪", "").trim().toIntOrNull() ?: 50
      val warrantyMonths = getVal("warranty").replace("ماه", "").trim().toIntOrNull() ?: 6
      val statusRaw = getVal("status")
      val status = when {
        statusRaw.contains("اورهال") -> DeviceStatus.OVERHAUL
        statusRaw.contains("فروخته") -> DeviceStatus.SOLD
        else -> DeviceStatus.READY
      }
      val specs = getVal("specs")
      val notes = getVal("notes")

      devices.add(
        DeviceEntity(
          name = name,
          model = model,
          category = category,
          price = price,
          cashPercentage = cashPercent,
          installmentPercentage = installmentPercent,
          installmentCount = 4,
          warrantyMonths = warrantyMonths,
          status = status,
          specs = specs,
          notes = notes
        )
      )
    }

    return devices
  }

  fun exportToCsv(devices: List<DeviceEntity>): String {
    val sb = StringBuilder()
    sb.append("نام دستگاه,مدل,دسته‌بندی,قیمت (تومان),درصد نقد,درصد اقساط,گارانتی (ماه),وضعیت,مشخصات فنی,یادداشت\n")
    for (d in devices) {
      val row = listOf(
        escapeCsv(d.name),
        escapeCsv(d.model),
        escapeCsv(d.category),
        d.price.toString(),
        d.cashPercentage.toString(),
        d.installmentPercentage.toString(),
        d.warrantyMonths.toString(),
        escapeCsv(d.status),
        escapeCsv(d.specs),
        escapeCsv(d.notes)
      )
      sb.append(row.joinToString(",")).append("\n")
    }
    return sb.toString()
  }

  private fun escapeCsv(value: String): String {
    return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      "\"" + value.replace("\"", "\"\"") + "\""
    } else {
      value
    }
  }

  val sampleTemplateCsv: String = """
نام دستگاه,مدل,دسته‌بندی,قیمت,درصد نقد,درصد اقساط,گارانتی,وضعیت,مشخصات فنی
مک‌بوک پرو M2,MacBook Pro 14 M2 Pro 16/512,لپ‌تاپ و کامپیوتر,98000000,50,50,6,آماده فروش,چیپ M2 Pro ده هسته‌ای | رم 16 گیگ | هارد 512 SSD | صفحه رتینا 120Hz
آیفون 15 پرو,iPhone 15 Pro Max 256 Za/a,موبایل و تبلت,82000000,70,30,12,آماده فروش,رنگ نچرال تیتانیوم | باطری 100 | سری ZAA دو سیم
دستگاه کارتخوان پکس,Pax D210 Combo,دستگاه پوز و صندوق,3800000,100,0,12,آماده فروش,دارای وای‌فای و سیمکارت 4G | سرعت تراکنش بالا
روتر میکروتیک,RB4011iGS+RM,سرور و تجهیزات شبکه,12500000,60,40,3,اورهال,10 پورت گیگابیت | پورت 10G SFP+ | رکمونت
""".trimIndent()
}
