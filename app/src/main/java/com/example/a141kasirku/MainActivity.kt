package com.example.a141kasirku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.a141kasirku.ui.navigation.AppNav
import com.example.a141kasirku.ui.theme.KasirTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KasirTheme {
                AppNav()
            }
        }
    }
}
