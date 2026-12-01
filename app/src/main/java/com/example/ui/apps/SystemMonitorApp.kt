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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HardwareTelemetry
import com.example.data.OsSettingsState
import com.example.data.VirtualAppId
import com.example.ui.theme.SecurityVerified
import com.example.ui.theme.SecurityWarning

@Composable
fun SystemMonitorAppScreen(
  settings: OsSettingsState,
  telemetry: HardwareTelemetry,
  recentApps: List<VirtualAppId>,
  onKillApp: (VirtualAppId) -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  val ramRatio = (telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.coerceAtLeast(1L)).coerceIn(0f, 1f)
  val storageUsedGb = (telemetry.storageTotalGb - telemetry.storageFreeGb).coerceAtLeast(0f)
  val storageRatio = (storageUsedGb / telemetry.storageTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)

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
          modifier = Modifier.minimumInteractiveComponentSize().testTag("monitor_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
        }
        Spacer(Modifier.width(4.dp))
        Column {
          Text("Pemantau Sistem", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(
            text = "Telemetri perangkat keras langsung • ${telemetry.deviceModel}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            GaugeCard(
              title = "Memori RAM",
              ratio = ramRatio,
              centerLabel = "${(ramRatio * 100).toInt()}%",
              subtitle = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB\n+${settings.zRamGb} GB zRAM",
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f)
            )
            GaugeCard(
              title = "Penyimpanan",
              ratio = storageRatio,
              centerLabel = "${(storageRatio * 100).toInt()}%",
              subtitle = "${"%.1f".format(telemetry.storageFreeGb)} GB bebas\nTotal ${"%.0f".format(telemetry.storageTotalGb)} GB",
              color = SecurityVerified,
              modifier = Modifier.weight(1f)
            )
          }
        }

        item {
          SettingsSectionCard(title = "Baterai & Termal Perangkat") {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = if (telemetry.isCharging) SecurityVerified else MaterialTheme.colorScheme.primary
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = "${telemetry.batteryPercent}% • ${if (telemetry.isCharging) "Sedang Mengisi" else "Menggunakan Baterai"}",
                fontWeight = FontWeight.Bold
              )
            }
            Spacer(Modifier.height(10.dp))
            MetricLine("Suhu Baterai", "${telemetry.batteryTempC} °C")
            MetricLine("Tegangan Sel", "${telemetry.batteryVoltageMv} mV")
            MetricLine("Kesehatan Baterai", telemetry.batteryHealth)
          }
        }

        item {
          SettingsSectionCard(title = "CPU & Kernel Tuning Aktif") {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(10.dp))
              Text("${telemetry.cpuCores} Core Aktif • ${settings.cpuGovernor.label}", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            MetricLine("Frekuensi Target", settings.cpuGovernor.freqLabel)
            MetricLine("Jaringan", "${telemetry.networkType} (${if (telemetry.networkConnected) "Online" else "Offline"})")
            MetricLine("SELinux & Boot", "Enforcing / Verified")
          }
        }

        item {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
              text = "Proses Aplikasi Virtual Aktif (${recentApps.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
          }
        }

        if (recentApps.isEmpty()) {
          item {
            Text(
              text = "Semua proses pengguna dalam kondisi idle.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        } else {
          items(recentApps, key = { it.name }) { app ->
            Card(
              shape = MaterialTheme.shapes.small,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(app.icon, contentDescription = null, tint = app.accentColor)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(app.title, fontWeight = FontWeight.SemiBold)
                  Text("Sandbox terisolasi • ${app.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onKillApp(app) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                  Icon(Icons.Rounded.Close, contentDescription = "Hentikan ${app.title}", tint = SecurityWarning)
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
private fun GaugeCard(
  title: String,
  ratio: Float,
  centerLabel: String,
  subtitle: String,
  color: Color,
  modifier: Modifier = Modifier
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
      Spacer(Modifier.height(12.dp))
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(78.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawArc(
            color = Color.Gray.copy(alpha = 0.2f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
          )
          drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * ratio,
            useCenter = false,
            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
          )
        }
        Text(centerLabel, fontWeight = FontWeight.Bold, color = color)
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun MetricLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
  }
}
