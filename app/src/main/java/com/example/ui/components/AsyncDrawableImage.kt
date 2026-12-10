package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object DrawableBitmapCache {
  private val cache = LruCache<Int, ImageBitmap>(8)

  fun get(resId: Int): ImageBitmap? = cache.get(resId)

  fun put(resId: Int, bitmap: ImageBitmap) {
    cache.put(resId, bitmap)
  }
}

@Composable
fun AsyncDrawableImage(
  @DrawableRes resId: Int,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val context = LocalContext.current
  val cached = DrawableBitmapCache.get(resId)

  val imageBitmap by
    produceState<ImageBitmap?>(initialValue = cached, resId) {
      if (value == null) {
        value =
          withContext(Dispatchers.IO) {
            DrawableBitmapCache.get(resId)
              ?: BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()?.also {
                DrawableBitmapCache.put(resId, it)
              }
          }
      }
    }

  Crossfade(
    targetState = imageBitmap,
    modifier = modifier,
    label = "asyncDrawableFade",
  ) { bitmap ->
    if (bitmap != null) {
      Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)
      )
    }
  }
}
