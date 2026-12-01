package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BootStage
import com.example.data.VirtualAppId
import com.example.ui.OsViewModel
import com.example.ui.PinChallengeTarget
import com.example.ui.apps.CalculatorAppScreen
import com.example.ui.apps.ClockAppScreen
import com.example.ui.apps.FileManagerAppScreen
import com.example.ui.apps.NotesAppScreen
import com.example.ui.apps.SecurityCenterAppScreen
import com.example.ui.apps.SettingsAppScreen
import com.example.ui.apps.SystemMonitorAppScreen
import com.example.ui.apps.TerminalAppScreen
import com.example.ui.shell.AppDrawerOverlay
import com.example.ui.shell.BootSplashScreen
import com.example.ui.shell.ControlCenterOverlay
import com.example.ui.shell.HomeLauncherScreen
import com.example.ui.shell.LockScreen
import com.example.ui.shell.OsStatusBar
import com.example.ui.shell.PinChallengeDialog
import com.example.ui.shell.RecentsSwitcherOverlay
import com.example.ui.shell.SystemNavBar
import com.example.ui.shell.WallpaperLayer
import com.example.ui.theme.AetherOsTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  private val viewModel: OsViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val settings by viewModel.settings.collectAsStateWithLifecycle()

      LaunchedEffect(settings.flagSecureEnabled) {
        if (settings.flagSecureEnabled) {
          window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
          window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
      }

      LaunchedEffect(settings.brightnessLevel) {
        val attrs = window.attributes
        attrs.screenBrightness = settings.brightnessLevel.coerceIn(0.25f, 1.0f)
        window.attributes = attrs
      }

      AetherOsTheme(
        darkTheme = settings.darkMode,
        accentTheme = settings.accentTheme,
        fontOption = settings.fontOption,
        cornerRadiusDp = settings.cornerRadiusDp,
        uiScale = settings.uiScale
      ) {
        AetherOsRoot(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun AetherOsRoot(viewModel: OsViewModel) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val bootStage by viewModel.bootStage.collectAsStateWithLifecycle()
  val activeApp by viewModel.activeApp.collectAsStateWithLifecycle()
  val recentApps by viewModel.recentApps.collectAsStateWithLifecycle()
  val isAppDrawerOpen by viewModel.isAppDrawerOpen.collectAsStateWithLifecycle()
  val isControlCenterOpen by viewModel.isControlCenterOpen.collectAsStateWithLifecycle()
  val isRecentsOpen by viewModel.isRecentsOpen.collectAsStateWithLifecycle()
  val pinChallenge by viewModel.pinChallenge.collectAsStateWithLifecycle()
  val unlockedNoteId by viewModel.unlockedNoteId.collectAsStateWithLifecycle()
  val failedPinAttempts by viewModel.failedPinAttempts.collectAsStateWithLifecycle()
  val lockoutRemaining by viewModel.pinLockoutRemainingSec.collectAsStateWithLifecycle()
  val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
  val flashlightOn by viewModel.flashlightOn.collectAsStateWithLifecycle()
  val blockedTrackers by viewModel.blockedTrackerCount.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val appPermissions by viewModel.appPermissions.collectAsStateWithLifecycle()
  val notes by viewModel.notes.collectAsStateWithLifecycle()
  val securityLogs by viewModel.securityLogs.collectAsStateWithLifecycle()
  val currentFilePath by viewModel.currentFilePath.collectAsStateWithLifecycle()
  val currentFiles by viewModel.currentFiles.collectAsStateWithLifecycle()
  val terminalLines by viewModel.terminalLines.collectAsStateWithLifecycle()
  val stopwatchMs by viewModel.stopwatchMs.collectAsStateWithLifecycle()
  val stopwatchRunning by viewModel.stopwatchRunning.collectAsStateWithLifecycle()
  val stopwatchLaps by viewModel.stopwatchLaps.collectAsStateWithLifecycle()
  val timerRemaining by viewModel.timerRemainingSec.collectAsStateWithLifecycle()
  val timerTotal by viewModel.timerTotalSec.collectAsStateWithLifecycle()
  val timerRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
  val bannerMsg by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

  val animDurationMs = (240 * settings.animationScale * settings.cpuGovernor.speedMultiplier).toInt().coerceIn(0, 450)
  val securityScore = viewModel.computeSecurityScore(settings)

  LaunchedEffect(bannerMsg) {
    if (bannerMsg != null) {
      delay(2400)
      viewModel.clearBanner()
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    when (bootStage) {
      BootStage.BOOTING -> BootSplashScreen(settings = settings)

      BootStage.LOCKED -> LockScreen(
        settings = settings,
        telemetry = telemetry,
        notificationCount = notifications.size,
        failedAttempts = failedPinAttempts,
        lockoutRemainingSec = lockoutRemaining,
        onSwipeUnlock = viewModel::unlockWithSwipe,
        onSubmitPin = viewModel::submitLockScreenPin
      )

      BootStage.UNLOCKED -> {
        val onHomeDesktop = activeApp == null && !isAppDrawerOpen

        Box(modifier = Modifier.fillMaxSize()) {
          if (onHomeDesktop) {
            WallpaperLayer(settings = settings)
          } else {
            Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
          }

          Column(modifier = Modifier.fillMaxSize()) {
            OsStatusBar(
              settings = settings,
              telemetry = telemetry,
              flashlightOn = flashlightOn,
              notificationCount = notifications.size,
              overDarkWallpaper = onHomeDesktop,
              onOpenControlCenter = { viewModel.toggleControlCenter(true) }
            )

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
              AnimatedContent(
                targetState = activeApp,
                transitionSpec = {
                  fadeIn(tween(animDurationMs)) togetherWith fadeOut(tween(animDurationMs))
                },
                label = "active_app_transition"
              ) { app ->
                when (app) {
                  null -> HomeLauncherScreen(
                    settings = settings,
                    telemetry = telemetry,
                    securityScore = securityScore,
                    blockedTrackers = blockedTrackers,
                    onOpenApp = viewModel::openApp,
                    onOpenAppDrawer = { viewModel.toggleAppDrawer(true) },
                    onOpenControlCenter = { viewModel.toggleControlCenter(true) }
                  )
                  VirtualAppId.SETTINGS -> SettingsAppScreen(
                    settings = settings,
                    telemetry = telemetry,
                    viewModel = viewModel,
                    onBack = viewModel::navigateHome
                  )
                  VirtualAppId.SECURITY -> SecurityCenterAppScreen(
                    settings = settings,
                    securityScore = securityScore,
                    blockedTrackers = blockedTrackers,
                    appPermissions = appPermissions,
                    securityLogs = securityLogs,
                    viewModel = viewModel,
                    onBack = viewModel::navigateHome
                  )
                  VirtualAppId.TERMINAL -> TerminalAppScreen(
                    lines = terminalLines,
                    onExecute = viewModel::executeTerminalCommand,
                    onBack = viewModel::navigateHome
                  )
                  VirtualAppId.FILES -> FileManagerAppScreen(
                    currentPath = currentFilePath,
                    files = currentFiles,
                    devMountRw = settings.devMountRw,
                    onSelectPath = viewModel::selectFileDirectory,
                    onCreateFile = viewModel::createVirtualFile,
                    onDeleteFile = viewModel::deleteVirtualFile,
                    onBack = viewModel::navigateHome
                  )
                  VirtualAppId.NOTES -> NotesAppScreen(
                    notes = notes,
                    pinEnabled = settings.pinEnabled,
                    unlockedNoteId = unlockedNoteId,
                    onRequestOpenNote = viewModel::requestOpenNote,
                    onSaveNote = viewModel::saveNote,
                    onDeleteNote = viewModel::deleteNote,
                    onBack = viewModel::navigateHome
                  )
                  VirtualAppId.MONITOR -> SystemMonitorAppScreen(
                    settings = settings,
                    telemetry = telemetry,
                    recentApps = recentApps,
                    onKillApp = viewModel::closeRecentApp,
                    onBack = viewModel::navigateHome
                  )
                  VirtualAppId.CALCULATOR -> CalculatorAppScreen(onBack = viewModel::navigateHome)
                  VirtualAppId.CLOCK -> ClockAppScreen(
                    stopwatchMs = stopwatchMs,
                    stopwatchRunning = stopwatchRunning,
                    stopwatchLaps = stopwatchLaps,
                    timerRemainingSec = timerRemaining,
                    timerTotalSec = timerTotal,
                    timerRunning = timerRunning,
                    viewModel = viewModel,
                    onBack = viewModel::navigateHome
                  )
                }
              }

              // App Drawer
              androidx.compose.animation.AnimatedVisibility(
                visible = isAppDrawerOpen,
                enter = slideInVertically(tween(animDurationMs)) { it / 3 } + fadeIn(tween(animDurationMs)),
                exit = slideOutVertically(tween(animDurationMs)) { it / 3 } + fadeOut(tween(animDurationMs))
              ) {
                AppDrawerOverlay(
                  settings = settings,
                  onOpenApp = viewModel::openApp,
                  onClose = { viewModel.toggleAppDrawer(false) }
                )
              }
            }

            SystemNavBar(
              navMode = settings.navMode,
              overDarkWallpaper = onHomeDesktop,
              onBack = viewModel::navigateBack,
              onHome = viewModel::navigateHome,
              onRecents = { viewModel.toggleRecents() }
            )
          }

          // Control Center Overlay
          androidx.compose.animation.AnimatedVisibility(
            visible = isControlCenterOpen,
            enter = slideInVertically(tween(animDurationMs)) { -it / 4 } + fadeIn(tween(animDurationMs)),
            exit = slideOutVertically(tween(animDurationMs)) { -it / 4 } + fadeOut(tween(animDurationMs))
          ) {
            ControlCenterOverlay(
              settings = settings,
              telemetry = telemetry,
              flashlightOn = flashlightOn,
              blockedTrackers = blockedTrackers,
              notifications = notifications,
              onToggleDarkMode = { viewModel.setDarkMode(!settings.darkMode) },
              onToggleFlashlight = viewModel::toggleFlashlight,
              onToggleFirewall = { viewModel.setFirewallEnabled(!settings.firewallEnabled) },
              onToggleDnd = { viewModel.setDndEnabled(!settings.dndEnabled) },
              onCycleGovernor = viewModel::cycleCpuGovernor,
              onBrightnessChange = viewModel::setBrightnessLevel,
              onLockNow = viewModel::lockDeviceNow,
              onReboot = viewModel::rebootOs,
              onDismissNotification = viewModel::dismissNotification,
              onClearNotifications = viewModel::clearAllNotifications,
              onClose = { viewModel.toggleControlCenter(false) }
            )
          }

          // Recents Multitasking Overlay
          androidx.compose.animation.AnimatedVisibility(
            visible = isRecentsOpen,
            enter = fadeIn(tween(animDurationMs)),
            exit = fadeOut(tween(animDurationMs))
          ) {
            RecentsSwitcherOverlay(
              recentApps = recentApps,
              telemetry = telemetry,
              onSelectApp = viewModel::openApp,
              onCloseApp = viewModel::closeRecentApp,
              onClearAll = viewModel::clearAllRecents,
              onDismiss = { viewModel.toggleRecents(false) }
            )
          }

          // PIN Challenge Dialog for protected apps or locked notes
          pinChallenge?.let { challenge ->
            val challengeTitle = when (challenge) {
              is PinChallengeTarget.OpenApp -> "Buka ${challenge.appId.title}"
              is PinChallengeTarget.OpenNote -> "Buka Catatan Terkunci"
            }
            PinChallengeDialog(
              title = challengeTitle,
              onVerify = viewModel::verifyChallengePin,
              onDismiss = viewModel::dismissPinChallenge
            )
          }
        }
      }
    }

    // Virtual brightness dimming layer so brightness slider responds even on emulator
    val virtualDim = ((1f - settings.brightnessLevel) * 0.55f).coerceIn(0f, 0.45f)
    if (virtualDim > 0.01f) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = virtualDim))
      )
    }

    // Floating OS Banner Toast
    AnimatedVisibility(
      visible = bannerMsg != null,
      enter = fadeIn() + slideInVertically { -it },
      exit = fadeOut() + slideOutVertically { -it },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 56.dp, start = 20.dp, end = 20.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.inverseSurface,
        shadowElevation = 6.dp
      ) {
        Text(
          text = bannerMsg ?: "",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.inverseOnSurface,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
      }
    }
  }
}
