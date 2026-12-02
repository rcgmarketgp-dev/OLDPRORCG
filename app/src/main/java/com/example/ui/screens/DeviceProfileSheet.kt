package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DeviceCategory
import com.example.data.model.DeviceEntity
import com.example.data.model.DeviceStatus
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate700
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceProfileSheet(
  device: DeviceEntity,
  onDismiss: () -> Unit,
  onEdit: () -> Unit,
  onOpenCaptionStudio: () -> Unit,
  onStatusChange: (String) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val photoList = remember(device.imageUrisJson) {
    val list = mutableListOf<String>()
    try {
      val cleaned = device.imageUrisJson.removeSurrounding("[", "]")
      cleaned.split(",").forEach {
        val trimmed = it.trim().removeSurrounding("\"")
        if (trimmed.isNotEmpty()) list.add(trimmed)
      }
    } catch (_: Exception) {}
    list
  }

  var selectedPhotoIndex by remember { mutableStateOf(0) }
  var showStatusMenu by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Header Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "پروفایل اختصاصی دستگاه",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "بستن")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Gallery Showcase
      if (photoList.isNotEmpty()) {
        val currentPhoto = photoList.getOrNull(selectedPhotoIndex) ?: photoList.first()
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF1F5F9))
        ) {
          if (currentPhoto.startsWith("res://")) {
            val resId = if (currentPhoto.contains("laptop")) {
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
              model = currentPhoto,
              contentDescription = device.name,
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop
            )
          }
        }

        // Thumbnails if more than 1 photo
        if (photoList.size > 1) {
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            photoList.forEachIndexed { idx, pUri ->
              Box(
                modifier = Modifier
                  .size(54.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .border(
                    width = if (idx == selectedPhotoIndex) 2.dp else 1.dp,
                    color = if (idx == selectedPhotoIndex) PrimaryBlue else Slate200,
                    shape = RoundedCornerShape(8.dp)
                  )
                  .clickable { selectedPhotoIndex = idx }
              ) {
                if (pUri.startsWith("res://")) {
                  val resId = if (pUri.contains("laptop")) {
                    R.drawable.device_sample_laptop_1792243966796
                  } else {
                    R.drawable.device_sample_phone_1792243981225
                  }
                  androidx.compose.foundation.Image(
                    painter = painterResource(id = resId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                  )
                } else {
                  AsyncImage(
                    model = pUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                  )
                }
              }
            }
          }
        }
      } else {
        // Fallback banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(14.dp))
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

      Spacer(modifier = Modifier.height(14.dp))

      // Badges Row: Category & Status
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Category Pill
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DeviceCategory.getBackground(device.category))
            .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Text(
            text = device.category,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DeviceCategory.getColor(device.category)
          )
        }

        // Status Changer Dropdown
        Box {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(DeviceStatus.getBadgeBackground(device.status))
              .clickable { showStatusMenu = true }
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text(
              text = "وضعیت: ${device.status} ▼",
              fontSize = 11.sp,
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
                text = { Text(st, fontSize = 11.sp, color = DeviceStatus.getBadgeColor(st)) },
                onClick = {
                  onStatusChange(st)
                  showStatusMenu = false
                }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Device Name & Model
      Text(
        text = device.name,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      if (device.model.isNotEmpty()) {
        Text(
          text = device.model,
          style = MaterialTheme.typography.bodyMedium,
          color = Slate700
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Price & Payment Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("قیمت دستگاه:", fontSize = 12.sp, color = Slate700)
            Text(
              text = Formatters.formatPrice(device.price),
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = PrimaryBlue
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Payments, contentDescription = null, tint = Slate700, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("شرایط پرداخت:", fontSize = 11.sp, color = Slate700)
            }
            Text(
              text = Formatters.formatPaymentTerms(
                device.cashPercentage,
                device.installmentPercentage,
                device.installmentCount
              ),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("مدت گارانتی:", fontSize = 11.sp, color = Slate700)
            }
            Text(
              text = Formatters.formatWarranty(device.warrantyMonths),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0369A1)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Technical Specs
      if (device.specs.isNotEmpty()) {
        Text(
          text = "مشخصات فنی و قطعات:",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            device.specs.split("|", "،", "\n").forEach { spec ->
              val trimmed = spec.trim()
              if (trimmed.isNotEmpty()) {
                Row(
                  modifier = Modifier.padding(vertical = 3.dp),
                  verticalAlignment = Alignment.Top
                ) {
                  Text("• ", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  Text(trimmed, fontSize = 11.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                }
              }
            }
          }
        }
      }

      if (device.notes.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "یادداشت‌ها: ${device.notes}",
          fontSize = 11.sp,
          color = Slate700
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Bottom Primary Actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = {
            onDismiss()
            onEdit()
          },
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(10.dp)
        ) {
          Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("ویرایش", fontSize = 11.sp)
        }

        Button(
          onClick = {
            onDismiss()
            onOpenCaptionStudio()
          },
          modifier = Modifier.weight(1.8f),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
          Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("تولید کپشن هوشمند", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
