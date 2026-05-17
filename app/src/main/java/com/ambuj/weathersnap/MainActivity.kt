// app/src/main/java/com/ambuj/weathersnap/MainActivity.kt
package com.ambuj.weathersnap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ambuj.weathersnap.ui.navigation.AppNavigation
import com.ambuj.weathersnap.ui.theme.WeatherSnapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherSnapTheme {
                AppNavigation()
            }
        }
    }
}
