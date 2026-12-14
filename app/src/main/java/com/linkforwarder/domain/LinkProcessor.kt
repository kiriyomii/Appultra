package com.linkforwarder.domain

import java.security.MessageDigest

data class DetectedLink(
    val network: Network?,   // null = dominio no soportado
    val host: String?,
    val cleanUrl: String     // limpio solo si la red es soportada
)

object LinkProcessor {

    private val URL_REGEX = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)

    private val TRACKING_KEYS = setOf("fbclid", "igsh", "si", "t", "gclid", "mc_cid", "mc_eid")

    /** Devuelve null si el texto no contiene ningún http(s). */
    fun analyze(text: String): DetectedLink? {
        val raw = extractFirstUrl(text) ?: return null
        val host = hostOf(raw)
        val network = Network.fromHost(host)
        return DetectedLink(
            network = network,
            host = host,
            cleanUrl = if (network != null) clean(raw) else raw
        )
    }

    fun extractFirstUrl(text: String): String? =
        URL_REGEX.find(text)?.value?.trimEnd('.', ',', ')', ';', '!', '?')

    fun hostOf(url: String): String? =
        url.substringAfter("://", "")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringAfterLast('@')
            .substringBefore(':')
            .lowercase()
            .takeIf { it.isNotEmpty() }

    /**
     * Elimina SOLO los parámetros de tracking (fbclid, igsh, si, t, gclid, mc_cid, mc_eid y utm_*).
     * Preserva scheme, host, path, fragment y el resto de parámetros tal cual.
     */
    fun clean(url: String): String {
        val hashIdx = url.indexOf('#')
        val fragment = if (hashIdx >= 0) url.substring(hashIdx) else ""
        val noFragment = if (hashIdx >= 0) url.substring(0, hashIdx) else url

        val qIdx = noFragment.indexOf('?')
        if (qIdx < 0) return noFragment + fragment

        val base = noFragment.substring(0, qIdx)
        val kept = noFragment.substring(qIdx + 1)
            .split('&')
            .filter { it.isNotEmpty() && !isTracking(it.substringBefore('=')) }

        val query = if (kept.isEmpty()) "" else "?" + kept.joinToString("&")
        return base + query + fragment
    }

    private fun isTracking(key: String): Boolean {
        val k = key.lowercase()
        return k in TRACKING_KEYS || k.startsWith("utm_")
    }

    fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
