 package com.linkforwarder.domain

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

object WhatsApp {
    const val PKG = "com.whatsapp"
    const val PKG_BUSINESS = "com.whatsapp.w4b"
    val ALL = listOf(PKG, PKG_BUSINESS)

    fun label(pkg: String) = if (pkg == PKG_BUSINESS) "WhatsApp Business" else "WhatsApp"

    fun isInstalled(context: Context, pkg: String): Boolean = try {
        context.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    fun installed(context: Context): List<String> = ALL.filter { isInstalled(context, it) }

    /** Intent.ACTION_SEND dirigido directamente a WhatsApp / WA Business. */
    fun shareIntent(pkg: String, text: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage(pkg)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
}
