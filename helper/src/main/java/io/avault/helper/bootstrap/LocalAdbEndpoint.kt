/*
 * AVault Helper
 * Licensed under the GNU General Public License v3 or later.
 */
package io.avault.helper.bootstrap

import java.net.InetAddress
import java.net.NetworkInterface

private val ipv4 = Regex("""(?:[0-9]{1,3}\.){3}[0-9]{1,3}""")
private val ipv6 = Regex("""[a-fA-F0-9:.]+(?:%[a-zA-Z0-9_.-]+)?""")

private fun numericAddress(host: String): InetAddress? {
    // A colon or a complete decimal quad is mandatory. Never resolve an mDNS hostname.
    if (host.length !in 2..96) return null
    val literal = if (':' in host) {
        if (!ipv6.matches(host)) return null
        host.substringBefore('%')
    } else {
        if (!ipv4.matches(host) || host.split('.').any { it.toInt() > 255 || it.length > 1 && it[0] == '0' }) return null
        host
    }
    return runCatching { InetAddress.getByName(literal) }.getOrNull()
}

private fun thisPhoneAddresses(): List<InetAddress> = runCatching {
    NetworkInterface.getNetworkInterfaces()?.toList().orEmpty().flatMap { it.inetAddresses.toList() }
}.getOrDefault(emptyList())

/** mDNS is untrusted. Prefer the OS's numeric address (including its actual IPv6 scope). */
internal fun selectLocalEndpoint(
    endpoints: List<DiscoveredEndpoint>,
    interfaces: List<InetAddress> = thisPhoneAddresses(),
): DiscoveredEndpoint? {
    for (endpoint in endpoints) {
        if (endpoint.port !in 1..65535) continue
        val address = numericAddress(endpoint.host) ?: continue
        if (address.isAnyLocalAddress || address.isMulticastAddress) continue
        val local = if (address.isLoopbackAddress) address else interfaces.firstOrNull { it == address } ?: continue
        return DiscoveredEndpoint(local.hostAddress ?: continue, endpoint.port)
    }
    return null
}
