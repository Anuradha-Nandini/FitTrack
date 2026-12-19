package com.example.fittrack

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.feature.auth.AppLockScreen
import com.example.fittrack.feature.onboarding.OnboardingScreen
import com.example.fittrack.navigation.FitTrackNavHost
import com.example.fittrack.ui.theme.FitTrackTheme
import kotlinx.coroutines.launch

/**
 * Extends FragmentActivity (a subclass of ComponentActivity) so optional
 * AndroidX BiometricPrompt authentication works natively with Jetpack Compose.
 */
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FitTrackApplication).container

        setContent {
            val prefsOrNull by container.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()
            var isUnlocked by remember { mutableStateOf(false) }

            val prefs = prefsOrNull
            LaunchedEffect(prefs?.pinLockEnabled) {
                if (prefs != null && !prefs.pinLockEnabled) {
                    isUnlocked = true
                }
            }

            FitTrackTheme(themeMode = prefs?.themeMode ?: "SYSTEM") {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when {
                        prefs == null -> {
                            // Brief DataStore initial load frame
                        }
                        prefs.pinLockEnabled && !isUnlocked -> {
                            AppLockScreen(
                                pinHash = prefs.pinHash,
                                pinSalt = prefs.pinSalt,
                                biometricEnabled = prefs.biometricEnabled,
                                onUnlocked = { isUnlocked = true }
                            )
                        }
                        !prefs.onboardingCompleted -> {
                            OnboardingScreen(
                                onComplete = { name ->
                                    scope.launch {
                                        container.preferencesRepository.setUserName(name)
                                        container.preferencesRepository.setOnboardingCompleted(true)
                                    }
                                }
                            )
                        }
                        else -> {
                            FitTrackNavHost(container = container)
                        }
                    }
                }
            }
        }
    }
}
