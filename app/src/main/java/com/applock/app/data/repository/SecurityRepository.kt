package com.applock.app.data.repository

import com.applock.app.data.local.dao.SecurityDao
import com.applock.app.data.local.entity.SecuritySettingsEntity
import com.applock.app.data.security.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class SecurityRepository(private val dao: SecurityDao) {

    val securitySettings: Flow<SecuritySettingsEntity?> = dao.getSecuritySettings()

    suspend fun savePin(pin: String, isBiometricEnabled: Boolean, lockTimeout: Long) {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPin(pin, salt)
        val entity = SecuritySettingsEntity(
            id = 1,
            pinHash = hash,
            pinSalt = salt,
            isBiometricEnabled = isBiometricEnabled,
            lockTimeout = lockTimeout
        )
        dao.saveSecuritySettings(entity)
    }

    suspend fun verifyPin(inputPin: String, entity: SecuritySettingsEntity): Boolean {
        return SecurityUtils.verifyPin(inputPin, entity.pinHash, entity.pinSalt)
    }

    suspend fun updateBiometricEnabled(enabled: Boolean) {
        val current = dao.getSecuritySettings().firstOrNull() ?: return
        dao.saveSecuritySettings(current.copy(isBiometricEnabled = enabled))
    }

    suspend fun changePin(oldPin: String, newPin: String, currentSettings: SecuritySettingsEntity?): Boolean {
        if (currentSettings != null) {
            val isValid = verifyPin(oldPin, currentSettings)
            if (!isValid) return false
        }
        savePin(newPin, currentSettings?.isBiometricEnabled ?: true, currentSettings?.lockTimeout ?: 0L)
        return true
    }
}
