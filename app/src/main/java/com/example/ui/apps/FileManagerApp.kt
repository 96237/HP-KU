package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SecurityCrypto
import com.example.data.local.VirtualFileEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SecurityVerified
import com.example.ui.theme.SecurityWarning

@Composable
fun FileManagerAppScreen(
  currentPath: String,
  files: List<VirtualFileEntity>,
  devMountRw: Boolean,
  onSelectPath: (String) -> Unit,
  onCreateFile: (String, String) -> Unit,
  onDeleteFile: (VirtualFileEntity) -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  val partitions = listOf("/sdcard/Documents", "/data/vault", "/system")
  var inspectingFile by remember { mutableStateOf<VirtualFileEntity?>(null) }
  var showNewFileDialog by remember { mutableStateOf(false) }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showNewFileDialog = true },
        modifier = Modifier.testTag("files_create_fab")
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Buat berkas baru")
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("files_back_btn")
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
          }
          Spacer(Modifier.width(4.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("Manajer Berkas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
              text = if (currentPath == "/system" && !devMountRw) "Partisi /system • Read-Only Terlindung" else "Partisi $currentPath • Read-Write",
              style = MaterialTheme.typography.labelSmall,
              color = if (currentPath == "/system" && !devMountRw) SecurityWarning else SecurityVerified
            )
          }
        }

        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(partitions) { path ->
            FilterChip(
              selected = currentPath == path,
              onClick = { onSelectPath(path) },
              label = { Text(path, fontFamily = JetBrainsMonoFontFamily) },
              leadingIcon = {
                Icon(
                  if (path == "/system") Icons.Rounded.Lock else Icons.Rounded.Folder,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
              }
            )
          }
        }

        if (files.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))
            Text("Direktori kosong", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Ketuk + untuk membuat berkas baru di $currentPath", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(files, key = { it.id }) { file ->
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().clickable { inspectingFile = file }
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                  )
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(file.name, fontWeight = FontWeight.SemiBold)
                    Text(
                      text = "${file.permissions} • ${file.sizeBytes} B • SHA ${SecurityCrypto.sha256Short(file.content)}",
                      style = MaterialTheme.typography.labelSmall,
                      fontFamily = JetBrainsMonoFontFamily,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  IconButton(
                    onClick = { onDeleteFile(file) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                  ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${file.name}")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  inspectingFile?.let { file ->
    AlertDialog(
      onDismissRequest = { inspectingFile = null },
      title = { Text(file.name) },
      text = {
        Column {
          Text(
            text = "Path: ${file.parentPath}/${file.name}\nIzin: ${file.permissions}",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFontFamily,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = file.content.ifBlank { "(berkas kosong)" },
            style = MaterialTheme.typography.bodySmall,
            fontFamily = JetBrainsMonoFontFamily
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { inspectingFile = null }) { Text("Tutup") }
      }
    )
  }

  if (showNewFileDialog) {
    var name by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showNewFileDialog = false },
      title = { Text("Buat Berkas Baru") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama berkas (cth: catatan.txt)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Isi berkas") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (name.isNotBlank()) {
              onCreateFile(name, content)
              showNewFileDialog = false
            }
          }
        ) { Text("Simpan") }
      },
      dismissButton = {
        TextButton(onClick = { showNewFileDialog = false }) { Text("Batal") }
      }
    )
  }
}
