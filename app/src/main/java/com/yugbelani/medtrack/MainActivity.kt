package com.yugbelani.medtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.yugbelani.medtrack.ui.MedTrackApp
import com.yugbelani.medtrack.ui.theme.MedTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedTrackTheme {
                MedTrackApp()
            }
        }
    }
}
