package com.example.data.repository

import com.example.data.local.DeenTopicEntity
import com.example.data.local.DuaEntity
import com.example.data.local.MasjidDao
import com.example.data.local.ZikrHistoryEntity
import com.example.data.local.ZikrItemEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class IslamicContentRepository(private val dao: MasjidDao) {

    // Duas
    fun observeAllDuas(): Flow<List<DuaEntity>> = dao.observeAllDuas()

    suspend fun toggleDuaFavorite(dua: DuaEntity) {
        dao.setDuaFavorite(dua.id, !dua.isFavorite)
    }

    // Deen Essentials
    fun observeAllDeenTopics(): Flow<List<DeenTopicEntity>> = dao.observeAllDeenTopics()

    fun observeDeenTopicsByCategory(category: String): Flow<List<DeenTopicEntity>> =
        dao.observeDeenTopicsByCategory(category)

    // Digital Zikr
    fun observeZikrItems(): Flow<List<ZikrItemEntity>> = dao.observeZikrItems()

    fun observeZikrHistory(): Flow<List<ZikrHistoryEntity>> = dao.observeZikrHistory()

    fun observeTodayZikrTotal(): Flow<Int> = dao.observeTodayZikrTotal(todayDateKey())

    /**
     * Increments the active Zikr counter and logs history when a target cycle completes or incrementally.
     * Returns true if the target was just reached on this tap.
     */
    suspend fun incrementZikr(zikrId: String): Boolean {
        val item = dao.getZikrItemById(zikrId) ?: return false
        val nextCount = item.currentCount + 1
        val targetReached = nextCount == item.targetCount
        val newTotal = item.totalCompletedCount + 1L

        dao.upsertZikrItem(
            item.copy(
                currentCount = nextCount,
                totalCompletedCount = newTotal
            )
        )
        dao.insertZikrHistory(
            ZikrHistoryEntity(
                zikrId = item.id,
                zikrTitle = item.titleEn,
                arabicText = item.arabicText,
                countAdded = 1,
                completedTarget = if (targetReached) item.targetCount else 0,
                dateKey = todayDateKey()
            )
        )
        return targetReached
    }

    suspend fun resetZikrCount(zikrId: String) {
        val item = dao.getZikrItemById(zikrId) ?: return
        dao.upsertZikrItem(item.copy(currentCount = 0))
    }

    suspend fun updateZikrTarget(zikrId: String, newTarget: Int) {
        if (newTarget <= 0) return
        val item = dao.getZikrItemById(zikrId) ?: return
        dao.upsertZikrItem(item.copy(targetCount = newTarget))
    }

    suspend fun addCustomZikr(
        titleEn: String,
        arabicText: String,
        meaningEn: String,
        meaningUr: String,
        targetCount: Int
    ) {
        val custom = ZikrItemEntity(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            titleEn = titleEn.trim(),
            arabicText = arabicText.trim().ifBlank { titleEn.trim() },
            meaningEn = meaningEn.trim(),
            meaningUr = meaningUr.trim(),
            targetCount = targetCount.coerceIn(1, 10000),
            currentCount = 0,
            totalCompletedCount = 0L,
            isCustom = true,
            sortOrder = 100
        )
        dao.upsertZikrItem(custom)
    }

    suspend fun deleteCustomZikr(zikrId: String) {
        dao.deleteCustomZikr(zikrId)
    }

    private fun todayDateKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }
}
