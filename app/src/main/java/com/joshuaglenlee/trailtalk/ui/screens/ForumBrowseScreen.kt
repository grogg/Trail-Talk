package com.joshuaglenlee.trailtalk.ui.screens

import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joshuaglenlee.trailtalk.data.AdBlockStats
import com.joshuaglenlee.trailtalk.data.ForumCatalog
import com.joshuaglenlee.trailtalk.data.ForumListPageData
import com.joshuaglenlee.trailtalk.data.MtbForum
import com.joshuaglenlee.trailtalk.data.ThreadPageData
import com.joshuaglenlee.trailtalk.ui.components.ForumPaginationRow
import com.joshuaglenlee.trailtalk.ui.components.ForumPostCard
import com.joshuaglenlee.trailtalk.ui.components.ForumThreadCard
import com.joshuaglenlee.trailtalk.ui.components.ForumWebViewContainer
import com.joshuaglenlee.trailtalk.ui.components.openInCustomTab
import com.joshuaglenlee.trailtalk.ui.theme.ShieldEmerald
import com.joshuaglenlee.trailtalk.viewmodel.BrowserUiState

@Composable
fun ForumBrowseScreen(
  webView: WebView,
  activeForum: MtbForum,
  allForums: List<MtbForum>,
  browserState: BrowserUiState,
  adBlockStats: AdBlockStats,
  isBookmarked: Boolean,
  onSelectForum: (MtbForum) -> Unit,
  onLoginActiveForum: (MtbForum) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSubmitSearch: (String) -> Unit,
  onImageClicked: (String, List<String>) -> Unit,
  onGoBack: () -> Unit,
  onGoForward: () -> Unit,
  onReload: () -> Unit,
  onClearCookiesAndReload: () -> Unit,
  onToggleCleanReader: () -> Unit,
  onToggleBookmark: () -> Unit,
  onOpenAdShieldSheet: () -> Unit,
  onOpenReplySheet: () -> Unit,
  onTriggerPhotoUpload: () -> Unit,
  onNavigateUrl: (String, String?) -> Unit,
  onDismissSecurityBanner: () -> Unit = {},
  isHostVisible: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val customTabToolbarColor = MaterialTheme.colorScheme.primary.toArgb()
  var isSearchExpanded by remember { mutableStateOf(false) }
  var isForumMenuExpanded by remember { mutableStateOf(false) }

  val currentForumName = remember(browserState.currentUrl, allForums, activeForum) {
    ForumCatalog.resolveForumName(browserState.currentUrl, allForums, activeForum)
  }

  Column(modifier = modifier.fillMaxSize()) {
    Surface(
      tonalElevation = 2.dp,
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onGoBack,
            enabled = browserState.canGoBack,
            modifier = Modifier.testTag("web_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }

          IconButton(
            onClick = onGoForward,
            enabled = browserState.canGoForward,
            modifier = Modifier.testTag("web_forward_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Forward",
            )
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = 4.dp),
          ) {
            Text(
              text = browserState.pageTitle,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = browserState.currentUrl.removePrefix("https://www.").removePrefix("https://"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = { isSearchExpanded = !isSearchExpanded },
            modifier = Modifier.testTag("browse_search_toggle_button"),
          ) {
            Icon(
              imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
              contentDescription = if (isSearchExpanded) "Close forum search" else "Search forum",
            )
          }

          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.testTag("bookmark_button"),
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark thread",
              tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
            )
          }

          IconButton(
            onClick = onReload,
            modifier = Modifier.testTag("web_reload_button"),
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reload page")
          }
        }

        // Forum Context, Mode Toggle (Forum / Reader), Sign In, and Ad-Shield bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
              .clip(CircleShape)
              .clickable { isForumMenuExpanded = !isForumMenuExpanded }
              .testTag("browse_forum_switcher"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Forum,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = currentForumName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Icon(
                imageVector = if (isForumMenuExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = "Switch MTB forum",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp),
              )
            }
          }

          FilterChip(
            selected = browserState.cleanReaderActive,
            onClick = onToggleCleanReader,
            label = {
              Text(if (browserState.cleanReaderActive) "Reader" else "Forum")
            },
            leadingIcon = {
              Icon(
                imageVector = if (browserState.cleanReaderActive) Icons.Default.Article else Icons.Default.Web,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("reader_mode_toggle"),
          )

          Spacer(Modifier.weight(1f))

          Surface(
            shape = CircleShape,
            color = if (adBlockStats.adShieldEnabled) {
              ShieldEmerald.copy(alpha = 0.14f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier
              .clip(CircleShape)
              .clickable(onClick = onOpenAdShieldSheet)
              .testTag("ad_shield_pill"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Ad-Shield stats",
                tint = if (adBlockStats.adShieldEnabled) ShieldEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = adBlockStats.sessionBlockedRequests.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = if (adBlockStats.adShieldEnabled) ShieldEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        AnimatedVisibility(visible = isForumMenuExpanded) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            HorizontalDivider()
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(allForums, key = { it.id }) { forum ->
                FilterChip(
                  selected = forum.id == activeForum.id,
                  onClick = {
                    isForumMenuExpanded = false
                    onSelectForum(forum)
                  },
                  label = { Text(forum.name) },
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  isForumMenuExpanded = false
                  onLoginActiveForum(activeForum)
                },
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sign In")
              }
              OutlinedButton(
                onClick = {
                  isForumMenuExpanded = false
                  openInCustomTab(context, browserState.currentUrl, customTabToolbarColor)
                },
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Default.Web, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Chrome Tab")
              }
            }
          }
        }

        AnimatedVisibility(visible = isSearchExpanded) {
          OutlinedTextField(
            value = browserState.browseSearchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search $currentForumName...") },
            singleLine = true,
            leadingIcon = {
              Icon(Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
              if (browserState.browseSearchQuery.isNotBlank()) {
                IconButton(
                  onClick = {
                    onSubmitSearch(browserState.browseSearchQuery)
                    isSearchExpanded = false
                  },
                  modifier = Modifier.testTag("browse_search_submit_button"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Submit search")
                }
              }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
              onSearch = {
                onSubmitSearch(browserState.browseSearchQuery)
                isSearchExpanded = false
              },
            ),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
              .testTag("browse_search_input"),
          )
        }

        AnimatedVisibility(visible = browserState.isLoading) {
          LinearProgressIndicator(
            progress = { (browserState.loadingProgress / 100f).coerceIn(0.05f, 1f) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    AnimatedVisibility(
      visible = browserState.isSecurityChallengeDetected &&
        browserState.lastError.isNullOrBlank(),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("security_challenge_banner"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Security check or WAF block detected",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Button(
            onClick = {
              openInCustomTab(context, browserState.currentUrl, customTabToolbarColor)
            },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("banner_open_chrome_tab_button"),
          ) {
            Text("Chrome Tab")
          }
          IconButton(
            onClick = onDismissSecurityBanner,
            modifier = Modifier.testTag("dismiss_security_banner_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Dismiss banner",
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      ForumWebViewContainer(
        webView = webView,
        isVisible = isHostVisible && !browserState.cleanReaderActive && browserState.lastError.isNullOrBlank(),
        modifier = Modifier.fillMaxSize(),
      )

      if (browserState.cleanReaderActive) {
        Surface(
          color = MaterialTheme.colorScheme.background,
          modifier = Modifier.fillMaxSize(),
        ) {
          CleanReaderView(
            forumName = currentForumName,
            isLoading = browserState.isLoading,
            loadingProgress = browserState.loadingProgress,
            isSecurityChallengeDetected = browserState.isSecurityChallengeDetected,
            threadData = browserState.parsedThread,
            forumListData = browserState.parsedForumList,
            onNavigateUrl = onNavigateUrl,
            onImageClick = onImageClicked,
            onReload = onReload,
            onSwitchToWebView = onToggleCleanReader,
            onOpenChromeTab = {
              openInCustomTab(context, browserState.currentUrl, customTabToolbarColor)
            },
          )
        }
      }

      if (!browserState.lastError.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.background,
          modifier = Modifier.fillMaxSize(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            ElevatedCard(
              shape = MaterialTheme.shapes.large,
              modifier = Modifier.widthIn(max = 460.dp),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Web,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(40.dp),
                )
                Text(
                  text = "Unable to load $currentForumName",
                  style = MaterialTheme.typography.titleLarge,
                  textAlign = TextAlign.Center,
                )
                val friendlyHint = when {
                  browserState.lastError.contains("ERR_HTTP_RESPONSE_CODE_FAILURE") ->
                    "$currentForumName rejected this request (${browserState.lastError}). Try resetting cookies or opening in an external browser if Cloudflare blocks emulator traffic."
                  browserState.lastError.contains("ERR_CONNECTION_RESET") ->
                    "The connection to $currentForumName was reset during the TLS handshake (${browserState.lastError}). Check connectivity or retry."
                  else -> browserState.lastError
                }
                Text(
                  text = friendlyHint,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Button(
                    onClick = onReload,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("error_retry_button"),
                  ) {
                    Text("Retry")
                  }
                  OutlinedButton(
                    onClick = onClearCookiesAndReload,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("error_clear_cookies_button"),
                  ) {
                    Text("Reset Cookies")
                  }
                }
                OutlinedButton(
                  onClick = {
                    openInCustomTab(context, browserState.currentUrl, customTabToolbarColor)
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("error_open_external_button"),
                ) {
                  Text("Open in Chrome Tab")
                }
              }
            }
          }
        }
      }

      val lowerUrl = browserState.currentUrl.lowercase()
      val isViewingThread = browserState.parsedThread != null ||
        lowerUrl.contains("/threads/") ||
        lowerUrl.contains("/thread/") ||
        lowerUrl.contains("/topic/") ||
        lowerUrl.contains("showthread.php") ||
        lowerUrl.contains("/forum/discuss/") ||
        lowerUrl.contains("listcomments") ||
        lowerUrl.contains("threadid=")
      val canShowThreadActions = browserState.isLoggedIn && isViewingThread && browserState.canReply

      if (canShowThreadActions) {
        Row(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SmallFloatingActionButton(
            onClick = onTriggerPhotoUpload,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.testTag("quick_upload_photo_button"),
          ) {
            Icon(
              imageVector = Icons.Default.AddPhotoAlternate,
              contentDescription = "Upload trail photo",
            )
          }

          ExtendedFloatingActionButton(
            onClick = onOpenReplySheet,
            icon = {
              Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null)
            },
            text = { Text("Reply") },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.testTag("open_reply_sheet_fab"),
          )
        }
      }
    }
  }
}

@Composable
private fun CleanReaderView(
  forumName: String,
  isLoading: Boolean,
  loadingProgress: Int,
  isSecurityChallengeDetected: Boolean,
  threadData: ThreadPageData?,
  forumListData: ForumListPageData?,
  onNavigateUrl: (String, String?) -> Unit,
  onImageClick: (String, List<String>) -> Unit,
  onReload: () -> Unit,
  onSwitchToWebView: () -> Unit,
  onOpenChromeTab: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    when {
      threadData != null && threadData.posts.isNotEmpty() -> {
        val allThreadImages = threadData.posts.flatMap { it.imageUrls }.distinct()
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "$forumName • ${threadData.forumName}".uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
              )
              Text(
                text = threadData.title,
                style = MaterialTheme.typography.headlineSmall,
              )
              Text(
                text = "Page ${threadData.currentPage} of ${threadData.totalPages} • ${threadData.posts.size} posts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          itemsIndexed(threadData.posts, key = { index, post -> "${index}_${post.id}" }) { _, post ->
            ForumPostCard(
              post = post,
              onImageClick = { clicked -> onImageClick(clicked, allThreadImages) },
            )
          }

          item {
            ForumPaginationRow(
              currentPage = threadData.currentPage,
              totalPages = threadData.totalPages,
              prevUrl = threadData.prevPageUrl,
              nextUrl = threadData.nextPageUrl,
              onNavigateUrl = onNavigateUrl,
            )
          }
        }
      }

      forumListData != null && (forumListData.threads.isNotEmpty() || forumListData.subforums.isNotEmpty()) -> {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = forumName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
              )
              Text(
                text = forumListData.title,
                style = MaterialTheme.typography.headlineSmall,
              )
            }
          }

          if (forumListData.subforums.isNotEmpty()) {
            item {
              Text(
                text = "Boards & Subforums",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            itemsIndexed(forumListData.subforums, key = { index, sub -> "sub_${index}_${sub.id}" }) { _, sub ->
              ElevatedCard(
                onClick = { onNavigateUrl(sub.url, sub.name) },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(text = sub.name, style = MaterialTheme.typography.titleMedium)
                  if (sub.description.isNotBlank()) {
                    Text(
                      text = sub.description,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }

          if (forumListData.threads.isNotEmpty()) {
            item {
              Text(
                text = "Threads",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
              )
            }
            itemsIndexed(forumListData.threads, key = { index, thread -> "thr_${index}_${thread.id}" }) { _, thread ->
              ForumThreadCard(
                thread = thread,
                onClick = { onNavigateUrl(thread.url, thread.title) },
              )
            }
          }

          item {
            ForumPaginationRow(
              currentPage = forumListData.currentPage,
              totalPages = forumListData.totalPages,
              prevUrl = forumListData.prevPageUrl,
              nextUrl = forumListData.nextPageUrl,
              onNavigateUrl = onNavigateUrl,
            )
          }
        }
      }

      isSecurityChallengeDetected -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(48.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = "$forumName Security Check",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Complete the human verification in Forum Mode (or open in Chrome Tab if this network IP is blocked) to load Reader cards.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(16.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onSwitchToWebView) {
              Text("Verify in Forum Mode")
            }
            OutlinedButton(onClick = onOpenChromeTab) {
              Text("Chrome Tab")
            }
          }
        }
      }

      isLoading -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          CircularProgressIndicator()
          Spacer(Modifier.height(14.dp))
          Text(
            text = "Loading $forumName...",
            style = MaterialTheme.typography.titleLarge,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Building Reader cards simultaneously with the live forum ($loadingProgress%).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(16.dp))
          OutlinedButton(onClick = onSwitchToWebView) {
            Text("Switch to Forum Mode")
          }
        }
      }

      else -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Default.Article,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = "No Reader Cards on This Page",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "This $forumName page does not contain a thread or board list yet (such as a sign-in or search form).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(16.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onReload) {
              Text("Refresh")
            }
            Button(onClick = onSwitchToWebView) {
              Text("Show Live Page")
            }
          }
        }
      }
    }
  }
}
