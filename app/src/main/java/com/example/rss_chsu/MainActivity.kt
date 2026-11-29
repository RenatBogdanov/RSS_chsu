package com.example.rss_chsu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.rss_chsu.ui.model.OnboardingManager
import com.example.rss_chsu.ui.model.RssRepository
import com.example.rss_chsu.ui.screens.MainScreen
import com.example.rss_chsu.ui.screens.OnboardingScreen
import com.example.rss_chsu.ui.theme.RSS_chsuTheme
import com.example.rss_chsu.ui.theme.ThemeManager

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.init(applicationContext)
        OnboardingManager.init(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        super.onCreate(savedInstanceState)

        RssRepository.init(applicationContext)

        setContent {
            val currentTheme by ThemeManager.appTheme.collectAsState()
            val onboardingDone by OnboardingManager.isCompleted.collectAsState()

            RSS_chsuTheme(appTheme = currentTheme) {
                if (onboardingDone) {
                    MainScreen()
                } else {
                    OnboardingScreen(onComplete = {})
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            ThemeManager.applyPendingIconChange(this)
        }
    }
}