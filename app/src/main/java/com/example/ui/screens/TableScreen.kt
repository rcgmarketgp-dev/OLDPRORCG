package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DeviceCategory
import com.example.data.model.DeviceEntity
import com.example.data.model.DeviceStatus
import com.example.data.model.TableColumn
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.InventoryViewModel
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableScreen(
  viewModel: InventoryViewModel,
  onOpenCaptionStudio: (DeviceEntity) -> Unit,
  onOpenProfile: (DeviceEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  val devices by viewModel.filteredDevices.collectAsState()
  val allDevices by viewModel.allDevices.collectAsState()
  val columns by viewModel.tableColumns.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val selectedCategory by viewModel.selectedCategoryFilter.collectAsState()
  val selectedStatus by viewModel.selectedStatusFilter.collectAsState()

  var showDeleteConfirmDialog by remember { mutableStateOf<DeviceEntity?>(null) }
  var showFiltersSheet by remember { mutableStateOf(false) }

  val visibleColumns = columns.filter { it.isVisible }
  val horizontalScrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Bar & Quick Stats
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "جدول و موجودی دستگاه‌ها",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "مجموع ${Formatters.toPersianDigits(allDevices.size.toString())} دستگاه در سیستم ثبت شده",
              style = MaterialTheme.typography.bodySmall,
              color = Slate700
            )
          }

          Button(
            onClick = { viewModel.isAddingDevice.value = true },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("ثبت دستگاه", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { viewModel.searchQuery.value = it },
          placeholder = { Text("جستجو در نام، مدل، مشخصات یا دسته‌بندی...", fontSize = 11.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "پاک کردن", modifier = Modifier.size(16.dp))
              }
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
          shape = RoundedCornerShape(10.dp),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Category & Status Filter Pills
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          FilterChip(
            selected = selectedCategory == null && selectedStatus == null,
            onClick = {
              viewModel.selectedCategoryFilter.value = null
              viewModel.selectedStatusFilter.value = null
            },
            label = { Text("همه", fontSize = 11.sp) },
            shape = RoundedCornerShape(8.dp)
          )

          // Status Filters
          DeviceStatus.all.forEach { st ->
            FilterChip(
              selected = selectedStatus == st,
              onClick = {
                viewModel.selectedStatusFilter.value = if (selectedStatus == st) null else st
              },
              label = { Text(st, fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = DeviceStatus.getBadgeBackground(st),
                selectedLabelColor = DeviceStatus.getBadgeColor(st)
              ),
              shape = RoundedCornerShape(8.dp)
            )
          }

          // Category Filters
          DeviceCategory.all.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = {
                viewModel.selectedCategoryFilter.value = if (selectedCategory == cat) null else cat
              },
              label = { Text(cat, fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = DeviceCategory.getBackground(cat),
                selectedLabelColor = DeviceCategory.getColor(cat)
              ),
              shape = RoundedCornerShape(8.dp)
            )
          }
        }
      }
    }

    // Spreadsheet Table Container
    if (devices.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "دستگاهی یافت نشد",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Slate700
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "می‌توانید فیلترها را پاک کنید یا دستگاه جدیدی اضافه نمایید",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = {
              viewModel.searchQuery.value = ""
              viewModel.selectedCategoryFilter.value = null
              viewModel.selectedStatusFilter.value = null
            },
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("پاکسازی فیلترها", fontSize = 11.sp)
          }
        }
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        // Table with Horizontal and Vertical Scrolling
        Surface(
          modifier = Modifier.fillMaxSize(),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surface,
          border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .horizontalScroll(horizontalScrollState)
          ) {
            // Header Row
            Row(
              modifier = Modifier
                .background(Color(0xFFF1F5F9))
                .padding(vertical = 10.dp, horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              visibleColumns.forEach { col ->
                Box(
                  modifier = Modifier.width(col.widthDp.dp),
                  contentAlignment = Alignment.CenterStart
                ) {
                  Text(
                    text = col.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Slate900
                  )
                }
              }
            }

            // Data Rows
            LazyColumn(modifier = Modifier.fillMaxSize()) {
              itemsIndexed(devices) { index, device ->
                val rowBg = if (index % 2 == 0) Color.White else Color(0xFFF8FAFC)
                TableRowItem(
                  device = device,
                  visibleColumns = visibleColumns,
                  backgroundColor = rowBg,
                  onEdit = {
                    viewModel.selectedDevice.value = device
                    viewModel.isEditingDevice.value = true
                  },
                  onDelete = { showDeleteConfirmDialog = device },
                  onCaption = { onOpenCaptionStudio(device) },
                  onProfile = { onOpenProfile(device) },
                  onStatusChange = { newStatus ->
                    viewModel.updateDeviceStatus(device, newStatus)
                  }
                )
              }
            }
          }
        }
      }
    }
  }

  // Delete Confirmation Dialog
  showDeleteConfirmDialog?.let { dev ->
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = null },
      title = { Text("حذف دستگاه", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
      text = { Text("آیا از حذف دستگاه «${dev.name}» از لیست اطمینان دارید؟", fontSize = 12.sp) },
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteDevice(dev)
            showDeleteConfirmDialog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
          Text("حذف قطعی", fontSize = 11.sp)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirmDialog = null }) {
          Text("انصراف", fontSize = 11.sp)
        }
      }
    )
  }
}

@Composable
private fun TableRowItem(
  device: DeviceEntity,
  visibleColumns: List<TableColumn>,
  backgroundColor: Color,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onCaption: () -> Unit,
  onProfile: () -> Unit,
  onStatusChange: (String) -> Unit
) {
  var showStatusMenu by remember { mutableStateOf(false) }

  Row(
    modifier = Modifier
      .background(backgroundColor)
      .clickable { onProfile() }
      .padding(vertical = 8.dp, horizontal = 12.dp)
      .height(IntrinsicSize.Min),
    verticalAlignment = Alignment.CenterVertically
  ) {
    visibleColumns.forEach { col ->
      Box(
        modifier = Modifier
          .width(col.widthDp.dp)
          .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart
      ) {
        when (col.id) {
          "name" -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
              // Mini Thumbnail or Icon
              DeviceThumbnail(imageUrisJson = device.imageUrisJson, category = device.category)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = device.name,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
          "model" -> {
            Text(
              text = device.model.ifEmpty { "-" },
              fontSize = 11.sp,
              color = Slate700,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          "category" -> {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(DeviceCategory.getBackground(device.category))
                .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
              Text(
                text = device.category,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = DeviceCategory.getColor(device.category),
                maxLines = 1
              )
            }
          }
          "price" -> {
            Text(
              text = Formatters.formatPrice(device.price),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = PrimaryBlue,
              maxLines = 1
            )
          }
          "payment" -> {
            Text(
              text = Formatters.formatPaymentTerms(
                device.cashPercentage,
                device.installmentPercentage,
                device.installmentCount
              ),
              fontSize = 10.sp,
              color = Slate700,
              maxLines = 1
            )
          }
          "warranty" -> {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE0F2FE))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              val wText = if (device.warrantyMonths > 0) "${Formatters.toPersianDigits(device.warrantyMonths.toString())} ماهه" else "بدون گارانتی"
              Text(
                text = wText,
                fontSize = 10.sp,
                color = Color(0xFF0369A1),
                fontWeight = FontWeight.Medium
              )
            }
          }
          "status" -> {
            Box {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(DeviceStatus.getBadgeBackground(device.status))
                  .clickable { showStatusMenu = true }
                  .padding(horizontal = 6.dp, vertical = 3.dp)
              ) {
                Text(
                  text = "${device.status} ▼",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = DeviceStatus.getBadgeColor(device.status)
                )
              }

              DropdownMenu(
                expanded = showStatusMenu,
                onDismissRequest = { showStatusMenu = false }
              ) {
                DeviceStatus.all.forEach { st ->
                  DropdownMenuItem(
                    text = {
                      Text(st, fontSize = 11.sp, color = DeviceStatus.getBadgeColor(st))
                    },
                    onClick = {
                      onStatusChange(st)
                      showStatusMenu = false
                    }
                  )
                }
              }
            }
          }
          "specs" -> {
            Text(
              text = device.specs.ifEmpty { "-" },
              fontSize = 10.sp,
              color = Slate700,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          "actions" -> {
            Row(
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(
                onClick = onCaption,
                modifier = Modifier.size(28.dp)
              ) {
                Icon(
                  Icons.Default.AutoAwesome,
                  contentDescription = "کپشن ساز هوش مصنوعی",
                  tint = PrimaryBlue,
                  modifier = Modifier.size(16.dp)
                )
              }

              IconButton(
                onClick = onEdit,
                modifier = Modifier.size(28.dp)
              ) {
                Icon(
                  Icons.Default.Edit,
                  contentDescription = "ویرایش",
                  tint = Slate700,
                  modifier = Modifier.size(15.dp)
                )
              }

              IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
              ) {
                Icon(
                  Icons.Default.Delete,
                  contentDescription = "حذف",
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(15.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun DeviceThumbnail(imageUrisJson: String, category: String) {
  var firstUri: String? = null
  try {
    val cleaned = imageUrisJson.removeSurrounding("[", "]")
    val first = cleaned.split(",").firstOrNull()?.trim()?.removeSurrounding("\"")
    if (!first.isNullOrEmpty()) firstUri = first
  } catch (_: Exception) {}

  Box(
    modifier = Modifier
      .size(32.dp)
      .clip(RoundedCornerShape(6.dp))
      .background(Color(0xFFE2E8F0)),
    contentAlignment = Alignment.Center
  ) {
    if (firstUri != null) {
      if (firstUri.startsWith("res://")) {
        val resId = if (firstUri.contains("laptop")) {
          R.drawable.device_sample_laptop_1792243966796
        } else {
          R.drawable.device_sample_phone_1792243981225
        }
        androidx.compose.foundation.Image(
          painter = painterResource(id = resId),
          contentDescription = null,
          modifier = Modifier.size(32.dp),
          contentScale = ContentScale.Crop
        )
      } else {
        AsyncImage(
          model = firstUri,
          contentDescription = null,
          modifier = Modifier.size(32.dp),
          contentScale = ContentScale.Crop
        )
      }
    } else {
      Text(
        text = category.take(1),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Slate700
      )
    }
  }
}
