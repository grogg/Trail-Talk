package com.joshuaglenlee.trailtalk.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joshuaglenlee.trailtalk.data.SavedForumItem
import com.joshuaglenlee.trailtalk.data.SavedItemType

@Composable
fun SavedThreadsScreen(
  savedItems: List<SavedForumItem>,
  recentItems: List<SavedForumItem>,
  onOpenItem: (String, String) -> Unit,
  onRemoveBookmark: (String) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSection by remember { mutableIntStateOf(0) }

  val groupedBookmarks = remember(savedItems) {
    savedItems.groupBy { it.forumName.ifBlank { "MTB Forum" } }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp)
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Saved & Recent",
          style = MaterialTheme.typography.headlineMedium,
        )
        if (selectedSection == 1 && recentItems.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Text("Clear History")
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = selectedSection == 0,
          onClick = { selectedSection = 0 },
          label = { Text("Bookmarks (${savedItems.size})") },
          leadingIcon = {
            Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.testTag("bookmarks_filter_chip"),
        )
        FilterChip(
          selected = selectedSection == 1,
          onClick = { selectedSection = 1 },
          label = { Text("History (${recentItems.size})") },
          leadingIcon = {
            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.testTag("history_filter_chip"),
        )
      }

      val activeList = if (selectedSection == 0) savedItems else recentItems

      if (activeList.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = if (selectedSection == 0) Icons.Default.Bookmark else Icons.Default.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(48.dp),
            )
            Text(
              text = if (selectedSection == 0) "No bookmarked threads yet" else "No recent threads yet",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = if (selectedSection == 0) {
                "Tap the bookmark icon while reading any MTB thread to save it under its forum."
              } else {
                "Threads and boards you visit in Browse will appear here for quick access."
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else if (selectedSection == 0) {
        LazyColumn(
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          groupedBookmarks.forEach { (forumName, itemsInForum) ->
            item(key = "forum_group_$forumName") {
              ForumGroupHeader(
                forumName = forumName,
                count = itemsInForum.size,
              )
            }
            items(itemsInForum, key = { "bm_${it.url}" }) { item ->
              SavedItemCard(
                item = item,
                showDelete = true,
                subtitleText = item.subtitle,
                onClick = { onOpenItem(item.url, item.title) },
                onDelete = { onRemoveBookmark(item.url) },
              )
            }
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(recentItems, key = { "hist_${it.url}" }) { item ->
            val subtitle = if (item.subtitle.contains(item.forumName)) {
              item.subtitle
            } else {
              "${item.forumName} • ${item.subtitle}"
            }
            SavedItemCard(
              item = item,
              showDelete = false,
              subtitleText = subtitle,
              onClick = { onOpenItem(item.url, item.title) },
              onDelete = {},
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ForumGroupHeader(
  forumName: String,
  count: Int,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 6.dp, bottom = 2.dp)
      .testTag("saved_forum_group_${forumName.lowercase().replace(" ", "_")}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Forum,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = forumName,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer,
    ) {
      Text(
        text = "$count saved",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      )
    }
  }
}

@Composable
private fun SavedItemCard(
  item: SavedForumItem,
  showDelete: Boolean,
  subtitleText: String,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  ElevatedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("saved_thread_card"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = if (item.type == SavedItemType.THREAD) Icons.Default.Forum else Icons.Default.Bookmark,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitleText,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (showDelete) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("remove_bookmark_button"),
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Remove bookmark",
          )
        }
      }
    }
  }
}
