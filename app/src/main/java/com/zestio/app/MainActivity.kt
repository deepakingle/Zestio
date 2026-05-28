package com.zestio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.zestio.app.navigation.ZestioNavHost
import com.zestio.core.ui.theme.ZestioTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single host Activity.
 *
 * Razorpay's PaymentResultWithDataListener will be added back here once the project
 * upgrades to AGP 8.6+ / compileSdk 35 and the Razorpay SDK is un-stubbed.
 * See RazorpayPaymentProvider for the activation checklist.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZestioTheme {
                ZestioNavHost(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
