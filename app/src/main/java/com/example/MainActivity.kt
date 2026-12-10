package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.GrimoireRepository
import com.example.ui.MainShell
import com.example.ui.theme.ChaosGrimoireTheme
import com.example.ui.viewmodel.GrimoireViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      var darkTheme by remember { mutableStateOf(true) }
      ChaosGrimoireTheme(darkTheme = darkTheme) {
        val viewModel: GrimoireViewModel =
          viewModel(
            factory =
              viewModelFactory {
                initializer {
                  val app =
                    checkNotNull(this[APPLICATION_KEY]) {
                      "APPLICATION_KEY missing from CreationExtras"
                    }
                  GrimoireViewModel(repository = GrimoireRepository(app))
                }
              },
          )

        MainShell(
          viewModel = viewModel,
          darkTheme = darkTheme,
          onToggleTheme = { darkTheme = it },
        )
      }
    }
  }
}
