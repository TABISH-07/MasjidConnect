package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MasjidDao {

    // Mosques
    @Query("SELECT * FROM mosques WHERE active = 1 ORDER BY name ASC")
    fun observeActiveMosques(): Flow<List<MosqueEntity>>

    @Query("SELECT * FROM mosques ORDER BY name ASC")
    fun observeAllMosques(): Flow<List<MosqueEntity>>

    @Query("SELECT * FROM mosques WHERE id = :id LIMIT 1")
    fun observeMosqueById(id: String): Flow<MosqueEntity?>

    @Query("SELECT * FROM mosques WHERE id = :id LIMIT 1")
    suspend fun getMosqueById(id: String): MosqueEntity?

    @Query("SELECT * FROM mosques WHERE active = 1 ORDER BY name ASC")
    suspend fun getActiveMosquesOnce(): List<MosqueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMosques(mosques: List<MosqueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMosque(mosque: MosqueEntity)

    @Query("DELETE FROM mosques WHERE id = :id")
    suspend fun deleteMosqueById(id: String)

    // Pending Admin Timing Updates
    @Query("SELECT * FROM pending_timing_updates ORDER BY localUpdatedAtMillis DESC")
    fun observePendingUpdates(): Flow<List<PendingTimingUpdateEntity>>

    @Query("SELECT * FROM pending_timing_updates WHERE mosqueId = :mosqueId LIMIT 1")
    fun observePendingUpdateForMosque(mosqueId: String): Flow<PendingTimingUpdateEntity?>

    @Query("SELECT * FROM pending_timing_updates WHERE syncStatus IN ('PENDING_SYNC', 'FAILED')")
    suspend fun getSyncablePendingUpdates(): List<PendingTimingUpdateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPendingUpdate(update: PendingTimingUpdateEntity)

    @Query("DELETE FROM pending_timing_updates WHERE mosqueId = :mosqueId")
    suspend fun deletePendingUpdate(mosqueId: String)

    // Duas
    @Query("SELECT * FROM duas ORDER BY category ASC, titleEn ASC")
    fun observeAllDuas(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas")
    suspend fun getAllDuasOnce(): List<DuaEntity>

    @Query("SELECT COUNT(*) FROM duas")
    suspend fun getDuaCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuas(duas: List<DuaEntity>)

    @Query("UPDATE duas SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setDuaFavorite(id: String, isFavorite: Boolean)

    // Deen Essentials
    @Query("SELECT * FROM deen_topics ORDER BY category ASC, orderIndex ASC")
    fun observeAllDeenTopics(): Flow<List<DeenTopicEntity>>

    @Query("SELECT * FROM deen_topics WHERE category = :category ORDER BY orderIndex ASC")
    fun observeDeenTopicsByCategory(category: String): Flow<List<DeenTopicEntity>>

    @Query("SELECT * FROM deen_topics ORDER BY category ASC, orderIndex ASC")
    suspend fun getAllDeenTopicsOnce(): List<DeenTopicEntity>

    @Query("SELECT COUNT(*) FROM deen_topics")
    suspend fun getDeenTopicCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeenTopics(topics: List<DeenTopicEntity>)

    // Digital Zikr
    @Query("SELECT * FROM zikr_items ORDER BY sortOrder ASC, titleEn ASC")
    fun observeZikrItems(): Flow<List<ZikrItemEntity>>

    @Query("SELECT * FROM zikr_items WHERE id = :id LIMIT 1")
    suspend fun getZikrItemById(id: String): ZikrItemEntity?

    @Query("SELECT COUNT(*) FROM zikr_items")
    suspend fun getZikrItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikrItems(items: List<ZikrItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertZikrItem(item: ZikrItemEntity)

    @Query("DELETE FROM zikr_items WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomZikr(id: String)

    // Zikr History
    @Query("SELECT * FROM zikr_history ORDER BY timestampMillis DESC LIMIT 100")
    fun observeZikrHistory(): Flow<List<ZikrHistoryEntity>>

    @Query("SELECT COALESCE(SUM(countAdded), 0) FROM zikr_history WHERE dateKey = :dateKey")
    fun observeTodayZikrTotal(dateKey: String): Flow<Int>

    @Insert
    suspend fun insertZikrHistory(entry: ZikrHistoryEntity)
}
