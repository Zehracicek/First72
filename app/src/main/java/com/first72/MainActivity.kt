package com.first72

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.first72.data.ThemePreference
import com.first72.data.UserPreferencesStore
import com.first72.ui.First72App
import com.first72.ui.theme.First72Theme
import com.first72.ui.theme.resolveUseDarkTheme

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleManager.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 12+ Splash Screen API — dismisses when first frame is drawn (no fixed wait).
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefs = remember(context.applicationContext) {
                UserPreferencesStore(context.applicationContext)
            }
            val theme by prefs.theme.collectAsState(initial = ThemePreference.Light)
            val language by prefs.language.collectAsState(
                initial = LocaleManager.getLanguage(context),
            )
            val useDark = resolveUseDarkTheme(theme.name)
            val layoutDirection = if (language.code == "ar") {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                First72Theme(useDarkTheme = useDark) {
                    First72App()
                }
            }
        }
    }
}
