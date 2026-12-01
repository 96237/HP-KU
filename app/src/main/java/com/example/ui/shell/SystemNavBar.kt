package com.example.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.NavMode

@Composable
fun SystemNavBar(
  navMode: NavMode,
  overDarkWallpaper: Boolean,
  onBack: () -> Unit,
  onHome: () -> Unit,
  onRecents: () -> Unit,
  modifier: Modifier = Modifier
) {
  val fg = if (overDarkWallpaper) Color.White else MaterialTheme.colorScheme.onSurface
  val bg = if (overDarkWallpaper) {
    Color.Black.copy(alpha = 0.32f)
  } else {
    MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(bg)
      .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    if (navMode == NavMode.GESTURE) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("nav_gesture_back")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Kembali",
            tint = fg.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp)
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onHome)
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .testTag("nav_gesture_home")
        ) {
          Box(
            modifier = Modifier
              .width(108.dp)
              .height(4.5.dp)
              .clip(RoundedCornerShape(50))
              .background(fg.copy(alpha = 0.85f))
          )
        }

        IconButton(
          onClick = onRecents,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("nav_gesture_recents")
        ) {
          Icon(
            imageVector = Icons.Rounded.ViewCarousel,
            contentDescription = "Aplikasi Terbaru",
            tint = fg.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp)
          )
        }
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 32.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("nav_btn_back")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Tombol Kembali",
            tint = fg,
            modifier = Modifier.size(22.dp)
          )
        }
        IconButton(
          onClick = onHome,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("nav_btn_home")
        ) {
          Icon(
            imageVector = Icons.Rounded.Home,
            contentDescription = "Tombol Beranda",
            tint = fg,
            modifier = Modifier.size(24.dp)
          )
        }
        IconButton(
          onClick = onRecents,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("nav_btn_recents")
        ) {
          Icon(
            imageVector = Icons.Rounded.Circle,
            contentDescription = "Tombol Terbaru",
            tint = fg.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}
