package com.applock.app.data.repository

import com.applock.app.data.local.dao.SecurityDao
import com.applock.app.data.local.entity.SecuritySettingsEntity
import com.applock.app.data.security.SecurityUtils
import kotlinx.coroutines.flow.Flow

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
}
