package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mosques")
data class MosqueEntity(
    @PrimaryKey val id: String,
    val name: String,
    val area: String,
    val address: String,
    val city: String = "Kahuta",
    val fajrTime: String,
    val zuhrTime: String,
    val asrTime: String,
    val maghribTime: String,
    val ishaTime: String,
    val jumuahTime: String,
    val active: Boolean = true,
    val version: Long = 1L,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val updatedByEmail: String = "",
    val isSynced: Boolean = true
)

@Entity(tableName = "pending_timing_updates")
data class PendingTimingUpdateEntity(
    @PrimaryKey val mosqueId: String,
    val mosqueName: String,
    val fajrTime: String,
    val zuhrTime: String,
    val asrTime: String,
    val maghribTime: String,
    val ishaTime: String,
    val jumuahTime: String,
    val expectedVersion: Long,
    val updatedByUid: String,
    val updatedByEmail: String,
    val localUpdatedAtMillis: Long,
    val syncStatus: String, // PENDING_SYNC, SYNCING, CONFLICT, FAILED
    val conflictServerFajr: String? = null,
    val conflictServerZuhr: String? = null,
    val conflictServerAsr: String? = null,
    val conflictServerMaghrib: String? = null,
    val conflictServerIsha: String? = null,
    val conflictServerJumuah: String? = null,
    val conflictServerVersion: Long? = null,
    val errorMessage: String? = null
)

@Entity(tableName = "duas")
data class DuaEntity(
    @PrimaryKey val id: String,
    val category: String,
    val titleEn: String,
    val titleUr: String,
    val arabicText: String,
    val transliteration: String,
    val translationEn: String,
    val translationUr: String,
    val reference: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "deen_topics")
data class DeenTopicEntity(
    @PrimaryKey val id: String,
    val category: String, // WUDU, GHUSL, NAMAZ, FASTING, ZAKAT, TAHARAH
    val sectionType: String,
    val titleEn: String,
    val titleUr: String,
    val arabicTerm: String,
    val summaryEn: String,
    val summaryUr: String,
    val detailsEn: String,
    val detailsUr: String,
    val hanafiNoteEn: String,
    val shafiiNoteEn: String,
    val reference: String,
    val rulingClassification: String,
    val orderIndex: Int
)

@Entity(tableName = "zikr_items")
data class ZikrItemEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val arabicText: String,
    val meaningEn: String,
    val meaningUr: String,
    val targetCount: Int = 33,
    val currentCount: Int = 0,
    val totalCompletedCount: Long = 0L,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "zikr_history")
data class ZikrHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val zikrId: String,
    val zikrTitle: String,
    val arabicText: String,
    val countAdded: Int,
    val completedTarget: Int,
    val dateKey: String,
    val timestampMillis: Long = System.currentTimeMillis()
)
