package io.github.davekingdoms.pixelcontrols.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnabledServicesTest {
    private val other = "com.example.other/com.example.other.TouchService"
    private val ours = "com.example.app/com.example.app.service.KeyService"

    private fun EnabledServices.hasOurs() =
        contains("com.example.app", "com.example.app.service.KeyService")

    @Test
    fun `finds the service in the full and in the short form`() {
        assertTrue(EnabledServices("$other:$ours").hasOurs())
        assertTrue(EnabledServices("com.example.app/.service.KeyService:$other").hasOurs())
    }

    @Test
    fun `an empty list or another service is not ours`() {
        assertFalse(EnabledServices(null).hasOurs())
        assertFalse(EnabledServices("").hasOurs())
        assertFalse(EnabledServices(other).hasOurs())
        assertFalse(EnabledServices("${ours}Two").hasOurs())
    }

    @Test
    fun `turning ours on keeps the others`() {
        val service = "com.example.app.service.KeyService"
        assertEquals(ours, EnabledServices(null).plus("com.example.app", service))
        assertEquals("$other:$ours", EnabledServices(other).plus("com.example.app", service))
        assertEquals("$ours:$other", EnabledServices("$ours:$other").plus("com.example.app", service))
    }
}
