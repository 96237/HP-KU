package com.example.ui.shell

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HardwareTelemetry
import com.example.data.OsNotification
import com.example.data.OsSettingsState
import com.example.ui.theme.SecurityVerified
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ControlCenterOverlay(
  settings: OsSettingsState,
  telemetry: HardwareTelemetry,
  flashlightOn: Boolean,
  blockedTrackers: Int,
  notifications: List<OsNotification>,
  onToggleDarkMode: () -> Unit,
  onToggleFlashlight: () -> Unit,
  onToggleFirewall: () -> Unit,
  onToggleDnd: () -> Unit,
  onCycleGovernor: () -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onLockNow: () -> Unit,
  onReboot: () -> Unit,
  onDismissNotification: (String) -> Unit,
  onClearNotifications: () -> Unit,
  onClose: () -> Unit
) {
  BackHandler(onBack = onClose)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.72f))
      .clickable(onClick = onClose)
      .windowInsetsPadding(WindowInsets.statusBars)
      .padding(16.dp),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .clip(RoundedCornerShape(28.dp))
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
        .clickable(enabled = false) {}
        .padding(18.dp)
        .testTag("control_center_panel")
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Pusat Kontrol • ${settings.deviceAlias}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "${telemetry.networkType} • Baterai ${telemetry.batteryPercent}% • $blockedTrackers pelacak diblokir",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row {
          IconButton(
            onClick = onLockNow,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("cc_lock_btn")
          ) {
            Icon(Icons.Rounded.Lock, contentDescription = "Kunci Layar")
          }
          IconButton(
            onClick = onReboot,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("cc_reboot_btn")
          ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = "Mulai Ulang OS")
          }
          IconButton(
            onClick = onClose,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("cc_close_btn")
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Tutup Pusat Kontrol")
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      // Quick Settings Grid (2 rows of 3)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        QuickTile(
          icon = if (settings.darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
          label = if (settings.darkMode) "Mode Gelap" else "Mode Terang",
          active = settings.darkMode,
          onClick = onToggleDarkMode,
          modifier = Modifier.weight(1f).testTag("qs_dark_mode")
        )
        QuickTile(
          icon = Icons.Rounded.FlashlightOn,
          label = if (flashlightOn) "Senter Hidup" else "Senter",
          active = flashlightOn,
          onClick = onToggleFlashlight,
          modifier = Modifier.weight(1f).testTag("qs_flashlight")
        )
        QuickTile(
          icon = Icons.Rounded.Shield,
          label = if (settings.firewallEnabled) "Firewall On" else "Firewall Off",
          active = settings.firewallEnabled,
          activeColor = SecurityVerified,
          onClick = onToggleFirewall,
          modifier = Modifier.weight(1f).testTag("qs_firewall")
        )
      }

      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        QuickTile(
          icon = Icons.Rounded.DoNotDisturbOn,
          label = if (settings.dndEnabled) "DND Aktif" else "Jangan Ganggu",
          active = settings.dndEnabled,
          onClick = onToggleDnd,
          modifier = Modifier.weight(1f).testTag("qs_dnd")
        )
        QuickTile(
          icon = Icons.Rounded.Speed,
          label = settings.cpuGovernor.label,
          active = true,
          onClick = onCycleGovernor,
          modifier = Modifier.weight(1f).testTag("qs_governor")
        )
        QuickTile(
          icon = Icons.Rounded.Lock,
          label = "Kunci Sekarang",
          active = false,
          onClick = onLockNow,
          modifier = Modifier.weight(1f).testTag("qs_lock_tile")
        )
      }

      Spacer(Modifier.height(14.dp))

      // Brightness Slider
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
          .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Rounded.BrightnessHigh,
          contentDescription = "Kecerahan layar",
          tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(10.dp))
        Slider(
          value = settings.brightnessLevel,
          onValueChange = onBrightnessChange,
          valueRange = 0.25f..1.0f,
          colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary
          ),
          modifier = Modifier.weight(1f).testTag("cc_brightness_slider")
        )
        Text(
          text = "${(settings.brightnessLevel * 100).toInt()}%",
          style = MaterialTheme.typography.labelSmall,
          modifier = Modifier.width(38.dp)
        )
      }

      Spacer(Modifier.height(14.dp))

      // Notifications Section
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Notifikasi Sistem (${notifications.size})",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold
        )
        if (notifications.isNotEmpty()) {
          TextButton(onClick = onClearNotifications) {
            Text("Bersihkan")
          }
        }
      }

      if (notifications.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "Tidak ada notifikasi baru",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.height(210.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(notifications, key = { it.id }) { notif ->
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                verticalAlignment = Alignment.Top
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = notif.appName,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (notif.isSecurityAlert) SecurityVerified else MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(notif.timestampMs)),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(Modifier.height(2.dp))
                  Text(
                    text = notif.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = notif.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                IconButton(
                  onClick = { onDismissNotification(notif.id) },
                  modifier = Modifier.size(32.dp)
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus notifikasi",
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuickTile(
  icon: ImageVector,
  label: String,
  active: Boolean,
  activeColor: Color = MaterialTheme.colorScheme.primary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (active) activeColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    modifier = modifier
      .height(74.dp)
      .clip(RoundedCornerShape(18.dp))
      .border(
        width = 1.dp,
        color = if (active) activeColor.copy(alpha = 0.6f) else Color.Transparent,
        shape = RoundedCornerShape(18.dp)
      )
      .clickable(onClick = onClick)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(10.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(22.dp)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
