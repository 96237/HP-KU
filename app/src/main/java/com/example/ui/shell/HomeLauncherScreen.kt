package com.example.ui.shell

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HardwareTelemetry
import com.example.data.IconStyle
import com.example.data.OsSettingsState
import com.example.data.VirtualAppId
import com.example.ui.theme.SecurityVerified
import com.example.ui.theme.SecurityWarning
import kotlinx.coroutines.delay

@Composable
fun HomeLauncherScreen(
  settings: OsSettingsState,
  telemetry: HardwareTelemetry,
  securityScore: Int,
  blockedTrackers: Int,
  onOpenApp: (VirtualAppId) -> Unit,
  onOpenAppDrawer: () -> Unit,
  onOpenControlCenter: () -> Unit,
  modifier: Modifier = Modifier
) {
  var timeNow by remember { mutableStateOf(formatCurrentTime()) }
  var dateNow by remember { mutableStateOf(formatCurrentDate()) }

  LaunchedEffect(Unit) {
    while (true) {
      timeNow = formatCurrentTime()
      dateNow = formatCurrentDate()
      delay(5000)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Hero Clock + Hardware & Security Widgets
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Clock & Device Alias Widget
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
            .background(Color.Black.copy(alpha = 0.34f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(settings.cornerRadiusDp.dp))
            .clickable { onOpenApp(VirtualAppId.CLOCK) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = timeNow,
              style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, lineHeight = 48.sp),
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = dateNow,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.8f)
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = settings.deviceAlias,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.12f))
                .clickable(onClick = onOpenControlCenter)
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Pusat Kontrol",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = "Pusat Kontrol",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
              )
            }
          }
        }

        // Dual Telemetry & Security Widgets
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // RAM & Kernel Widget
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(settings.cornerRadiusDp.dp))
              .clickable { onOpenApp(VirtualAppId.MONITOR) }
              .padding(14.dp)
              .testTag("widget_system_health")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Sistem & Kernel",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f)
              )
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "${settings.cpuGovernor.label} • +${settings.zRamGb}GB zRAM",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          // Security Shield Widget
          val scoreColor = if (securityScore >= 80) SecurityVerified else SecurityWarning
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, scoreColor.copy(alpha = 0.35f), RoundedCornerShape(settings.cornerRadiusDp.dp))
              .clickable { onOpenApp(VirtualAppId.SECURITY) }
              .padding(14.dp)
              .testTag("widget_security_score")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = scoreColor,
                modifier = Modifier.size(16.dp)
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "AetherGuard",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f)
              )
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = "Skor $securityScore%",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = if (settings.firewallEnabled) "$blockedTrackers pelacak diblokir" else "Firewall nonaktif",
              style = MaterialTheme.typography.labelSmall,
              color = scoreColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // Main App Grid
      LazyVerticalGrid(
        columns = GridCells.Fixed(settings.gridColumns.coerceIn(4, 5)),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f, fill = false)
      ) {
        items(VirtualAppId.entries, key = { it.name }) { app ->
          LauncherAppTile(
            app = app,
            settings = settings,
            onClick = { onOpenApp(app) }
          )
        }
      }

      // Bottom Dock + App Drawer Button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape((settings.cornerRadiusDp + 6f).dp))
          .background(Color.Black.copy(alpha = 0.44f))
          .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape((settings.cornerRadiusDp + 6f).dp))
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val dockApps = listOf(
          VirtualAppId.SETTINGS,
          VirtualAppId.SECURITY,
          VirtualAppId.TERMINAL,
          VirtualAppId.FILES
        )
        dockApps.forEach { app ->
          DockIconButton(app = app, settings = settings, onClick = { onOpenApp(app) })
        }
        Surface(
          shape = resolveIconShape(settings.iconStyle, settings.cornerRadiusDp),
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
          modifier = Modifier
            .size(52.dp)
            .clip(resolveIconShape(settings.iconStyle, settings.cornerRadiusDp))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), resolveIconShape(settings.iconStyle, settings.cornerRadiusDp))
            .clickable(onClick = onOpenAppDrawer)
            .testTag("open_app_drawer_btn")
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Apps,
              contentDescription = "Buka Laci Aplikasi",
              tint = Color.White,
              modifier = Modifier.size(26.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
fun LauncherAppTile(
  app: VirtualAppId,
  settings: OsSettingsState,
  onClick: () -> Unit
) {
  val haptics = LocalHapticFeedback.current
  val iconShape = resolveIconShape(settings.iconStyle, settings.cornerRadiusDp)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable {
        if (settings.hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClick()
      }
      .padding(vertical = 4.dp)
      .testTag("launcher_app_${app.name.lowercase()}")
  ) {
    AppIconBadge(app = app, iconStyle = settings.iconStyle, shape = iconShape, sizeDp = 56)
    Spacer(Modifier.height(6.dp))
    Text(
      text = app.title,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White,
      fontWeight = FontWeight.Medium,
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun DockIconButton(
  app: VirtualAppId,
  settings: OsSettingsState,
  onClick: () -> Unit
) {
  val shape = resolveIconShape(settings.iconStyle, settings.cornerRadiusDp)
  Box(
    modifier = Modifier
      .clickable(onClick = onClick)
      .testTag("dock_app_${app.name.lowercase()}")
  ) {
    AppIconBadge(app = app, iconStyle = settings.iconStyle, shape = shape, sizeDp = 52)
  }
}

@Composable
fun AppIconBadge(
  app: VirtualAppId,
  iconStyle: IconStyle,
  shape: Shape,
  sizeDp: Int
) {
  val bgColor = when (iconStyle) {
    IconStyle.GLASS -> app.accentColor.copy(alpha = 0.24f)
    IconStyle.SOLID_SQUIRCLE -> app.accentColor
    IconStyle.NEON_OUTLINE -> Color.Black.copy(alpha = 0.55f)
    IconStyle.CIRCLE -> app.accentColor.copy(alpha = 0.85f)
  }
  val borderColor = when (iconStyle) {
    IconStyle.GLASS -> Color.White.copy(alpha = 0.28f)
    IconStyle.SOLID_SQUIRCLE -> Color.White.copy(alpha = 0.15f)
    IconStyle.NEON_OUTLINE -> app.accentColor
    IconStyle.CIRCLE -> Color.White.copy(alpha = 0.25f)
  }
  val iconTint = when (iconStyle) {
    IconStyle.SOLID_SQUIRCLE, IconStyle.CIRCLE -> Color(0xFF06101B)
    else -> app.accentColor
  }

  Box(
    modifier = Modifier
      .size(sizeDp.dp)
      .clip(shape)
      .background(bgColor)
      .border(1.2.dp, borderColor, shape),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = app.icon,
      contentDescription = app.title,
      tint = iconTint,
      modifier = Modifier.size((sizeDp * 0.5f).dp)
    )
  }
}

fun resolveIconShape(style: IconStyle, cornerRadiusDp: Float): Shape = when (style) {
  IconStyle.CIRCLE -> CircleShape
  else -> RoundedCornerShape(cornerRadiusDp.coerceIn(8f, 26f).dp)
}

@Composable
fun AppDrawerOverlay(
  settings: OsSettingsState,
  onOpenApp: (VirtualAppId) -> Unit,
  onClose: () -> Unit
) {
  BackHandler(onBack = onClose)
  var query by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("Semua") }
  val categories = listOf("Semua", "Sistem", "Keamanan", "Developer", "Produktivitas", "Utilitas")

  val filteredApps = remember(query, selectedCategory) {
    VirtualAppId.entries.filter { app ->
      val matchCat = selectedCategory == "Semua" || app.category == selectedCategory
      val matchQuery = query.isBlank() ||
        app.title.contains(query, ignoreCase = true) ||
        app.category.contains(query, ignoreCase = true)
      matchCat && matchQuery
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag("app_drawer_overlay")
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .align(Alignment.TopCenter)
        .fillMaxSize()
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Laci Aplikasi",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold
        )
        IconButton(
          onClick = onClose,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("close_app_drawer_btn")
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Tutup Laci Aplikasi")
        }
      }

      Spacer(Modifier.height(10.dp))

      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Cari aplikasi atau fitur OS...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.fillMaxWidth().testTag("app_drawer_search")
      )

      Spacer(Modifier.height(10.dp))

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories) { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { selectedCategory = cat },
            label = { Text(cat) }
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      LazyVerticalGrid(
        columns = GridCells.Fixed(settings.gridColumns.coerceIn(4, 5)),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f)
      ) {
        items(filteredApps, key = { it.name }) { app ->
          val shape = resolveIconShape(settings.iconStyle, settings.cornerRadiusDp)
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .clickable { onOpenApp(app) }
              .padding(6.dp)
          ) {
            AppIconBadge(app = app, iconStyle = settings.iconStyle, shape = shape, sizeDp = 56)
            Spacer(Modifier.height(6.dp))
            Text(
              text = app.title,
              style = MaterialTheme.typography.labelSmall,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}

@Composable
fun RecentsSwitcherOverlay(
  recentApps: List<VirtualAppId>,
  telemetry: HardwareTelemetry,
  onSelectApp: (VirtualAppId) -> Unit,
  onCloseApp: (VirtualAppId) -> Unit,
  onClearAll: () -> Unit,
  onDismiss: () -> Unit
) {
  BackHandler(onBack = onDismiss)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.82f))
      .clickable(onClick = onDismiss)
      .padding(20.dp)
      .testTag("recents_overlay"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .clickable(enabled = false) {}
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Aplikasi Terbaru",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "RAM Tersedia: ${telemetry.ramTotalMb - telemetry.ramUsedMb} MB",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
          )
        }
        if (recentApps.isNotEmpty()) {
          Button(onClick = onClearAll, modifier = Modifier.testTag("recents_clear_all")) {
            Icon(Icons.Rounded.ClearAll, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Tutup Semua")
          }
        }
      }

      Spacer(Modifier.height(16.dp))

      if (recentApps.isEmpty()) {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Rounded.Speed,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = "Tidak ada aplikasi berjalan di latar",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White
            )
            Text(
              text = "Buka aplikasi dari Layar Utama untuk melihatnya di sini.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF94A3B8)
            )
          }
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.height(380.dp)
        ) {
          items(recentApps, key = { it.name }) { app ->
            Card(
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectApp(app) }
                .testTag("recent_card_${app.name.lowercase()}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                AppIconBadge(
                  app = app,
                  iconStyle = IconStyle.GLASS,
                  shape = RoundedCornerShape(14.dp),
                  sizeDp = 46
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = app.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "${app.category} • Sandbox Terisolasi",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                  )
                }
                IconButton(
                  onClick = { onCloseApp(app) },
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hentikan ${app.title}",
                    tint = Color.White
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
