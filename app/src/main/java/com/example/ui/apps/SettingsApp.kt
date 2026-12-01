package com.example.ui.apps

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CpuGovernor
import com.example.data.HardwareTelemetry
import com.example.data.IconStyle
import com.example.data.NavMode
import com.example.data.OsSettingsState
import com.example.data.WallpaperPreset
import com.example.ui.OsViewModel
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.OsFontOption
import com.example.ui.theme.SecurityCritical

@Composable
fun SettingsAppScreen(
  settings: OsSettingsState,
  telemetry: HardwareTelemetry,
  viewModel: OsViewModel,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showResetConfirm by remember { mutableStateOf(false) }
  var aliasDraft by remember(settings.deviceAlias) { mutableStateOf(settings.deviceAlias) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
      }
      viewModel.setCustomWallpaperUri(uri.toString())
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize()
    ) {
      // Top Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
        }
        Spacer(Modifier.width(4.dp))
        Column {
          Text(
            text = "Pengaturan OS",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Kustomisasi antarmuka, kernel & identitas perangkat",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      TabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Tampilan") },
          icon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Kernel & Daya") },
          icon = { Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Sistem") },
          icon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
      }

      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        when (selectedTab) {
          0 -> {
            item {
              SettingsSectionCard(title = "Tema & Warna Aksen") {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                      Text("Mode Gelap Sistem", fontWeight = FontWeight.SemiBold)
                      Text("Gunakan palet obsidian hemat OLED", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                  Switch(
                    checked = settings.darkMode,
                    onCheckedChange = viewModel::setDarkMode,
                    modifier = Modifier.testTag("switch_dark_mode")
                  )
                }

                Spacer(Modifier.height(14.dp))
                Text("Palet Aksen", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  items(AccentTheme.entries) { accent ->
                    val selected = settings.accentTheme == accent
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.setAccentTheme(accent) }
                        .padding(6.dp)
                        .testTag("accent_${accent.name.lowercase()}")
                    ) {
                      Box(
                        modifier = Modifier
                          .size(42.dp)
                          .clip(CircleShape)
                          .background(accent.previewColor)
                          .border(
                            width = if (selected) 3.dp else 0.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape
                          ),
                        contentAlignment = Alignment.Center
                      ) {
                        if (selected) {
                          Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Terpilih",
                            tint = Color(0xFF06101B),
                            modifier = Modifier.size(20.dp)
                          )
                        }
                      }
                      Spacer(Modifier.height(4.dp))
                      Text(accent.label.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }
            }

            item {
              SettingsSectionCard(title = "Wallpaper & Efek Layar") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM_PHOTO }) { preset ->
                    FilterChip(
                      selected = settings.wallpaperPreset == preset,
                      onClick = { viewModel.setWallpaperPreset(preset) },
                      label = { Text(preset.label) },
                      leadingIcon = { Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                  }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                  onClick = {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  modifier = Modifier.fillMaxWidth().testTag("pick_custom_wallpaper")
                ) {
                  Icon(Icons.Rounded.Image, contentDescription = null)
                  Spacer(Modifier.width(8.dp))
                  Text("Pilih Foto dari Galeri Perangkat")
                }

                Spacer(Modifier.height(12.dp))
                Text("Blur Wallpaper: ${settings.wallpaperBlur.toInt()} dp", style = MaterialTheme.typography.labelMedium)
                Slider(
                  value = settings.wallpaperBlur,
                  onValueChange = viewModel::setWallpaperBlur,
                  valueRange = 0f..24f
                )
                Text("Redupkan Wallpaper: ${(settings.wallpaperDim * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                Slider(
                  value = settings.wallpaperDim,
                  onValueChange = viewModel::setWallpaperDim,
                  valueRange = 0.05f..0.7f
                )
              }
            }

            item {
              SettingsSectionCard(title = "Tipografi, DPI & Geometri") {
                Text("Jenis Huruf Sistem", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(OsFontOption.entries) { font ->
                    FilterChip(
                      selected = settings.fontOption == font,
                      onClick = { viewModel.setFontOption(font) },
                      label = { Text(font.label) }
                    )
                  }
                }
                Spacer(Modifier.height(12.dp))
                Text("Skala UI / DPI Virtual: ${"%.2f".format(settings.uiScale)}x", style = MaterialTheme.typography.labelMedium)
                Slider(
                  value = settings.uiScale,
                  onValueChange = viewModel::setUiScale,
                  valueRange = 0.85f..1.20f
                )
                Text("Radius Sudut Komponen: ${settings.cornerRadiusDp.toInt()} dp", style = MaterialTheme.typography.labelMedium)
                Slider(
                  value = settings.cornerRadiusDp,
                  onValueChange = viewModel::setCornerRadius,
                  valueRange = 8f..26f
                )
              }
            }

            item {
              SettingsSectionCard(title = "Peluncur & Navigasi") {
                Text("Gaya Ikon Aplikasi", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(IconStyle.entries) { style ->
                    FilterChip(
                      selected = settings.iconStyle == style,
                      onClick = { viewModel.setIconStyle(style) },
                      label = { Text(style.label) }
                    )
                  }
                }
                Spacer(Modifier.height(10.dp))
                Text("Kolom Grid Beranda", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  listOf(4, 5).forEach { cols ->
                    FilterChip(
                      selected = settings.gridColumns == cols,
                      onClick = { viewModel.setGridColumns(cols) },
                      label = { Text("$cols Kolom") }
                    )
                  }
                }
                Spacer(Modifier.height(10.dp))
                Text("Mode Bilah Navigasi", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  NavMode.entries.forEach { mode ->
                    FilterChip(
                      selected = settings.navMode == mode,
                      onClick = { viewModel.setNavMode(mode) },
                      label = { Text(mode.label) }
                    )
                  }
                }
              }
            }
          }

          1 -> {
            item {
              SettingsSectionCard(title = "CPU Governor & Profil Performa") {
                CpuGovernor.entries.forEach { gov ->
                  val selected = settings.cpuGovernor == gov
                  Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                      containerColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                      } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                      }
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 4.dp)
                      .clickable { viewModel.setCpuGovernor(gov) }
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(gov.label, fontWeight = FontWeight.Bold)
                        Text(gov.freqLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(gov.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                      if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Aktif", tint = MaterialTheme.colorScheme.primary)
                      }
                    }
                  }
                }
              }
            }

            item {
              SettingsSectionCard(title = "Memori Virtual zRAM & Animasi") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Spacer(Modifier.width(8.dp))
                  Text("Kapasitas zRAM Swap", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  listOf(2, 4, 8).forEach { gb ->
                    FilterChip(
                      selected = settings.zRamGb == gb,
                      onClick = { viewModel.setZRamGb(gb) },
                      label = { Text("$gb GB") }
                    )
                  }
                }
                Spacer(Modifier.height(12.dp))
                Text("Skala Kecepatan Animasi", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf(0.5f to "0.5x Cepat", 1.0f to "1.0x Normal", 1.5f to "1.5x Halus", 0f to "Mati").forEach { (scale, label) ->
                    FilterChip(
                      selected = settings.animationScale == scale,
                      onClick = { viewModel.setAnimationScale(scale) },
                      label = { Text(label) }
                    )
                  }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text("Umpan Balik Haptik", fontWeight = FontWeight.SemiBold)
                    Text("Getaran halus saat mengetuk tombol & PIN", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Switch(checked = settings.hapticEnabled, onCheckedChange = viewModel::setHapticEnabled)
                }
              }
            }
          }

          2 -> {
            item {
              SettingsSectionCard(title = "Identitas Perangkat") {
                OutlinedTextField(
                  value = aliasDraft,
                  onValueChange = { aliasDraft = it },
                  label = { Text("Nama Perangkat Virtual") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                  onClick = {
                    if (aliasDraft.isNotBlank()) viewModel.setDeviceAlias(aliasDraft.trim())
                  },
                  modifier = Modifier.align(Alignment.End)
                ) {
                  Text("Simpan Nama")
                }
              }
            }

            item {
              SettingsSectionCard(title = "Spesifikasi AetherOS & Perangkat Keras") {
                InfoRow("Versi OS", "AetherOS 2.4 Hardened")
                InfoRow("Versi Kernel", "6.6.32-aether-lts (${telemetry.cpuCores} Core)")
                InfoRow("Perangkat Induk", telemetry.deviceModel)
                InfoRow("Android Induk", "Android ${telemetry.androidVersion}")
                InfoRow("Patch Keamanan", telemetry.securityPatch)
                InfoRow("SELinux Status", "Enforcing (Strict)")
                InfoRow("Bootloader", "Verified Boot (Locked)")
              }
            }

            item {
              SettingsSectionCard(title = "Pemulihan & Reset") {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  OutlinedButton(
                    onClick = { viewModel.rebootOs() },
                    modifier = Modifier.weight(1f)
                  ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Reboot OS")
                  }
                  Button(
                    onClick = { showResetConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SecurityCritical),
                    modifier = Modifier.weight(1f)
                  ) {
                    Text("Reset Bawaan")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("Reset Pengaturan OS?") },
      text = { Text("Tema, font, DPI, dan tuning kernel akan dikembalikan ke setelan awal. Catatan dan berkas Anda tetap aman.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.resetOsToDefaults()
            showResetConfirm = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = SecurityCritical)
        ) { Text("Reset") }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) { Text("Batal") }
      }
    )
  }
}

@Composable
fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
      Spacer(Modifier.height(12.dp))
      content()
    }
  }
}

@Composable
private fun InfoRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
  }
}
