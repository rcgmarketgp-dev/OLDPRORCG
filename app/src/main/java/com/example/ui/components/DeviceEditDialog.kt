package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.PriceChange
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DeviceCategory
import com.example.data.model.DeviceEntity
import com.example.data.model.DeviceStatus
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueLight
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StatusOverhaul
import com.example.ui.theme.StatusReady
import com.example.ui.theme.StatusSold
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DeviceEditDialog(
  device: DeviceEntity?,
  onDismiss: () -> Unit,
  onSave: (DeviceEntity) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var name by remember { mutableStateOf(device?.name ?: "") }
  var model by remember { mutableStateOf(device?.model ?: "") }
  var status by remember { mutableStateOf(device?.status ?: DeviceStatus.READY) }
  var cashPercent by remember { mutableFloatStateOf(device?.cashPercentage?.toFloat() ?: 50f) }
  var installmentMonths by remember { mutableIntStateOf(device?.installmentCount ?: 4) }
  var priceStr by remember { mutableStateOf(if (device != null && device.price > 0) device.price.toString() else "") }
  var category by remember { mutableStateOf(device?.category ?: DeviceCategory.LAPTOP) }
  var warrantyMonths by remember { mutableIntStateOf(device?.warrantyMonths ?: 6) }
  var specs by remember { mutableStateOf(device?.specs ?: "") }
  var notes by remember { mutableStateOf(device?.notes ?: "") }
  var showMoreDetails by remember { mutableStateOf(device != null) }

  val photoUris = remember {
    mutableStateListOf<String>().apply {
      if (device != null && device.imageUrisJson.isNotEmpty() && device.imageUrisJson != "[]") {
        try {
          val cleaned = device.imageUrisJson.removeSurrounding("[", "]")
          cleaned.split(",").forEach {
            val trimmed = it.trim().removeSurrounding("\"")
            if (trimmed.isNotEmpty()) add(trimmed)
          }
        } catch (_: Exception) {}
      }
    }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia()
  ) { uris ->
    uris.forEach { uri ->
      photoUris.add(uri.toString())
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    dragHandle = {
      Box(
        modifier = Modifier
          .padding(top = 10.dp, bottom = 4.dp)
          .size(width = 40.dp, height = 4.dp)
          .clip(CircleShape)
          .background(Color(0xFFCBD5E1))
      )
    }
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(PrimaryBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.Devices,
              contentDescription = null,
              tint = PrimaryBlue,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = if (device == null) "افزودن دستگاه جدید" else "ویرایش اطلاعات دستگاه",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Slate900
            )
            Text(
              text = "فرم استاندارد ثبت کالا، وضعیت انبار و شرایط فروش",
              style = MaterialTheme.typography.bodySmall,
              color = Slate700
            )
          }
        }

        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(Icons.Default.Close, contentDescription = "بستن", tint = Slate700)
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // ----------------------------------------------------
      // SECTION 1: NAME & MODEL (بخش نام و مدل دستگاه)
      // ----------------------------------------------------
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "مشخصات هویتی دستگاه",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Slate900
          )
          Spacer(modifier = Modifier.height(10.dp))

          // Device Name Field
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("نام دستگاه *", fontSize = 12.sp) },
            placeholder = { Text("مثال: لپ‌تاپ دل یا گوشی سامسونگ", fontSize = 11.sp) },
            leadingIcon = {
              Icon(
                Icons.Outlined.Devices,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(18.dp)
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("device_name_input"),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.White,
              unfocusedContainerColor = Color.White
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Device Model Field
          OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("مدل دقیق کالا", fontSize = 12.sp) },
            placeholder = { Text("مثال: Latitude 5490 یا Galaxy S24 Ultra", fontSize = 11.sp) },
            leadingIcon = {
              Icon(
                Icons.Outlined.QrCode,
                contentDescription = null,
                tint = Slate700,
                modifier = Modifier.size(18.dp)
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("device_model_input"),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.White,
              unfocusedContainerColor = Color.White
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ----------------------------------------------------
      // SECTION 2: STATUS SELECTOR (آماده فروش، اورهال، فروخته شده)
      // ----------------------------------------------------
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "وضعیت فعلی دستگاه در انبار",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Slate900
            )

            // Current status indicator pill
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(DeviceStatus.getBadgeBackground(status))
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text(
                text = status,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = DeviceStatus.getBadgeColor(status)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Three Material3 Segmented Status Cards
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            // 1. آماده فروش
            StatusSelectorCard(
              title = DeviceStatus.READY,
              subtitle = "سالم و تست‌شده",
              icon = Icons.Default.CheckCircle,
              color = StatusReady,
              isSelected = status == DeviceStatus.READY,
              modifier = Modifier
                .weight(1f)
                .testTag("status_ready_chip"),
              onClick = { status = DeviceStatus.READY }
            )

            // 2. اورهال
            StatusSelectorCard(
              title = DeviceStatus.OVERHAUL,
              subtitle = "سرویس و بازبینی",
              icon = Icons.Default.Build,
              color = StatusOverhaul,
              isSelected = status == DeviceStatus.OVERHAUL,
              modifier = Modifier
                .weight(1f)
                .testTag("status_overhaul_chip"),
              onClick = { status = DeviceStatus.OVERHAUL }
            )

            // 3. فروخته شده
            StatusSelectorCard(
              title = DeviceStatus.SOLD,
              subtitle = "تحویل خریدار",
              icon = Icons.Default.ShoppingBag,
              color = StatusSold,
              isSelected = status == DeviceStatus.SOLD,
              modifier = Modifier
                .weight(1f)
                .testTag("status_sold_chip"),
              onClick = { status = DeviceStatus.SOLD }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ----------------------------------------------------
      // SECTION 3: PAYMENT CONDITIONS (شرایط پرداخت نقد و اقساط)
      // ----------------------------------------------------
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Default.Payments,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "شرایط پرداخت و تسویه‌حساب",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
              )
            }

            Text(
              text = Formatters.formatPaymentTerms(cashPercent.toInt(), 100 - cashPercent.toInt(), installmentMonths),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = PrimaryBlue
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Quick Presets Row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(
              "۱۰۰٪ نقد" to 100f,
              "۵۰٪ نقد + ۵۰٪ اقساط" to 50f,
              "۳۰٪ نقد + ۷۰٪ اقساط" to 30f,
              "تمام اقساطی" to 0f
            ).forEach { (label, presetVal) ->
              FilterChip(
                selected = cashPercent == presetVal,
                onClick = { cashPercent = presetVal },
                label = { Text(label, fontSize = 10.sp) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = PrimaryBlue.copy(alpha = 0.12f),
                  selectedLabelColor = PrimaryBlue
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Visual Ratio Split Bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(12.dp)
              .clip(RoundedCornerShape(6.dp))
          ) {
            if (cashPercent > 0) {
              Box(
                modifier = Modifier
                  .weight(cashPercent.coerceAtLeast(1f))
                  .height(12.dp)
                  .background(PrimaryBlue)
              )
            }
            if (100f - cashPercent > 0) {
              Box(
                modifier = Modifier
                  .weight((100f - cashPercent).coerceAtLeast(1f))
                  .height(12.dp)
                  .background(Color(0xFF0D9488))
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "نقدی: ${Formatters.toPersianDigits(cashPercent.toInt().toString())}٪",
              fontSize = 11.sp,
              color = PrimaryBlue,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "اقساطی: ${Formatters.toPersianDigits((100 - cashPercent.toInt()).toString())}٪",
              fontSize = 11.sp,
              color = Color(0xFF0D9488),
              fontWeight = FontWeight.Bold
            )
          }

          // Slider
          Slider(
            value = cashPercent,
            onValueChange = { cashPercent = it },
            valueRange = 0f..100f,
            steps = 9,
            colors = SliderDefaults.colors(
              thumbColor = PrimaryBlue,
              activeTrackColor = PrimaryBlue
            )
          )

          // Installment Months (Visible if installments > 0)
          AnimatedVisibility(
            visible = cashPercent < 100f,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
          ) {
            Column(modifier = Modifier.padding(top = 4.dp)) {
              Text(
                text = "تعداد ماه‌های بازپرداخت اقساط:",
                fontSize = 11.sp,
                color = Slate700,
                fontWeight = FontWeight.Medium
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf(2, 3, 4, 6, 9, 12).forEach { m ->
                  FilterChip(
                    selected = installmentMonths == m,
                    onClick = { installmentMonths = m },
                    label = { Text("${Formatters.toPersianDigits(m.toString())} ماهه", fontSize = 10.sp) },
                    shape = RoundedCornerShape(8.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Price Field
          OutlinedTextField(
            value = priceStr,
            onValueChange = { priceStr = it.filter { char -> char.isDigit() } },
            label = { Text("مبلغ قیمت کل (تومان)", fontSize = 12.sp) },
            placeholder = { Text("مثال: ۲۸۵۰۰۰۰۰", fontSize = 11.sp) },
            leadingIcon = {
              Icon(
                Icons.Outlined.PriceChange,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(18.dp)
              )
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color.White,
              unfocusedContainerColor = Color.White
            ),
            supportingText = {
              val p = priceStr.toLongOrNull() ?: 0L
              if (p > 0) {
                Text(
                  "معادل: ${Formatters.formatPrice(p)}",
                  color = PrimaryBlue,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp
                )
              }
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ----------------------------------------------------
      // SECTION 4: TOGGLEABLE EXTRA DETAILS (گارانتی، مشخصات، عکس)
      // ----------------------------------------------------
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { showMoreDetails = !showMoreDetails },
        color = Color(0xFFF1F5F9),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (showMoreDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
              contentDescription = null,
              tint = PrimaryBlue,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (showMoreDetails) "بستن مشخصات تکمیلی (گارانتی، قطعات و عکس)" else "افزودن مشخصات تکمیلی (گارانتی، قطعات فنی و عکس)",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Slate900
            )
          }
        }
      }

      AnimatedVisibility(
        visible = showMoreDetails,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
      ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          // Category Chips
          Text(
            text = "دسته‌بندی کالا:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            DeviceCategory.all.forEach { cat ->
              FilterChip(
                selected = category == cat,
                onClick = { category = cat },
                label = { Text(cat, fontSize = 10.sp) },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = DeviceCategory.getBackground(cat),
                  selectedLabelColor = DeviceCategory.getColor(cat)
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Warranty Selector
          Text(
            text = "مدت گارانتی دستگاه:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(0, 3, 6, 9, 12).forEach { m ->
              val label = if (m == 0) "بدون گارانتی" else "${Formatters.toPersianDigits(m.toString())} ماهه"
              FilterChip(
                selected = warrantyMonths == m,
                onClick = { warrantyMonths = m },
                label = { Text(label, fontSize = 10.sp) },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Technical Specs
          OutlinedTextField(
            value = specs,
            onValueChange = { specs = it },
            label = { Text("مشخصات فنی و سخت‌افزاری", fontSize = 12.sp) },
            placeholder = { Text("مثال: رم ۱۶ گیگ | پردازنده Core i7 | حافظه 512 SSD | سلامت باتری ۹۵٪", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(10.dp)
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Photos Section
          Text(
            text = "گالری تصاویر دستگاه:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("انتخاب عکس از گوشی", fontSize = 11.sp)
            }

            OutlinedButton(
              onClick = {
                if (category.contains("لپ‌تاپ")) {
                  photoUris.add("res://drawable/device_sample_laptop_1792243966796")
                } else {
                  photoUris.add("res://drawable/device_sample_phone_1792243981225")
                }
              },
              shape = RoundedCornerShape(8.dp)
            ) {
              Text("+ عکس نمونه", fontSize = 11.sp)
            }
          }

          if (photoUris.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              photoUris.forEachIndexed { index, uriStr ->
                Box(
                  modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Slate200, RoundedCornerShape(8.dp))
                ) {
                  if (uriStr.startsWith("res://")) {
                    val resId = if (uriStr.contains("laptop")) {
                      R.drawable.device_sample_laptop_1792243966796
                    } else {
                      R.drawable.device_sample_phone_1792243981225
                    }
                    androidx.compose.foundation.Image(
                      painter = painterResource(id = resId),
                      contentDescription = null,
                      modifier = Modifier.size(64.dp),
                      contentScale = ContentScale.Crop
                    )
                  } else {
                    AsyncImage(
                      model = uriStr,
                      contentDescription = null,
                      modifier = Modifier.size(64.dp),
                      contentScale = ContentScale.Crop
                    )
                  }
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .size(20.dp)
                      .clip(CircleShape)
                      .background(Color.Black.copy(alpha = 0.6f))
                      .clickable { photoUris.removeAt(index) },
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Default.Close,
                      contentDescription = "حذف",
                      tint = Color.White,
                      modifier = Modifier.size(12.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // ----------------------------------------------------
      // SECTION 5: ACTION BUTTONS (دکمه‌های ذخیره و انصراف)
      // ----------------------------------------------------
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("انصراف", fontSize = 12.sp)
        }

        Button(
          onClick = {
            if (name.isNotBlank()) {
              val cashP = cashPercent.toInt()
              val instP = 100 - cashP
              val imageJson = if (photoUris.isEmpty()) "[]" else {
                "[\"" + photoUris.joinToString("\",\"") + "\"]"
              }
              onSave(
                DeviceEntity(
                  id = device?.id ?: 0L,
                  name = name.trim(),
                  model = model.trim(),
                  category = category,
                  price = priceStr.toLongOrNull() ?: 0L,
                  cashPercentage = cashP,
                  installmentPercentage = instP,
                  installmentCount = installmentMonths,
                  warrantyMonths = warrantyMonths,
                  status = status,
                  specs = specs.trim(),
                  imageUrisJson = imageJson,
                  notes = notes.trim()
                )
              )
            }
          },
          enabled = name.isNotBlank(),
          modifier = Modifier
            .weight(2f)
            .testTag("save_device_button"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
          Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (device == null) "ثبت و افزودن دستگاه" else "ذخیره تغییرات",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}

@Composable
private fun StatusSelectorCard(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  isSelected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val animatedBorderColor by animateColorAsState(
    targetValue = if (isSelected) color else Slate200,
    animationSpec = tween(200),
    label = "borderColor"
  )
  val animatedBgColor by animateColorAsState(
    targetValue = if (isSelected) color.copy(alpha = 0.12f) else Color.White,
    animationSpec = tween(200),
    label = "bgColor"
  )

  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable { onClick() },
    shape = RoundedCornerShape(12.dp),
    color = animatedBgColor,
    border = androidx.compose.foundation.BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = animatedBorderColor
    )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(30.dp)
          .clip(CircleShape)
          .background(if (isSelected) color.copy(alpha = 0.2f) else Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (isSelected) color else Slate700,
          modifier = Modifier.size(16.dp)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        color = if (isSelected) color else Slate900,
        maxLines = 1
      )

      Text(
        text = subtitle,
        fontSize = 9.sp,
        color = Slate700,
        maxLines = 1
      )
    }
  }
}
