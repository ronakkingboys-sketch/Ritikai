package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.RitikRepository
import com.example.data.ai.FirebaseAiRepository
import com.example.data.ai.configureAppCheck
import com.example.data.local.PreferencesRepository
import com.example.data.local.RitikDatabase
import com.example.ui.RitikAiApp
import com.example.ui.RitikViewModel
import com.example.ui.RitikViewModelFactory
import com.example.ui.theme.RitikAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModel, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = RitikDatabase.getInstance(applicationContext)
        val repository = RitikRepository(
            auditDao = database.auditDao(),
            messageDao = database.agentMessageDao()
        )
        val aiRepository = FirebaseAiRepository()
        val preferences = PreferencesRepository(applicationContext)
        val factory = RitikViewModelFactory(repository, aiRepository, preferences)

        setContent {
            val viewModel: RitikViewModel = viewModel(factory = factory)
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            RitikAiTheme(themeMode = themeMode) {
                RitikAiApp(viewModel = viewModel)
            }
        }
    }
}
