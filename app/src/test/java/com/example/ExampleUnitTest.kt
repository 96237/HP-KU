package com.example

import com.example.data.SecurityCrypto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun securityCrypto_pinHashAndVerify_isDeterministicAndSalted() {
    val salt1 = SecurityCrypto.generateSaltHex()
    val salt2 = SecurityCrypto.generateSaltHex()
    assertNotEquals(salt1, salt2)
    assertEquals(32, salt1.length)

    val hash1 = SecurityCrypto.hashPin("2468", salt1)
    val hash2 = SecurityCrypto.hashPin("2468", salt2)
    assertNotEquals(hash1, hash2)

    assertTrue(SecurityCrypto.verifyPin("2468", salt1, hash1))
    assertFalse(SecurityCrypto.verifyPin("1357", salt1, hash1))
    assertFalse(SecurityCrypto.verifyPin("2468", "", hash1))
  }
}
