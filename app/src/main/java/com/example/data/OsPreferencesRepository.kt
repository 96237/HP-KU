package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.OsFontOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.osDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_os_prefs")

class OsPreferencesRepository(private val context: Context) {

  private object Keys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val ACCENT_THEME = stringPreferencesKey("accent_theme")
    val FONT_OPTION = stringPreferencesKey("font_option")
    val CORNER_RADIUS = floatPreferencesKey("corner_radius")
    val UI_SCALE = floatPreferencesKey("ui_scale")
    val GRID_COLUMNS = intPreferencesKey("grid_columns")
    val ICON_STYLE = stringPreferencesKey("icon_style")
    val NAV_MODE = stringPreferencesKey("nav_mode")
    val CPU_GOVERNOR = stringPreferencesKey("cpu_governor")
    val ANIMATION_SCALE = floatPreferencesKey("animation_scale")
    val ZRAM_GB = intPreferencesKey("zram_gb")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val WALLPAPER_BLUR = floatPreferencesKey("wallpaper_blur")
    val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
    val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PIN_SALT = stringPreferencesKey("pin_salt")
    val AUTO_LOCK_SECONDS = intPreferencesKey("auto_lock_seconds")
    val FLAG_SECURE = booleanPreferencesKey("flag_secure")
    val STRICT_SANDBOX = booleanPreferencesKey("strict_sandbox")
    val FIREWALL_ENABLED = booleanPreferencesKey("firewall_enabled")
    val DEV_MOUNT_RW = booleanPreferencesKey("dev_mount_rw")
    val DND_ENABLED = booleanPreferencesKey("dnd_enabled")
    val BRIGHTNESS_LEVEL = floatPreferencesKey("brightness_level")
    val DEVICE_ALIAS = stringPreferencesKey("device_alias")
  }

  val settingsFlow: Flow<OsSettingsState> = context.osDataStore.data.map { prefs ->
    OsSettingsState(
      darkMode = prefs[Keys.DARK_MODE] ?: true,
      accentTheme = parseEnum(prefs[Keys.ACCENT_THEME], AccentTheme.CYAN_ELECTRIC),
      fontOption = parseEnum(prefs[Keys.FONT_OPTION], OsFontOption.SPACE_GROTESK),
      cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 18f,
      uiScale = prefs[Keys.UI_SCALE] ?: 1.0f,
      gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
      iconStyle = parseEnum(prefs[Keys.ICON_STYLE], IconStyle.GLASS),
      navMode = parseEnum(prefs[Keys.NAV_MODE], NavMode.GESTURE),
      cpuGovernor = parseEnum(prefs[Keys.CPU_GOVERNOR], CpuGovernor.BALANCED),
      animationScale = prefs[Keys.ANIMATION_SCALE] ?: 1.0f,
      zRamGb = prefs[Keys.ZRAM_GB] ?: 4,
      hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
      wallpaperPreset = parseEnum(prefs[Keys.WALLPAPER_PRESET], WallpaperPreset.OBSIDIAN),
      customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
      wallpaperBlur = prefs[Keys.WALLPAPER_BLUR] ?: 0f,
      wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: 0.25f,
      pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
      pinHash = prefs[Keys.PIN_HASH] ?: "",
      pinSalt = prefs[Keys.PIN_SALT] ?: "",
      autoLockSeconds = prefs[Keys.AUTO_LOCK_SECONDS] ?: 60,
      flagSecureEnabled = prefs[Keys.FLAG_SECURE] ?: true,
      strictSandbox = prefs[Keys.STRICT_SANDBOX] ?: true,
      firewallEnabled = prefs[Keys.FIREWALL_ENABLED] ?: true,
      devMountRw = prefs[Keys.DEV_MOUNT_RW] ?: false,
      dndEnabled = prefs[Keys.DND_ENABLED] ?: false,
      brightnessLevel = prefs[Keys.BRIGHTNESS_LEVEL] ?: 0.85f,
      deviceAlias = prefs[Keys.DEVICE_ALIAS] ?: "AetherPhone One"
    )
  }

  suspend fun updateDarkMode(enabled: Boolean) = edit { it[Keys.DARK_MODE] = enabled }
  suspend fun updateAccent(accent: AccentTheme) = edit { it[Keys.ACCENT_THEME] = accent.name }
  suspend fun updateFont(font: OsFontOption) = edit { it[Keys.FONT_OPTION] = font.name }
  suspend fun updateCornerRadius(radius: Float) = edit { it[Keys.CORNER_RADIUS] = radius }
  suspend fun updateUiScale(scale: Float) = edit { it[Keys.UI_SCALE] = scale }
  suspend fun updateGridColumns(cols: Int) = edit { it[Keys.GRID_COLUMNS] = cols }
  suspend fun updateIconStyle(style: IconStyle) = edit { it[Keys.ICON_STYLE] = style.name }
  suspend fun updateNavMode(mode: NavMode) = edit { it[Keys.NAV_MODE] = mode.name }
  suspend fun updateCpuGovernor(gov: CpuGovernor) = edit { it[Keys.CPU_GOVERNOR] = gov.name }
  suspend fun updateAnimationScale(scale: Float) = edit { it[Keys.ANIMATION_SCALE] = scale }
  suspend fun updateZRam(gb: Int) = edit { it[Keys.ZRAM_GB] = gb }
  suspend fun updateHaptic(enabled: Boolean) = edit { it[Keys.HAPTIC_ENABLED] = enabled }

  suspend fun updateWallpaperPreset(preset: WallpaperPreset) = edit {
    it[Keys.WALLPAPER_PRESET] = preset.name
  }

  suspend fun updateCustomWallpaper(uri: String) = edit {
    it[Keys.CUSTOM_WALLPAPER_URI] = uri
    it[Keys.WALLPAPER_PRESET] = WallpaperPreset.CUSTOM_PHOTO.name
  }

  suspend fun updateWallpaperBlur(blur: Float) = edit { it[Keys.WALLPAPER_BLUR] = blur }
  suspend fun updateWallpaperDim(dim: Float) = edit { it[Keys.WALLPAPER_DIM] = dim }

  suspend fun setPin(pin: String) = edit {
    val salt = SecurityCrypto.generateSaltHex()
    val hash = SecurityCrypto.hashPin(pin, salt)
    it[Keys.PIN_SALT] = salt
    it[Keys.PIN_HASH] = hash
    it[Keys.PIN_ENABLED] = true
  }

  suspend fun disablePin() = edit {
    it[Keys.PIN_ENABLED] = false
    it[Keys.PIN_HASH] = ""
    it[Keys.PIN_SALT] = ""
  }

  suspend fun updateAutoLock(seconds: Int) = edit { it[Keys.AUTO_LOCK_SECONDS] = seconds }
  suspend fun updateFlagSecure(enabled: Boolean) = edit { it[Keys.FLAG_SECURE] = enabled }
  suspend fun updateStrictSandbox(enabled: Boolean) = edit { it[Keys.STRICT_SANDBOX] = enabled }
  suspend fun updateFirewall(enabled: Boolean) = edit { it[Keys.FIREWALL_ENABLED] = enabled }
  suspend fun updateDevMountRw(enabled: Boolean) = edit { it[Keys.DEV_MOUNT_RW] = enabled }
  suspend fun updateDnd(enabled: Boolean) = edit { it[Keys.DND_ENABLED] = enabled }
  suspend fun updateBrightness(level: Float) = edit { it[Keys.BRIGHTNESS_LEVEL] = level }
  suspend fun updateDeviceAlias(alias: String) = edit { it[Keys.DEVICE_ALIAS] = alias }

  suspend fun hardenAllSecurity() = edit {
    it[Keys.FLAG_SECURE] = true
    it[Keys.STRICT_SANDBOX] = true
    it[Keys.FIREWALL_ENABLED] = true
    it[Keys.DEV_MOUNT_RW] = false
    it[Keys.AUTO_LOCK_SECONDS] = 30
  }

  suspend fun resetToDefaults() {
    context.osDataStore.edit { it.clear() }
  }

  private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
    context.osDataStore.edit(block)
  }

  private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
    if (raw.isNullOrBlank()) return fallback
    return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
  }
}
