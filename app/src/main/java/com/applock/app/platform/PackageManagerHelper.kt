package com.applock.app.platform

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.text.TextUtils
import android.util.LruCache
import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.applock.app.domain.model.AppModel

object PackageManagerHelper {

    private val iconCache = LruCache<String, ImageBitmap>(120)

    fun getInstalledApps(context: Context): List<AppModel> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = packageManager.queryIntentActivities(intent, 0)
        val selfPackage = context.packageName

        return resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != selfPackage }
            .map { resolveInfo ->
                val packageName = resolveInfo.activityInfo.packageName
                val appName = resolveInfo.loadLabel(packageManager).toString()
                val category = determineCategory(packageName)
                AppModel(
                    packageName = packageName,
                    appName = appName,
                    isProtected = false,
                    category = category
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
            .toList()
    }

    fun getAppIconBitmap(context: Context, packageName: String): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        return try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bitmap = drawableToBitmap(drawable, 96)
            val imageBitmap = bitmap.asImageBitmap()
            iconCache.put(packageName, imageBitmap)
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    fun getAppLabel(context: Context, packageName: String): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            packageName
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    fun isOverlayPermissionGranted(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val expectedComponent = ComponentName(context, AppLockAccessibilityService::class.java)
        val enabledServices = am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        if (enabledServices?.any {
                it.resolveInfo?.serviceInfo?.let { si ->
                    si.packageName == expectedComponent.packageName && si.name == expectedComponent.className
                } == true
            } == true
        ) {
            return true
        }

        val enabledSetting = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledSetting)
        val flattened = expectedComponent.flattenToString()
        val shortFlattened = expectedComponent.flattenToShortString()
        while (splitter.hasNext()) {
            val service = splitter.next()
            if (service.equals(flattened, ignoreCase = true) ||
                service.equals(shortFlattened, ignoreCase = true)
            ) {
                return true
            }
        }
        return false
    }

    private fun determineCategory(packageName: String): String {
        val lower = packageName.lowercase()
        return when {
            lower.contains("whatsapp") || lower.contains("telegram") || lower.contains("messenger") ||
                lower.contains("discord") || lower.contains("signal") || lower.contains("chat") -> "Messaging"
            lower.contains("instagram") || lower.contains("facebook") || lower.contains("twitter") ||
                lower.contains("tiktok") || lower.contains("snapchat") || lower.contains("reddit") -> "Social"
            lower.contains("bank") || lower.contains("wallet") || lower.contains("pay") ||
                lower.contains("finance") || lower.contains("paypal") -> "Finance"
            lower.contains("photo") || lower.contains("gallery") || lower.contains("music") ||
                lower.contains("spotify") || lower.contains("youtube") || lower.contains("video") -> "Media"
            lower.contains("mail") || lower.contains("gmail") || lower.contains("outlook") ||
                lower.contains("notes") || lower.contains("docs") -> "Productivity"
            else -> "Application"
        }
    }
}
