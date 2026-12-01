package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BootStage
import com.example.data.CpuGovernor
import com.example.data.HardwareTelemetry
import com.example.data.HardwareTelemetryProvider
import com.example.data.IconStyle
import com.example.data.NavMode
import com.example.data.OsNotification
import com.example.data.OsPreferencesRepository
import com.example.data.OsSettingsState
import com.example.data.SecurityCrypto
import com.example.data.TerminalLine
import com.example.data.VirtualAppId
import com.example.data.WallpaperPreset
import com.example.data.local.AetherDataRepository
import com.example.data.local.AetherDatabase
import com.example.data.local.SecureNoteEntity
import com.example.data.local.SecurityLogEntity
import com.example.data.local.VirtualAppPermissionEntity
import com.example.data.local.VirtualFileEntity
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.OsFontOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class PinChallengeTarget {
  data class OpenApp(val appId: VirtualAppId) : PinChallengeTarget()
  data class OpenNote(val note: SecureNoteEntity) : PinChallengeTarget()
}

@OptIn(ExperimentalCoroutinesApi::class)
class OsViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = OsPreferencesRepository(application)
  private val db = AetherDatabase.getInstance(application)
  private val dataRepo = AetherDataRepository(db.dao())
  private val telemetryProvider = HardwareTelemetryProvider(application)

  val settings: StateFlow<OsSettingsState> = prefsRepo.settingsFlow
    .stateIn(viewModelScope, SharingStarted.Eagerly, OsSettingsState())

  val appPermissions: StateFlow<List<VirtualAppPermissionEntity>> = dataRepo.appPermissions
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notes: StateFlow<List<SecureNoteEntity>> = dataRepo.notes
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val securityLogs: StateFlow<List<SecurityLogEntity>> = dataRepo.securityLogs
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _currentFilePath = MutableStateFlow("/sdcard/Documents")
  val currentFilePath: StateFlow<String> = _currentFilePath.asStateFlow()

  val currentFiles: StateFlow<List<VirtualFileEntity>> = _currentFilePath
    .flatMapLatest { path -> dataRepo.filesInPath(path) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _bootStage = MutableStateFlow(BootStage.BOOTING)
  val bootStage: StateFlow<BootStage> = _bootStage.asStateFlow()

  private val _activeApp = MutableStateFlow<VirtualAppId?>(null)
  val activeApp: StateFlow<VirtualAppId?> = _activeApp.asStateFlow()

  private val _recentApps = MutableStateFlow<List<VirtualAppId>>(emptyList())
  val recentApps: StateFlow<List<VirtualAppId>> = _recentApps.asStateFlow()

  private val _isAppDrawerOpen = MutableStateFlow(false)
  val isAppDrawerOpen: StateFlow<Boolean> = _isAppDrawerOpen.asStateFlow()

  private val _isControlCenterOpen = MutableStateFlow(false)
  val isControlCenterOpen: StateFlow<Boolean> = _isControlCenterOpen.asStateFlow()

  private val _isRecentsOpen = MutableStateFlow(false)
  val isRecentsOpen: StateFlow<Boolean> = _isRecentsOpen.asStateFlow()

  private val _pinChallenge = MutableStateFlow<PinChallengeTarget?>(null)
  val pinChallenge: StateFlow<PinChallengeTarget?> = _pinChallenge.asStateFlow()

  private val _unlockedNoteId = MutableStateFlow<Long?>(null)
  val unlockedNoteId: StateFlow<Long?> = _unlockedNoteId.asStateFlow()

  private val _failedPinAttempts = MutableStateFlow(0)
  val failedPinAttempts: StateFlow<Int> = _failedPinAttempts.asStateFlow()

  private val _pinLockoutRemainingSec = MutableStateFlow(0)
  val pinLockoutRemainingSec: StateFlow<Int> = _pinLockoutRemainingSec.asStateFlow()

  private val _telemetry = MutableStateFlow(telemetryProvider.readTelemetry())
  val telemetry: StateFlow<HardwareTelemetry> = _telemetry.asStateFlow()

  private val _flashlightOn = MutableStateFlow(false)
  val flashlightOn: StateFlow<Boolean> = _flashlightOn.asStateFlow()

  private val _blockedTrackerCount = MutableStateFlow(14)
  val blockedTrackerCount: StateFlow<Int> = _blockedTrackerCount.asStateFlow()

  private val _notifications = MutableStateFlow(
    listOf(
      OsNotification(
        id = "boot_sec",
        appName = "AetherGuard",
        title = "Verified Boot & SELinux Aktif",
        body = "Integritas sistem terverifikasi. Firewall memblokir telemetri latar.",
        timestampMs = System.currentTimeMillis(),
        isSecurityAlert = true
      ),
      OsNotification(
        id = "tip_cc",
        appName = "Sistem",
        title = "Pusat Kontrol Siap",
        body = "Ketuk bilah status di atas kapan saja untuk cepat mengatur tema, senter & keamanan.",
        timestampMs = System.currentTimeMillis() - 60_000L
      )
    )
  )
  val notifications: StateFlow<List<OsNotification>> = _notifications.asStateFlow()

  private val _terminalLines = MutableStateFlow(
    listOf(
      TerminalLine("AetherShell v2.4 (Hardened Sandbox TTY)"),
      TerminalLine("Ketik 'help' untuk daftar perintah OS & keamanan.")
    )
  )
  val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

  // Clock / Stopwatch / Timer state
  private val _stopwatchMs = MutableStateFlow(0L)
  val stopwatchMs: StateFlow<Long> = _stopwatchMs.asStateFlow()

  private val _stopwatchRunning = MutableStateFlow(false)
  val stopwatchRunning: StateFlow<Boolean> = _stopwatchRunning.asStateFlow()

  private val _stopwatchLaps = MutableStateFlow<List<Long>>(emptyList())
  val stopwatchLaps: StateFlow<List<Long>> = _stopwatchLaps.asStateFlow()

  private val _timerTotalSec = MutableStateFlow(60)
  val timerTotalSec: StateFlow<Int> = _timerTotalSec.asStateFlow()

  private val _timerRemainingSec = MutableStateFlow(60)
  val timerRemainingSec: StateFlow<Int> = _timerRemainingSec.asStateFlow()

  private val _timerRunning = MutableStateFlow(false)
  val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()

  private val _statusBannerMessage = MutableStateFlow<String?>(null)
  val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

  init {
    viewModelScope.launch {
      withContext(Dispatchers.IO) { dataRepo.seedInitialSystemIfNeeded() }
      prefsRepo.settingsFlow.first()
      delay(1150)
      _bootStage.value = BootStage.LOCKED
    }

    // Telemetry & firewall ticker
    viewModelScope.launch {
      while (true) {
        delay(2500)
        val snap = withContext(Dispatchers.IO) { telemetryProvider.readTelemetry() }
        _telemetry.value = snap
        if (settings.value.firewallEnabled && _bootStage.value == BootStage.UNLOCKED) {
          if ((0..4).random() == 0) {
            _blockedTrackerCount.update { it + 1 }
          }
        }
      }
    }

    // Stopwatch ticker
    viewModelScope.launch {
      var lastTick = System.currentTimeMillis()
      while (true) {
        delay(50)
        val now = System.currentTimeMillis()
        if (_stopwatchRunning.value) {
          _stopwatchMs.update { it + (now - lastTick) }
        }
        lastTick = now
      }
    }

    // Countdown timer ticker
    viewModelScope.launch {
      while (true) {
        delay(1000)
        if (_timerRunning.value) {
          val next = _timerRemainingSec.value - 1
          if (next <= 0) {
            _timerRemainingSec.value = 0
            _timerRunning.value = false
            pushNotification(
              appName = "Jam & Timer",
              title = "Timer Selesai!",
              body = "Penghitung waktu mundur ${_timerTotalSec.value} detik telah berakhir."
            )
          } else {
            _timerRemainingSec.value = next
          }
        }
      }
    }

    // PIN lockout ticker
    viewModelScope.launch {
      while (true) {
        delay(1000)
        if (_pinLockoutRemainingSec.value > 0) {
          _pinLockoutRemainingSec.update { (it - 1).coerceAtLeast(0) }
        }
      }
    }
  }

  fun clearBanner() {
    _statusBannerMessage.value = null
  }

  private fun showBanner(msg: String) {
    _statusBannerMessage.value = msg
  }

  // --- Boot & Lock ---
  fun unlockWithSwipe() {
    if (!settings.value.pinEnabled) {
      _bootStage.value = BootStage.UNLOCKED
    }
  }

  fun submitLockScreenPin(pin: String): Boolean {
    if (_pinLockoutRemainingSec.value > 0) return false
    val st = settings.value
    val valid = SecurityCrypto.verifyPin(pin, st.pinSalt, st.pinHash)
    return if (valid) {
      _failedPinAttempts.value = 0
      _bootStage.value = BootStage.UNLOCKED
      viewModelScope.launch(Dispatchers.IO) {
        dataRepo.logSecurity("AUTH", "Layar Dibuka", "Autentikasi PIN SHA-256 berhasil.", "INFO")
      }
      true
    } else {
      val nextFail = _failedPinAttempts.value + 1
      _failedPinAttempts.value = nextFail
      if (nextFail >= 5) {
        _pinLockoutRemainingSec.value = 30
        _failedPinAttempts.value = 0
        viewModelScope.launch(Dispatchers.IO) {
          dataRepo.logSecurity(
            "AUTH",
            "Percobaan PIN Gagal Berulang",
            "Perangkat dikunci sementara selama 30 detik (anti brute-force).",
            "BLOCKED"
          )
        }
      }
      false
    }
  }

  fun verifyChallengePin(pin: String): Boolean {
    val st = settings.value
    val ok = !st.pinEnabled || SecurityCrypto.verifyPin(pin, st.pinSalt, st.pinHash)
    if (ok) {
      when (val target = _pinChallenge.value) {
        is PinChallengeTarget.OpenApp -> {
          _pinChallenge.value = null
          launchAppInternal(target.appId)
        }
        is PinChallengeTarget.OpenNote -> {
          _pinChallenge.value = null
          _unlockedNoteId.value = target.note.id
        }
        null -> Unit
      }
    }
    return ok
  }

  fun dismissPinChallenge() {
    _pinChallenge.value = null
  }

  fun lockDeviceNow() {
    _isControlCenterOpen.value = false
    _isAppDrawerOpen.value = false
    _isRecentsOpen.value = false
    _unlockedNoteId.value = null
    _bootStage.value = BootStage.LOCKED
  }

  fun rebootOs() {
    _isControlCenterOpen.value = false
    _isAppDrawerOpen.value = false
    _isRecentsOpen.value = false
    _activeApp.value = null
    _unlockedNoteId.value = null
    _bootStage.value = BootStage.BOOTING
    viewModelScope.launch {
      dataRepo.logSecurity("KERNEL", "Mulai Ulang OS", "AetherOS reboot & verifikasi kernel ulang.", "INFO")
      delay(1300)
      _bootStage.value = BootStage.LOCKED
    }
  }

  // --- Navigation & Shell ---
  fun openApp(appId: VirtualAppId) {
    _isAppDrawerOpen.value = false
    _isControlCenterOpen.value = false
    _isRecentsOpen.value = false

    val perm = appPermissions.value.firstOrNull { it.appId == appId.name }
    if (settings.value.pinEnabled && perm?.requirePinToOpen == true) {
      _pinChallenge.value = PinChallengeTarget.OpenApp(appId)
      return
    }
    launchAppInternal(appId)
  }

  private fun launchAppInternal(appId: VirtualAppId) {
    _activeApp.value = appId
    _recentApps.update { list -> listOf(appId) + list.filterNot { it == appId } }
  }

  fun navigateHome() {
    _isControlCenterOpen.value = false
    _isAppDrawerOpen.value = false
    _isRecentsOpen.value = false
    _unlockedNoteId.value = null
    _activeApp.value = null
  }

  fun navigateBack() {
    when {
      _pinChallenge.value != null -> _pinChallenge.value = null
      _isControlCenterOpen.value -> _isControlCenterOpen.value = false
      _isRecentsOpen.value -> _isRecentsOpen.value = false
      _isAppDrawerOpen.value -> _isAppDrawerOpen.value = false
      _activeApp.value != null -> {
        _unlockedNoteId.value = null
        _activeApp.value = null
      }
    }
  }

  fun toggleAppDrawer(open: Boolean? = null) {
    _isControlCenterOpen.value = false
    _isRecentsOpen.value = false
    _isAppDrawerOpen.value = open ?: !_isAppDrawerOpen.value
  }

  fun toggleControlCenter(open: Boolean? = null) {
    _isAppDrawerOpen.value = false
    _isRecentsOpen.value = false
    _isControlCenterOpen.value = open ?: !_isControlCenterOpen.value
  }

  fun toggleRecents(open: Boolean? = null) {
    _isAppDrawerOpen.value = false
    _isControlCenterOpen.value = false
    _isRecentsOpen.value = open ?: !_isRecentsOpen.value
  }

  fun closeRecentApp(appId: VirtualAppId) {
    _recentApps.update { it.filterNot { item -> item == appId } }
    if (_activeApp.value == appId) {
      _activeApp.value = null
    }
  }

  fun clearAllRecents() {
    _recentApps.value = emptyList()
    _activeApp.value = null
    _isRecentsOpen.value = false
    showBanner("Memori dibersihkan • Semua proses virtual dihentikan")
  }

  // --- Quick Settings & Hardware ---
  fun toggleFlashlight() {
    val target = !_flashlightOn.value
    val hwSuccess = telemetryProvider.toggleFlashlight(target)
    _flashlightOn.value = target
    if (!hwSuccess) {
      showBanner(if (target) "Senter virtual aktif (perangkat tanpa lampu kilat)" else "Senter dimatikan")
    }
  }

  fun dismissNotification(id: String) {
    _notifications.update { list -> list.filterNot { it.id == id } }
  }

  fun clearAllNotifications() {
    _notifications.value = emptyList()
  }

  fun pushNotification(appName: String, title: String, body: String, isSecurityAlert: Boolean = false) {
    if (settings.value.dndEnabled && !isSecurityAlert) return
    val item = OsNotification(
      id = UUID.randomUUID().toString(),
      appName = appName,
      title = title,
      body = body,
      timestampMs = System.currentTimeMillis(),
      isSecurityAlert = isSecurityAlert
    )
    _notifications.update { listOf(item) + it.take(14) }
  }

  // --- OS Customization Actions ---
  fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateDarkMode(enabled) }
  fun setAccentTheme(accent: AccentTheme) = viewModelScope.launch { prefsRepo.updateAccent(accent) }
  fun setFontOption(font: OsFontOption) = viewModelScope.launch { prefsRepo.updateFont(font) }
  fun setCornerRadius(dp: Float) = viewModelScope.launch { prefsRepo.updateCornerRadius(dp) }
  fun setUiScale(scale: Float) = viewModelScope.launch { prefsRepo.updateUiScale(scale) }
  fun setGridColumns(cols: Int) = viewModelScope.launch { prefsRepo.updateGridColumns(cols) }
  fun setIconStyle(style: IconStyle) = viewModelScope.launch { prefsRepo.updateIconStyle(style) }
  fun setNavMode(mode: NavMode) = viewModelScope.launch { prefsRepo.updateNavMode(mode) }
  fun setCpuGovernor(gov: CpuGovernor) = viewModelScope.launch { prefsRepo.updateCpuGovernor(gov) }
  fun setAnimationScale(scale: Float) = viewModelScope.launch { prefsRepo.updateAnimationScale(scale) }
  fun setZRamGb(gb: Int) = viewModelScope.launch { prefsRepo.updateZRam(gb) }
  fun setHapticEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateHaptic(enabled) }
  fun setWallpaperPreset(preset: WallpaperPreset) = viewModelScope.launch { prefsRepo.updateWallpaperPreset(preset) }
  fun setCustomWallpaperUri(uri: String) = viewModelScope.launch { prefsRepo.updateCustomWallpaper(uri) }
  fun setWallpaperBlur(blur: Float) = viewModelScope.launch { prefsRepo.updateWallpaperBlur(blur) }
  fun setWallpaperDim(dim: Float) = viewModelScope.launch { prefsRepo.updateWallpaperDim(dim) }
  fun setDndEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateDnd(enabled) }
  fun setBrightnessLevel(level: Float) = viewModelScope.launch { prefsRepo.updateBrightness(level) }
  fun setDeviceAlias(alias: String) = viewModelScope.launch { prefsRepo.updateDeviceAlias(alias) }

  fun cycleCpuGovernor() {
    val entries = CpuGovernor.entries
    val next = entries[(settings.value.cpuGovernor.ordinal + 1) % entries.size]
    setCpuGovernor(next)
    showBanner("Governor CPU: ${next.label}")
  }

  // --- Security Center Actions ---
  fun setOsPin(pin: String) = viewModelScope.launch {
    prefsRepo.setPin(pin)
    dataRepo.logSecurity("AUTH", "PIN Sistem Diperbarui", "Kunci layar SHA-256 + salt acak diaktifkan.", "INFO")
    showBanner("PIN keamanan berhasil disimpan dengan hash SHA-256")
  }

  fun disableOsPin() = viewModelScope.launch {
    prefsRepo.disablePin()
    dataRepo.logSecurity("AUTH", "PIN Sistem Dinonaktifkan", "Layar kunci beralih ke mode geser.", "WARN")
  }

  fun setAutoLockSeconds(sec: Int) = viewModelScope.launch { prefsRepo.updateAutoLock(sec) }

  fun setFlagSecure(enabled: Boolean) = viewModelScope.launch {
    prefsRepo.updateFlagSecure(enabled)
    dataRepo.logSecurity(
      "PRIVACY",
      if (enabled) "Anti-Screenshot Aktif" else "Anti-Screenshot Dimatikan",
      if (enabled) "FLAG_SECURE melindungi layar dari tangkapan & perekaman." else "Perlindungan tangkapan layar dinonaktifkan.",
      if (enabled) "INFO" else "WARN"
    )
  }

  fun setStrictSandbox(enabled: Boolean) = viewModelScope.launch {
    prefsRepo.updateStrictSandbox(enabled)
    dataRepo.logSecurity(
      "SANDBOX",
      if (enabled) "Strict Sandbox Aktif" else "Strict Sandbox Longgar",
      if (enabled) "Isolasi clipboard & proses latar diterapkan." else "Isolasi ketat dimatikan.",
      if (enabled) "INFO" else "WARN"
    )
  }

  fun setFirewallEnabled(enabled: Boolean) = viewModelScope.launch {
    prefsRepo.updateFirewall(enabled)
    dataRepo.logSecurity(
      "FIREWALL",
      if (enabled) "Firewall Diaktifkan" else "Firewall Dimatikan",
      if (enabled) "Pemblokiran pelacak & koneksi latar aktif." else "Semua lalu lintas virtual diizinkan.",
      if (enabled) "INFO" else "WARN"
    )
  }

  fun setDevMountRw(enabled: Boolean) = viewModelScope.launch {
    prefsRepo.updateDevMountRw(enabled)
    dataRepo.logSecurity(
      "FILESYSTEM",
      if (enabled) "Partisi /system Mount R/W" else "Partisi /system Read-Only",
      if (enabled) "Peringatan: penulisan ke partisi sistem dibuka." else "Partisi /system kembali terkunci Read-Only.",
      if (enabled) "WARN" else "INFO"
    )
  }

  fun hardenAllSecurity() = viewModelScope.launch {
    prefsRepo.hardenAllSecurity()
    dataRepo.logSecurity(
      "HARDENING",
      "Perkuat Keamanan Satu Ketukan",
      "Firewall, Strict Sandbox, FLAG_SECURE, dan proteksi /system R/O diaktifkan.",
      "INFO"
    )
    showBanner("Semua proteksi kernel & privasi diperkuat")
  }

  fun updateAppPermission(entity: VirtualAppPermissionEntity) = viewModelScope.launch {
    dataRepo.updateAppPermission(entity)
    dataRepo.logSecurity(
      "SANDBOX",
      "Izin ${entity.appId} Diubah",
      "Net:${entity.allowNetwork} Loc:${entity.allowLocation} Cam:${entity.allowCamera} PIN:${entity.requirePinToOpen}",
      "INFO"
    )
  }

  fun clearSecurityLogs() = viewModelScope.launch { dataRepo.clearLogs() }

  fun resetOsToDefaults() = viewModelScope.launch {
    prefsRepo.resetToDefaults()
    dataRepo.logSecurity("SYSTEM", "Reset Pengaturan OS", "Tema, DPI, dan tuning kernel dikembalikan ke bawaan.", "INFO")
    showBanner("Pengaturan sistem dikembalikan ke bawaan")
  }

  fun computeSecurityScore(state: OsSettingsState = settings.value): Int {
    var score = 20 // Base Verified Boot + SELinux Enforcing
    if (state.pinEnabled) score += 25
    if (state.flagSecureEnabled) score += 15
    if (state.strictSandbox) score += 15
    if (state.firewallEnabled) score += 15
    if (!state.devMountRw) score += 10
    return score.coerceIn(0, 100)
  }

  // --- Notes App ---
  fun requestOpenNote(note: SecureNoteEntity, onUnlocked: (SecureNoteEntity) -> Unit) {
    if (!note.isLocked || !settings.value.pinEnabled || _unlockedNoteId.value == note.id) {
      onUnlocked(note)
    } else {
      _pinChallenge.value = PinChallengeTarget.OpenNote(note)
    }
  }

  fun saveNote(id: Long = 0, title: String, content: String, isLocked: Boolean) = viewModelScope.launch {
    dataRepo.saveNote(
      SecureNoteEntity(
        id = id,
        title = title.ifBlank { "Catatan Tanpa Judul" },
        content = content,
        isLocked = isLocked,
        updatedAt = System.currentTimeMillis()
      )
    )
  }

  fun deleteNote(id: Long) = viewModelScope.launch { dataRepo.deleteNote(id) }

  // --- File Manager ---
  fun selectFileDirectory(path: String) {
    _currentFilePath.value = path
  }

  fun createVirtualFile(name: String, content: String) = viewModelScope.launch {
    val path = _currentFilePath.value
    if (path == "/system" && !settings.value.devMountRw) {
      dataRepo.logSecurity("FILESYSTEM", "Penulisan /system Diblokir", "Gagal menulis $name ke /system (Read-Only).", "BLOCKED")
      showBanner("Ditolak: Partisi /system terkunci Read-Only")
      return@launch
    }
    dataRepo.saveFile(
      VirtualFileEntity(
        parentPath = path,
        name = name.trim(),
        isDirectory = false,
        content = content,
        permissions = if (path == "/data/vault") "rw-------" else "rw-rw----",
        sizeBytes = content.toByteArray().size
      )
    )
  }

  fun deleteVirtualFile(file: VirtualFileEntity) = viewModelScope.launch {
    if (file.parentPath == "/system" && !settings.value.devMountRw) {
      dataRepo.logSecurity("FILESYSTEM", "Penghapusan /system Diblokir", "Akses ditolak untuk ${file.name}.", "BLOCKED")
      showBanner("Ditolak: Partisi /system terkunci Read-Only")
      return@launch
    }
    dataRepo.deleteFile(file.id)
  }

  // --- Terminal Interpreter ---
  fun executeTerminalCommand(rawInput: String) {
    val cmd = rawInput.trim()
    if (cmd.isEmpty()) return
    appendTerminal(TerminalLine("root@aether:${_currentFilePath.value}# $cmd", isCommand = true))

    val parts = cmd.split(Regex("\\s+"))
    val verb = parts[0].lowercase()
    val arg = parts.drop(1).joinToString(" ")

    viewModelScope.launch {
      when (verb) {
        "help" -> appendLines(
          "Perintah tersedia:",
          "  neofetch      - Info OS, kernel & perangkat keras",
          "  sysinfo       - Status RAM, storage & baterai real-time",
          "  secstatus     - Skor & status keamanan OS",
          "  ps            - Daftar proses aplikasi virtual aktif",
          "  kill <app>    - Hentikan aplikasi virtual",
          "  ls [path]     - Daftar berkas partisi",
          "  cat <file>    - Baca isi berkas di direktori aktif",
          "  firewall on|off - Atur firewall sandbox",
          "  theme <cyan|emerald|amber|crimson|violet> - Ganti aksen OS",
          "  reboot        - Mulai ulang AetherOS",
          "  clear         - Bersihkan terminal"
        )
        "clear" -> _terminalLines.value = emptyList()
        "neofetch" -> {
          val t = _telemetry.value
          val s = settings.value
          appendLines(
            "   ___       __  __           ____  _____",
            "  / _ | ___ / /_/ /  ___ ____/ __ \\/ ___/",
            " / __ |/ -_) __/ _ \\/ -_) __/ /_/ /\\__ \\ ",
            "/_/ |_|\\__/\\__/_//_/\\__/_/  \\____/____/  ",
            "-----------------------------------------",
            "OS        : AetherOS 2.4 Hardened",
            "Host      : ${t.deviceModel} (Android ${t.androidVersion})",
            "Kernel    : 6.6.32-aether-lts (${t.cpuCores} cores)",
            "Governor  : ${s.cpuGovernor.label} (${s.cpuGovernor.freqLabel})",
            "Theme     : ${s.accentTheme.label} | ${s.fontOption.label}",
            "Security  : ${computeSecurityScore(s)}/100 (SELinux Enforcing)"
          )
        }
        "sysinfo" -> {
          val t = _telemetry.value
          appendLines(
            "RAM Terpakai  : ${t.ramUsedMb} MB / ${t.ramTotalMb} MB (+${settings.value.zRamGb} GB zRAM)",
            "Penyimpanan   : ${"%.1f".format(t.storageFreeGb)} GB bebas / ${"%.1f".format(t.storageTotalGb)} GB",
            "Baterai       : ${t.batteryPercent}% (${if (t.isCharging) "Mengisi" else "Baterai"}) • ${t.batteryTempC}°C",
            "Jaringan      : ${t.networkType} (${if (t.networkConnected) "Online" else "Offline"})"
          )
        }
        "secstatus" -> {
          val s = settings.value
          appendLines(
            "Skor Keamanan : ${computeSecurityScore(s)}%",
            "PIN SHA-256   : ${if (s.pinEnabled) "AKTIF" else "NONAKTIF"}",
            "FLAG_SECURE   : ${if (s.flagSecureEnabled) "AKTIF" else "NONAKTIF"}",
            "Firewall      : ${if (s.firewallEnabled) "AKTIF (${_blockedTrackerCount.value} diblokir)" else "NONAKTIF"}",
            "Strict Sandbox: ${if (s.strictSandbox) "AKTIF" else "NONAKTIF"}",
            "/system Mount : ${if (s.devMountRw) "R/W (Developer)" else "R/O (Protected)"}"
          )
        }
        "ps" -> {
          val running = _recentApps.value
          if (running.isEmpty()) {
            appendTerminal(TerminalLine("Tidak ada proses aplikasi user berjalan."))
          } else {
            running.forEachIndexed { idx, app ->
              appendTerminal(TerminalLine("PID ${1040 + idx * 17}  com.aether.${app.name.lowercase()}  [SANDBOXED]"))
            }
          }
        }
        "kill" -> {
          val target = VirtualAppId.entries.firstOrNull {
            it.name.equals(arg, ignoreCase = true) || it.title.equals(arg, ignoreCase = true)
          }
          if (target == null) {
            appendTerminal(TerminalLine("kill: aplikasi '$arg' tidak ditemukan", isError = true))
          } else {
            closeRecentApp(target)
            appendTerminal(TerminalLine("Proses ${target.title} dihentikan."))
          }
        }
        "ls" -> {
          val targetPath = if (arg.startsWith("/")) arg else _currentFilePath.value
          val files = withContext(Dispatchers.IO) { dataRepo.getFilesInPathOnce(targetPath) }
          if (files.isEmpty()) {
            appendTerminal(TerminalLine("(direktori $targetPath kosong)"))
          } else {
            files.forEach {
              appendTerminal(TerminalLine("${it.permissions}  ${it.sizeBytes.toString().padStart(5)}B  ${it.name}"))
            }
          }
        }
        "cat" -> {
          if (arg.isBlank()) {
            appendTerminal(TerminalLine("Penggunaan: cat <nama_file>", isError = true))
          } else {
            val file = withContext(Dispatchers.IO) { dataRepo.findFile(_currentFilePath.value, arg) }
            if (file == null) {
              appendTerminal(TerminalLine("cat: $arg: berkas tidak ditemukan di ${_currentFilePath.value}", isError = true))
            } else {
              file.content.lines().forEach { appendTerminal(TerminalLine(it)) }
            }
          }
        }
        "firewall" -> {
          when (arg.lowercase()) {
            "on" -> {
              setFirewallEnabled(true)
              appendTerminal(TerminalLine("Firewall diaktifkan."))
            }
            "off" -> {
              setFirewallEnabled(false)
              appendTerminal(TerminalLine("Firewall dinonaktifkan."))
            }
            else -> appendTerminal(TerminalLine("Penggunaan: firewall on | off", isError = true))
          }
        }
        "theme" -> {
          val match = when (arg.lowercase()) {
            "cyan" -> AccentTheme.CYAN_ELECTRIC
            "emerald" -> AccentTheme.EMERALD_MATRIX
            "amber" -> AccentTheme.AMBER_GOLD
            "crimson" -> AccentTheme.CRIMSON_PULSE
            "violet" -> AccentTheme.VIOLET_NEON
            "titanium" -> AccentTheme.TITANIUM_MONO
            else -> null
          }
          if (match == null) {
            appendTerminal(TerminalLine("Tema tersedia: cyan, emerald, amber, crimson, violet, titanium", isError = true))
          } else {
            setAccentTheme(match)
            appendTerminal(TerminalLine("Aksen OS diubah ke ${match.label}."))
          }
        }
        "reboot" -> rebootOs()
        else -> appendTerminal(TerminalLine("aethersh: perintah '$verb' tidak dikenal. Ketik 'help'.", isError = true))
      }
    }
  }

  private fun appendTerminal(line: TerminalLine) {
    _terminalLines.update { (it + line).takeLast(120) }
  }

  private fun appendLines(vararg lines: String) {
    lines.forEach { appendTerminal(TerminalLine(it)) }
  }

  // --- Clock / Stopwatch / Timer Controls ---
  fun toggleStopwatch() { _stopwatchRunning.value = !_stopwatchRunning.value }
  fun lapStopwatch() {
    if (_stopwatchMs.value > 0L) _stopwatchLaps.update { listOf(_stopwatchMs.value) + it }
  }
  fun resetStopwatch() {
    _stopwatchRunning.value = false
    _stopwatchMs.value = 0L
    _stopwatchLaps.value = emptyList()
  }
  fun setTimerDuration(seconds: Int) {
    _timerRunning.value = false
    _timerTotalSec.value = seconds.coerceIn(5, 3600)
    _timerRemainingSec.value = _timerTotalSec.value
  }
  fun toggleTimer() {
    if (_timerRemainingSec.value <= 0) _timerRemainingSec.value = _timerTotalSec.value
    _timerRunning.value = !_timerRunning.value
  }
  fun resetTimer() {
    _timerRunning.value = false
    _timerRemainingSec.value = _timerTotalSec.value
  }
}
