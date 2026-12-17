package com.applock.app.platform

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.applock.app.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppLockAccessibilityService : AccessibilityService() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
        var currentUnlockedPackage: String? = null
        var onAppDetected: ((String) -> Unit)? = null
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            if (packageName == applicationContext.packageName) return

            serviceScope.launch {
                val db = AppDatabase.getDatabase(applicationContext)
                val lockedApps = db.protectedAppDao().getLockedApps().first()
                val isProtected = lockedApps.any { it.packageName == packageName }

                if (isProtected && currentUnlockedPackage != packageName) {
                    onAppDetected?.invoke(packageName)
                }
            }
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }
}
