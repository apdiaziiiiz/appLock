package com.applock.app.domain.model

data class AppModel(
    val packageName: String,
    val appName: String,
    val iconResId: Int? = null,
    val isProtected: Boolean = false,
    val category: String = "General"
)
