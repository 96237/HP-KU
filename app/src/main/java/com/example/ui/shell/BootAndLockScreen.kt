package com.example.ui.shell

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.HardwareTelemetry
import com.example.data.OsSettingsState
import com.example.ui.theme.SecurityCritical
import com.example.ui.theme.SecurityVerified
import kotlinx.coroutines.delay

@Composable
fun BootSplashScreen(settings: OsSettingsState) {
  val pulse = rememberInfiniteTransition(label = "boot_pulse")
  val alpha by pulse.animateFloat(
    initialValue = 0.55f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
    label = "alpha"
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF070B14))
      .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(32.dp)
    ) {
      Image(
        painter = painterResource(id = R.drawable.ic_aetheros_logo),
        contentDescription = "Logo AetherOS",
        modifier = Modifier
          .size(104.dp)
          .clip(RoundedCornerShape(28.dp))
          .alpha(alpha)
      )
      Spacer(Modifier.height(24.dp))
      Text(
        text = "AetherOS",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Verified Boot: ENFORCING • Kernel 6.6-LTS",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary
      )
      Spacer(Modifier.height(24.dp))
      LinearProgressIndicator(
        modifier = Modifier
          .width(180.dp)
          .height(4.dp)
          .clip(RoundedCornerShape(50)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = Color(0xFF1E293B)
      )
      Spacer(Modifier.height(12.dp))
      Text(
        text = if (settings.pinEnabled) "Memuat Brankas SHA-256..." else "Menyiapkan Ruang Kerja...",
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF94A3B8)
      )
    }
  }
}

@Composable
fun LockScreen(
  settings: OsSettingsState,
  telemetry: HardwareTelemetry,
  notificationCount: Int,
  failedAttempts: Int,
  lockoutRemainingSec: Int,
  onSwipeUnlock: () -> Unit,
  onSubmitPin: (String) -> Boolean
) {
  var enteredPin by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }
  var timeNow by remember { mutableStateOf(formatCurrentTime()) }
  var dateNow by remember { mutableStateOf(formatCurrentDate()) }
  val haptics = LocalHapticFeedback.current

  LaunchedEffect(Unit) {
    while (true) {
      timeNow = formatCurrentTime()
      dateNow = formatCurrentDate()
      delay(5000)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    WallpaperLayer(settings = settings, extraDim = 0.18f)

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Top security & status pill
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(Color.Black.copy(alpha = 0.42f))
          .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
          .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = if (settings.pinEnabled) Icons.Rounded.VerifiedUser else Icons.Rounded.Shield,
          contentDescription = null,
          tint = SecurityVerified,
          modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = if (settings.pinEnabled) "Terkunci SHA-256 • ${telemetry.batteryPercent}%" else "${settings.deviceAlias} • ${telemetry.batteryPercent}%",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White
        )
      }

      // Clock & date hero
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = timeNow,
          style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
          color = Color.White,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = dateNow,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White.copy(alpha = 0.86f)
        )
        if (notificationCount > 0) {
          Spacer(Modifier.height(14.dp))
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Rounded.Notifications,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "$notificationCount notifikasi sistem menunggu",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White
            )
          }
        }
      }

      // Unlock area
      if (!settings.pinEnabled) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
          Button(
            onClick = {
              if (settings.hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onSwipeUnlock()
            },
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White.copy(alpha = 0.22f),
              contentColor = Color.White
            ),
            modifier = Modifier
              .fillMaxWidth(0.75f)
              .height(54.dp)
              .testTag("lockscreen_unlock_button")
          ) {
            Icon(Icons.Rounded.LockOpen, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Buka Layar Kunci", fontWeight = FontWeight.SemiBold)
          }
          Spacer(Modifier.height(8.dp))
          Text(
            text = "Aktifkan PIN di aplikasi Keamanan untuk proteksi penuh",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
          )
        }
      } else {
        PinKeypadPanel(
          enteredPin = enteredPin,
          errorMessage = when {
            lockoutRemainingSec > 0 -> "Terlalu banyak percobaan. Tunggu ${lockoutRemainingSec}d"
            errorMsg != null -> errorMsg
            failedAttempts > 0 -> "PIN salah ($failedAttempts/5)"
            else -> null
          },
          disabled = lockoutRemainingSec > 0,
          onDigit = { digit ->
            if (enteredPin.length < 6) {
              if (settings.hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              errorMsg = null
              val next = enteredPin + digit
              enteredPin = next
              if (next.length >= 4 && onSubmitPin(next)) {
                enteredPin = ""
              }
            }
          },
          onBackspace = {
            if (enteredPin.isNotEmpty()) {
              enteredPin = enteredPin.dropLast(1)
              errorMsg = null
            }
          },
          onConfirm = {
            if (enteredPin.length >= 4) {
              val ok = onSubmitPin(enteredPin)
              if (!ok) {
                errorMsg = "PIN tidak cocok"
                enteredPin = ""
              }
            }
          }
        )
      }
    }
  }
}

@Composable
fun PinKeypadPanel(
  enteredPin: String,
  errorMessage: String?,
  disabled: Boolean = false,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: () -> Unit
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxWidth()
  ) {
    // PIN dots
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      val dotCount = maxOf(4, enteredPin.length)
      repeat(dotCount) { index ->
        val filled = index < enteredPin.length
        Box(
          modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(if (filled) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        )
      }
    }

    Spacer(Modifier.height(8.dp))
    if (errorMessage != null) {
      Text(
        text = errorMessage,
        style = MaterialTheme.typography.labelMedium,
        color = SecurityCritical
      )
    } else {
      Text(
        text = "Masukkan PIN Keamanan",
        style = MaterialTheme.typography.labelMedium,
        color = Color.White.copy(alpha = 0.8f)
      )
    }

    Spacer(Modifier.height(14.dp))
    val rows = listOf(
      listOf("1", "2", "3"),
      listOf("4", "5", "6"),
      listOf("7", "8", "9"),
      listOf("DEL", "0", "OK")
    )
    rows.forEach { row ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.padding(vertical = 5.dp)
      ) {
        row.forEach { key ->
          Surface(
            shape = CircleShape,
            color = when (key) {
              "OK" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
              else -> Color.White.copy(alpha = 0.16f)
            },
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .clickable(enabled = !disabled) {
                when (key) {
                  "DEL" -> onBackspace()
                  "OK" -> onConfirm()
                  else -> onDigit(key)
                }
              }
              .testTag("pin_key_$key")
          ) {
            Box(contentAlignment = Alignment.Center) {
              when (key) {
                "DEL" -> Icon(
                  Icons.AutoMirrored.Rounded.Backspace,
                  contentDescription = "Hapus digit",
                  tint = Color.White
                )
                "OK" -> Icon(
                  Icons.Rounded.LockOpen,
                  contentDescription = "Konfirmasi PIN",
                  tint = MaterialTheme.colorScheme.onPrimary
                )
                else -> Text(
                  text = key,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PinChallengeDialog(
  title: String,
  onVerify: (String) -> Boolean,
  onDismiss: () -> Unit
) {
  var pin by remember { mutableStateOf("") }
  var wrong by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))
        PinKeypadPanel(
          enteredPin = pin,
          errorMessage = if (wrong) "PIN salah, coba lagi" else null,
          onDigit = { d ->
            if (pin.length < 6) {
              wrong = false
              val next = pin + d
              pin = next
              if (next.length >= 4 && onVerify(next)) {
                pin = ""
              }
            }
          },
          onBackspace = { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
          onConfirm = {
            if (!onVerify(pin)) {
              wrong = true
              pin = ""
            }
          }
        )
        TextButton(onClick = onDismiss) {
          Text("Batal", color = Color(0xFF94A3B8))
        }
      }
    }
  }
}
