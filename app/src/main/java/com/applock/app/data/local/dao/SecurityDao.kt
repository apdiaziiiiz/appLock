package com.applock.app.data.local.dao

import androidx.room.*
import com.applock.app.data.local.entity.SecuritySettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityDao {
    @Query("SELECT * FROM security_settings WHERE id = 1")
    fun getSecuritySettings(): Flow<SecuritySettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSecuritySettings(settings: SecuritySettingsEntity)
}
