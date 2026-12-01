package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.OsSettingsState
import com.example.data.VirtualAppId
import com.example.data.local.SecurityLogEntity
import com.example.data.local.VirtualAppPermissionEntity
import com.example.ui.OsViewModel
import com.example.ui.theme.SecurityCritical
import com.example.ui.theme.SecurityVerified
import com.example.ui.theme.SecurityWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SecurityCenterAppScreen(
  settings: OsSettingsState,
  securityScore: Int,
  blockedTrackers: Int,
  appPermissions: List<VirtualAppPermissionEntity>,
  securityLogs: List<SecurityLogEntity>,
  viewModel: OsViewModel,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  var selectedTab by remember { mutableIntStateOf(0) }
  var showPinDialog by remember { mutableStateOf(false) }

  val scoreColor = when {
    securityScore >= 85 -> SecurityVerified
    securityScore >= 60 -> SecurityWarning
    else -> SecurityCritical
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
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("security_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
        }
        Spacer(Modifier.width(4.dp))
        Column {
          Text("Brankas & Keamanan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(
            "Isolasi sandbox, enkripsi SHA-256 & izin aplikasi",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      TabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Perisai") },
          icon = { Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Sandbox App") },
          icon = { Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Audit Log") },
          icon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
      }

      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        when (selectedTab) {
          0 -> {
            // Security Score Banner
            item {
              Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(18.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      drawArc(
                        color = Color.Gray.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                      )
                      drawArc(
                        color = scoreColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (securityScore / 100f),
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                      )
                    }
                    Text(
                      text = "$securityScore%",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = scoreColor
                    )
                  }
                  Spacer(Modifier.width(16.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = if (securityScore >= 85) "Sistem Sangat Aman" else "Perlu Penguatan",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold
                    )
                    Text(
                      text = "$blockedTrackers koneksi pelacak diblokir • SELinux Enforcing",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                      onClick = { viewModel.hardenAllSecurity() },
                      colors = ButtonDefaults.buttonColors(containerColor = SecurityVerified),
                      modifier = Modifier.testTag("harden_all_btn")
                    ) {
                      Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text("Perkuat Semua")
                    }
                  }
                }
              }
            }

            // PIN Lock Management
            item {
              SettingsSectionCard(title = "Kunci Layar & Brankas SHA-256") {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                      Text(
                        if (settings.pinEnabled) "PIN SHA-256 Aktif" else "PIN Belum Diatur",
                        fontWeight = FontWeight.SemiBold
                      )
                      Text(
                        "Disimpan dengan salt acak 128-bit & kunci brute-force",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                  Button(
                    onClick = { showPinDialog = true },
                    modifier = Modifier.testTag("setup_pin_btn")
                  ) {
                    Text(if (settings.pinEnabled) "Ubah" else "Atur PIN")
                  }
                }

                if (settings.pinEnabled) {
                  Spacer(Modifier.height(10.dp))
                  OutlinedButton(
                    onClick = { viewModel.disableOsPin() },
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Text("Nonaktifkan PIN (Kembali ke Mode Geser)")
                  }
                }

                Spacer(Modifier.height(12.dp))
                Text("Batas Kunci Otomatis", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf(30 to "30d", 60 to "1m", 300 to "5m", 0 to "Manual").forEach { (sec, label) ->
                    FilterChip(
                      selected = settings.autoLockSeconds == sec,
                      onClick = { viewModel.setAutoLockSeconds(sec) },
                      label = { Text(label) }
                    )
                  }
                }
              }
            }

            // Kernel & Privacy Guards
            item {
              SettingsSectionCard(title = "Proteksi Kernel & Privasi") {
                SecurityToggleRow(
                  icon = Icons.Rounded.ScreenshotMonitor,
                  title = "Anti-Screenshot (FLAG_SECURE)",
                  subtitle = "Mencegah tangkapan layar & perekaman layar OS Android",
                  checked = settings.flagSecureEnabled,
                  onCheckedChange = viewModel::setFlagSecure,
                  testTag = "toggle_flag_secure"
                )
                Spacer(Modifier.height(10.dp))
                SecurityToggleRow(
                  icon = Icons.Rounded.EnhancedEncryption,
                  title = "Strict Sandbox Mode",
                  subtitle = "Mengisolasi clipboard & akses latar belakang antar aplikasi",
                  checked = settings.strictSandbox,
                  onCheckedChange = viewModel::setStrictSandbox,
                  testTag = "toggle_strict_sandbox"
                )
                Spacer(Modifier.height(10.dp))
                SecurityToggleRow(
                  icon = Icons.Rounded.Security,
                  title = "Firewall OS Aktif",
                  subtitle = "Memblokir pelacak & telemetri jaringan keluar",
                  checked = settings.firewallEnabled,
                  onCheckedChange = viewModel::setFirewallEnabled,
                  testTag = "toggle_firewall"
                )
                Spacer(Modifier.height(10.dp))
                SecurityToggleRow(
                  icon = Icons.Rounded.Shield,
                  title = "Mount Partisi /system R/W (Developer)",
                  subtitle = "Biarkan mati agar berkas sistem terlindung Read-Only",
                  checked = settings.devMountRw,
                  onCheckedChange = viewModel::setDevMountRw,
                  testTag = "toggle_dev_rw"
                )
              }
            }
          }

          1 -> {
            item {
              Text(
                text = "Atur izin granular & kunci PIN untuk setiap aplikasi di dalam AetherOS:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            items(appPermissions, key = { it.appId }) { perm ->
              val appMeta = VirtualAppId.entries.firstOrNull { it.name == perm.appId }
              if (appMeta != null) {
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                  Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(appMeta.icon, contentDescription = null, tint = appMeta.accentColor)
                      Spacer(Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(appMeta.title, fontWeight = FontWeight.Bold)
                        Text(appMeta.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      FilterChip(
                        selected = perm.allowNetwork,
                        onClick = { viewModel.updateAppPermission(perm.copy(allowNetwork = !perm.allowNetwork)) },
                        label = { Text("Jaringan") }
                      )
                      FilterChip(
                        selected = perm.allowClipboard,
                        onClick = { viewModel.updateAppPermission(perm.copy(allowClipboard = !perm.allowClipboard)) },
                        label = { Text("Clipboard") }
                      )
                      FilterChip(
                        selected = perm.requirePinToOpen,
                        onClick = { viewModel.updateAppPermission(perm.copy(requirePinToOpen = !perm.requirePinToOpen)) },
                        label = { Text("Kunci PIN") }
                      )
                    }
                  }
                }
              }
            }
          }

          2 -> {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Riwayat Kejadian Keamanan (${securityLogs.size})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold
                )
                if (securityLogs.isNotEmpty()) {
                  TextButton(onClick = { viewModel.clearSecurityLogs() }) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Bersihkan")
                  }
                }
              }
            }
            items(securityLogs, key = { it.id }) { log ->
              val badgeColor = when (log.severity) {
                "BLOCKED" -> SecurityCritical
                "WARN" -> SecurityWarning
                else -> SecurityVerified
              }
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text(
                      text = "${log.category} • ${log.severity}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = badgeColor
                    )
                    Text(
                      text = SimpleDateFormat("dd MMM HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(Modifier.height(4.dp))
                  Text(log.title, fontWeight = FontWeight.SemiBold)
                  Text(log.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }
        }
      }
    }
  }

  if (showPinDialog) {
    SetPinDialog(
      onSave = { pin ->
        viewModel.setOsPin(pin)
        showPinDialog = false
      },
      onDismiss = { showPinDialog = false }
    )
  }
}

@Composable
private fun SecurityToggleRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.width(10.dp))
      Column {
        Text(title, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
  }
}

@Composable
private fun SetPinDialog(
  onSave: (String) -> Unit,
  onDismiss: () -> Unit
) {
  var pin1 by remember { mutableStateOf("") }
  var pin2 by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Atur PIN Keamanan (4–6 digit)") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = pin1,
          onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin1 = it },
          label = { Text("PIN Baru") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_new_pin")
        )
        OutlinedTextField(
          value = pin2,
          onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin2 = it },
          label = { Text("Konfirmasi PIN") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_confirm_pin")
        )
        if (error != null) {
          Text(error!!, color = SecurityCritical, style = MaterialTheme.typography.labelSmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          when {
            pin1.length < 4 -> error = "PIN minimal 4 angka"
            pin1 != pin2 -> error = "Konfirmasi PIN tidak cocok"
            else -> onSave(pin1)
          }
        },
        modifier = Modifier.testTag("confirm_save_pin_btn")
      ) { Text("Simpan PIN") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    }
  )
}
