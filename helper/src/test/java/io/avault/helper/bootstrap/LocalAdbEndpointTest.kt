package io.avault.helper.bootstrap

import java.net.InetAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalAdbEndpointTest {
    private val own = InetAddress.getByName("192.168.1.7")
    private val ipv6 = InetAddress.getByName("fe80::abc")
    private val local = listOf(own, ipv6)

    @Test fun skipsOtherPhonesAndNeverMixesHostAndPort() {
        val remote = DiscoveredEndpoint("192.168.1.55", 45001)
        val here = DiscoveredEndpoint("192.168.1.7", 45678)
        assertEquals(here, selectLocalEndpoint(listOf(remote, here), local))
        assertNull(selectLocalEndpoint(listOf(here), emptyList()))
    }

    @Test fun rejectsHostnamesUnspecifiedAndInvalidPorts() {
        for (host in listOf("example.com", "localhost", "0.0.0.0", "::", "127.1", "10.0.0.1", "192.168.001.007", "fe80::def%wlan0")) {
            assertNull(host, selectLocalEndpoint(listOf(DiscoveredEndpoint(host, 45001)), local))
        }
        for (port in listOf(0, -1, 65536)) {
            assertNull(selectLocalEndpoint(listOf(DiscoveredEndpoint("127.0.0.1", port)), local))
        }
    }

    @Test fun recognisesLoopbackAndUsesTheSystemIpv6Scope() {
        for (host in listOf("127.0.0.1", "::1", "fe80::abc%wlan0")) {
            val expected = InetAddress.getByName(host.substringBefore('%')).hostAddress
            assertEquals(expected, selectLocalEndpoint(listOf(DiscoveredEndpoint(host, 55023)), local)?.host)
        }
    }
}
