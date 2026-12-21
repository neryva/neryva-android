package com.example.neryva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.neryva.core.designsystem.theme.NeryvaTheme
import com.example.neryva.feature.explore.ExploreFeature

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeryvaTheme(darkTheme = true) {
                ExploreFeature()
            }
        }
    }
}