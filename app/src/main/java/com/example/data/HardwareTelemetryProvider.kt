package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs

class HardwareTelemetryProvider(private val context: Context) {

  fun readTelemetry(): HardwareTelemetry {
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 92
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
      status == BatteryManager.BATTERY_STATUS_FULL
    val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 314) ?: 314
    val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4180) ?: 4180
    val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
      ?: BatteryManager.BATTERY_HEALTH_GOOD
    val healthLabel = when (healthCode) {
      BatteryManager.BATTERY_HEALTH_GOOD -> "Baik"
      BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Panas"
      BatteryManager.BATTERY_HEALTH_COLD -> "Dingin"
      else -> "Normal"
    }

    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val ramTotalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1024L)
    val ramAvailMb = memInfo.availMem / (1024L * 1024L)
    val ramUsedMb = (ramTotalMb - ramAvailMb).coerceAtLeast(256L)

    val statFs = StatFs(Environment.getDataDirectory().path)
    val totalBytes = statFs.totalBytes
    val availBytes = statFs.availableBytes
    val totalGb = totalBytes / (1024f * 1024f * 1024f)
    val freeGb = availBytes / (1024f * 1024f * 1024f)

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val activeNet = cm?.activeNetwork
    val caps = cm?.getNetworkCapabilities(activeNet)
    val connected = caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    val netType = when {
      caps == null -> "Offline"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "5G / Seluler"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
      else -> "Terhubung"
    }

    val model = listOfNotNull(Build.MANUFACTURER, Build.MODEL)
      .joinToString(" ")
      .replaceFirstChar { it.uppercase() }

    return HardwareTelemetry(
      batteryPercent = batteryPct,
      isCharging = isCharging,
      batteryTempC = tempTenths / 10f,
      batteryVoltageMv = voltageMv,
      batteryHealth = healthLabel,
      ramUsedMb = ramUsedMb,
      ramTotalMb = ramTotalMb,
      storageFreeGb = freeGb,
      storageTotalGb = totalGb,
      networkType = netType,
      networkConnected = connected,
      deviceModel = model,
      androidVersion = Build.VERSION.RELEASE ?: "15",
      securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Build.VERSION.SECURITY_PATCH
      } else {
        "2026-12-01"
      },
      cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(4)
    )
  }

  fun toggleFlashlight(turnOn: Boolean): Boolean {
    return try {
      val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
      val cameraId = cm.cameraIdList.firstOrNull { id ->
        cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
      } ?: return false
      cm.setTorchMode(cameraId, turnOn)
      true
    } catch (_: Exception) {
      false
    }
  }
}
