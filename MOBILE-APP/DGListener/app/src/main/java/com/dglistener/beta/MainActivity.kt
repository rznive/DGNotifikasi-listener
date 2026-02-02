@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.dglistener.beta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dglistener.beta.ui.screens.PermissionStatusScreen
import com.dglistener.beta.ui.theme.NotificationListenerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotificationListenerTheme {
                PermissionStatusScreen(this@MainActivity)
            }
        }
    }
}
