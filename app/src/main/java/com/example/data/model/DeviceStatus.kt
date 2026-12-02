package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.StatusOverhaul
import com.example.ui.theme.StatusOverhaulBg
import com.example.ui.theme.StatusReady
import com.example.ui.theme.StatusReadyBg
import com.example.ui.theme.StatusSold
import com.example.ui.theme.StatusSoldBg

object DeviceStatus {
  const val READY = "آماده فروش"
  const val OVERHAUL = "اورهال"
  const val SOLD = "فروخته شده"

  val all = listOf(READY, OVERHAUL, SOLD)

  fun getBadgeColor(status: String): Color {
    return when (status) {
      READY -> StatusReady
      OVERHAUL -> StatusOverhaul
      SOLD -> StatusSold
      else -> StatusReady
    }
  }

  fun getBadgeBackground(status: String): Color {
    return when (status) {
      READY -> StatusReadyBg
      OVERHAUL -> StatusOverhaulBg
      SOLD -> StatusSoldBg
      else -> StatusReadyBg
    }
  }
}
