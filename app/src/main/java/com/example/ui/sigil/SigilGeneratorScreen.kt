package com.example.ui.sigil

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Sigil
import com.example.data.model.SigilInkColor
import com.example.data.model.SigilStyle
import com.example.data.model.UiState
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.theme.AmethystViolet
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CrimsonWarning
import com.example.ui.theme.ParchmentIvory
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SigilGeneratorScreen(
  sigilsState: UiState<List<Sigil>>,
  isSubmitting: Boolean,
  onSaveSigil: (
    intent: String,
    reducedLetters: String,
    style: SigilStyle,
    inkColor: SigilInkColor,
    seed: Long,
    showOuterRing: Boolean,
    charged: Boolean,
    notes: String,
  ) -> Unit,
  onToggleCharged: (Sigil) -> Unit,
  onDeleteSigil: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var intentText by remember { mutableStateOf("I CHANNEL FOCUS AND CREATIVE CLARITY") }
  var stripVowels by remember { mutableStateOf(true) }
  var selectedStyle by remember { mutableStateOf(SigilStyle.CHAOSPHERE) }
  var selectedInk by remember { mutableStateOf(SigilInkColor.GOLD) }
  var seed by remember { mutableLongStateOf(418L) }
  var showOuterRing by remember { mutableStateOf(true) }
  var gnosisPulseActive by remember { mutableStateOf(false) }
  var ritualNotes by remember { mutableStateOf("") }

  val reduction = remember(intentText, stripVowels) {
    SigilEngine.reduceIntent(intentText, stripVowels)
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).align(Alignment.TopCenter),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header Photo Banner
      item {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(145.dp)
              .clip(MaterialTheme.shapes.large)
        ) {
          AsyncDrawableImage(
            resId = R.drawable.img_sigil_atelier,
            contentDescription = "Sigil drafting atelier photograph",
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
                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                      )
                  )
                )
          )
          Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "SPARE CIPHER & GEOMETRIC FORGE",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Sigil Generator",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }

      // Statement of Intent Input & Reduction Engine
      item {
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
            OutlinedTextField(
              value = intentText,
              onValueChange = { if (it.length <= 240) intentText = it },
              label = { Text("Statement of Intent (Present Tense, Positive)") },
              placeholder = { Text("e.g. I WALK WITH CALM CONFIDENCE") },
              minLines = 2,
              maxLines = 3,
              modifier = Modifier.fillMaxWidth().testTag("sigil_intent_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Strip Vowels (Classic Spare Method)",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Removes A, E, I, O, U before deduplicating consonants",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = stripVowels,
                onCheckedChange = { stripVowels = it },
                modifier = Modifier.testTag("sigil_strip_vowels_switch"),
              )
            }

            // Live Letter Reduction Telemetry
            Surface(
              color = MaterialTheme.colorScheme.background,
              shape = MaterialTheme.shapes.small,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "1. NORMALIZED: ${reduction.normalizedInput.ifEmpty { "—" }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = "2. CONSONANTS: ${reduction.vowelsRemoved.ifEmpty { "—" }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = "3. CIPHER GLYPHS: ${reduction.uniqueGlyphs}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }

      // Live Interactive Sigil Canvas
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
          shape = MaterialTheme.shapes.large,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SigilCanvas(
              reducedLetters = reduction.uniqueGlyphs,
              style = selectedStyle,
              inkColor = selectedInk,
              seed = seed,
              showOuterRing = showOuterRing,
              pulseActive = gnosisPulseActive,
              modifier =
                Modifier.fillMaxWidth(0.82f)
                  .widthIn(max = 320.dp)
                  .aspectRatio(1f)
                  .testTag("sigil_preview_canvas"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { seed = Random.nextLong(100, 999999) },
                modifier = Modifier.weight(1f).testTag("sigil_randomize_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Reshape")
              }
              OutlinedButton(
                onClick = { gnosisPulseActive = !gnosisPulseActive },
                modifier = Modifier.weight(1f).testTag("sigil_gnosis_pulse_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Bolt,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(if (gnosisPulseActive) "End Gnosis" else "Gnosis Focus")
              }
            }
          }
        }
      }

      // Geometry Style & Ink Controls
      item {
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
            Text(
              text = "Sacred Geometry Matrix",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(SigilStyle.entries) { style ->
                FilterChip(
                  selected = selectedStyle == style,
                  onClick = { selectedStyle = style },
                  label = { Text(style.label) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
              }
            }

            Text(
              text = "Ritual Ink Palette",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(SigilInkColor.entries) { ink ->
                FilterChip(
                  selected = selectedInk == ink,
                  onClick = { selectedInk = ink },
                  label = { Text(ink.label) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Chaosphere Containment Ring",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Switch(
                checked = showOuterRing,
                onCheckedChange = { showOuterRing = it },
              )
            }

            OutlinedTextField(
              value = ritualNotes,
              onValueChange = { if (it.length <= 500) ritualNotes = it },
              label = { Text("Ritual Notes / Charging Method (Optional)") },
              placeholder = { Text("e.g. Charged under Waxing Crescent with rosemary incense") },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth(),
            )

            Button(
              onClick = {
                onSaveSigil(
                  intentText.trim().ifEmpty { "KIA FOCUS" },
                  reduction.uniqueGlyphs,
                  selectedStyle,
                  selectedInk,
                  seed,
                  showOuterRing,
                  gnosisPulseActive,
                  ritualNotes,
                )
              },
              enabled = !isSubmitting && intentText.isNotBlank(),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_sigil_button"),
            ) {
              if (isSubmitting) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = MaterialTheme.colorScheme.onPrimary,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(
                  imageVector = Icons.Filled.BookmarkAdd,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Save Sigil to Offline Grimoire")
              }
            }
          }
        }
      }

      // Saved Cloud Sigil Archive Header
      item {
        Text(
          text = "Your Archived Sigils",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      when (sigilsState) {
        is UiState.Loading -> {
          item {
            Box(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator()
            }
          }
        }
        is UiState.Error -> {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = sigilsState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        }
        is UiState.Success -> {
          val sigils = sigilsState.data
          if (sigils.isEmpty()) {
            item {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.AutoFixHigh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                  )
                  Text(
                    text = "No sigils archived yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Craft your statement of intent above, reshape its geometry, and save it to your offline grimoire.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            items(sigils, key = { it.id }) { sigil ->
              ArchivedSigilCard(
                sigil = sigil,
                onLoadIntoForge = {
                  intentText = sigil.intent
                  selectedStyle = sigil.resolvedStyle()
                  selectedInk = sigil.resolvedInkColor()
                  seed = sigil.seed
                  showOuterRing = sigil.showOuterRing
                  ritualNotes = sigil.notes
                },
                onToggleCharged = { onToggleCharged(sigil) },
                onDelete = { onDeleteSigil(sigil.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ArchivedSigilCard(
  sigil: Sigil,
  onLoadIntoForge: () -> Unit,
  onToggleCharged: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border =
      BorderStroke(
        1.dp,
        if (sigil.charged) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.outline,
      ),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().clickable(onClick = onLoadIntoForge),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.size(78.dp),
      ) {
        SigilCanvas(
          reducedLetters = sigil.reducedLetters,
          style = sigil.resolvedStyle(),
          inkColor = sigil.resolvedInkColor(),
          seed = sigil.seed,
          showOuterRing = sigil.showOuterRing,
          pulseActive = false,
          modifier = Modifier.fillMaxSize().padding(4.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color =
              if (sigil.charged) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surface,
            shape = CircleShape,
          ) {
            Text(
              text = if (sigil.charged) "CHARGED" else "DORMANT",
              style = MaterialTheme.typography.labelSmall,
              color =
                if (sigil.charged) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          Text(
            text = sigil.reducedLetters,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Text(
          text = sigil.intent,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (sigil.notes.isNotBlank()) {
          Text(
            text = sigil.notes,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        IconButton(onClick = onToggleCharged) {
          Icon(
            imageVector = if (sigil.charged) Icons.Filled.Verified else Icons.Filled.Bolt,
            contentDescription = "Toggle sigil charged state",
            tint =
              if (sigil.charged) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Delete sigil",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
fun SigilCanvas(
  reducedLetters: String,
  style: SigilStyle,
  inkColor: SigilInkColor,
  seed: Long,
  showOuterRing: Boolean,
  pulseActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val strokeColor =
    when (inkColor) {
      SigilInkColor.GOLD -> BurnishedGold
      SigilInkColor.CRIMSON -> CrimsonWarning
      SigilInkColor.AMETHYST -> AmethystViolet
      SigilInkColor.SILVER -> ParchmentIvory
    }

  val infiniteTransition = rememberInfiniteTransition(label = "gnosisPulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.25f,
      targetValue = 0.9f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1200),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseAlpha",
    )

  val normalizedVertices =
    remember(reducedLetters, style, seed) {
      SigilEngine.computeVertices(reducedLetters, style, seed)
    }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val minDim = minOf(w, h)
    val outerRadius = minDim * 0.44f

    // Subtle radial gnosis glow when active
    if (pulseActive) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(strokeColor.copy(alpha = pulseAlpha * 0.45f), Color.Transparent),
            center = Offset(cx, cy),
            radius = minDim * 0.49f,
          ),
        radius = minDim * 0.49f,
        center = Offset(cx, cy),
      )
    }

    // Outer containment geometry
    if (showOuterRing) {
      drawCircle(
        color = strokeColor.copy(alpha = 0.55f),
        radius = outerRadius,
        center = Offset(cx, cy),
        style = Stroke(width = minDim * 0.008f),
      )
      drawCircle(
        color = strokeColor.copy(alpha = 0.28f),
        radius = outerRadius * 0.86f,
        center = Offset(cx, cy),
        style = Stroke(width = minDim * 0.004f),
      )

      // 8 Chaosphere directional ticks
      for (i in 0 until 8) {
        val angle = i * (PI / 4.0)
        val innerR = outerRadius * 0.86f
        val outerR = outerRadius * 0.99f
        val start = Offset(cx + innerR * cos(angle).toFloat(), cy + innerR * sin(angle).toFloat())
        val end = Offset(cx + outerR * cos(angle).toFloat(), cy + outerR * sin(angle).toFloat())
        drawLine(
          color = strokeColor.copy(alpha = 0.7f),
          start = start,
          end = end,
          strokeWidth = minDim * 0.007f,
          cap = StrokeCap.Round,
        )
      }
    }

    // Kamea 3x3 faint grid markers when in KAMEA mode
    if (style == SigilStyle.KAMEA) {
      val gridCoords = listOf(0.22f, 0.50f, 0.78f)
      for (gx in gridCoords) {
        for (gy in gridCoords) {
          drawCircle(
            color = strokeColor.copy(alpha = 0.25f),
            radius = minDim * 0.012f,
            center = Offset(gx * w, gy * h),
          )
        }
      }
    }

    // Main Sigil Path
    if (normalizedVertices.isNotEmpty()) {
      val pts = normalizedVertices.map { Offset(it.x * w, it.y * h) }
      val path = Path()
      path.moveTo(pts.first().x, pts.first().y)

      if (style == SigilStyle.WITCHCRAFT && pts.size >= 3) {
        for (i in 1 until pts.size) {
          val prev = pts[i - 1]
          val curr = pts[i]
          val mid = Offset((prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
          path.quadraticTo(prev.x, prev.y, mid.x, mid.y)
        }
        path.lineTo(pts.last().x, pts.last().y)
      } else {
        for (i in 1 until pts.size) {
          path.lineTo(pts[i].x, pts[i].y)
        }
      }

      drawPath(
        path = path,
        color = strokeColor,
        style =
          Stroke(
            width = minDim * 0.018f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
          ),
      )

      // Start origin circle
      drawCircle(
        color = strokeColor,
        radius = minDim * 0.028f,
        center = pts.first(),
        style = Stroke(width = minDim * 0.012f),
      )

      // Terminal crossbar or arrowhead
      if (pts.size >= 2) {
        val last = pts.last()
        val prev = pts[pts.size - 2]
        val theta = atan2((last.y - prev.y).toDouble(), (last.x - prev.x).toDouble())
        val wingLen = minDim * 0.045f
        val leftAngle = theta + PI * 0.78
        val rightAngle = theta - PI * 0.78
        drawLine(
          color = strokeColor,
          start = last,
          end =
            Offset(
              last.x + wingLen * cos(leftAngle).toFloat(),
              last.y + wingLen * sin(leftAngle).toFloat(),
            ),
          strokeWidth = minDim * 0.015f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = strokeColor,
          start = last,
          end =
            Offset(
              last.x + wingLen * cos(rightAngle).toFloat(),
              last.y + wingLen * sin(rightAngle).toFloat(),
            ),
          strokeWidth = minDim * 0.015f,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}
