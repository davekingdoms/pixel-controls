package io.github.davekingdoms.pixelcontrols.service

import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceStatusTest {
    @Test
    fun `a connected service is active whatever the setting says`() {
        // The setting may be read just before the system updates it.
        assertEquals(ServiceStatus.ACTIVE, ServiceStatus.of(true, true, false))
        assertEquals(ServiceStatus.ACTIVE, ServiceStatus.of(false, true, true))
    }

    @Test
    fun `a service turned on gets some time to connect`() {
        assertEquals(ServiceStatus.STARTING, ServiceStatus.of(true, false, false))
        assertEquals(ServiceStatus.STUCK, ServiceStatus.of(true, false, true))
    }

    @Test
    fun `a service turned off does not wait`() {
        assertEquals(ServiceStatus.DISABLED, ServiceStatus.of(false, false, true))
    }
}
