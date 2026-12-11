package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.CogniCoachNavHost
import com.example.ui.theme.CogniCoachTheme
import com.example.ui.viewmodel.CogniCoachViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CogniCoachViewModel = viewModel()
            val uiState by viewModel.appUiState.collectAsStateWithLifecycle()
            val tutorState by viewModel.tutorState.collectAsStateWithLifecycle()
            val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
            val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
            val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()

            CogniCoachTheme(darkTheme = uiState.preferences.darkThemeEnabled) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (uiState.isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        CogniCoachNavHost(
                            viewModel = viewModel,
                            uiState = uiState,
                            tutorState = tutorState,
                            tutorMessages = tutorMessages,
                            practiceState = practiceState,
                            voiceState = voiceState
                        )
                    }
                }
            }
        }
    }
}
