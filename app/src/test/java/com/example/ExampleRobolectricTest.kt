package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MasjidDao
import com.example.data.local.MasjidDatabase
import com.example.data.local.SeedDeenEssentials
import com.example.data.local.SeedDuas
import com.example.data.local.SeedMosquesAndZikr
import com.example.data.repository.IslamicContentRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var db: MasjidDatabase
  private lateinit var dao: MasjidDao
  private lateinit var contentRepo: IslamicContentRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, MasjidDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    dao = db.masjidDao()
    runBlocking {
      dao.upsertMosques(SeedMosquesAndZikr.kahutaMosques())
      dao.insertDuas(SeedDuas.allDuas)
      dao.insertDeenTopics(SeedDeenEssentials.allTopics)
      dao.insertZikrItems(SeedMosquesAndZikr.defaultZikrItems())
    }
    contentRepo = IslamicContentRepository(dao)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches MasjidConnect`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MasjidConnect", appName)
  }

  @Test
  fun `seeded Kahuta mosques and 12 Dua categories are available offline`() = runBlocking {
    val mosques = dao.observeActiveMosques().first()
    assertTrue(mosques.isNotEmpty())
    assertTrue(mosques.all { it.city == "Kahuta" })

    val duas = contentRepo.observeAllDuas().first()
    val categories = duas.map { it.category }.toSet()
    assertEquals(12, categories.size)
  }

  @Test
  fun `zikr increment updates count and daily history`() = runBlocking {
    val initialItems = contentRepo.observeZikrItems().first()
    val firstZikr = initialItems.first()
    assertEquals(0, firstZikr.currentCount)

    contentRepo.incrementZikr(firstZikr.id)
    val updated = contentRepo.observeZikrItems().first().first { it.id == firstZikr.id }
    assertEquals(1, updated.currentCount)
    assertEquals(1L, updated.totalCompletedCount)

    val history = contentRepo.observeZikrHistory().first()
    assertTrue(history.any { it.zikrId == firstZikr.id && it.countAdded >= 1 })
  }

  @Test
  fun `deen essentials covers all six core categories`() = runBlocking {
    val topics = contentRepo.observeAllDeenTopics().first()
    val categories = topics.map { it.category }.toSet()
    assertTrue(categories.containsAll(listOf("WUDU", "GHUSL", "NAMAZ", "FASTING", "ZAKAT", "TAHARAH")))
  }
}
