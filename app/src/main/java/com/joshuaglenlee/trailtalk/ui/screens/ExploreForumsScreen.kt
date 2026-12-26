package com.joshuaglenlee.trailtalk.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joshuaglenlee.trailtalk.R
import com.joshuaglenlee.trailtalk.data.AdBlockStats
import com.joshuaglenlee.trailtalk.data.MtbForum
import com.joshuaglenlee.trailtalk.ui.theme.ShieldEmerald

@Composable
fun ExploreForumsScreen(
  forums: List<MtbForum>,
  activeForum: MtbForum,
  adBlockStats: AdBlockStats,
  filterQuery: String,
  onFilterQueryChange: (String) -> Unit,
  onSelectForumBrowse: (MtbForum) -> Unit,
  onSelectForumLogin: (MtbForum) -> Unit,
  onOpenDirectUrl: (String) -> Unit,
  onOpenAddForumDialog: () -> Unit,
  onRemoveCustomForum: (String) -> Unit,
  onOpenAdShieldSheet: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredForums = remember(forums, filterQuery) {
    val q = filterQuery.trim().lowercase()
    if (q.isBlank()) {
      forums
    } else {
      forums.filter { f ->
        f.name.lowercase().contains(q) ||
          f.host.lowercase().contains(q) ||
          f.platformTag.lowercase().contains(q) ||
          f.description.lowercase().contains(q)
      }
    }
  }

  val looksLikeUrl = remember(filterQuery) {
    val t = filterQuery.trim()
    t.contains(".") && !t.contains(" ") && t.length >= 4
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        TrailHeroHeader(
          adBlockStats = adBlockStats,
          onOpenAdShieldSheet = onOpenAdShieldSheet,
          onOpenActiveForum = { onSelectForumBrowse(activeForum) },
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = filterQuery,
            onValueChange = onFilterQueryChange,
            placeholder = { Text("Filter MTB forums or paste URL...") },
            singleLine = true,
            leadingIcon = {
              Icon(Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
              if (filterQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onFilterQueryChange("") },
                  modifier = Modifier.testTag("clear_forum_filter_button"),
                ) {
                  Icon(Icons.Default.Close, contentDescription = "Clear filter")
                }
              }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(
              onGo = {
                if (looksLikeUrl) {
                  onOpenDirectUrl(filterQuery)
                } else {
                  filteredForums.firstOrNull()?.let(onSelectForumBrowse)
                }
              },
            ),
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("forum_filter_input"),
          )

          FilledTonalButton(
            onClick = onOpenAddForumDialog,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            modifier = Modifier.testTag("add_forum_button"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add")
          }
        }
      }

      if (looksLikeUrl) {
        item {
          ElevatedCard(
            onClick = { onOpenDirectUrl(filterQuery) },
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.elevatedCardColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_typed_url_card"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Open in Browse",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = filterQuery.trim(),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open forum URL",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "MTB Communities",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Choose a forum to browse or sign in to your account",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = "${filteredForums.size} forums",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      if (filteredForums.isEmpty()) {
        item {
          ElevatedCard(
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Forum,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "No matching forum in catalog",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Add any mountain biking forum URL so you can sign in and read it in Browse.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = onOpenAddForumDialog,
                modifier = Modifier.testTag("empty_add_forum_button"),
              ) {
                Text("Add Custom MTB Forum")
              }
            }
          }
        }
      } else {
        items(filteredForums, key = { it.id }) { forum ->
          ForumDirectoryCard(
            forum = forum,
            isActive = forum.id == activeForum.id,
            onBrowse = { onSelectForumBrowse(forum) },
            onSignIn = { onSelectForumLogin(forum) },
            onRemove = { onRemoveCustomForum(forum.id) },
          )
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun TrailHeroHeader(
  adBlockStats: AdBlockStats,
  onOpenAdShieldSheet: () -> Unit,
  onOpenActiveForum: () -> Unit,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.extraLarge,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
    modifier = Modifier
      .fillMaxWidth()
      .height(196.dp)
      .clip(MaterialTheme.shapes.extraLarge)
      .clickable(onClick = onOpenActiveForum)
      .testTag("hero_open_forums_card"),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_trail_hero_1797041972141),
        contentDescription = "Pacific Northwest mountain bike trail",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Black.copy(alpha = 0.25f),
                Color.Black.copy(alpha = 0.80f),
              ),
            ),
          ),
      )

      Surface(
        shape = CircleShape,
        color = if (adBlockStats.adShieldEnabled) {
          ShieldEmerald.copy(alpha = 0.92f)
        } else {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
        },
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(14.dp)
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .clickable(onClick = onOpenAdShieldSheet)
          .testTag("hero_ad_shield_badge"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = "Ad-Shield status",
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (adBlockStats.adShieldEnabled) {
              "Ad-Free • ${adBlockStats.totalBlockedRequests} blocked"
            } else {
              "Ad-Shield Paused"
            },
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
          )
        }
      }

      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "TrailTalk for MTB",
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
        )
        Text(
          text = "All mountain biking forums in one ad-free reader & browser.",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.90f),
        )
      }
    }
  }
}

@Composable
private fun ForumDirectoryCard(
  forum: MtbForum,
  isActive: Boolean,
  onBrowse: () -> Unit,
  onSignIn: () -> Unit,
  onRemove: () -> Unit,
) {
  ElevatedCard(
    onClick = onBrowse,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("forum_card_${forum.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = if (isActive) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.primaryContainer
          },
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Forum,
              contentDescription = null,
              tint = if (isActive) {
                MaterialTheme.colorScheme.onPrimary
              } else {
                MaterialTheme.colorScheme.onPrimaryContainer
              },
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = forum.name,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (isActive) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected forum",
                tint = ShieldEmerald,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Text(
            text = "${forum.platformTag} • ${forum.host}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (forum.isCustom) {
          IconButton(
            onClick = onRemove,
            modifier = Modifier.testTag("remove_custom_forum_${forum.id}"),
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Remove ${forum.name}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (forum.description.isNotBlank()) {
        Text(
          text = forum.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onSignIn,
          modifier = Modifier
            .weight(1f)
            .testTag("forum_login_${forum.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Login,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Sign In")
        }

        Button(
          onClick = onBrowse,
          modifier = Modifier
            .weight(1f)
            .testTag("forum_browse_${forum.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Browse")
        }
      }
    }
  }
}
