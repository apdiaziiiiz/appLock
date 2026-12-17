package com.applock.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "security_settings")
data class SecuritySettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val pinHash: String,
    val pinSalt: String,
    val isBiometricEnabled: Boolean,
    val lockTimeout: Long
)
