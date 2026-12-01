package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.OsViewModel
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.abs

@Composable
fun CalculatorAppScreen(onBack: () -> Unit) {
  BackHandler(onBack = onBack)

  var display by remember { mutableStateOf("0") }
  var expression by remember { mutableStateOf("") }
  var storedValue by remember { mutableStateOf<Double?>(null) }
  var pendingOp by remember { mutableStateOf<String?>(null) }
  var resetOnNextDigit by remember { mutableStateOf(false) }

  fun formatNumber(v: Double): String {
    return if (abs(v - v.toLong()) < 1e-9) v.toLong().toString() else "%.6f".format(v).trimEnd('0').trimEnd('.')
  }

  fun applyOp(a: Double, b: Double, op: String): Double = when (op) {
    "+" -> a + b
    "-" -> a - b
    "×" -> a * b
    "÷" -> if (abs(b) < 1e-12) Double.NaN else a / b
    "%" -> a % b
    else -> b
  }

  fun onPress(key: String) {
    when (key) {
      "C" -> {
        display = "0"
        expression = ""
        storedValue = null
        pendingOp = null
        resetOnNextDigit = false
      }
      "DEL" -> {
        if (!resetOnNextDigit) {
          display = if (display.length > 1) display.dropLast(1) else "0"
        }
      }
      "+", "-", "×", "÷", "%" -> {
        val current = display.toDoubleOrNull() ?: 0.0
        val prev = storedValue
        val op = pendingOp
        val nextStored = if (prev != null && op != null && !resetOnNextDigit) applyOp(prev, current, op) else current
        storedValue = nextStored
        pendingOp = key
        expression = "${formatNumber(nextStored)} $key"
        display = formatNumber(nextStored)
        resetOnNextDigit = true
      }
      "=" -> {
        val current = display.toDoubleOrNull() ?: 0.0
        val prev = storedValue
        val op = pendingOp
        if (prev != null && op != null) {
          val result = applyOp(prev, current, op)
          expression = "${formatNumber(prev)} $op ${formatNumber(current)} ="
          display = if (result.isNaN()) "Error" else formatNumber(result)
          storedValue = null
          pendingOp = null
          resetOnNextDigit = true
        }
      }
      "." -> {
        if (resetOnNextDigit) {
          display = "0."
          resetOnNextDigit = false
        } else if (!display.contains(".")) {
          display += "."
        }
      }
      else -> {
        if (resetOnNextDigit || display == "0" || display == "Error") {
          display = key
          resetOnNextDigit = false
        } else if (display.length < 14) {
          display += key
        }
      }
    }
  }

  val rows = listOf(
    listOf("C", "DEL", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "-"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "=")
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("calc_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
        }
        Spacer(Modifier.width(6.dp))
        Text("Kalkulator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(MaterialTheme.shapes.large)
          .background(MaterialTheme.colorScheme.surface)
          .padding(20.dp),
        horizontalAlignment = Alignment.End
      ) {
        Text(
          text = expression,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = display,
          style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
          fontFamily = JetBrainsMonoFontFamily,
          maxLines = 1,
          modifier = Modifier.testTag("calc_display")
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            row.forEach { key ->
              val weight = if (key == "0") 2f else 1f
              val isOp = key in listOf("÷", "×", "-", "+", "=")
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = when {
                  key == "=" -> MaterialTheme.colorScheme.primary
                  isOp -> MaterialTheme.colorScheme.primaryContainer
                  key in listOf("C", "DEL", "%") -> MaterialTheme.colorScheme.surfaceVariant
                  else -> MaterialTheme.colorScheme.surface
                },
                modifier = Modifier
                  .weight(weight)
                  .height(64.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .clickable { onPress(key) }
                  .testTag("calc_key_$key")
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (key == "DEL") {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Hapus")
                  } else {
                    Text(
                      text = key,
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = if (key == "=") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
}

@Composable
fun ClockAppScreen(
  stopwatchMs: Long,
  stopwatchRunning: Boolean,
  stopwatchLaps: List<Long>,
  timerRemainingSec: Int,
  timerTotalSec: Int,
  timerRunning: Boolean,
  viewModel: OsViewModel,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  var selectedTab by remember { mutableIntStateOf(0) }

  fun formatStopwatch(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    val centi = (ms % 1000) / 10
    return "%02d:%02d.%02d".format(min, sec, centi)
  }

  fun formatTimer(secTotal: Int): String {
    val m = secTotal / 60
    val s = secTotal % 60
    return "%02d:%02d".format(m, s)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("clock_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
        }
        Spacer(Modifier.width(6.dp))
        Text("Jam, Stopwatch & Timer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      }

      TabRow(selectedTabIndex = selectedTab) {
        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Stopwatch") })
        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Timer") })
      }

      if (selectedTab == 0) {
        Column(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Spacer(Modifier.height(20.dp))
          Text(
            text = formatStopwatch(stopwatchMs),
            style = MaterialTheme.typography.displayLarge,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold
          )
          Spacer(Modifier.height(20.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { viewModel.toggleStopwatch() }) {
              Icon(if (stopwatchRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(if (stopwatchRunning) "Jeda" else "Mulai")
            }
            OutlinedButton(onClick = { viewModel.lapStopwatch() }, enabled = stopwatchRunning) {
              Icon(Icons.Rounded.Flag, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Putaran")
            }
            OutlinedButton(onClick = { viewModel.resetStopwatch() }) {
              Icon(Icons.Rounded.Refresh, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Reset")
            }
          }
          Spacer(Modifier.height(20.dp))
          LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
          ) {
            itemsIndexed(stopwatchLaps) { idx, lap ->
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text("Putaran #${stopwatchLaps.size - idx}", fontWeight = FontWeight.SemiBold)
                  Text(formatStopwatch(lap), fontFamily = JetBrainsMonoFontFamily)
                }
              }
            }
          }
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Spacer(Modifier.height(20.dp))
          Text(
            text = formatTimer(timerRemainingSec),
            style = MaterialTheme.typography.displayLarge,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
          )
          Spacer(Modifier.height(12.dp))
          LinearProgressIndicator(
            progress = {
              if (timerTotalSec > 0) timerRemainingSec.toFloat() / timerTotalSec.toFloat() else 0f
            },
            modifier = Modifier.fillMaxWidth(0.75f).height(8.dp).clip(RoundedCornerShape(50))
          )
          Spacer(Modifier.height(18.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(15 to "15d", 60 to "1m", 300 to "5m", 600 to "10m").forEach { (sec, label) ->
              FilterChip(
                selected = timerTotalSec == sec,
                onClick = { viewModel.setTimerDuration(sec) },
                label = { Text(label) }
              )
            }
          }
          Spacer(Modifier.height(18.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { viewModel.toggleTimer() }) {
              Icon(if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(if (timerRunning) "Jeda" else "Mulai Timer")
            }
            OutlinedButton(onClick = { viewModel.resetTimer() }) {
              Icon(Icons.Rounded.Refresh, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Reset")
            }
          }
        }
      }
    }
  }
}
