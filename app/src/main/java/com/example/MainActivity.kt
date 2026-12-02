package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.DeviceEntity
import com.example.ui.components.DeviceEditDialog
import com.example.ui.screens.AiCaptionScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DeviceProfileSheet
import com.example.ui.screens.ExcelImportScreen
import com.example.ui.screens.TableScreen
import com.example.ui.theme.DeviceHubTheme
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate700
import com.example.ui.viewmodel.InventoryViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      DeviceHubTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          MainAppContent()
        }
      }
    }
  }
}

@Composable
fun MainAppContent(viewModel: InventoryViewModel = viewModel()) {
  var currentTabIndex by remember { mutableIntStateOf(0) }

  val isAdding by viewModel.isAddingDevice.collectAsState()
  val isEditing by viewModel.isEditingDevice.collectAsState()
  val selectedDevice by viewModel.selectedDevice.collectAsState()

  Scaffold(
    floatingActionButton = {
      if (currentTabIndex == 0 || currentTabIndex == 1) {
        FloatingActionButton(
          onClick = { viewModel.isAddingDevice.value = true },
          containerColor = PrimaryBlue,
          contentColor = Color.White,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.testTag("add_device_fab")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "افزودن دستگاه",
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "افزودن دستگاه",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    },
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
      ) {
        val navItems = listOf(
          Triple("جدول دستگاه‌ها", Icons.Default.TableChart, 0),
          Triple("ویترین کاتالوگ", Icons.Default.GridView, 1),
          Triple("کپشن هوشمند", Icons.Default.AutoAwesome, 2),
          Triple("درون‌ریزی اکسل", Icons.Default.PostAdd, 3)
        )

        navItems.forEach { (label, icon, index) ->
          val selected = currentTabIndex == index
          NavigationBarItem(
            selected = selected,
            onClick = { currentTabIndex = index },
            icon = {
              Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PrimaryBlue else Slate700
              )
            },
            label = {
              Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) PrimaryBlue else Slate700
              )
            },
            colors = NavigationBarItemDefaults.colors(
              indicatorColor = PrimaryBlue.copy(alpha = 0.12f)
            )
          )
        }
      }
    }
  ) { paddingValues ->
    Crossfade(
      targetState = currentTabIndex,
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      label = "ScreenTransition"
    ) { screenIndex ->
      when (screenIndex) {
        0 -> TableScreen(
          viewModel = viewModel,
          onOpenCaptionStudio = { device ->
            viewModel.selectDeviceForCaption(device)
            currentTabIndex = 2
          },
          onOpenProfile = { device ->
            viewModel.selectedDevice.value = device
          }
        )
        1 -> CatalogScreen(
          viewModel = viewModel,
          onOpenCaptionStudio = { device ->
            viewModel.selectDeviceForCaption(device)
            currentTabIndex = 2
          },
          onOpenProfile = { device ->
            viewModel.selectedDevice.value = device
          }
        )
        2 -> AiCaptionScreen(
          viewModel = viewModel
        )
        3 -> ExcelImportScreen(
          viewModel = viewModel
        )
      }
    }

    // Add or Edit Device Dialog
    if (isAdding || isEditing) {
      DeviceEditDialog(
        device = if (isEditing) selectedDevice else null,
        onDismiss = {
          viewModel.isAddingDevice.value = false
          viewModel.isEditingDevice.value = false
        },
        onSave = { updatedDevice ->
          viewModel.saveDevice(updatedDevice)
        }
      )
    }

    // View Profile Sheet
    if (selectedDevice != null && !isEditing) {
      DeviceProfileSheet(
        device = selectedDevice!!,
        onDismiss = { viewModel.selectedDevice.value = null },
        onEdit = { viewModel.isEditingDevice.value = true },
        onOpenCaptionStudio = {
          viewModel.selectDeviceForCaption(selectedDevice!!)
          viewModel.selectedDevice.value = null
          currentTabIndex = 2
        },
        onStatusChange = { newStatus ->
          viewModel.updateDeviceStatus(selectedDevice!!, newStatus)
          viewModel.selectedDevice.value = selectedDevice!!.copy(status = newStatus)
        }
      )
    }
  }
}
