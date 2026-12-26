package com.joshuaglenlee.trailtalk

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.joshuaglenlee.trailtalk.data.ForumCatalog
import com.joshuaglenlee.trailtalk.ui.components.AdShieldSheet
import com.joshuaglenlee.trailtalk.ui.components.AddCustomForumDialog
import com.joshuaglenlee.trailtalk.ui.components.ImageViewerDialog
import com.joshuaglenlee.trailtalk.ui.components.ReplyComposerSheet
import com.joshuaglenlee.trailtalk.ui.components.rememberRetainedForumWebView
import com.joshuaglenlee.trailtalk.ui.screens.ExploreForumsScreen
import com.joshuaglenlee.trailtalk.ui.screens.ForumBrowseScreen
import com.joshuaglenlee.trailtalk.ui.screens.SavedThreadsScreen
import com.joshuaglenlee.trailtalk.ui.theme.TrailTalkTheme
import com.joshuaglenlee.trailtalk.viewmodel.TrailTalkViewModel

private const val ROUTE_EXPLORE = "explore"
private const val ROUTE_BROWSE = "browse"
private const val ROUTE_SAVED = "saved"

private data class TrailNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
    )
    setContent {
      TrailTalkTheme {
        TrailTalkApp()
      }
    }
  }
}

@Composable
fun TrailTalkApp(
  viewModel: TrailTalkViewModel = viewModel(),
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_EXPLORE

  val allForums by viewModel.allForums.collectAsStateWithLifecycle()
  val activeForum by viewModel.activeForum.collectAsStateWithLifecycle()
  val browserState by viewModel.browserState.collectAsStateWithLifecycle()
  val adBlockStats by viewModel.adBlockStats.collectAsStateWithLifecycle()
  val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
  val recentItems by viewModel.recentItems.collectAsStateWithLifecycle()

  val retainedWebView = rememberRetainedForumWebView(
    initialUrl = browserState.currentUrl,
    forums = allForums,
    adShieldEnabled = adBlockStats.adShieldEnabled,
    webCommands = viewModel.webCommands,
    onPageStarted = viewModel::onWebPageStarted,
    onProgressChanged = viewModel::onWebProgressChanged,
    onTitleAndNavUpdated = viewModel::onWebTitleAndNavUpdated,
    onPageFinished = viewModel::onWebPageFinished,
    onWebError = viewModel::onWebError,
    onBlockedRequest = viewModel::recordBlockedRequest,
    onDomExtracted = viewModel::onDomExtracted,
    onImageClicked = viewModel::openImageViewer,
    onNotifyMessage = viewModel::notifyMessage,
    onChallengeDetected = viewModel::onChallengeDetected,
  )

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  BackHandler(enabled = currentRoute == ROUTE_BROWSE && (browserState.cleanReaderActive || browserState.canGoBack)) {
    if (browserState.canGoBack) {
      viewModel.goBack()
    } else if (browserState.cleanReaderActive) {
      viewModel.setCleanReaderMode(false)
    }
  }

  val navItems = remember {
    listOf(
      TrailNavItem(
        route = ROUTE_EXPLORE,
        label = "Explore",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore",
      ),
      TrailNavItem(
        route = ROUTE_BROWSE,
        label = "Browse",
        selectedIcon = Icons.Filled.Forum,
        unselectedIcon = Icons.Outlined.Forum,
        testTag = "nav_browse",
      ),
      TrailNavItem(
        route = ROUTE_SAVED,
        label = "Saved",
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved",
      ),
    )
  }

  val navigateToTab: (String) -> Unit = { route ->
    if (currentRoute != route) {
      navController.navigate(route) {
        popUpTo(ROUTE_EXPLORE) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  val openInBrowse: (String, String?) -> Unit = { url, titleHint ->
    viewModel.openUrlInBrowser(url, titleHint)
    navigateToTab(ROUTE_BROWSE)
  }

  val isCurrentBookmarked = savedItems.any { it.url == browserState.currentUrl }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 700.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar {
            navItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavigationRail) {
          NavigationRail {
            navItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          val isBrowseTab = currentRoute == ROUTE_BROWSE
          ForumBrowseScreen(
            webView = retainedWebView,
            activeForum = activeForum,
            allForums = allForums,
            browserState = browserState,
            adBlockStats = adBlockStats,
            isBookmarked = isCurrentBookmarked,
            onSelectForum = viewModel::selectForumAndBrowse,
            onLoginActiveForum = viewModel::selectForumAndLogin,
            onSearchQueryChange = viewModel::updateBrowseSearchQuery,
            onSubmitSearch = viewModel::searchInActiveForum,
            onImageClicked = viewModel::openImageViewer,
            onGoBack = viewModel::goBack,
            onGoForward = viewModel::goForward,
            onReload = viewModel::reload,
            onClearCookiesAndReload = viewModel::clearCookiesAndReload,
            onToggleCleanReader = viewModel::toggleCleanReaderMode,
            onToggleBookmark = viewModel::toggleBookmarkCurrent,
            onOpenAdShieldSheet = { viewModel.openAdShieldSheet(true) },
            onOpenReplySheet = viewModel::openReplySheet,
            onTriggerPhotoUpload = viewModel::triggerPhotoUploadOnPage,
            onNavigateUrl = openInBrowse,
            onDismissSecurityBanner = viewModel::dismissSecurityChallengeBanner,
            isHostVisible = isBrowseTab,
            modifier = Modifier
              .fillMaxSize()
              .zIndex(if (isBrowseTab) 1f else 0f),
          )

          if (!isBrowseTab) {
            Surface(
              color = MaterialTheme.colorScheme.background,
              modifier = Modifier
                .fillMaxSize()
                .zIndex(0.5f)
                .pointerInput(Unit) {
                  awaitPointerEventScope {
                    while (true) {
                      awaitPointerEvent().changes.forEach { it.consume() }
                    }
                  }
                },
            ) {}
          }

          NavHost(
            navController = navController,
            startDestination = ROUTE_EXPLORE,
            modifier = Modifier
              .fillMaxSize()
              .zIndex(if (isBrowseTab) 0f else 1f),
          ) {
            composable(ROUTE_EXPLORE) {
              ExploreForumsScreen(
                forums = allForums,
                activeForum = activeForum,
                adBlockStats = adBlockStats,
                filterQuery = browserState.forumFilterQuery,
                onFilterQueryChange = viewModel::updateForumFilterQuery,
                onSelectForumBrowse = { forum ->
                  viewModel.selectForumAndBrowse(forum)
                  navigateToTab(ROUTE_BROWSE)
                },
                onSelectForumLogin = { forum ->
                  viewModel.selectForumAndLogin(forum)
                  navigateToTab(ROUTE_BROWSE)
                },
                onOpenDirectUrl = { rawUrl ->
                  openInBrowse(rawUrl, null)
                },
                onOpenAddForumDialog = { viewModel.setAddForumDialogOpen(true) },
                onRemoveCustomForum = viewModel::removeCustomForum,
                onOpenAdShieldSheet = { viewModel.openAdShieldSheet(true) },
              )
            }

            composable(ROUTE_BROWSE) {
              Box(modifier = Modifier.fillMaxSize())
            }

            composable(ROUTE_SAVED) {
              SavedThreadsScreen(
                savedItems = savedItems,
                recentItems = recentItems,
                onOpenItem = { url, title ->
                  openInBrowse(url, title)
                },
                onRemoveBookmark = viewModel::removeBookmark,
                onClearHistory = viewModel::clearHistory,
              )
            }
          }
        }
      }
    }
  }

  if (browserState.isImageViewerOpen) {
    ImageViewerDialog(
      images = browserState.viewerImages,
      startIndex = browserState.viewerStartIndex,
      onDismiss = viewModel::closeImageViewer,
    )
  }

  if (browserState.isReplySheetOpen) {
    val activeForumName = ForumCatalog.resolveForumName(
      url = browserState.currentUrl,
      forums = allForums,
      fallbackForum = activeForum,
    )
    ReplyComposerSheet(
      forumName = activeForumName,
      threadTitle = browserState.pageTitle,
      replyDraft = browserState.replyDraft,
      isLoggedIn = browserState.isLoggedIn,
      canReply = browserState.canReply,
      onDraftChange = viewModel::updateReplyDraft,
      onAttachPhoto = {
        viewModel.setCleanReaderMode(false)
        viewModel.triggerPhotoUploadOnPage()
      },
      onSubmitReply = viewModel::submitReplyFromSheet,
      onOpenSignIn = {
        val targetForum = ForumCatalog.resolveForumForUrl(browserState.currentUrl, allForums) ?: activeForum
        viewModel.selectForumAndLogin(targetForum)
        navigateToTab(ROUTE_BROWSE)
      },
      onDismiss = viewModel::closeReplySheet,
    )
  }

  if (browserState.isAdShieldSheetOpen) {
    AdShieldSheet(
      stats = adBlockStats,
      onToggleShield = viewModel::toggleAdShield,
      onDismiss = { viewModel.openAdShieldSheet(false) },
    )
  }

  if (browserState.isAddForumDialogOpen) {
    AddCustomForumDialog(
      onConfirm = viewModel::addCustomForum,
      onDismiss = { viewModel.setAddForumDialogOpen(false) },
    )
  }
}
