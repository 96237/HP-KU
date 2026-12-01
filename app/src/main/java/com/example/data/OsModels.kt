package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.OsFontOption

enum class BootStage {
  BOOTING,
  LOCKED,
  UNLOCKED
}

enum class IconStyle(val label: String) {
  GLASS("Kaca Transparan"),
  SOLID_SQUIRCLE("Squircle Solid"),
  NEON_OUTLINE("Garis Neon"),
  CIRCLE("Lingkaran Klasik")
}

enum class NavMode(val label: String) {
  GESTURE("Gestur Layar Penuh"),
  THREE_BUTTON("3 Tombol Klasik")
}

enum class CpuGovernor(
  val label: String,
  val freqLabel: String,
  val description: String,
  val speedMultiplier: Float
) {
  POWERSAVE(
    label = "Hemat Daya",
    freqLabel = "1.4 GHz • Eco",
    description = "Membatasi clock virtual & meminimalkan proses latar",
    speedMultiplier = 1.2f
  ),
  BALANCED(
    label = "Schedutil",
    freqLabel = "2.4 GHz • Adaptif",
    description = "Keseimbangan optimal antara responsivitas & efisiensi baterai",
    speedMultiplier = 1.0f
  ),
  PERFORMANCE(
    label = "Performa Maks",
    freqLabel = "3.2 GHz • Turbo",
    description = "Prioritas latensi rendah & respons animasi instan",
    speedMultiplier = 0.7f
  )
}

enum class WallpaperPreset(val label: String) {
  OBSIDIAN("Obsidian Flow"),
  AURORA("Aurora Ridge"),
  CYBER_DUNE("Amber Dunes"),
  CUSTOM_PHOTO("Galeri Perangkat")
}

enum class VirtualAppId(
  val title: String,
  val category: String,
  val icon: ImageVector,
  val accentColor: Color,
  val isSystemApp: Boolean
) {
  SETTINGS("Pengaturan", "Sistem", Icons.Rounded.Settings, Color(0xFF38BDF8), true),
  SECURITY("Keamanan", "Keamanan", Icons.Rounded.Security, Color(0xFF10B981), true),
  TERMINAL("AetherShell", "Developer", Icons.Rounded.Terminal, Color(0xFFA78BFA), true),
  FILES("Berkas", "Utilitas", Icons.Rounded.Folder, Color(0xFFF59E0B), false),
  NOTES("Catatan Aman", "Produktivitas", Icons.Rounded.Lock, Color(0xFF22D3EE), false),
  MONITOR("Pemantau", "Sistem", Icons.Rounded.Memory, Color(0xFFFB7185), true),
  CALCULATOR("Kalkulator", "Utilitas", Icons.Rounded.Calculate, Color(0xFF34D399), false),
  CLOCK("Jam & Timer", "Utilitas", Icons.Rounded.Schedule, Color(0xFF60A5FA), false)
}

data class OsSettingsState(
  val darkMode: Boolean = true,
  val accentTheme: AccentTheme = AccentTheme.CYAN_ELECTRIC,
  val fontOption: OsFontOption = OsFontOption.SPACE_GROTESK,
  val cornerRadiusDp: Float = 18f,
  val uiScale: Float = 1.0f,
  val gridColumns: Int = 4,
  val iconStyle: IconStyle = IconStyle.GLASS,
  val navMode: NavMode = NavMode.GESTURE,
  val cpuGovernor: CpuGovernor = CpuGovernor.BALANCED,
  val animationScale: Float = 1.0f,
  val zRamGb: Int = 4,
  val hapticEnabled: Boolean = true,
  val wallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN,
  val customWallpaperUri: String? = null,
  val wallpaperBlur: Float = 0f,
  val wallpaperDim: Float = 0.25f,
  val pinEnabled: Boolean = false,
  val pinHash: String = "",
  val pinSalt: String = "",
  val autoLockSeconds: Int = 60,
  val flagSecureEnabled: Boolean = true,
  val strictSandbox: Boolean = true,
  val firewallEnabled: Boolean = true,
  val devMountRw: Boolean = false,
  val dndEnabled: Boolean = false,
  val brightnessLevel: Float = 0.85f,
  val deviceAlias: String = "AetherPhone One"
)

data class HardwareTelemetry(
  val batteryPercent: Int = 100,
  val isCharging: Boolean = false,
  val batteryTempC: Float = 31.4f,
  val batteryVoltageMv: Int = 4180,
  val batteryHealth: String = "Baik",
  val ramUsedMb: Long = 2048,
  val ramTotalMb: Long = 8192,
  val storageFreeGb: Float = 64f,
  val storageTotalGb: Float = 128f,
  val networkType: String = "Wi-Fi",
  val networkConnected: Boolean = true,
  val deviceModel: String = "AetherPhone",
  val androidVersion: String = "15",
  val securityPatch: String = "2026-12-01",
  val cpuCores: Int = 8
)

data class OsNotification(
  val id: String,
  val appName: String,
  val title: String,
  val body: String,
  val timestampMs: Long,
  val isSecurityAlert: Boolean = false
)

data class TerminalLine(
  val text: String,
  val isCommand: Boolean = false,
  val isError: Boolean = false
)
