package com.example

import com.example.security.SecurityVault
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun kdf_iterations_meet_owasp_minimum() {
        assertTrue(SecurityVault.PBKDF2_ITERATIONS >= 210_000)
    }

    @Test
    fun arithmetic_sanity_check() {
        assertEquals(4, 2 + 2)
    }
}
