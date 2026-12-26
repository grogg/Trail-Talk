package com.joshuaglenlee.trailtalk.ui.components

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage

@Composable
fun ImageViewerDialog(
  images: List<String>,
  startIndex: Int,
  onDismiss: () -> Unit,
) {
  if (images.isEmpty()) return
  val context = LocalContext.current
  val safeStart = startIndex.coerceIn(0, images.lastIndex)
  val pagerState = rememberPagerState(initialPage = safeStart, pageCount = { images.size })

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black),
    ) {
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
      ) { page ->
        ZoomableImagePage(imageUrl = images[page])
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .displayCutoutPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = Color.Black.copy(alpha = 0.65f),
        ) {
          Text(
            text = "${pagerState.currentPage + 1} / ${images.size}",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.65f),
          ) {
            IconButton(
              onClick = {
                val url = images[pagerState.currentPage]
                runCatching {
                  context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                }
              },
              modifier = Modifier.testTag("open_image_external_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open image externally",
                tint = Color.White,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.65f),
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_image_viewer_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close photo viewer",
                tint = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ZoomableImagePage(imageUrl: String) {
  var scale by remember(imageUrl) { mutableFloatStateOf(1f) }
  var offset by remember(imageUrl) { mutableStateOf(Offset.Zero) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .pointerInput(imageUrl) {
        detectTapGestures(
          onDoubleTap = {
            if (scale > 1.1f) {
              scale = 1f
              offset = Offset.Zero
            } else {
              scale = 2.5f
            }
          },
        )
      }
      .pointerInput(imageUrl) {
        detectTransformGestures { _, pan, zoom, _ ->
          val nextScale = (scale * zoom).coerceIn(1f, 4.5f)
          scale = nextScale
          offset = if (nextScale > 1.02f) {
            offset + pan
          } else {
            Offset.Zero
          }
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    SubcomposeAsyncImage(
      model = imageUrl,
      contentDescription = "Thread attachment photo",
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer(
          scaleX = scale,
          scaleY = scale,
          translationX = offset.x,
          translationY = offset.y,
        ),
      loading = {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
      },
      error = {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = "Unable to load photo",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
    )
  }
}
