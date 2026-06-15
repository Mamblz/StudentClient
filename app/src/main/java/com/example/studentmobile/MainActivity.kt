package com.example.studentmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.studentmobile.Data.SessionManager
import com.example.studentmobile.Navigation.AppNavHost
import com.example.studentmobile.ui.theme.BrandIndigo
import com.example.studentmobile.ui.theme.StudentMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)
        SessionManager.init(this)

        setContent {
            StudentMobileTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BrandIndigo
                ) {
                    AppNavHost()
                }
            }
        }
    }
}