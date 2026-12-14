 package com.linkforwarder.domain

/** Redes soportadas. El prefijo es FIJO (no editable por el usuario). */
enum class Network(val label: String, val prefix: String, val domains: Set<String>) {
    FACEBOOK(
        "Facebook", ".fb",
        setOf("facebook.com", "www.facebook.com", "m.facebook.com", "web.facebook.com", "fb.watch", "fb.gg")
    ),
    INSTAGRAM(
        "Instagram", ".ig",
        setOf("instagram.com", "www.instagram.com", "instagr.am")
    ),
    TIKTOK(
        "TikTok", ".tiktok",
        setOf("tiktok.com", "www.tiktok.com", "vm.tiktok.com", "vt.tiktok.com")
    ),
    TWITTER(
        "X/Twitter", ".twitter",
        setOf("x.com", "www.x.com", "twitter.com", "www.twitter.com", "t.co")
    ),
    YOUTUBE(
        "YouTube", ".ytmp3",
        setOf("youtube.com", "www.youtube.com", "m.youtube.com", "youtu.be", "music.youtube.com")
    ),
    MEDIAFIRE(
        "MediaFire", ".mediafire",
        setOf("mediafire.com", "www.mediafire.com")
    );

    companion object {
        fun fromHost(host: String?): Network? {
            if (host.isNullOrBlank()) return null
            val h = host.lowercase()
            return values().firstOrNull { h in it.domains }
        }

        fun fromLabel(label: String): Network? = values().firstOrNull { it.label == label }
    }
}
