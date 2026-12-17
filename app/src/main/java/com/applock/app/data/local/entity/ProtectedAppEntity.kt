package com.applock.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "protected_apps")
data class ProtectedAppEntity(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val isProtected: Boolean,
    val dateAdded: Long,
    val category: String
)
