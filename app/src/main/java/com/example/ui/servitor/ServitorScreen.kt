package com.example.ui.servitor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.codex.ChaosCodexData
import com.example.data.codex.ServitorGuideSection
import com.example.data.model.Servitor
import com.example.data.model.ServitorPolarity
import com.example.data.model.ServitorStatus
import com.example.data.model.UiState
import com.example.ui.components.AsyncDrawableImage
import kotlin.math.roundToInt

private enum class ServitorSectionTab(val label: String) {
  DASHBOARD("Dashboard"),
  FORGE("Create Servitor"),
  GUIDES("Guides & Law"),
}

private enum class DashboardFilter(val label: String) {
  ALL("All"),
  ACTIVE("Active"),
  BENEVOLENT("Benevolent"),
  MALEVOLENT("Malevolent"),
  DISSOLVED("Dissolved"),
}

@Composable
fun ServitorScreen(
  servitorsState: UiState<List<Servitor>>,
  isSubmitting: Boolean,
  onCreateServitor: (
    name: String,
    polarity: ServitorPolarity,
    purpose: String,
    sustenance: String,
    vessel: String,
    dissolutionTrigger: String,
    initialEnergy: Long,
    threefoldAcknowledged: Boolean,
    initialLogNote: String,
    onSuccess: () -> Unit,
  ) -> Unit,
  onFeedServitor: (Servitor) -> Unit,
  onToggleDormant: (Servitor) -> Unit,
  onUpdateNote: (Servitor, String, Long) -> Unit,
  onDissolveServitor: (Servitor, String) -> Unit,
  onDeleteServitor: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentTab by remember { mutableStateOf(ServitorSectionTab.DASHBOARD) }
  var dashboardFilter by remember { mutableStateOf(DashboardFilter.ALL) }
  var noteTarget by remember { mutableStateOf<Servitor?>(null) }
  var dissolveTarget by remember { mutableStateOf<Servitor?>(null) }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 780.dp).align(Alignment.TopCenter),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner
      item {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(148.dp)
              .clip(MaterialTheme.shapes.large)
        ) {
          AsyncDrawableImage(
            resId = R.drawable.img_servitor_vessel,
            contentDescription = "Astral servitor vessel photograph",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors =
                      listOf(
                        Color.Black.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.93f),
                      )
                  )
                )
          )
          Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "CONSTRUCT OBSERVATORY • MALDEVIUR GROUP (PTY) LTD.",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Servitor Forge & Tracker",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }

      // Section Switcher
      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          ServitorSectionTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
              selected = currentTab == tab,
              onClick = { currentTab = tab },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = ServitorSectionTab.entries.size,
                ),
              modifier = Modifier.testTag("servitor_tab_${tab.name.lowercase()}"),
            ) {
              Text(tab.label, maxLines = 1)
            }
          }
        }
      }

      when (currentTab) {
        ServitorSectionTab.DASHBOARD -> {
          // Persistent Law of Threefold Warning Banner
          item { LawOfThreefoldWarningBanner() }

          when (servitorsState) {
            is UiState.Loading -> {
              item {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(32.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  CircularProgressIndicator()
                }
              }
            }
            is UiState.Error -> {
              item {
                Card(
                  colors =
                    CardDefaults.cardColors(
                      containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = servitorsState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp),
                  )
                }
              }
            }
            is UiState.Success -> {
              val allServitors = servitorsState.data
              val activeCount = allServitors.count { it.resolvedStatus() == ServitorStatus.ACTIVE }
              val benevolentCount =
                allServitors.count {
                  it.resolvedPolarity() == ServitorPolarity.BENEVOLENT &&
                    it.resolvedStatus() != ServitorStatus.DISSOLVED
                }
              val malevolentCount =
                allServitors.count {
                  it.resolvedPolarity() == ServitorPolarity.MALEVOLENT &&
                    it.resolvedStatus() != ServitorStatus.DISSOLVED
                }
              val avgEnergy =
                allServitors
                  .filter { it.resolvedStatus() == ServitorStatus.ACTIVE }
                  .let { list ->
                    if (list.isEmpty()) 0 else list.map { it.energyLevel }.average().roundToInt()
                  }

              // Telemetry Strip
              item {
                ServitorTelemetryStrip(
                  activeCount = activeCount,
                  benevolentCount = benevolentCount,
                  malevolentCount = malevolentCount,
                  avgEnergy = avgEnergy,
                  onOpenForge = { currentTab = ServitorSectionTab.FORGE },
                )
              }

              // Filter Chips
              item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(DashboardFilter.entries) { filter ->
                    FilterChip(
                      selected = dashboardFilter == filter,
                      onClick = { dashboardFilter = filter },
                      label = { Text(filter.label) },
                      colors =
                        FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                  }
                }
              }

              val filtered =
                allServitors.filter { servitor ->
                  when (dashboardFilter) {
                    DashboardFilter.ALL -> true
                    DashboardFilter.ACTIVE -> servitor.resolvedStatus() == ServitorStatus.ACTIVE
                    DashboardFilter.BENEVOLENT ->
                      servitor.resolvedPolarity() == ServitorPolarity.BENEVOLENT
                    DashboardFilter.MALEVOLENT ->
                      servitor.resolvedPolarity() == ServitorPolarity.MALEVOLENT
                    DashboardFilter.DISSOLVED ->
                      servitor.resolvedStatus() == ServitorStatus.DISSOLVED
                  }
                }

              if (filtered.isEmpty()) {
                item {
                  EmptyServitorDashboardCard(
                    hasAnyServitors = allServitors.isNotEmpty(),
                    onCreateClick = { currentTab = ServitorSectionTab.FORGE },
                    onReadGuidesClick = { currentTab = ServitorSectionTab.GUIDES },
                  )
                }
              } else {
                items(filtered, key = { it.id }) { servitor ->
                  ServitorTrackerCard(
                    servitor = servitor,
                    onFeed = { onFeedServitor(servitor) },
                    onToggleDormant = { onToggleDormant(servitor) },
                    onEditNote = { noteTarget = servitor },
                    onDissolve = { dissolveTarget = servitor },
                    onDelete = { onDeleteServitor(servitor.id) },
                  )
                }
              }
            }
          }
        }

        ServitorSectionTab.FORGE -> {
          item {
            ServitorForgeForm(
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
                note ->
                onCreateServitor(
                  name,
                  polarity,
                  purpose,
                  sustenance,
                  vessel,
                  trigger,
                  energy,
                  ack,
                  note,
                ) {
                  currentTab = ServitorSectionTab.DASHBOARD
                }
              },
            )
          }
        }

        ServitorSectionTab.GUIDES -> {
          items(ChaosCodexData.servitorGuides, key = { it.id }) { guide ->
            ServitorGuideCard(guide = guide)
          }
          item {
            Button(
              onClick = { currentTab = ServitorSectionTab.FORGE },
              modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.AddCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text("Proceed to Servitor Creation Forge")
            }
          }
        }
      }
    }
  }

  if (noteTarget != null) {
    EditServitorLogDialog(
      servitor = noteTarget!!,
      onDismiss = { noteTarget = null },
      onSave = { note, energy ->
        onUpdateNote(noteTarget!!, note, energy)
        noteTarget = null
      },
    )
  }

  if (dissolveTarget != null) {
    DissolveServitorDialog(
      servitor = dissolveTarget!!,
      onDismiss = { dissolveTarget = null },
      onConfirm = { closingNote ->
        onDissolveServitor(dissolveTarget!!, closingNote)
        dissolveTarget = null
      },
    )
  }
}

@Composable
private fun LawOfThreefoldWarningBanner() {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("threefold_warning_banner"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Filled.Warning,
        contentDescription = "Law of Threefold Warning",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(22.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "LAW OF THREEFOLD RETURN — ACTIVE GUARDRAIL",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
        Text(
          text =
            "Every servitor amplifies the emotional and ethical signature of its directive threefold. Monitor energy levels, never abandon a construct without dissolution, and treat malefic constructs strictly as cautionary warnings.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
    }
  }
}

@Composable
private fun ServitorTelemetryStrip(
  activeCount: Int,
  benevolentCount: Int,
  malevolentCount: Int,
  avgEnergy: Int,
  onOpenForge: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Live Construct Telemetry",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedButton(onClick = onOpenForge, modifier = Modifier.testTag("open_servitor_forge_btn")) {
          Icon(
            imageVector = Icons.Filled.AddCircleOutline,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text("New Servitor")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TelemetryStatBox(
          label = "ACTIVE",
          value = activeCount.toString(),
          accent = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
        TelemetryStatBox(
          label = "BENEVOLENT",
          value = benevolentCount.toString(),
          accent = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.weight(1f),
        )
        TelemetryStatBox(
          label = "MALEVOLENT",
          value = malevolentCount.toString(),
          accent = MaterialTheme.colorScheme.error,
          modifier = Modifier.weight(1f),
        )
        TelemetryStatBox(
          label = "AVG CHARGE",
          value = "$avgEnergy%",
          accent = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun TelemetryStatBox(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    shape = MaterialTheme.shapes.small,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ServitorTrackerCard(
  servitor: Servitor,
  onFeed: () -> Unit,
  onToggleDormant: () -> Unit,
  onEditNote: () -> Unit,
  onDissolve: () -> Unit,
  onDelete: () -> Unit,
) {
  val polarity = servitor.resolvedPolarity()
  val status = servitor.resolvedStatus()
  val isMalevolent = polarity == ServitorPolarity.MALEVOLENT
  val isDissolved = status == ServitorStatus.DISSOLVED

  val borderColor =
    when {
      isDissolved -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
      isMalevolent -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
      else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
    }

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.2.dp, borderColor),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("servitor_card_${servitor.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              color =
                if (isMalevolent) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
              shape = CircleShape,
            ) {
              Text(
                text = if (isMalevolent) "MALEVOLENT • CAUTION" else "BENEVOLENT",
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (isMalevolent) MaterialTheme.colorScheme.onErrorContainer
                  else MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.background,
              shape = CircleShape,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Text(
                text = status.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color =
                  when (status) {
                    ServitorStatus.ACTIVE -> MaterialTheme.colorScheme.primary
                    ServitorStatus.DORMANT -> MaterialTheme.colorScheme.secondary
                    ServitorStatus.DISSOLVED -> MaterialTheme.colorScheme.onSurfaceVariant
                  },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Text(
            text = servitor.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Delete servitor record",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (isMalevolent && !isDissolved) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Warning,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text =
                "Threefold Backlash Risk: Monitor for emotional strain and dissolve immediately if disharmony appears.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }

      Text(
        text = "Directive: ${servitor.purpose}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Resonance / Charge (${servitor.energyLevel}%)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Feedings: ${servitor.feedCount}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        LinearProgressIndicator(
          progress = { (servitor.energyLevel / 100f).coerceIn(0f, 1f) },
          color =
            when {
              isDissolved -> MaterialTheme.colorScheme.onSurfaceVariant
              isMalevolent -> MaterialTheme.colorScheme.error
              else -> MaterialTheme.colorScheme.tertiary
            },
          trackColor = MaterialTheme.colorScheme.background,
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        )
      }

      Text(
        text = "Vessel: ${servitor.vessel}  •  Fuel: ${servitor.sustenance}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Kill-Switch: ${servitor.dissolutionTrigger}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
      )
      if (servitor.lastLogNote.isNotBlank()) {
        Text(
          text = "Log: ${servitor.lastLogNote}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      if (!isDissolved) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onFeed,
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text("Feed", maxLines = 1)
          }
          OutlinedButton(
            onClick = onToggleDormant,
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector =
                if (status == ServitorStatus.ACTIVE) Icons.Filled.PauseCircleOutline
                else Icons.Filled.PlayCircleOutline,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(if (status == ServitorStatus.ACTIVE) "Rest" else "Wake", maxLines = 1)
          }
          IconButton(onClick = onEditNote) {
            Icon(
              imageVector = Icons.Filled.EditNote,
              contentDescription = "Log observation",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(onClick = onDissolve) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Dissolve servitor",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ServitorForgeForm(
  isSubmitting: Boolean,
  onCreateServitor: (
    name: String,
    polarity: ServitorPolarity,
    purpose: String,
    sustenance: String,
    vessel: String,
    dissolutionTrigger: String,
    initialEnergy: Long,
    threefoldAcknowledged: Boolean,
    initialLogNote: String,
  ) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var polarity by remember { mutableStateOf(ServitorPolarity.BENEVOLENT) }
  var purpose by remember { mutableStateOf("") }
  var sustenance by remember { mutableStateOf("Beeswax candlelight & morning gratitude") }
  var vessel by remember { mutableStateOf("Obsidian pocket stone & sigil card") }
  var dissolutionTrigger by remember { mutableStateOf("Burn sigil card and thank construct upon goal completion") }
  var initialEnergy by remember { mutableFloatStateOf(75f) }
  var threefoldAck by remember { mutableStateOf(false) }
  var initialNote by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Program New Astral Construct",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Polarity Selector
      Text(
        text = "Construct Polarity",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilterChip(
          selected = polarity == ServitorPolarity.BENEVOLENT,
          onClick = { polarity = ServitorPolarity.BENEVOLENT },
          label = { Text("Benevolent (Good)") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Shield,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
          modifier = Modifier.weight(1f).testTag("polarity_benevolent"),
        )
        FilterChip(
          selected = polarity == ServitorPolarity.MALEVOLENT,
          onClick = { polarity = ServitorPolarity.MALEVOLENT },
          label = { Text("Malevolent (Warn)") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Warning,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
          modifier = Modifier.weight(1f).testTag("polarity_malevolent"),
        )
      }

      if (polarity == ServitorPolarity.MALEVOLENT) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
          modifier = Modifier.fillMaxWidth().testTag("malevolent_threefold_caution"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "CRITICAL WARNING: LAW OF THREEFOLD RETURN",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
              text =
                "Programming a malevolent, coercive, or hostile servitor exposes the creator to psychological obsession, energy drain, and threefold karmic return. Maldeviur Group (Pty) Ltd. strongly advises redirecting your directive into protective, boundary-setting, or benevolent forms.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 80) name = it },
        label = { Text("Servitor Name (2–80 chars)") },
        placeholder = { Text("e.g. Aegis Lantern or Focus Weaver") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("servitor_name_input"),
      )

      OutlinedTextField(
        value = purpose,
        onValueChange = { if (it.length <= 400) purpose = it },
        label = { Text("Operational Purpose & Ethical Bounds") },
        placeholder = { Text("e.g. Guard deep studio focus and dissolve procrastination") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("servitor_purpose_input"),
      )

      OutlinedTextField(
        value = sustenance,
        onValueChange = { if (it.length <= 200) sustenance = it },
        label = { Text("Sustenance / Feeding Protocol") },
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = vessel,
        onValueChange = { if (it.length <= 150) vessel = it },
        label = { Text("Physical Vessel / Sigil Housing") },
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = dissolutionTrigger,
        onValueChange = { if (it.length <= 250) dissolutionTrigger = it },
        label = { Text("Kill-Switch / Dissolution Condition") },
        modifier = Modifier.fillMaxWidth(),
      )

      Column {
        Text(
          text = "Initial Ritual Charge: ${initialEnergy.roundToInt()}%",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Slider(
          value = initialEnergy,
          onValueChange = { initialEnergy = it },
          valueRange = 10f..100f,
        )
      }

      OutlinedTextField(
        value = initialNote,
        onValueChange = { if (it.length <= 300) initialNote = it },
        label = { Text("Initial Activation Note (Optional)") },
        maxLines = 2,
        modifier = Modifier.fillMaxWidth(),
      )

      Surface(
        color = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Checkbox(
            checked = threefoldAck,
            onCheckedChange = { threefoldAck = it },
            modifier = Modifier.testTag("threefold_ack_checkbox"),
          )
          Text(
            text =
              "I acknowledge the Law of Threefold Return, take full responsibility for this construct, and commit to dissolving it cleanly.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (validationError != null) {
        Text(
          text = validationError ?: "",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Button(
        onClick = {
          validationError =
            when {
              name.trim().length < 2 -> "Enter a servitor name (at least 2 characters)."
              purpose.trim().length < 5 -> "Describe the servitor's purpose (at least 5 characters)."
              sustenance.trim().length < 2 -> "Specify a feeding/sustenance protocol."
              vessel.trim().length < 2 -> "Specify a physical or symbolic vessel."
              dissolutionTrigger.trim().length < 2 -> "Specify a dissolution kill-switch."
              !threefoldAck -> "Acknowledge the Law of Threefold Return before forging."
              else -> null
            }
          if (validationError == null) {
            onCreateServitor(
              name.trim(),
              polarity,
              purpose.trim(),
              sustenance.trim(),
              vessel.trim(),
              dissolutionTrigger.trim(),
              initialEnergy.roundToInt().toLong(),
              true,
              initialNote.trim(),
            )
          }
        },
        enabled = !isSubmitting,
        colors =
          ButtonDefaults.buttonColors(
            containerColor =
              if (polarity == ServitorPolarity.MALEVOLENT) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary,
            contentColor =
              if (polarity == ServitorPolarity.MALEVOLENT) MaterialTheme.colorScheme.onError
              else MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("create_servitor_submit_btn"),
      ) {
        if (isSubmitting) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
          Text("Forge & Register Servitor")
        }
      }
    }
  }
}

@Composable
private fun ServitorGuideCard(guide: ServitorGuideSection) {
  Card(
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (guide.isWarning) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.surfaceVariant
      ),
    border =
      BorderStroke(
        1.dp,
        if (guide.isWarning) MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f),
      ),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color =
          if (guide.isWarning) MaterialTheme.colorScheme.error
          else MaterialTheme.colorScheme.tertiaryContainer,
        shape = CircleShape,
      ) {
        Text(
          text = guide.badge,
          style = MaterialTheme.typography.labelSmall,
          color =
            if (guide.isWarning) MaterialTheme.colorScheme.onError
            else MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Text(
        text = guide.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = guide.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      guide.points.forEach { bullet ->
        Text(
          text = "• $bullet",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun EmptyServitorDashboardCard(
  hasAnyServitors: Boolean,
  onCreateClick: () -> Unit,
  onReadGuidesClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.MenuBook,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(34.dp),
      )
      Text(
        text = if (hasAnyServitors) "No servitors match this filter" else "No active servitors tracked",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text =
          "Review the Benevolent vs. Malevolent programming guides and the Law of Threefold before forging your first construct.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onReadGuidesClick) { Text("Read Guides") }
        Button(onClick = onCreateClick) { Text("Create Servitor") }
      }
    }
  }
}

@Composable
private fun EditServitorLogDialog(
  servitor: Servitor,
  onDismiss: () -> Unit,
  onSave: (String, Long) -> Unit,
) {
  var note by remember { mutableStateOf(servitor.lastLogNote) }
  var energy by remember { mutableFloatStateOf(servitor.energyLevel.toFloat()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Update ${servitor.name} Log") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Resonance Level: ${energy.roundToInt()}%",
          style = MaterialTheme.typography.titleSmall,
        )
        Slider(value = energy, onValueChange = { energy = it }, valueRange = 0f..100f)
        OutlinedTextField(
          value = note,
          onValueChange = { if (it.length <= 300) note = it },
          label = { Text("Observation / Synchronicity Note") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(onClick = { onSave(note, energy.roundToInt().toLong()) }) { Text("Save Log") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun DissolveServitorDialog(
  servitor: Servitor,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var closingNote by remember {
    mutableStateOf("Purpose complete. Construct dissolved and energy reabsorbed.")
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Dissolve ${servitor.name}?") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text =
            "Dissolving permanently closes this construct on your dashboard and seals its status per your kill-switch: \"${servitor.dissolutionTrigger}\".",
          style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
          value = closingNote,
          onValueChange = { if (it.length <= 300) closingNote = it },
          label = { Text("Closing Reabsorption Note") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(closingNote) },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
      ) {
        Text("Dissolve & Reabsorb")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
