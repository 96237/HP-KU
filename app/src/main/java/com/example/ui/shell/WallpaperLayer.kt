package com.example.ui.shell

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OsSettingsState
import com.example.data.WallpaperPreset

@Composable
fun WallpaperLayer(
  settings: OsSettingsState,
  extraDim: Float = 0f,
  modifier: Modifier = Modifier
) {
  val blurModifier = if (settings.wallpaperBlur > 0.5f) {
    Modifier.blur(settings.wallpaperBlur.dp)
  } else {
    Modifier
  }

  Box(modifier = modifier.fillMaxSize()) {
    val customUri = settings.customWallpaperUri
    if (settings.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO && !customUri.isNullOrBlank()) {
      AsyncImage(
        model = Uri.parse(customUri),
        contentDescription = "Wallpaper kustom perangkat",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().then(blurModifier)
      )
    } else {
      val resId = when (settings.wallpaperPreset) {
        WallpaperPreset.OBSIDIAN -> R.drawable.img_wall_obsidian
        WallpaperPreset.AURORA -> R.drawable.img_wall_aurora
        WallpaperPreset.CYBER_DUNE -> R.drawable.img_wall_cyber_dune
        WallpaperPreset.CUSTOM_PHOTO -> R.drawable.img_wall_obsidian
      }
      Image(
        painter = painterResource(id = resId),
        contentDescription = "Wallpaper sistem ${settings.wallpaperPreset.label}",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().then(blurModifier)
      )
    }

    val totalDim = (settings.wallpaperDim + extraDim).coerceIn(0.05f, 0.85f)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Black.copy(alpha = totalDim * 0.85f),
              Color.Black.copy(alpha = totalDim),
              Color.Black.copy(alpha = (totalDim + 0.15f).coerceAtMost(0.9f))
            )
          )
        )
    )
  }
}
