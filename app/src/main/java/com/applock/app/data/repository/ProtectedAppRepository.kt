package com.applock.app.data.repository

import com.applock.app.data.local.dao.ProtectedAppDao
import com.applock.app.data.local.entity.ProtectedAppEntity
import com.applock.app.domain.model.AppModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProtectedAppRepository(private val dao: ProtectedAppDao) {

    val allProtectedApps: Flow<List<AppModel>> = dao.getAllProtectedApps().map { entities ->
        entities.map { entity ->
            AppModel(
                packageName = entity.packageName,
                appName = entity.appName,
                isProtected = entity.isProtected,
                category = entity.category
            )
        }
    }

    val lockedApps: Flow<List<AppModel>> = dao.getLockedApps().map { entities ->
        entities.map { entity ->
            AppModel(
                packageName = entity.packageName,
                appName = entity.appName,
                isProtected = entity.isProtected,
                category = entity.category
            )
        }
    }

    suspend fun insertOrUpdateApp(app: AppModel) {
        val entity = ProtectedAppEntity(
            packageName = app.packageName,
            appName = app.appName,
            isProtected = app.isProtected,
            dateAdded = System.currentTimeMillis(),
            category = app.category
        )
        dao.insertApp(entity)
    }

    suspend fun deleteApp(packageName: String) {
        dao.deleteApp(packageName)
    }
}
