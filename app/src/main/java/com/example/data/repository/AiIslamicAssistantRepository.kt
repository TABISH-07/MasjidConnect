package com.example.data.repository

import android.util.Log
import com.example.data.local.DeenTopicEntity
import com.example.data.local.DuaEntity
import com.example.data.local.MasjidDao
import com.example.data.local.MosqueEntity
import com.example.data.local.UserPreferencesRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "AiIslamicAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

private val ARABIC_SCRIPT_REGEX = Regex("[\\u0600-\\u06FF]")
private val URDU_EXCLUSIVE_CHAR_REGEX = Regex("[\\u0679\\u067E\\u0686\\u0688\\u0691\\u0698\\u06A9\\u06AF\\u06BA\\u06C1\\u06BE\\u06CC\\u06D2]")
private val ROMAN_URDU_TOKENS = setOf(
    "mein", "main", "ki", "ka", "ke", "ko", "se", "hai", "hain", "ho",
    "sunao", "suna", "sunaye", "sunayen", "parho", "padho", "parhne", "padhne",
    "batao", "bataiye", "bataye", "kya", "kaise", "kab", "kahan", "kon", "kaun",
    "dakhil", "nikalne", "hone", "karne", "sone", "uthne", "khane", "peene",
    "chahiye", "tarika", "tareeqa", "waqt", "auqat", "ghar", "subah", "shaam",
    "kuch", "aur", "liye", "hum", "aap", "mera", "meri", "tum", "mujhe"
)

data class SpeechSegment(
    val text: String,
    val languageTag: String
)

data class GroundedContextSnapshot(
    val systemPrompt: String,
    val dataSourceLabel: String,
    val mosques: List<MosqueEntity>,
    val duas: List<DuaEntity>,
    val topics: List<DeenTopicEntity>
)

sealed interface AiStreamChunk {
    data class Delta(val accumulatedText: String, val dataSourceLabel: String) : AiStreamChunk
    data class Completed(
        val finalText: String,
        val dataSourceLabel: String,
        val arabicDuaText: String?,
        val replyLanguage: String
    ) : AiStreamChunk
}

class AiIslamicAssistantRepository(
    private val dao: MasjidDao,
    private val masjidRepository: MasjidRepository,
    private val prefs: UserPreferencesRepository
) {

    companion object {
        /**
         * Detects whether the user's message is in Urdu (Urdu script or Roman Urdu) or English.
         */
        fun detectQueryLanguage(query: String): String {
            if (ARABIC_SCRIPT_REGEX.containsMatchIn(query)) {
                return "ur"
            }
            val words = query.lowercase()
                .split(Regex("[^a-zA-Z]+"))
                .filter { it.isNotBlank() }
            if (words.any { it in ROMAN_URDU_TOKENS }) {
                return "ur"
            }
            return "en"
        }

        fun containsArabicOrUrduScript(text: String): Boolean =
            ARABIC_SCRIPT_REGEX.containsMatchIn(text)

        fun isPureArabicDuaLine(line: String): Boolean {
            val trimmed = line.trim()
            if (trimmed.length < 6) return false
            if (!ARABIC_SCRIPT_REGEX.containsMatchIn(trimmed)) return false
            if (URDU_EXCLUSIVE_CHAR_REGEX.containsMatchIn(trimmed)) return false
            val latinCount = trimmed.count { it in 'a'..'z' || it in 'A'..'Z' }
            if (latinCount > 2) return false
            val commonUrduWords = listOf("دعا", "مسجد", "داخل", "نکلنے", "پڑھیں", "مطلب", "ترجمہ", "ہیں", "اور", "کا", "کی", "کے")
            if (commonUrduWords.any { w -> trimmed.split(" ").contains(w) }) return false
            return true
        }

        fun extractArabicDuaLine(text: String): String? {
            return text.lines()
                .map { it.trim() }
                .firstOrNull { isPureArabicDuaLine(it) }
        }

        fun findMatchingDua(query: String, duas: List<DuaEntity>): DuaEntity? {
            val q = query.lowercase()
            val mentionsDuaIntent = listOf(
                "dua", "دعا", "adhkar", "اذکار", "sunao", "suna", "recite", "pronounce", "read"
            ).any { it in q }

            // Direct contextual matches (English, Urdu script, Roman Urdu)
            val targetId = when {
                ("masjid" in q || "mosque" in q || "مسجد" in q) &&
                    ("enter" in q || "entry" in q || "dakhil" in q || "داخل" in q) -> "dua_masjid_entry"
                ("masjid" in q || "mosque" in q || "مسجد" in q) &&
                    ("exit" in q || "leav" in q || "nikal" in q || "نکل" in q) -> "dua_masjid_exit"
                ("wudu" in q || "wuzu" in q || "ablution" in q || "وضو" in q) &&
                    ("after" in q || "finish" in q || "complet" in q || "baad" in q || "بعد" in q) -> "dua_wudu_after"
                ("wudu" in q || "wuzu" in q || "ablution" in q || "وضو" in q) && mentionsDuaIntent -> "dua_wudu_start"
                ("eat" in q || "food" in q || "drink" in q || "khan" in q || "peen" in q || "کھان" in q || "پین" in q) &&
                    ("after" in q || "finish" in q || "baad" in q || "بعد" in q) -> "dua_eating_after"
                ("eat" in q || "food" in q || "drink" in q || "khan" in q || "peen" in q || "کھان" in q || "پین" in q) &&
                    mentionsDuaIntent -> "dua_eating_before"
                ("sleep" in q || "sone" in q || "سونے" in q || "نیند" in q) &&
                    !("wake" in q || "uth" in q || "بیدار" in q) -> "dua_sleeping"
                ("wake" in q || "waking" in q || "uthn" in q || "بیدار" in q || "جاگ" in q) -> "dua_waking_up"
                ("washroom" in q || "toilet" in q || "bathroom" in q || "baitul" in q || "بیت الخلا" in q) &&
                    ("exit" in q || "leav" in q || "nikal" in q || "نکل" in q) -> "dua_washroom_exit"
                ("washroom" in q || "toilet" in q || "bathroom" in q || "baitul" in q || "بیت الخلا" in q) -> "dua_washroom_entry"
                ("travel" in q || "journey" in q || "safar" in q || "سفر" in q || "سواری" in q) -> "dua_travelling"
                ("morning" in q || "subah" in q || "صبح" in q) && mentionsDuaIntent -> "dua_morning_adhkar"
                ("evening" in q || "shaam" in q || "شام" in q) && mentionsDuaIntent -> "dua_evening_adhkar"
                ("protect" in q || "harm" in q || "hifazat" in q || "حفاظت" in q || "نقصان" in q) -> "dua_protection"
                ("home" in q || "house" in q || "ghar" in q || "گھر" in q) &&
                    ("leav" in q || "exit" in q || "nikal" in q || "نکل" in q) -> "dua_other_leaving_home"
                ("knowledge" in q || "ilm" in q || "علم" in q) && mentionsDuaIntent -> "dua_other_knowledge"
                else -> null
            }

            if (targetId != null) {
                return duas.firstOrNull { it.id == targetId }
            }

            if (!mentionsDuaIntent) return null

            return duas.firstOrNull { d ->
                q.contains(d.titleEn.lowercase()) ||
                    q.contains(d.titleUr) ||
                    q.contains(d.category.lowercase().substringBefore(" "))
            }
        }

        /**
         * Splits an AI reply into ordered speech segments so Arabic Duas are recited in Arabic (ar-SA)
         * and explanations are spoken in the detected user language (ur-PK or en-US).
         */
        fun buildSpeechSegments(
            replyText: String,
            arabicDua: String?,
            replyLanguage: String
        ): List<SpeechSegment> {
            val segments = mutableListOf<SpeechSegment>()
            val defaultLangTag = if (replyLanguage == "ur") "ur-PK" else "en-US"
            var includedArabicDua = false

            val lines = replyText.lines()
                .map { it.replace("*", "").replace("#", "").trim() }
                .filter { it.isNotBlank() }

            for (line in lines) {
                val matchesKnownDua = !arabicDua.isNullOrBlank() &&
                    (line == arabicDua.trim() || line.contains(arabicDua.trim()))

                if (matchesKnownDua || isPureArabicDuaLine(line)) {
                    if (matchesKnownDua) includedArabicDua = true
                    segments.add(SpeechSegment(text = line, languageTag = "ar-SA"))
                } else {
                    val lang = if (ARABIC_SCRIPT_REGEX.containsMatchIn(line) || replyLanguage == "ur") {
                        "ur-PK"
                    } else {
                        defaultLangTag
                    }
                    segments.add(SpeechSegment(text = line, languageTag = lang))
                }
            }

            if (!arabicDua.isNullOrBlank() && !includedArabicDua) {
                segments.add(SpeechSegment(text = arabicDua.trim(), languageTag = "ar-SA"))
            }

            if (segments.isEmpty() && replyText.isNotBlank()) {
                segments.add(SpeechSegment(text = replyText, languageTag = defaultLangTag))
            }
            return segments
        }
    }

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
            maxOutputTokens = 2048
        },
        systemInstruction = content { text(systemInstructionText) }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun buildGroundedContext(detectedLanguage: String): GroundedContextSnapshot {
        val online = masjidRepository.isNetworkAvailable()
        var cloudFresh = false
        if (online) {
            val refreshResult = masjidRepository.refreshMosquesFromCloud()
            cloudFresh = refreshResult.isSuccess
        }

        val mosques = dao.getActiveMosquesOnce()
        val duas = dao.getAllDuasOnce()
        val topics = dao.getAllDeenTopicsOnce()
        val userPrefs = prefs.preferencesFlow.first()

        val selectedMosque = mosques.firstOrNull { it.id == userPrefs.selectedMosqueId }
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val syncTimestampStr = if (userPrefs.lastCloudSyncMillis > 0L) {
            dateFormat.format(Date(userPrefs.lastCloudSyncMillis))
        } else {
            "Pre-bundled / Not yet synced with cloud"
        }

        val dataSourceLabel = when {
            cloudFresh -> "Live Cloud Firestore + Verified Local Knowledge Base"
            online -> "Cached Room Database + Verified Knowledge Base"
            else -> "Offline Cached Room Database"
        }

        val mosqueCatalog = buildString {
            appendLine("=== KAHUTA MOSQUE DATABASE ($dataSourceLabel) ===")
            appendLine("Last Cloud Sync: $syncTimestampStr")
            if (selectedMosque != null) {
                appendLine("User's Selected Mosque: ${selectedMosque.name} (${selectedMosque.area})")
            }
            mosques.forEach { m ->
                val updatedStr = dateFormat.format(Date(m.updatedAtMillis))
                val statusTag = if (m.isSynced) "Synced" else "Local Cache"
                appendLine(
                    "- ${m.name} | Area: ${m.area} | Address: ${m.address} | " +
                        "Fajr: ${m.fajrTime}, Zuhr: ${m.zuhrTime}, Asr: ${m.asrTime}, " +
                        "Maghrib: ${m.maghribTime}, Isha: ${m.ishaTime}, Jumuah: ${m.jumuahTime} | " +
                        "Updated: $updatedStr ($statusTag)"
                )
            }
        }

        val knowledgeCatalog = buildString {
            appendLine("=== VERIFIED MASJIDCONNECT ISLAMIC EDUCATIONAL KNOWLEDGE BASE ===")
            topics.forEach { t ->
                appendLine(
                    "[${t.category}] ${t.titleEn} | ${t.titleUr}\n" +
                        "Summary EN: ${t.summaryEn}\n" +
                        "Details EN: ${t.detailsEn.replace("\n", " ")}\n" +
                        "Summary UR: ${t.summaryUr}\n" +
                        "Details UR: ${t.detailsUr.replace("\n", " ")}"
                )
            }
            appendLine("=== VERIFIED MASNOON DUAS ===")
            duas.forEach { d ->
                appendLine(
                    "[${d.category}] ${d.titleEn} | ${d.titleUr}\n" +
                        "Arabic: ${d.arabicText}\n" +
                        "English: ${d.translationEn}\n" +
                        "Urdu: ${d.translationUr}"
                )
            }
        }

        val languageRule = if (detectedLanguage == "ur") {
            "The user's current query is in URDU (Urdu script or Roman Urdu). You MUST reply in clear, natural URDU script (اردو). Do NOT switch to English."
        } else {
            "The user's current query is in ENGLISH. You MUST reply in clear, natural ENGLISH (except when quoting an Arabic Dua)."
        }

        val systemInstruction = """
            You are MasjidConnect AI, a warm, respectful Islamic voice companion and Kahuta Mosque assistant.
            Follow these strict rules on every response:
            1. AUTOMATIC LANGUAGE MATCHING (CRITICAL): $languageRule Always match the user's language (Urdu -> Urdu script; English -> English).
            2. DUA PRONUNCIATION & DISPLAY: When the user asks for any Dua (in English, Urdu, or Roman Urdu such as "Masjid mein dakhil hone ki dua sunao"), identify the exact Dua from the VERIFIED MASNOON DUAS below, place ONLY the pure Arabic text of the Dua on its own separate line (no labels or English brackets on that line), and briefly provide its meaning in the user's language. Never add Roman English transliteration.
            3. MOSQUE DATA ACCURACY: For any question about mosques in Kahuta or prayer timings, answer STRICTLY using the KAHUTA MOSQUE DATABASE below. Never invent mosques or guess timings.
            4. ISLAMIC KNOWLEDGE INTEGRITY: Ground Islamic answers in the VERIFIED MASJIDCONNECT ISLAMIC EDUCATIONAL KNOWLEDGE BASE below. NEVER invent Quranic verses or Hadith numbers.
            5. NO FATWA CLAIMS: Never present yourself as a Mufti or issue binding rulings (Fatwa). Keep answers concise and natural for Text-to-Speech.

            $mosqueCatalog

            $knowledgeCatalog
        """.trimIndent()

        return GroundedContextSnapshot(
            systemPrompt = systemInstruction,
            dataSourceLabel = dataSourceLabel,
            mosques = mosques,
            duas = duas,
            topics = topics
        )
    }

    fun askAssistantStream(
        userQuery: String,
        chatHistory: List<Content>
    ): Flow<AiStreamChunk> = flow {
        val detectedLanguage = detectQueryLanguage(userQuery)
        val snapshot = buildGroundedContext(detectedLanguage)
        val matchedDua = findMatchingDua(userQuery, snapshot.duas)

        if (!masjidRepository.isNetworkAvailable()) {
            val offlineReply = answerFromVerifiedLocalCache(userQuery, snapshot, detectedLanguage, matchedDua)
            val arabicDua = matchedDua?.arabicText ?: extractArabicDuaLine(offlineReply)
            emit(
                AiStreamChunk.Completed(
                    finalText = offlineReply,
                    dataSourceLabel = snapshot.dataSourceLabel,
                    arabicDuaText = arabicDua,
                    replyLanguage = detectedLanguage
                )
            )
            return@flow
        }

        val primaryModel = buildModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            systemInstructionText = snapshot.systemPrompt
        )
        val fallbackModel = buildModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = snapshot.systemPrompt
        )

        val fullText = runWithFallback(primaryModel, fallbackModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userQuery).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(AiStreamChunk.Delta(buffer.toString(), snapshot.dataSourceLabel))
                }
            }
            buffer.toString()
        }

        if (fullText.isBlank()) {
            throw IllegalStateException("AI Assistant returned an empty response.")
        }
        val arabicDua = matchedDua?.arabicText ?: extractArabicDuaLine(fullText)
        emit(
            AiStreamChunk.Completed(
                finalText = fullText,
                dataSourceLabel = snapshot.dataSourceLabel,
                arabicDuaText = arabicDua,
                replyLanguage = detectedLanguage
            )
        )
    }

    /**
     * When offline, answers strictly from verified local Room records in the user's detected language.
     */
    fun answerFromVerifiedLocalCache(
        query: String,
        snapshot: GroundedContextSnapshot,
        detectedLanguage: String,
        preMatchedDua: DuaEntity? = null
    ): String {
        val q = query.lowercase()
        val isUrdu = detectedLanguage == "ur"

        // 1. Check Dua queries first (so "Masjid mein dakhil hone ki dua sunao" matches Dua before mosque timings!)
        val matchedDua = preMatchedDua ?: findMatchingDua(query, snapshot.duas)
        if (matchedDua != null) {
            return if (isUrdu) {
                buildString {
                    appendLine(matchedDua.titleUr)
                    appendLine(matchedDua.arabicText)
                    appendLine("ترجمہ: ${matchedDua.translationUr}")
                }.trim()
            } else {
                buildString {
                    appendLine(matchedDua.titleEn)
                    appendLine(matchedDua.arabicText)
                    appendLine("Meaning: ${matchedDua.translationEn}")
                }.trim()
            }
        }

        // 2. Check mosque-related queries
        if (listOf("mosque", "masjid", "kahuta", "fajr", "zuhr", "asr", "maghrib", "isha", "jumuah", "timing", "earliest", "نماز", "مسجد", "فجر", "ظہر", "عصر", "مغرب", "عشاء", "جمعہ", "وقت").any { it in q }) {
            val matchedMosque = snapshot.mosques.firstOrNull { m ->
                q.contains(m.name.lowercase()) || q.contains(m.area.lowercase())
            }
            return if (isUrdu) {
                buildString {
                    appendLine("آف لائن محفوظ شدہ کہوٹہ مساجد کے اوقاتِ نماز:")
                    if (matchedMosque != null) {
                        appendLine("${matchedMosque.name} (${matchedMosque.area})")
                        appendLine("فجر: ${matchedMosque.fajrTime} | ظہر: ${matchedMosque.zuhrTime} | عصر: ${matchedMosque.asrTime} | مغرب: ${matchedMosque.maghribTime} | عشاء: ${matchedMosque.ishaTime} | جمعہ: ${matchedMosque.jumuahTime}")
                    } else {
                        snapshot.mosques.forEach { m ->
                            appendLine("• ${m.name}: فجر ${m.fajrTime}، ظہر ${m.zuhrTime}، عصر ${m.asrTime}، مغرب ${m.maghribTime}، عشاء ${m.ishaTime}")
                        }
                    }
                }.trim()
            } else {
                buildString {
                    appendLine("Offline Cached Kahuta Mosque Timings:")
                    if (matchedMosque != null) {
                        appendLine("${matchedMosque.name} (${matchedMosque.area})")
                        appendLine("Fajr: ${matchedMosque.fajrTime} | Zuhr: ${matchedMosque.zuhrTime} | Asr: ${matchedMosque.asrTime} | Maghrib: ${matchedMosque.maghribTime} | Isha: ${matchedMosque.ishaTime} | Jumuah: ${matchedMosque.jumuahTime}")
                    } else {
                        snapshot.mosques.forEach { m ->
                            appendLine("• ${m.name} (${m.area}): Fajr ${m.fajrTime}, Zuhr ${m.zuhrTime}, Asr ${m.asrTime}, Maghrib ${m.maghribTime}, Isha ${m.ishaTime}")
                        }
                    }
                }.trim()
            }
        }

        // 3. Check Deen Essentials queries
        val matchedTopic = snapshot.topics.firstOrNull { t ->
            q.contains(t.category.lowercase()) ||
                q.contains(t.titleUr) ||
                t.titleEn.lowercase().split(" ").any { word -> word.length > 3 && word in q }
        }
        if (matchedTopic != null) {
            return if (isUrdu) {
                "${matchedTopic.titleUr}\n${matchedTopic.detailsUr}"
            } else {
                "${matchedTopic.titleEn}\n${matchedTopic.detailsEn}"
            }
        }

        return if (isUrdu) {
            "آپ اس وقت آف لائن ہیں۔ میں کہوٹہ مساجد کے اوقات، مسنون دعائیں اور بنیادی دینی مسائل کے بارے میں محفوظ شدہ معلومات سے جواب دے سکتا ہوں۔ مکمل گفتگو کے لیے انٹرنیٹ سے منسلک ہوں۔"
        } else {
            "You are currently offline. I can still help with cached Kahuta mosque timings, Masnoon Duas, and Deen Essentials topics. Connect to the internet for full AI Voice Assistant conversations."
        }
    }
}
