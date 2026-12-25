package com.joshuaglenlee.trailtalk.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.joshuaglenlee.trailtalk.data.ForumPost
import com.joshuaglenlee.trailtalk.data.ForumThread

@Composable
fun ForumThreadCard(
  thread: ForumThread,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier
      .fillMaxWidth()
      .testTag("reader_thread_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (thread.isSticky) {
          Icon(
            imageVector = Icons.Default.PushPin,
            contentDescription = "Pinned thread",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
          )
        }
        Text(
          text = thread.title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        if (thread.author.isNotBlank()) {
          Text(
            text = "By ${thread.author}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Spacer(Modifier.size(1.dp))
        }
        val metaText = buildList {
          if (thread.replyCount.isNotBlank() && thread.replyCount != "0") {
            add("${thread.replyCount} replies")
          }
          if (thread.lastPostTime.isNotBlank()) {
            add(thread.lastPostTime)
          }
        }.joinToString(" • ").ifBlank { "Open thread" }
        Text(
          text = metaText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun ForumPostCard(
  post: ForumPost,
  onImageClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    modifier = modifier
      .fillMaxWidth()
      .testTag("reader_post_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (!post.avatarUrl.isNullOrBlank()) {
            AsyncImage(
              model = post.avatarUrl,
              contentDescription = "${post.author} avatar",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape),
            )
          } else {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = post.author.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }

          Column {
            Text(
              text = post.author,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            if (post.timestamp.isNotBlank()) {
              Text(
                text = post.timestamp,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        if (post.postNumber.isNotBlank()) {
          Text(
            text = post.postNumber,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (!post.quoteText.isNullOrBlank()) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            if (!post.quoteAuthor.isNullOrBlank()) {
              Text(
                text = "${post.quoteAuthor} wrote:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.height(2.dp))
            }
            Text(
              text = post.quoteText,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 4,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (post.bodyText.isNotBlank()) {
        Text(
          text = post.bodyText,
          style = MaterialTheme.typography.bodyLarge,
        )
      }

      if (post.imageUrls.isNotEmpty()) {
        HorizontalDivider()
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(post.imageUrls) { imgUrl ->
            AsyncImage(
              model = imgUrl,
              contentDescription = "Post photo attachment",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(width = 180.dp, height = 132.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onImageClick(imgUrl) }
                .testTag("reader_post_image"),
            )
          }
        }
      }
    }
  }
}

@Composable
fun ForumPaginationRow(
  currentPage: Int,
  totalPages: Int,
  prevUrl: String?,
  nextUrl: String?,
  onNavigateUrl: (String, String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (totalPages <= 1 && prevUrl == null && nextUrl == null) return
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedButton(
      onClick = { prevUrl?.let { onNavigateUrl(it, null) } },
      enabled = prevUrl != null,
    ) {
      Text("Previous")
    }
    Text(
      text = "Page $currentPage / $totalPages",
      style = MaterialTheme.typography.labelLarge,
    )
    Button(
      onClick = { nextUrl?.let { onNavigateUrl(it, null) } },
      enabled = nextUrl != null,
    ) {
      Text("Next Page")
    }
  }
}
