package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import com.example.R
import com.example.ai.CaptionTone
import com.example.ai.SocialPlatform
import com.example.data.model.DeviceEntity
import com.example.ui.components.MessengerPreviewBubble
import com.example.ui.theme.ColorBale
import com.example.ui.theme.ColorEitaa
import com.example.ui.theme.ColorTelegram
import com.example.ui.theme.ColorWhatsApp
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate700
import com.example.ui.viewmodel.InventoryViewModel
import com.example.util.Formatters
import com.example.util.ShareHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiCaptionScreen(
  viewModel: InventoryViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val allDevices by viewModel.allDevices.collectAsState()
  val targetDevice by viewModel.captionTargetDevice.collectAsState()
  val platform by viewModel.captionPlatform.collectAsState()
  val tone by viewModel.captionTone.collectAsState()
  val contact by viewModel.sellerContact.collectAsState()
  val channel by viewModel.channelId.collectAsState()
  val caption by viewModel.generatedCaption.collectAsState()
  val isGenerating by viewModel.isGeneratingAi.collectAsState()
  val attachedUris by viewModel.attachedImages.collectAsState()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Editor & Settings, 1: Live Messenger Preview
  var showDevicePicker by remember { mutableStateOf(false) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia()
  ) { uris ->
    viewModel.attachedImages.value = uris
  }

  // Auto-select first device if none selected
  if (targetDevice == null && allDevices.isNotEmpty()) {
    viewModel.selectDeviceForCaption(allDevices.first())
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "استودیو کپشن هوش مصنوعی",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "تولید آگهی اختصاصی برای تلگرام، ایتا، بله و واتساپ همراه با عکس و پیش‌نمایش",
              style = MaterialTheme.typography.bodySmall,
              color = Slate700
            )
          }

          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(24.dp)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Device Selection Pill
        Box(modifier = Modifier.fillMaxWidth()) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { showDevicePicker = true },
            color = Color(0xFFF1F5F9),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Default.Devices,
                  contentDescription = null,
                  tint = PrimaryBlue,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = targetDevice?.let { "${it.name} - ${it.model}" } ?: "انتخاب دستگاه...",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  targetDevice?.let {
                    Text(
                      text = "${Formatters.formatPrice(it.price)} | ${it.status}",
                      fontSize = 10.sp,
                      color = Slate700
                    )
                  }
                }
              }

              Text("تغییر ▼", fontSize = 11.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
            }
          }

          DropdownMenu(
            expanded = showDevicePicker,
            onDismissRequest = { showDevicePicker = false },
            modifier = Modifier.fillMaxWidth(0.9f)
          ) {
            allDevices.forEach { dev ->
              DropdownMenuItem(
                text = {
                  Column {
                    Text("${dev.name} - ${dev.model}", fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Text("${Formatters.formatPrice(dev.price)} | ${dev.category}", fontSize = 10.sp, color = Color.Gray)
                  }
                },
                onClick = {
                  viewModel.selectDeviceForCaption(dev)
                  showDevicePicker = false
                }
              )
            }
          }
        }
      }
    }

    // Tabs: Settings / Editor vs Live Realistic Messenger Preview
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = PrimaryBlue
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("تنظیمات و متن کپشن", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("پیش‌نمایش زنده در پیام‌رسان", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
    }

    // Scrollable Content
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(14.dp)
    ) {
      if (selectedTab == 0) {
        // Tab 0: Generation Controls & In-place Editor

        // Platform Selector
        Text(
          text = "انتخاب شبکه اجتماعی و پیام‌رسان مقصد:",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SocialPlatform.values().forEach { p ->
            val color = when (p) {
              SocialPlatform.TELEGRAM -> ColorTelegram
              SocialPlatform.EITAA -> ColorEitaa
              SocialPlatform.BALE -> ColorBale
              SocialPlatform.WHATSAPP -> ColorWhatsApp
              SocialPlatform.INSTAGRAM -> Color(0xFFE1306C)
            }
            FilterChip(
              selected = platform == p,
              onClick = {
                viewModel.captionPlatform.value = p
                viewModel.generateCaptionForCurrentDevice()
              },
              label = { Text(p.displayName, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = color.copy(alpha = 0.15f),
                selectedLabelColor = color
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tone Selector
        Text(
          text = "لحن تولید متن هوش مصنوعی:",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CaptionTone.values().forEach { t ->
            FilterChip(
              selected = tone == t,
              onClick = {
                viewModel.captionTone.value = t
                viewModel.generateCaptionForCurrentDevice()
              },
              label = { Text(t.displayName, fontSize = 11.sp) }
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Contact info & Channel
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = contact,
            onValueChange = { viewModel.sellerContact.value = it },
            label = { Text("شماره تماس فروشنده", fontSize = 11.sp) },
            modifier = Modifier.weight(1f),
            singleLine = true
          )

          OutlinedTextField(
            value = channel,
            onValueChange = { viewModel.channelId.value = it },
            label = { Text("آیدی کانال / فروشگاه", fontSize = 11.sp) },
            modifier = Modifier.weight(1f),
            singleLine = true
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Generate / Re-generate Button
        Button(
          onClick = { viewModel.generateCaptionForCurrentDevice() },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
          enabled = !isGenerating && targetDevice != null
        ) {
          if (isGenerating) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("در حال نگارش هوشمند با هوش مصنوعی...", fontSize = 11.sp)
          } else {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تولید و بازنویسی کپشن هوشمند", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick AI Polish/Refine Chips
        Text(
          text = "بهبود هوشمند با هوش مصنوعی:",
          fontSize = 11.sp,
          color = Slate700,
          fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          listOf(
            "کوتاه‌تر و خلاصه کن" to "کوتاه",
            "شرایط اقساطی رو برجسته کن" to "اقساط",
            "هیجانی و تخفیفی کن" to "هیجانی",
            "رسمی و اداری بازنویسی کن" to "رسمی"
          ).forEach { (label, keyword) ->
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = Color(0xFFEFF6FF),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
              modifier = Modifier.clickable { viewModel.refineCurrentCaption(keyword) }
            ) {
              Text(
                text = "✨ $label",
                fontSize = 10.sp,
                color = PrimaryBlue,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // In-place Editable Caption
        Text(
          text = "متن کپشن (قابل ویرایش دستی):",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
          value = caption,
          onValueChange = { viewModel.updateCaptionText(it) },
          modifier = Modifier.fillMaxWidth(),
          minLines = 8,
          maxLines = 16,
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Photo Attachment Section
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "پیوست عکس‌ها به آگهی:",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
              )
              Text(
                text = if (attachedUris.isEmpty()) "عکس‌های پیش‌فرض دستگاه ارسال می‌شود" else "${Formatters.toPersianDigits(attachedUris.size.toString())} عکس اختصاصی انتخاب شد",
                fontSize = 10.sp,
                color = Slate700
              )
            }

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
              Text("انتخاب عکس", fontSize = 11.sp)
            }
          }
        }
      } else {
        // Tab 1: Live Realistic WYSIWYG Messenger Preview
        val sampleDrawableRes = targetDevice?.let { dev ->
          if (dev.category.contains("لپ‌تاپ")) R.drawable.device_sample_laptop_1792243966796
          else R.drawable.device_sample_phone_1792243981225
        }

        MessengerPreviewBubble(
          platform = platform,
          caption = caption,
          channelOrContact = if (platform == SocialPlatform.WHATSAPP) contact else channel,
          sampleDrawableRes = sampleDrawableRes,
          imageUris = attachedUris
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Direct Messenger Share Actions Bar
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        tonalElevation = 2.dp
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "ارسال مستقیم و اشتراک‌گذاری:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(10.dp))

          // Primary Platform Button
          val platformButtonColor = when (platform) {
            SocialPlatform.TELEGRAM -> ColorTelegram
            SocialPlatform.EITAA -> ColorEitaa
            SocialPlatform.BALE -> ColorBale
            SocialPlatform.WHATSAPP -> ColorWhatsApp
            SocialPlatform.INSTAGRAM -> Color(0xFFE1306C)
          }

          Button(
            onClick = {
              ShareHelper.shareToMessenger(context, platform, caption, attachedUris)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = platformButtonColor)
          ) {
            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "ارسال مستقیم به ${platform.displayName}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Secondary Actions
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = {
                ShareHelper.copyToClipboard(context, caption)
              },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("کپی متن", fontSize = 11.sp)
            }

            OutlinedButton(
              onClick = {
                ShareHelper.shareGeneral(context, caption, attachedUris)
              },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("سایر برنامه‌ها", fontSize = 11.sp)
            }
          }
        }
      }
    }
  }
}
