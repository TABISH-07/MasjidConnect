package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DeenTopicEntity
import com.example.data.local.DuaEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.ZikrHistoryEntity
import com.example.data.local.ZikrItemEntity
import com.example.data.repository.IslamicContentRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IslamicContentViewModel(
    private val repository: IslamicContentRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences())

    // --- Duas ---
    private val _duaSearchQuery = MutableStateFlow("")
    val duaSearchQuery: StateFlow<String> = _duaSearchQuery.asStateFlow()

    private val _selectedDuaCategory = MutableStateFlow("All")
    val selectedDuaCategory: StateFlow<String> = _selectedDuaCategory.asStateFlow()

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly.asStateFlow()

    val allDuas: StateFlow<List<DuaEntity>> = repository.observeAllDuas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredDuas: StateFlow<List<DuaEntity>> =
        combine(allDuas, _duaSearchQuery, _selectedDuaCategory, _showFavoritesOnly) { duas, query, cat, favOnly ->
            val q = query.trim().lowercase()
            duas.filter { dua ->
                val matchesCat = cat == "All" || dua.category == cat
                val matchesFav = !favOnly || dua.isFavorite
                val matchesQuery = q.isBlank() ||
                    dua.titleEn.lowercase().contains(q) ||
                    dua.titleUr.contains(q) ||
                    dua.category.lowercase().contains(q) ||
                    dua.translationEn.lowercase().contains(q) ||
                    dua.translationUr.contains(q) ||
                    dua.arabicText.contains(q)
                matchesCat && matchesFav && matchesQuery
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun setDuaSearchQuery(query: String) {
        _duaSearchQuery.value = query
    }

    fun setSelectedDuaCategory(category: String) {
        _selectedDuaCategory.value = category
    }

    fun toggleFavoritesOnly() {
        _showFavoritesOnly.value = !_showFavoritesOnly.value
    }

    fun toggleDuaFavorite(dua: DuaEntity) {
        viewModelScope.launch {
            repository.toggleDuaFavorite(dua)
        }
    }

    // --- Deen Essentials ---
    private val _selectedDeenCategory = MutableStateFlow("WUDU")
    val selectedDeenCategory: StateFlow<String> = _selectedDeenCategory.asStateFlow()

    val allDeenTopics: StateFlow<List<DeenTopicEntity>> = repository.observeAllDeenTopics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredDeenTopics: StateFlow<List<DeenTopicEntity>> =
        combine(allDeenTopics, _selectedDeenCategory) { topics, category ->
            topics.filter { it.category == category }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun selectDeenCategory(category: String) {
        _selectedDeenCategory.value = category
    }

    fun setFiqhSchool(school: String) {
        viewModelScope.launch { prefs.setFiqhSchool(school) }
    }

    fun setContentLanguage(lang: String) {
        viewModelScope.launch { prefs.setContentLanguage(lang) }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch { prefs.setDarkMode(mode) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
    }

    // --- Digital Zikr ---
    val zikrItems: StateFlow<List<ZikrItemEntity>> = repository.observeZikrItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val zikrHistory: StateFlow<List<ZikrHistoryEntity>> = repository.observeZikrHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val todayZikrTotal: StateFlow<Int> = repository.observeTodayZikrTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    private val _selectedZikrId = MutableStateFlow("zikr_subhanallah")
    val selectedZikrId: StateFlow<String> = _selectedZikrId.asStateFlow()

    val selectedZikr: StateFlow<ZikrItemEntity?> =
        combine(zikrItems, _selectedZikrId) { items, id ->
            items.firstOrNull { it.id == id } ?: items.firstOrNull()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _targetReachedEvent = MutableSharedFlow<String>()
    val targetReachedEvent: SharedFlow<String> = _targetReachedEvent.asSharedFlow()

    fun selectZikr(id: String) {
        _selectedZikrId.value = id
    }

    fun incrementSelectedZikr() {
        val current = selectedZikr.value ?: return
        viewModelScope.launch {
            val reached = repository.incrementZikr(current.id)
            if (reached) {
                _targetReachedEvent.emit("Target of ${current.targetCount} completed for ${current.titleEn}!")
            }
        }
    }

    fun resetSelectedZikr() {
        val current = selectedZikr.value ?: return
        viewModelScope.launch {
            repository.resetZikrCount(current.id)
        }
    }

    fun updateTarget(newTarget: Int) {
        val current = selectedZikr.value ?: return
        viewModelScope.launch {
            repository.updateZikrTarget(current.id, newTarget)
        }
    }

    fun addCustomZikr(
        titleEn: String,
        arabicText: String,
        meaningEn: String,
        meaningUr: String,
        targetCount: Int
    ) {
        viewModelScope.launch {
            repository.addCustomZikr(titleEn, arabicText, meaningEn, meaningUr, targetCount)
        }
    }

    fun deleteCustomZikr(zikrId: String) {
        viewModelScope.launch {
            repository.deleteCustomZikr(zikrId)
        }
    }
}
