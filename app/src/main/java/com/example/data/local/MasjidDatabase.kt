package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MosqueEntity::class,
        PendingTimingUpdateEntity::class,
        DuaEntity::class,
        DeenTopicEntity::class,
        ZikrItemEntity::class,
        ZikrHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MasjidDatabase : RoomDatabase() {
    abstract fun masjidDao(): MasjidDao

    companion object {
        @Volatile
        private var INSTANCE: MasjidDatabase? = null

        fun getInstance(context: Context): MasjidDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MasjidDatabase::class.java,
                    "masjid_connect.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { db ->
                        INSTANCE = db
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialDataIfNeeded(db.masjidDao())
                        }
                    }
            }
        }

        suspend fun seedInitialDataIfNeeded(dao: MasjidDao) {
            if (dao.getActiveMosquesOnce().isEmpty()) {
                dao.upsertMosques(SeedMosquesAndZikr.kahutaMosques())
            }
            if (dao.getDuaCount() == 0) {
                dao.insertDuas(SeedDuas.allDuas)
            }
            dao.insertDeenTopics(SeedDeenEssentials.allTopics)
            if (dao.getZikrItemCount() == 0) {
                dao.insertZikrItems(SeedMosquesAndZikr.defaultZikrItems())
            }
        }
    }
}
