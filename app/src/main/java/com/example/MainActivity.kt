package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.configureAppCheck
import com.example.data.local.MasjidDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.AiIslamicAssistantRepository
import com.example.data.repository.IslamicContentRepository
import com.example.data.repository.MasjidRepository
import com.example.ui.MasjidConnectRoot
import com.example.ui.theme.MasjidConnectTheme
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.IslamicContentViewModel
import com.example.ui.viewmodel.MosqueViewModel
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory: Configure Firebase App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            val mosqueViewModel: MosqueViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        val room = MasjidDatabase.getInstance(app)
                        val prefs = UserPreferencesRepository(app)
                        val repo = MasjidRepository(app, db, room.masjidDao(), prefs)
                        MosqueViewModel(repo, prefs)
                    }
                }
            )

            val contentViewModel: IslamicContentViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val room = MasjidDatabase.getInstance(app)
                        val prefs = UserPreferencesRepository(app)
                        val repo = IslamicContentRepository(room.masjidDao())
                        IslamicContentViewModel(repo, prefs)
                    }
                }
            )

            val aiViewModel: AiAssistantViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        val room = MasjidDatabase.getInstance(app)
                        val prefs = UserPreferencesRepository(app)
                        val masjidRepo = MasjidRepository(app, db, room.masjidDao(), prefs)
                        val aiRepo = AiIslamicAssistantRepository(room.masjidDao(), masjidRepo, prefs)
                        AiAssistantViewModel(aiRepo)
                    }
                }
            )

            val userPrefs by contentViewModel.userPreferences.collectAsStateWithLifecycle()

            MasjidConnectTheme(darkThemeMode = userPrefs.darkMode) {
                MasjidConnectRoot(
                    mosqueViewModel = mosqueViewModel,
                    contentViewModel = contentViewModel,
                    aiViewModel = aiViewModel
                )
            }
        }
    }
}
