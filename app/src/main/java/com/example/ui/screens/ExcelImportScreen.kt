package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.InventoryViewModel
import com.example.util.ExcelCsvParser
import com.example.util.Formatters
import com.example.util.ParsedTable
import com.example.util.ShareHelper
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcelImportScreen(
  viewModel: InventoryViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val columns by viewModel.tableColumns.collectAsState()
  val allDevices by viewModel.allDevices.collectAsState()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Import CSV, 1: Column Order, 2: Export & Backup

  var rawInputText by remember { mutableStateOf(ExcelCsvParser.sampleTemplateCsv) }
  var parsedTable by remember { mutableStateOf<ParsedTable?>(null) }
  val columnMapping = remember { mutableStateMapOf<String, Int>() }

  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    uri?.let {
      try {
        val inputStream = context.contentResolver.openInputStream(it)
        val reader = BufferedReader(InputStreamReader(inputStream))
        val content = reader.readText()
        reader.close()
        rawInputText = content
        val parsed = ExcelCsvParser.parseDelimitedText(content)
        parsedTable = parsed
        autoMapColumns(parsed.headers, columnMapping)
        Toast.makeText(context, "فایل با موفقیت بارگذاری شد", Toast.LENGTH_SHORT).show()
      } catch (e: Exception) {
        Toast.makeText(context, "خطا در خواندن فایل: ${e.message}", Toast.LENGTH_SHORT).show()
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Header
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "درون‌ریزی اکسل و تنظیمات ستون‌ها",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "بارگذاری دسته‌جمعی از فایل اکسل/CSV و سفارشی‌سازی ترتیب ستون‌های جدول",
          style = MaterialTheme.typography.bodySmall,
          color = Slate700
        )
      }
    }

    // Tabs
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = PrimaryBlue
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("درون‌ریزی اکسل/CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("ترتیب و نمایش ستون‌ها", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = { Text("خروجی و پشتیبان", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(14.dp)
    ) {
      when (selectedTab) {
        0 -> {
          // Tab 0: Excel/CSV Import
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = { filePickerLauncher.launch("*/*") },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
              Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("انتخاب فایل اکسل / CSV", fontSize = 11.sp)
            }

            OutlinedButton(
              onClick = {
                rawInputText = ExcelCsvParser.sampleTemplateCsv
                val parsed = ExcelCsvParser.parseDelimitedText(rawInputText)
                parsedTable = parsed
                autoMapColumns(parsed.headers, columnMapping)
              },
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("بارگذاری نمونه", fontSize = 11.sp)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Raw Data / CSV input
          Text(
            text = "محتوای جدول یا متن اکسل:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = rawInputText,
            onValueChange = {
              rawInputText = it
              val parsed = ExcelCsvParser.parseDelimitedText(it)
              parsedTable = parsed
              autoMapColumns(parsed.headers, columnMapping)
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(10.dp)
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Visual Column Mapper
          val currentParsed = parsedTable ?: ExcelCsvParser.parseDelimitedText(rawInputText).also {
            parsedTable = it
            autoMapColumns(it.headers, columnMapping)
          }

          if (currentParsed.headers.isNotEmpty()) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFFF8FAFC),
              border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "تنظیم و تطبیق ستون‌های فایل با مشخصات دستگاه:",
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = Slate900
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "مشخص کنید هر ستون فایل ارسالی به کدام ویژگی دستگاه اختصاص دارد:",
                  fontSize = 10.sp,
                  color = Slate700
                )

                Spacer(modifier = Modifier.height(10.dp))

                listOf(
                  "name" to "نام دستگاه",
                  "model" to "مدل دستگاه",
                  "category" to "دسته‌بندی",
                  "price" to "قیمت (تومان)",
                  "cash" to "درصد پرداخت نقدی",
                  "installment" to "درصد پرداخت اقساطی",
                  "warranty" to "مدت گارانتی (ماه)",
                  "status" to "وضعیت فعلی",
                  "specs" to "مشخصات فنی"
                ).forEach { (fieldKey, fieldLabel) ->
                  ColumnMappingRow(
                    fieldKey = fieldKey,
                    fieldLabel = fieldLabel,
                    headers = currentParsed.headers,
                    selectedIndex = columnMapping[fieldKey],
                    onSelect = { idx -> columnMapping[fieldKey] = idx }
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Confirm Import Button
            Button(
              onClick = {
                val devices = ExcelCsvParser.mapRowsToDevices(currentParsed.rows, columnMapping)
                if (devices.isNotEmpty()) {
                  viewModel.importDevicesFromText(rawInputText, columnMapping)
                  Toast.makeText(context, "${Formatters.toPersianDigits(devices.size.toString())} دستگاه با موفقیت اضافه شد", Toast.LENGTH_SHORT).show()
                } else {
                  Toast.makeText(context, "سطری برای افزودن یافت نشد", Toast.LENGTH_SHORT).show()
                }
              },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
              Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                "تأیید و افزودن ${Formatters.toPersianDigits(currentParsed.rows.size.toString())} سطر به جدول دستگاه‌ها",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        1 -> {
          // Tab 1: Column Ordering & Visibility
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = "تنظیم ستون‌های جدول اصلی:",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
              )
              Text(
                text = "می‌توانید ستون‌های دلخواه را مخفی کنید یا ترتیب نمایش آنها را با دکمه‌های بالا/پایین جابجا کنید:",
                fontSize = 10.sp,
                color = Slate700
              )

              Spacer(modifier = Modifier.height(12.dp))

              columns.forEachIndexed { index, col ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                      checked = col.isVisible,
                      onCheckedChange = { viewModel.toggleColumnVisibility(col.id) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = col.title,
                      fontSize = 12.sp,
                      fontWeight = if (col.isVisible) FontWeight.Bold else FontWeight.Normal,
                      color = if (col.isVisible) Slate900 else Color.Gray
                    )
                  }

                  Row {
                    IconButton(
                      onClick = { viewModel.moveColumn(index, index - 1) },
                      enabled = index > 0,
                      modifier = Modifier.size(32.dp)
                    ) {
                      Icon(Icons.Default.ArrowUpward, contentDescription = "بالا", modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                      onClick = { viewModel.moveColumn(index, index + 1) },
                      enabled = index < columns.size - 1,
                      modifier = Modifier.size(32.dp)
                    ) {
                      Icon(Icons.Default.ArrowDownward, contentDescription = "پایین", modifier = Modifier.size(16.dp))
                    }
                  }
                }
              }
            }
          }
        }

        2 -> {
          // Tab 2: Export & Backup
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = "خروجی و پشتیبان‌گیری از اطلاعات:",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
              )
              Text(
                text = "اطلاعات تمام دستگاه‌های موجود را به صورت فایل استاندارد CSV خروجی بگیرید:",
                fontSize = 10.sp,
                color = Slate700
              )

              Spacer(modifier = Modifier.height(12.dp))

              Button(
                onClick = {
                  val csv = viewModel.exportCsv()
                  ShareHelper.copyToClipboard(context, csv, "DeviceHub Export CSV")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("کپی خروجی CSV در حافظه کلیپ‌بورد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedButton(
                onClick = {
                  val csv = viewModel.exportCsv()
                  ShareHelper.shareGeneral(context, csv)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
              ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("اشتراک‌گذاری و ذخیره فایل خروجی", fontSize = 11.sp)
              }

              Spacer(modifier = Modifier.height(20.dp))

              // Reset to samples button
              OutlinedButton(
                onClick = {
                  viewModel.resetToSampleData()
                  Toast.makeText(context, "اطلاعات پیش‌فرض بارگذاری شد", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
              ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("بازیابی نمونه‌های اولیه دستگاه‌ها", fontSize = 11.sp)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ColumnMappingRow(
  fieldKey: String,
  fieldLabel: String,
  headers: List<String>,
  selectedIndex: Int?,
  onSelect: (Int) -> Unit
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val currentHeaderName = selectedIndex?.let { if (it in headers.indices) headers[it] else null } ?: "انتخاب نشده"

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(text = fieldLabel, fontSize = 11.sp, color = Slate900, fontWeight = FontWeight.Medium)

    Box {
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        modifier = Modifier.clickable { menuExpanded = true }
      ) {
        Text(
          text = "$currentHeaderName ▼",
          fontSize = 11.sp,
          color = if (selectedIndex != null) PrimaryBlue else Color.Gray,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }

      DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false }
      ) {
        headers.forEachIndexed { idx, h ->
          DropdownMenuItem(
            text = { Text(h, fontSize = 11.sp) },
            onClick = {
              onSelect(idx)
              menuExpanded = false
            }
          )
        }
      }
    }
  }
}

private fun autoMapColumns(headers: List<String>, mapping: MutableMap<String, Int>) {
  headers.forEachIndexed { index, header ->
    val clean = header.trim()
    when {
      clean.contains("نام") -> mapping["name"] = index
      clean.contains("مدل") -> mapping["model"] = index
      clean.contains("دسته") -> mapping["category"] = index
      clean.contains("قیمت") -> mapping["price"] = index
      clean.contains("نقد") -> mapping["cash"] = index
      clean.contains("اقساط") -> mapping["installment"] = index
      clean.contains("گارانتی") -> mapping["warranty"] = index
      clean.contains("وضعیت") -> mapping["status"] = index
      clean.contains("مشخصات") -> mapping["specs"] = index
      clean.contains("یادداشت") -> mapping["notes"] = index
    }
  }
}
