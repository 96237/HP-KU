package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom

object SecurityCrypto {
  private val secureRandom = SecureRandom()

  fun generateSaltHex(bytes: Int = 16): String {
    val buffer = ByteArray(bytes)
    secureRandom.nextBytes(buffer)
    return buffer.joinToString("") { "%02x".format(it) }
  }

  fun hashPin(pin: String, saltHex: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val input = "$saltHex:$pin:aetheros_v2".toByteArray(Charsets.UTF_8)
    val hashed = digest.digest(input)
    return hashed.joinToString("") { "%02x".format(it) }
  }

  fun verifyPin(pin: String, saltHex: String, expectedHash: String): Boolean {
    if (saltHex.isBlank() || expectedHash.isBlank()) return false
    val candidate = hashPin(pin, saltHex)
    return MessageDigest.isEqual(
      candidate.toByteArray(Charsets.UTF_8),
      expectedHash.toByteArray(Charsets.UTF_8)
    )
  }

  fun sha256Short(content: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val hashed = digest.digest(content.toByteArray(Charsets.UTF_8))
    return hashed.take(8).joinToString("") { "%02x".format(it) }
  }
}
