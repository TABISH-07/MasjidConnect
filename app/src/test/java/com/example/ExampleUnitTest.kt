package com.example

import com.example.data.local.SeedDeenEssentials
import com.example.data.local.SeedDuas
import com.example.data.local.SeedMosquesAndZikr
import com.example.data.repository.AiIslamicAssistantRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `seeded Kahuta mosques have valid timings and city`() {
    val mosques = SeedMosquesAndZikr.kahutaMosques()
    assertTrue(mosques.isNotEmpty())
    assertTrue(mosques.all { it.city == "Kahuta" && it.active })
    assertTrue(mosques.all {
      it.fajrTime.isNotBlank() &&
        it.zuhrTime.isNotBlank() &&
        it.asrTime.isNotBlank() &&
        it.maghribTime.isNotBlank() &&
        it.ishaTime.isNotBlank() &&
        it.jumuahTime.isNotBlank()
    })
  }

  @Test
  fun `seeded Duas cover all 12 Masnoon categories with Arabic and translations`() {
    val duas = SeedDuas.allDuas
    val categories = duas.map { it.category }.toSet()
    assertEquals(12, categories.size)
    assertTrue(duas.all {
      it.arabicText.isNotBlank() &&
        it.translationEn.isNotBlank() &&
        it.translationUr.isNotBlank()
    })
  }

  @Test
  fun `seeded Deen Essentials cover all 6 categories with clear Urdu headings`() {
    val topics = SeedDeenEssentials.allTopics
    val categories = topics.map { it.category }.toSet()
    assertTrue(categories.containsAll(listOf("WUDU", "GHUSL", "NAMAZ", "FASTING", "ZAKAT", "TAHARAH")))
    assertTrue(topics.all { it.titleEn.isNotBlank() && it.titleUr.isNotBlank() })

    val urduTitles = topics.map { it.titleUr }.toSet()
    assertTrue(urduTitles.containsAll(listOf(
      "وضو کے فرائض",
      "وضو کا طریقہ",
      "غسل کے فرائض",
      "غسل کا طریقہ",
      "نماز کے فرائض اور واجبات",
      "نماز کا طریقہ اور عام غلطیاں"
    )))
  }

  @Test
  fun `seeded Digital Zikr includes 6 presets`() {
    val items = SeedMosquesAndZikr.defaultZikrItems()
    assertEquals(6, items.size)
    assertTrue(items.all { it.arabicText.isNotBlank() && it.targetCount > 0 })
  }

  @Test
  fun `AI assistant detects Urdu script, Roman Urdu, and English accurately`() {
    assertEquals("ur", AiIslamicAssistantRepository.detectQueryLanguage("Masjid mein dakhil hone ki dua sunao"))
    assertEquals("ur", AiIslamicAssistantRepository.detectQueryLanguage("مسجد میں داخل ہونے کی دعا سنائیں"))
    assertEquals("en", AiIslamicAssistantRepository.detectQueryLanguage("What are the Faraiz of Wudu?"))
  }

  @Test
  fun `AI assistant matches Dua queries and splits Arabic Dua speech segments`() {
    val entryDua = AiIslamicAssistantRepository.findMatchingDua(
      "Masjid mein dakhil hone ki dua sunao",
      SeedDuas.allDuas
    )
    assertNotNull(entryDua)
    assertEquals("dua_masjid_entry", entryDua?.id)

    val exitDua = AiIslamicAssistantRepository.findMatchingDua(
      "Please recite the dua for leaving the mosque",
      SeedDuas.allDuas
    )
    assertNotNull(exitDua)
    assertEquals("dua_masjid_exit", exitDua?.id)

    val sampleReply = buildString {
      appendLine("مسجد میں داخل ہونے کی دعا:")
      appendLine(entryDua!!.arabicText)
      appendLine("ترجمہ: اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔")
    }
    val segments = AiIslamicAssistantRepository.buildSpeechSegments(
      replyText = sampleReply,
      arabicDua = entryDua!!.arabicText,
      replyLanguage = "ur"
    )
    assertTrue(segments.any { it.languageTag == "ar-SA" && it.text == entryDua.arabicText })
    assertTrue(segments.any { it.languageTag == "ur-PK" })
  }
}
