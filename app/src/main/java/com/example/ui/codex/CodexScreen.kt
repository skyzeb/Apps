package com.example.ui.codex

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.codex.ChaosCodexData
import com.example.data.codex.CodexArticle
import com.example.data.codex.CodexCategory
import com.example.data.codex.PhotoPlate
import com.example.ui.components.AsyncDrawableImage

@Composable
fun CodexScreen(
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf(CodexCategory.ALL) }
  var activeArticle by remember { mutableStateOf<CodexArticle?>(null) }
  var inspectedPlate by remember { mutableStateOf<PhotoPlate?>(null) }

  if (activeArticle != null) {
    BackHandler { activeArticle = null }
    CodexArticleDetailView(
      article = activeArticle!!,
      onBack = { activeArticle = null },
      modifier = modifier,
    )
    return
  }

  val filteredArticles =
    remember(selectedCategory) {
      if (selectedCategory == CodexCategory.ALL) {
        ChaosCodexData.articles
      } else {
        ChaosCodexData.articles.filter { it.category == selectedCategory }
      }
    }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).align(Alignment.TopCenter),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner with Maldeviur Group (Pty) Ltd. Attribution
      item {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(210.dp)
              .clip(MaterialTheme.shapes.large)
        ) {
          AsyncDrawableImage(
            resId = R.drawable.img_chaos_magick_altar,
            contentDescription = "Chaos Magick ritual altar photograph",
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
                        Color.Black.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                      )
                  )
                )
          )
          Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
              shape = CircleShape,
            ) {
              Text(
                text = "PUBLISHED BY MALDEVIUR GROUP (PTY) LTD.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Text(
              text = "The Chaos Codex",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Chaos Magick, Chaos Witchcraft, Field Photography & Threefold Ethics",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Field Photography Plates Gallery
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.PhotoLibrary,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Ritual Field Plates (Tap to Inspect)",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(ChaosCodexData.photoPlates, key = { it.id }) { plate ->
              PhotoPlateCard(
                plate = plate,
                onClick = { inspectedPlate = plate },
              )
            }
          }
        }
      }

      // Category Filter Chips
      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(CodexCategory.entries) { category ->
            val selected = selectedCategory == category
            FilterChip(
              selected = selected,
              onClick = { selectedCategory = category },
              label = { Text(category.label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
              modifier = Modifier.testTag("codex_filter_${category.name.lowercase()}"),
            )
          }
        }
      }

      // Articles List
      items(filteredArticles, key = { it.id }) { article ->
        CodexArticleCard(
          article = article,
          onClick = { activeArticle = article },
        )
      }

      // Persistent Colophon Footer
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Chaos Grimoire — Official Edition",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text =
                "Designed, engineered, and published by Maldeviur Group (Pty) Ltd. Content is provided for comparative esoteric study, symbolic mindfulness, and responsible Chaos practice.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (inspectedPlate != null) {
    PhotoPlateDialog(
      plate = inspectedPlate!!,
      onDismiss = { inspectedPlate = null },
    )
  }
}

@Composable
private fun PhotoPlateCard(
  plate: PhotoPlate,
  onClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.width(236.dp)
        .clickable(onClick = onClick)
        .testTag("photo_plate_${plate.id}"),
  ) {
    Column {
      AsyncDrawableImage(
        resId = plate.imageRes,
        contentDescription = plate.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(132.dp),
      )
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = plate.tradition.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = plate.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CodexArticleCard(
  article: CodexArticle,
  onClick: () -> Unit,
) {
  val isThreefold = article.category == CodexCategory.THREEFOLD_LAW
  Card(
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isThreefold) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.surfaceVariant
      ),
    border =
      BorderStroke(
        1.dp,
        if (isThreefold) MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.outline,
      ),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("codex_article_${article.id}"),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(144.dp)) {
        AsyncDrawableImage(
          resId = article.imageRes,
          contentDescription = article.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                )
              )
        )
        Row(
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color =
              if (isThreefold) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              if (isThreefold) {
                Icon(
                  imageVector = Icons.Filled.Warning,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onError,
                  modifier = Modifier.size(12.dp),
                )
              }
              Text(
                text = article.category.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (isThreefold) MaterialTheme.colorScheme.onError
                  else MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
        Row(
          modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "${article.readTimeMinutes} min read",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
          )
        }
      }

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = article.title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = article.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.AutoStories,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Open full chapter (${article.sections.size} sections)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun CodexArticleDetailView(
  article: CodexArticle,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 24.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
      AsyncDrawableImage(
        resId = article.imageRes,
        contentDescription = article.title,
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
                    Color.Black.copy(alpha = 0.45f),
                    MaterialTheme.colorScheme.background,
                  )
              )
            )
      )
      IconButton(
        onClick = onBack,
        modifier =
          Modifier.align(Alignment.TopStart)
            .padding(12.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .testTag("codex_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back to Codex",
          tint = Color.White,
        )
      }
      Column(
        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = article.category.label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = article.title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = article.imageCaption,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      // Key Takeaways Box
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "CORE PRINCIPLES",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          article.keyTakeaways.forEach { point ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp).size(16.dp),
              )
              Text(
                text = point,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Sections
      article.sections.forEach { section ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = section.heading,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = section.body,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun PhotoPlateDialog(
  plate: PhotoPlate,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = MaterialTheme.shapes.large,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth().padding(18.dp).widthIn(max = 620.dp),
    ) {
      Column {
        Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
          AsyncDrawableImage(
            resId = plate.imageRes,
            contentDescription = plate.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          IconButton(
            onClick = onDismiss,
            modifier =
              Modifier.align(Alignment.TopEnd)
                .padding(10.dp)
                .background(Color.Black.copy(alpha = 0.65f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Close plate preview",
              tint = Color.White,
            )
          }
        }
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = plate.tradition.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = plate.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = plate.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Archival Photography — Maldeviur Group (Pty) Ltd.",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }
  }
}
