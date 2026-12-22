package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.screens.JhalakApp
import com.example.ui.theme.JhalakTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#09090D")),
    )
    setContent {
      CompositionLocalProvider(
        LocalActivityResultRegistryOwner provides this,
        LocalOnBackPressedDispatcherOwner provides this,
      ) {
        JhalakTheme {
          JhalakApp()
        }
      }
    }
  }
}
