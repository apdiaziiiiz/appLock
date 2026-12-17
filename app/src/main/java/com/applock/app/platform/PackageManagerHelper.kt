package com.applock.app.platform

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.applock.app.domain.model.AppModel

object PackageManagerHelper {

    fun getInstalledApps(context: Context): List<AppModel> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = packageManager.queryIntentActivities(intent, 0)

        return resolveInfos.map { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            val appName = resolveInfo.loadLabel(packageManager).toString()
            val category = determineCategory(packageName)
            AppModel(
                packageName = packageName,
                appName = appName,
                isProtected = false,
                category = category
            )
        }.distinctBy { it.packageName }.sortedBy { it.appName }
    }

    private fun determineCategory(packageName: String): String {
        return when {
            packageName.contains("social") || packageName.contains("whatsapp") || packageName.contains("instagram") || packageName.contains("telegram") -> "Social"
            packageName.contains("mail") || packageName.contains("messaging") || packageName.contains("messages") -> "Productivity"
            packageName.contains("photo") || packageName.contains("gallery") || packageName.contains("music") || packageName.contains("video") -> "Media"
            else -> "General"
        }
    }
}
