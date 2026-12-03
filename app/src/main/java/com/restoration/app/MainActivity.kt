package com.restoration.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.restoration.app.ui.RestorationViewModel
import com.restoration.app.ui.screens.RestorationAppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: RestorationViewModel = viewModel()
            RestorationAppRoot(viewModel = vm)
        }
    }
}
