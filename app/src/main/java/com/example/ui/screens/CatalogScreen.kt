package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.viewmodel.InventoryViewModel
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
  viewModel: InventoryViewModel,
  onOpenCaptionStudio: (DeviceEntity) -> Unit,
  onOpenProfile: (DeviceEntity) -> Unit,
  modifier: Modifier = Modifier
) {
  val devices by viewModel.filteredDevices.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val selectedCategory by viewModel.selectedCategoryFilter.collectAsState()
  val selectedStatus by viewModel.selectedStatusFilter.collectAsState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Header & Search
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "ویترین و کاتالوگ فروشگاه",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "نمایش کارت و آلبوم کلیه دستگاه‌های موجود همراه با مشخصات و عکس",
          style = MaterialTheme.typography.bodySmall,
          color = Slate700
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Search Field
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { viewModel.searchQuery.value = it },
          placeholder = { Text("جستجو در بین کاتالوگ دستگاه‌ها...", fontSize = 11.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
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

        // Categories & Status Filter Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { viewModel.selectedCategoryFilter.value = null },
            label = { Text("همه دسته‌ها", fontSize = 11.sp) },
            shape = RoundedCornerShape(8.dp)
          )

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

    // Catalog Grid
    if (devices.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Default.Devices,
            contentDescription = null,
            tint = Slate600,
            modifier = Modifier.size(48.dp)
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "هیچ دستگاهی با این مشخصات یافت نشد",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 280.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        items(devices, key = { it.id }) { device ->
          CatalogDeviceCard(
            device = device,
            onOpenProfile = { onOpenProfile(device) },
            onOpenCaptionStudio = { onOpenCaptionStudio(device) }
          )
        }
      }
    }
  }
}

@Composable
fun CatalogDeviceCard(
  device: DeviceEntity,
  onOpenProfile: () -> Unit,
  onOpenCaptionStudio: () -> Unit
) {
  var firstUri: String? = null
  try {
    val cleaned = device.imageUrisJson.removeSurrounding("[", "]")
    val first = cleaned.split(",").firstOrNull()?.trim()?.removeSurrounding("\"")
    if (!first.isNullOrEmpty()) firstUri = first
  } catch (_: Exception) {}

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onOpenProfile() },
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
  ) {
    Column {
      // Image Banner & Badges
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(160.dp)
          .background(Color(0xFFF1F5F9))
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
              contentDescription = device.name,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop
            )
          } else {
            AsyncImage(
              model = firstUri,
              contentDescription = device.name,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop
            )
          }
        } else {
          // Placeholder gradient
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(DeviceCategory.getBackground(device.category)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Devices,
              contentDescription = null,
              tint = DeviceCategory.getColor(device.category),
              modifier = Modifier.size(54.dp)
            )
          }
        }

        // Status Badge Top-Start
        Box(
          modifier = Modifier
            .padding(10.dp)
            .align(Alignment.TopStart)
            .clip(RoundedCornerShape(6.dp))
            .background(DeviceStatus.getBadgeBackground(device.status))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = device.status,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = DeviceStatus.getBadgeColor(device.status)
          )
        }

        // Category Badge Top-End
        Box(
          modifier = Modifier
            .padding(10.dp)
            .align(Alignment.TopEnd)
            .clip(RoundedCornerShape(6.dp))
            .background(DeviceCategory.getBackground(device.category))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = device.category,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = DeviceCategory.getColor(device.category)
          )
        }
      }

      // Content Info
      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = device.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        if (device.model.isNotEmpty()) {
          Text(
            text = device.model,
            style = MaterialTheme.typography.bodySmall,
            color = Slate700,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Price & Payment Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = Formatters.formatPrice(device.price),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
          )

          // Warranty chip
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(Color(0xFFE0F2FE))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = Color(0xFF0284C7),
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = if (device.warrantyMonths > 0) "${Formatters.toPersianDigits(device.warrantyMonths.toString())} ماه" else "بدون گارانتی",
              fontSize = 10.sp,
              color = Color(0xFF0369A1),
              fontWeight = FontWeight.Medium
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Payment Condition Pill
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF1F5F9))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "شرایط پرداخت: ${Formatters.formatPaymentTerms(device.cashPercentage, device.installmentPercentage, device.installmentCount)}",
            fontSize = 10.sp,
            color = Slate700,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons: Profile and AI Caption
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = onOpenProfile,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
          ) {
            Text("پروفایل", fontSize = 11.sp)
          }

          Button(
            onClick = onOpenCaptionStudio,
            modifier = Modifier.weight(1.3f),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            contentPadding = PaddingValues(vertical = 6.dp)
          ) {
            Icon(
              Icons.Default.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("کپشن هوشمند", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
