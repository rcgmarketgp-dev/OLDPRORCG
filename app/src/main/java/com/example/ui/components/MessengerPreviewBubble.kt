package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ai.SocialPlatform
import com.example.ui.theme.ColorBale
import com.example.ui.theme.ColorEitaa
import com.example.ui.theme.ColorTelegram
import com.example.ui.theme.ColorWhatsApp
import com.example.util.Formatters

@Composable
fun MessengerPreviewBubble(
  platform: SocialPlatform,
  caption: String,
  channelOrContact: String,
  sampleDrawableRes: Int? = null,
  imageUris: List<Uri> = emptyList(),
  modifier: Modifier = Modifier
) {
  val (headerColor, platformLabel, bubbleBg, bubbleTextColor) = when (platform) {
    SocialPlatform.TELEGRAM -> Quadruple(
      ColorTelegram,
      "پیش‌نمایش کانال تلگرام",
      Color(0xFFE3EEF8),
      Color(0xFF1E293B)
    )
    SocialPlatform.EITAA -> Quadruple(
      ColorEitaa,
      "پیش‌نمایش کانال ایتا",
      Color(0xFFFFF7ED),
      Color(0xFF334155)
    )
    SocialPlatform.BALE -> Quadruple(
      ColorBale,
      "پیش‌نمایش پیام‌رسان بله",
      Color(0xFFEBFDF3),
      Color(0xFF1E293B)
    )
    SocialPlatform.WHATSAPP -> Quadruple(
      ColorWhatsApp,
      "پیش‌نمایش چت واتساپ",
      Color(0xFFE7FFDB),
      Color(0xFF111827)
    )
    SocialPlatform.INSTAGRAM -> Quadruple(
      Color(0xFFE1306C),
      "پیش‌نمایش پست اینستاگرام",
      Color(0xFFFFFFFF),
      Color(0xFF1E293B)
    )
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    tonalElevation = 2.dp,
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
    color = Color(0xFFF8FAFC)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      // Mock Messenger App Top Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
          .background(headerColor)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Send,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(14.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = platformLabel,
              color = Color.White,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = channelOrContact,
              color = Color.White.copy(alpha = 0.85f),
              fontSize = 10.sp
            )
          }
        }

        Text(
          text = "هم‌اکنون",
          color = Color.White.copy(alpha = 0.7f),
          fontSize = 10.sp
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Realistic Chat Bubble
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(bubbleBg)
          .border(0.5.dp, Color.Black.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
          .padding(10.dp)
      ) {
        Column {
          // Attached Image Preview if available
          if (imageUris.isNotEmpty()) {
            AsyncImage(
              model = imageUris.first(),
              contentDescription = "Device Photo",
              modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(8.dp)),
              contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
          } else if (sampleDrawableRes != null) {
            androidx.compose.foundation.Image(
              painter = painterResource(id = sampleDrawableRes),
              contentDescription = "Device Photo",
              modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(8.dp)),
              contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
          }

          // Caption Text
          Text(
            text = caption.ifEmpty { "متن کپشن پس از تولید اینجا نمایش داده می‌شود..." },
            color = bubbleTextColor,
            fontSize = 12.sp,
            lineHeight = 19.sp
          )

          Spacer(modifier = Modifier.height(6.dp))

          // Messenger timestamp & read receipts
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = Formatters.toPersianDigits("14:32"),
              fontSize = 10.sp,
              color = Color.Gray
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Default.DoneAll,
              contentDescription = "Read",
              tint = if (platform == SocialPlatform.WHATSAPP) Color(0xFF34B7F1) else headerColor,
              modifier = Modifier.size(14.dp)
            )
          }
        }
      }
    }
  }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
