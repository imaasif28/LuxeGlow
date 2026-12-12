package com.example.luxeglow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.luxeglow.data.local.entity.RestockAlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RestockAlertDao {
    @Query("SELECT * FROM restock_alerts ORDER BY isAcknowledged ASC, createdAtMillis DESC")
    fun observeAll(): Flow<List<RestockAlertEntity>>

    @Query("SELECT COUNT(*) FROM restock_alerts WHERE isAcknowledged = 0")
    fun observeUnacknowledgedCount(): Flow<Int>

    @Query("SELECT * FROM restock_alerts WHERE productId = :productId LIMIT 1")
    suspend fun getByProductId(productId: String): RestockAlertEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alert: RestockAlertEntity)

    @Query("DELETE FROM restock_alerts WHERE productId = :productId")
    suspend fun deleteByProductId(productId: String)

    @Query("UPDATE restock_alerts SET isAcknowledged = 1 WHERE id = :alertId")
    suspend fun acknowledge(alertId: String)
}
