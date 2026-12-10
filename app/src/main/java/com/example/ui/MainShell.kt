package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.codex.CodexScreen
import com.example.ui.sanctuary.SanctuaryScreen
import com.example.ui.servitor.ServitorScreen
import com.example.ui.sigil.SigilGeneratorScreen
import com.example.ui.viewmodel.GrimoireViewModel

enum class MainDestination(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  CODEX("Codex", Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
  SIGILS("Sigils", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
  SERVITORS("Servitors", Icons.Filled.Hub, Icons.Outlined.Hub),
  SANCTUARY("Sanctuary", Icons.Filled.Shield, Icons.Outlined.Shield),
}

@Composable
fun MainShell(
  viewModel: GrimoireViewModel,
  darkTheme: Boolean,
  onToggleTheme: (Boolean) -> Unit,
) {
  var currentDestination by rememberSaveable { mutableStateOf(MainDestination.CODEX) }
  val sigilsState by viewModel.sigilsState.collectAsStateWithLifecycle()
  val servitorsState by viewModel.servitorsState.collectAsStateWithLifecycle()
  val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
  val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearFeedback()
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            MainDestination.entries.forEach { dest ->
              val selected = currentDestination == dest
              NavigationBarItem(
                selected = selected,
                onClick = { currentDestination = dest },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label, maxLines = 1) },
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            MainDestination.entries.forEach { dest ->
              val selected = currentDestination == dest
              NavigationRailItem(
                selected = selected,
                onClick = { currentDestination = dest },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
              )
            }
          }
        }

        Box(modifier = Modifier.fillMaxSize()) {
          when (currentDestination) {
            MainDestination.CODEX -> CodexScreen()
            MainDestination.SIGILS ->
              SigilGeneratorScreen(
                sigilsState = sigilsState,
                isSubmitting = isSubmitting,
                onSaveSigil = { intent, letters, style, ink, seed, ring, charged, notes ->
                  viewModel.saveSigil(intent, letters, style, ink, seed, ring, charged, notes)
                },
                onToggleCharged = { viewModel.toggleSigilCharged(it) },
                onDeleteSigil = { viewModel.deleteSigil(it) },
              )
            MainDestination.SERVITORS ->
              ServitorScreen(
                servitorsState = servitorsState,
                isSubmitting = isSubmitting,
                onCreateServitor = {
                  name,
                  polarity,
                  purpose,
                  sustenance,
                  vessel,
                  trigger,
                  energy,
                  ack,
                  note,
                  onSuccess ->
                  viewModel.createServitor(
                    name = name,
                    polarity = polarity,
                    purpose = purpose,
                    sustenance = sustenance,
                    vessel = vessel,
                    dissolutionTrigger = trigger,
                    initialEnergy = energy,
                    threefoldAcknowledged = ack,
                    initialLogNote = note,
                    onSuccess = onSuccess,
                  )
                },
                onFeedServitor = { viewModel.feedServitor(it) },
                onToggleDormant = { viewModel.toggleServitorDormant(it) },
                onUpdateNote = { servitor, note, energy ->
                  viewModel.updateServitorNote(servitor, note, energy)
                },
                onDissolveServitor = { servitor, closingNote ->
                  viewModel.dissolveServitor(servitor, closingNote)
                },
                onDeleteServitor = { viewModel.deleteServitor(it) },
              )
            MainDestination.SANCTUARY ->
              SanctuaryScreen(
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
              )
          }
        }
      }
    }
  }
}
