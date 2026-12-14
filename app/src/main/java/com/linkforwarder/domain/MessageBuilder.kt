package com.linkforwarder.domain

object MessageBuilder {
    /** Formato: [textoPersonalizado + espacio]<prefijo><espacio><link_limpio> */
    fun build(customText: String, network: Network, link: String): String =
        listOfNotNull(
            customText.trim().takeIf { it.isNotEmpty() },
            network.prefix,
            link
        ).joinToString(" ")
}
