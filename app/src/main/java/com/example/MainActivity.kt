package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SwimDatabase
import com.example.data.SwimRepository
import com.example.data.UserPreferencesRepository
import com.example.ui.SwimLogApp
import com.example.ui.SwimViewModel
import com.example.ui.SwimViewModelFactory
import com.example.ui.theme.SwimLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = SwimDatabase.getInstance(applicationContext)
        val prefsRepository = UserPreferencesRepository(applicationContext)
        val swimRepository = SwimRepository(
            dao = database.swimSessionDao(),
            prefs = prefsRepository,
        )
        val factory = SwimViewModelFactory(swimRepository)

        setContent {
            SwimLogTheme {
                val swimViewModel: SwimViewModel = viewModel(factory = factory)
                SwimLogApp(viewModel = swimViewModel)
            }
        }
    }
}
