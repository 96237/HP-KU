package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TerminalLine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SecurityCritical
import com.example.ui.theme.SecurityVerified

@Composable
fun TerminalAppScreen(
  lines: List<TerminalLine>,
  onExecute: (String) -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  var input by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(lines.size) {
    if (lines.isNotEmpty()) {
      listState.animateScrollToItem(lines.lastIndex)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF060911)),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF0C1220))
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("terminal_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = Color.White)
        }
        Spacer(Modifier.width(6.dp))
        Column {
          Text(
            text = "AetherShell TTY0",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "Sandbox Root Terminal",
            style = MaterialTheme.typography.labelSmall,
            color = SecurityVerified
          )
        }
      }

      LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val quickCmds = listOf("neofetch", "sysinfo", "secstatus", "ps", "ls", "help", "clear")
        items(quickCmds) { cmd ->
          AssistChip(
            onClick = { onExecute(cmd) },
            label = {
              Text(cmd, fontFamily = JetBrainsMonoFontFamily, color = Color(0xFFE2E8F0))
            }
          )
        }
      }

      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 8.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF0A0F1A))
      ) {
        items(lines) { line ->
          Text(
            text = line.text,
            style = TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.5.sp,
              lineHeight = 18.sp,
              color = when {
                line.isError -> SecurityCritical
                line.isCommand -> MaterialTheme.colorScheme.primary
                else -> Color(0xFFD1FAE5)
              }
            )
          )
        }
      }

      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = input,
          onValueChange = { input = it },
          placeholder = {
            Text("Masukkan perintah (cth: neofetch)...", fontFamily = JetBrainsMonoFontFamily, color = Color(0xFF64748B))
          },
          singleLine = true,
          textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, color = Color.White, fontSize = 14.sp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color(0xFF334155)
          ),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
          keyboardActions = KeyboardActions(
            onSend = {
              if (input.isNotBlank()) {
                onExecute(input)
                input = ""
              }
            }
          ),
          modifier = Modifier.weight(1f).testTag("terminal_input")
        )
        Spacer(Modifier.width(8.dp))
        IconButton(
          onClick = {
            if (input.isNotBlank()) {
              onExecute(input)
              input = ""
            }
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("terminal_send_btn")
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Send,
            contentDescription = "Jalankan perintah",
            tint = MaterialTheme.colorScheme.primary
          )
        }
      }
    }
  }
}
