package com.applock.app.platform

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.applock.app.LockActivity
import com.applock.app.data.local.AppDatabase
import com.applock.app.data.local.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class AppLockAccessibilityService : AccessibilityService() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
        @Volatile
        var currentUnlockedPackage: String? = null
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return

        if (packageName == applicationContext.packageName ||
            packageName == "com.android.systemui" ||
            packageName.contains("inputmethod")
        ) {
            return
        }

        serviceScope.launch {
            val prefs = PreferencesManager(applicationContext)
            val protectionEnabled = prefs.protectionEnabled.first()
            if (!protectionEnabled) return@launch

            val db = AppDatabase.getDatabase(applicationContext)
            val hasPin = db.securityDao().getSecuritySettings().firstOrNull() != null
            if (!hasPin) return@launch

            val lockedApps = db.protectedAppDao().getLockedApps().first()
            val isProtected = lockedApps.any { it.packageName == packageName }

            if (!isProtected) {
                // User switched to an unlocked app or launcher; require lock next time
                currentUnlockedPackage = null
                return@launch
            }

            if (currentUnlockedPackage != packageName) {
                val lockIntent = Intent(applicationContext, LockActivity::class.java).apply {
                    putExtra(LockActivity.EXTRA_TARGET_PACKAGE, packageName)
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                }
                applicationContext.startActivity(lockIntent)
            }
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }
}
