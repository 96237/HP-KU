package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.VirtualAppId
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_permissions")
data class VirtualAppPermissionEntity(
  @PrimaryKey val appId: String,
  val allowNetwork: Boolean = true,
  val allowLocation: Boolean = false,
  val allowCamera: Boolean = false,
  val allowClipboard: Boolean = false,
  val allowBackground: Boolean = false,
  val requirePinToOpen: Boolean = false
)

@Entity(tableName = "secure_notes")
data class SecureNoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val content: String,
  val isLocked: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "virtual_files")
data class VirtualFileEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val parentPath: String,
  val name: String,
  val isDirectory: Boolean = false,
  val content: String = "",
  val permissions: String = "rw-r--r--",
  val sizeBytes: Int = 0,
  val modifiedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_logs")
data class SecurityLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val timestamp: Long = System.currentTimeMillis(),
  val category: String,
  val title: String,
  val detail: String,
  val severity: String // INFO, WARN, BLOCKED
)

@Dao
interface AetherDao {
  @Query("SELECT * FROM app_permissions")
  fun observeAppPermissions(): Flow<List<VirtualAppPermissionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAppPermission(entity: VirtualAppPermissionEntity)

  @Query("SELECT COUNT(*) FROM app_permissions")
  suspend fun countAppPermissions(): Int

  @Query("SELECT * FROM secure_notes ORDER BY updatedAt DESC")
  fun observeNotes(): Flow<List<SecureNoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertNote(note: SecureNoteEntity)

  @Query("DELETE FROM secure_notes WHERE id = :id")
  suspend fun deleteNote(id: Long)

  @Query("SELECT * FROM virtual_files WHERE parentPath = :path ORDER BY isDirectory DESC, name ASC")
  fun observeFilesInPath(path: String): Flow<List<VirtualFileEntity>>

  @Query("SELECT * FROM virtual_files WHERE parentPath = :path ORDER BY isDirectory DESC, name ASC")
  suspend fun getFilesInPath(path: String): List<VirtualFileEntity>

  @Query("SELECT * FROM virtual_files WHERE parentPath = :path AND name = :name LIMIT 1")
  suspend fun findFile(path: String, name: String): VirtualFileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFile(file: VirtualFileEntity)

  @Query("DELETE FROM virtual_files WHERE id = :id")
  suspend fun deleteFile(id: Long)

  @Query("SELECT COUNT(*) FROM virtual_files")
  suspend fun countFiles(): Int

  @Query("SELECT * FROM security_logs ORDER BY timestamp DESC LIMIT 80")
  fun observeSecurityLogs(): Flow<List<SecurityLogEntity>>

  @Insert
  suspend fun insertSecurityLog(log: SecurityLogEntity)

  @Query("DELETE FROM security_logs")
  suspend fun clearSecurityLogs()
}

@Database(
  entities = [
    VirtualAppPermissionEntity::class,
    SecureNoteEntity::class,
    VirtualFileEntity::class,
    SecurityLogEntity::class
  ],
  version = 1,
  exportSchema = false
)
abstract class AetherDatabase : RoomDatabase() {
  abstract fun dao(): AetherDao

  companion object {
    @Volatile private var INSTANCE: AetherDatabase? = null

    fun getInstance(context: Context): AetherDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AetherDatabase::class.java,
          "aether_os.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}

class AetherDataRepository(private val dao: AetherDao) {
  val appPermissions: Flow<List<VirtualAppPermissionEntity>> = dao.observeAppPermissions()
  val notes: Flow<List<SecureNoteEntity>> = dao.observeNotes()
  val securityLogs: Flow<List<SecurityLogEntity>> = dao.observeSecurityLogs()

  fun filesInPath(path: String): Flow<List<VirtualFileEntity>> = dao.observeFilesInPath(path)

  suspend fun getFilesInPathOnce(path: String): List<VirtualFileEntity> = dao.getFilesInPath(path)

  suspend fun findFile(path: String, name: String): VirtualFileEntity? = dao.findFile(path, name)

  suspend fun seedInitialSystemIfNeeded() {
    if (dao.countAppPermissions() == 0) {
      VirtualAppId.entries.forEach { app ->
        dao.upsertAppPermission(
          VirtualAppPermissionEntity(
            appId = app.name,
            allowNetwork = app == VirtualAppId.TERMINAL || app == VirtualAppId.MONITOR,
            allowLocation = false,
            allowCamera = false,
            allowClipboard = app == VirtualAppId.NOTES || app == VirtualAppId.TERMINAL,
            allowBackground = app.isSystemApp,
            requirePinToOpen = app == VirtualAppId.SECURITY
          )
        )
      }
    }

    if (dao.countFiles() == 0) {
      val systemProps = """
        ro.aether.version=2.4-Hardened
        ro.aether.kernel=6.6.32-aether-lts
        ro.aether.selinux=enforcing
        ro.aether.verified_boot=green
        persist.sys.zram.gb=4
      """.trimIndent()
      val secPolicy = """
        # AetherOS Sandbox Policy v2
        sandbox.clipboard_isolation=true
        sandbox.net_firewall=strict
        boot.flag_secure=true
        fs.system_readonly=true
      """.trimIndent()
      val welcomeTxt = """
        Selamat datang di AetherOS!
        Sistem operasi pribadi Anda berjalan di dalam lingkungan terenkripsi dan terisolasi.
        Gunakan Pengaturan untuk mengubah tema, font, DPI, dan profil kernel.
        Gunakan Keamanan untuk mengatur PIN SHA-256, izin aplikasi, dan audit sistem.
      """.trimIndent()
      val vaultInfo = """
        Vault Status: SEALED
        Key Derivation: SHA-256 + 128-bit CSPRNG Salt
        Screenshot Guard: FLAG_SECURE Ready
      """.trimIndent()

      val seedFiles = listOf(
        VirtualFileEntity(
          parentPath = "/system",
          name = "build.prop",
          isDirectory = false,
          content = systemProps,
          permissions = "r--r--r--",
          sizeBytes = systemProps.length
        ),
        VirtualFileEntity(
          parentPath = "/system",
          name = "sec_policy.conf",
          isDirectory = false,
          content = secPolicy,
          permissions = "r--r-----",
          sizeBytes = secPolicy.length
        ),
        VirtualFileEntity(
          parentPath = "/data/vault",
          name = "vault_manifest.key",
          isDirectory = false,
          content = vaultInfo,
          permissions = "rw-------",
          sizeBytes = vaultInfo.length
        ),
        VirtualFileEntity(
          parentPath = "/sdcard/Documents",
          name = "selamat_datang.txt",
          isDirectory = false,
          content = welcomeTxt,
          permissions = "rw-rw----",
          sizeBytes = welcomeTxt.length
        )
      )
      seedFiles.forEach { dao.upsertFile(it) }

      dao.upsertNote(
        SecureNoteEntity(
          title = "Panduan Cepat AetherOS",
          content = "Ketuk Status Bar di atas untuk membuka Pusat Kontrol (Quick Settings & Notifikasi).\n\nAktifkan PIN di aplikasi Keamanan untuk mengunci layar & melindungi catatan sensitif.",
          isLocked = false
        )
      )
      dao.upsertNote(
        SecureNoteEntity(
          title = "Kunci Cadangan Sistem",
          content = "ID Node: AETHER-SEC-01\nStatus Enkripsi: Aktif\nCatatan ini dilindungi oleh Brankas Keamanan.",
          isLocked = true
        )
      )
      dao.insertSecurityLog(
        SecurityLogEntity(
          category = "KERNEL",
          title = "Verified Boot Selesai",
          detail = "Integritas partisi /system tervalidasi. SELinux mode: Enforcing.",
          severity = "INFO"
        )
      )
      dao.insertSecurityLog(
        SecurityLogEntity(
          category = "FIREWALL",
          title = "Firewall & Sandbox Aktif",
          detail = "Isolasi clipboard dan kontrol izin per-aplikasi dijalankan.",
          severity = "INFO"
        )
      )
    }
  }

  suspend fun updateAppPermission(entity: VirtualAppPermissionEntity) = dao.upsertAppPermission(entity)

  suspend fun saveNote(note: SecureNoteEntity) = dao.upsertNote(note)
  suspend fun deleteNote(id: Long) = dao.deleteNote(id)

  suspend fun saveFile(file: VirtualFileEntity) = dao.upsertFile(file)
  suspend fun deleteFile(id: Long) = dao.deleteFile(id)

  suspend fun logSecurity(category: String, title: String, detail: String, severity: String = "INFO") {
    dao.insertSecurityLog(
      SecurityLogEntity(
        category = category,
        title = title,
        detail = detail,
        severity = severity
      )
    )
  }

  suspend fun clearLogs() = dao.clearSecurityLogs()
}
