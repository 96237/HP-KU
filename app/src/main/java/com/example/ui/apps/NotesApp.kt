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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SecureNoteEntity
import com.example.ui.theme.SecurityVerified

@Composable
fun NotesAppScreen(
  notes: List<SecureNoteEntity>,
  pinEnabled: Boolean,
  unlockedNoteId: Long?,
  onRequestOpenNote: (SecureNoteEntity, (SecureNoteEntity) -> Unit) -> Unit,
  onSaveNote: (Long, String, String, Boolean) -> Unit,
  onDeleteNote: (Long) -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  var editingNote by remember { mutableStateOf<SecureNoteEntity?>(null) }
  var isCreating by remember { mutableStateOf(false) }

  LaunchedEffect(unlockedNoteId) {
    if (unlockedNoteId != null) {
      val match = notes.firstOrNull { it.id == unlockedNoteId }
      if (match != null) {
        editingNote = match
        isCreating = false
      }
    }
  }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingNote = SecureNoteEntity(title = "", content = "", isLocked = false)
          isCreating = true
        },
        modifier = Modifier.testTag("notes_add_fab")
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Tambah catatan baru")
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("notes_back_btn")
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
          }
          Spacer(Modifier.width(4.dp))
          Column {
            Text("Catatan Aman", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
              text = if (pinEnabled) "Catatan terkunci dilindungi PIN SHA-256" else "Aktifkan PIN di Keamanan untuk mengunci catatan",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        if (notes.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(Icons.Rounded.NoteAlt, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))
            Text("Belum ada catatan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Ketuk + untuk membuat catatan baru yang aman.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(notes, key = { it.id }) { note ->
              val hidden = note.isLocked && pinEnabled && unlockedNoteId != note.id
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    onRequestOpenNote(note) { unlocked ->
                      editingNote = unlocked
                      isCreating = false
                    }
                  }
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = if (note.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = null,
                    tint = if (note.isLocked) SecurityVerified else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(note.title, fontWeight = FontWeight.Bold)
                    Text(
                      text = if (hidden) "•••••••••• (Ketuk & masukkan PIN untuk membuka)" else note.content,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  IconButton(
                    onClick = { onDeleteNote(note.id) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                  ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus catatan")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  editingNote?.let { target ->
    var title by remember(target.id, isCreating) { mutableStateOf(target.title) }
    var content by remember(target.id, isCreating) { mutableStateOf(target.content) }
    var locked by remember(target.id, isCreating) { mutableStateOf(target.isLocked) }

    AlertDialog(
      onDismissRequest = { editingNote = null },
      title = { Text(if (isCreating) "Catatan Baru" else "Edit Catatan") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Judul") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Isi catatan") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Kunci dengan PIN", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = locked, onCheckedChange = { locked = it })
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveNote(if (isCreating) 0L else target.id, title, content, locked)
            editingNote = null
          }
        ) { Text("Simpan") }
      },
      dismissButton = {
        TextButton(onClick = { editingNote = null }) { Text("Batal") }
      }
    )
  }
}
