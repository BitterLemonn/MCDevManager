package com.lemon.mcdevmanagermp.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import androidx.room.Upsert
import com.lemon.mcdevmanagermp.data.db.entity.EcoFeeRecordEntity
import kotlinx.coroutines.flow.Flow

data class EcoFeeRating(
    val dataMonth: String,
    val ecoFeeRate: Double?,
    val ecoFeeAmount: Double?,
    val needsReview: Boolean
)

@Dao
interface EcoFeeRecordDao {

    @Query("SELECT * FROM eco_fee_record WHERE accountKey = :accountKey AND dataMonth = :dataMonth LIMIT 1")
    suspend fun get(accountKey: String, dataMonth: String): EcoFeeRecordEntity?

    @Query("SELECT * FROM eco_fee_record WHERE accountKey = :accountKey AND ecoFeeRate IS NOT NULL ORDER BY dataMonth DESC")
    suspend fun getRatedByAccount(accountKey: String): List<EcoFeeRecordEntity>

    @RawQuery
    suspend fun getRatedHistory(query: RoomRawQuery): List<EcoFeeRating>

    @RawQuery(observedEntities = [EcoFeeRecordEntity::class])
    fun observeRatedHistory(query: RoomRawQuery): Flow<List<EcoFeeRating>>

    @Upsert
    suspend fun upsert(record: EcoFeeRecordEntity)
}
