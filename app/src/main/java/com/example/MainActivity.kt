package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.Screen
import com.example.data.UserRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.RobloxViewModel
import com.example.viewmodel.RobloxViewModelFactory

class MainActivity : ComponentActivity() {
    
    // Viewmodel retrieval inside Compose architecture lifecycle
    private val viewModel: RobloxViewModel by viewModels {
        val database = AppDatabase.getDatabase(this)
        val repository = UserRepository(database.userDao())
        RobloxViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RobloxMainContainer(viewModel)
                }
            }
        }
    }
}

@Composable
fun RobloxMainContainer(viewModel: RobloxViewModel) {
    val activeScreen by viewModel.currentScreen.collectAsState()
    val isBlocked by viewModel.isAccountBlocked.collectAsState()

    // Global moderation ban overlay takes absolute priority
    if (isBlocked) {
        BlockedAccountScreen(viewModel = viewModel)
    } else {
        Crossfade(targetState = activeScreen, label = "screen_trans") { screen ->
            when (screen) {
                is Screen.AgeCheck -> {
                    AgeCheckScreen(viewModel = viewModel)
                }
                is Screen.LoginRegistration -> {
                    LoginRegistrationScreen(viewModel = viewModel)
                }
                is Screen.AvatarCreator -> {
                    AvatarCreatorScreen(viewModel = viewModel)
                }
                is Screen.Dashboard -> {
                    DashboardScreen(viewModel = viewModel)
                }
                is Screen.PlaceActive -> {
                    PlaceActiveScreen(
                        viewModel = viewModel,
                        onExit = { viewModel.exitPlace() }
                    )
                }
            }
        }
    }
}
