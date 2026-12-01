package com.example.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HardwareTelemetry
import com.example.data.OsSettingsState
import com.example.ui.theme.SecurityVerified
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OsStatusBar(
  settings: OsSettingsState,
  telemetry: HardwareTelemetry,
  flashlightOn: Boolean,
  notificationCount: Int,
  overDarkWallpaper: Boolean,
  onOpenControlCenter: () -> Unit,
  modifier: Modifier = Modifier
) {
  var timeText by remember { mutableStateOf(formatCurrentTime()) }
  LaunchedEffect(Unit) {
    while (true) {
      timeText = formatCurrentTime()
      delay(5000)
    }
  }

  val fgColor = if (overDarkWallpaper || settings.darkMode) {
    Color.White
  } else {
    MaterialTheme.colorScheme.onSurface
  }
  val bgColor = if (overDarkWallpaper) {
    Color.Black.copy(alpha = 0.28f)
  } else {
    MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(bgColor)
      .windowInsetsPadding(WindowInsets.statusBars)
      .clickable(onClick = onOpenControlCenter)
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag("os_status_bar"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = timeText,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = fgColor
      )
      if (notificationCount > 0) {
        Spacer(Modifier.width(8.dp))
        Text(
          text = "$notificationCount",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 6.dp, vertical = 1.dp)
        )
      }
      if (settings.firewallEnabled) {
        Spacer(Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Rounded.Shield,
          contentDescription = "Firewall aktif",
          tint = SecurityVerified,
          modifier = Modifier.size(14.dp)
        )
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (flashlightOn) {
        Icon(
          imageVector = Icons.Rounded.FlashlightOn,
          contentDescription = "Senter aktif",
          tint = Color(0xFFFBBF24),
          modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(6.dp))
      }
      if (settings.dndEnabled) {
        Icon(
          imageVector = Icons.Rounded.DoNotDisturbOn,
          contentDescription = "Jangan Ganggu aktif",
          tint = fgColor.copy(alpha = 0.85f),
          modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(6.dp))
      }
      Icon(
        imageVector = when {
          !telemetry.networkConnected -> Icons.Rounded.WifiOff
          telemetry.networkType.contains("Seluler") -> Icons.Rounded.SignalCellularAlt
          else -> Icons.Rounded.Wifi
        },
        contentDescription = "Status jaringan ${telemetry.networkType}",
        tint = fgColor,
        modifier = Modifier.size(16.dp)
      )
      Spacer(Modifier.width(6.dp))
      Icon(
        imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
        contentDescription = "Baterai ${telemetry.batteryPercent}%",
        tint = if (telemetry.isCharging) SecurityVerified else fgColor,
        modifier = Modifier.size(17.dp)
      )
      Spacer(Modifier.width(3.dp))
      Text(
        text = "${telemetry.batteryPercent}%",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = fgColor
      )
      Spacer(Modifier.width(4.dp))
      Icon(
        imageVector = Icons.Rounded.ExpandMore,
        contentDescription = "Buka Pusat Kontrol",
        tint = fgColor.copy(alpha = 0.7f),
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

fun formatCurrentTime(): String =
  SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

fun formatCurrentDate(): String =
  SimpleDateFormat("EEEE, d MMMM", Locale("id", "ID")).format(Date())
