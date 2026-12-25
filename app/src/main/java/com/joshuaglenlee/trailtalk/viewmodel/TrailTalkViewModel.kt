package com.joshuaglenlee.trailtalk.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.joshuaglenlee.trailtalk.data.AdBlockStats
import com.joshuaglenlee.trailtalk.data.ForumCatalog
import com.joshuaglenlee.trailtalk.data.ForumListPageData
import com.joshuaglenlee.trailtalk.data.ForumParser
import com.joshuaglenlee.trailtalk.data.MtbForum
import com.joshuaglenlee.trailtalk.data.SavedForumItem
import com.joshuaglenlee.trailtalk.data.SavedItemType
import com.joshuaglenlee.trailtalk.data.ThreadPageData
import com.joshuaglenlee.trailtalk.data.TrailTalkPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface WebActionCommand {
  data class LoadUrl(val url: String) : WebActionCommand
  data object GoBack : WebActionCommand
  data object GoForward : WebActionCommand
  data object Reload : WebActionCommand
  data object ClearCookiesAndReload : WebActionCommand
  data class SubmitReply(val text: String) : WebActionCommand
  data object TriggerAttachmentUpload : WebActionCommand
  data object ReextractDom : WebActionCommand
}

data class BrowserUiState(
  val currentUrl: String = ForumCatalog.defaultForum().homeUrl,
  val pageTitle: String = ForumCatalog.defaultForum().name,
  val loadingProgress: Int = 0,
  val isLoading: Boolean = false,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val isLoggedIn: Boolean = false,
  val canReply: Boolean = false,
  val parsedThread: ThreadPageData? = null,
  val parsedForumList: ForumListPageData? = null,
  val cleanReaderActive: Boolean = false,
  val isReplySheetOpen: Boolean = false,
  val replyDraft: String = "",
  val viewerImages: List<String> = emptyList(),
  val viewerStartIndex: Int = 0,
  val isImageViewerOpen: Boolean = false,
  val isAdShieldSheetOpen: Boolean = false,
  val isAddForumDialogOpen: Boolean = false,
  val forumFilterQuery: String = "",
  val browseSearchQuery: String = "",
  val isSecurityChallengeDetected: Boolean = false,
  val lastError: String? = null,
)

class TrailTalkViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs = TrailTalkPreferences(application.applicationContext)
  private val parser = ForumParser()

  val allForums: StateFlow<List<MtbForum>> = prefs.customForumsFlow
    .combine(MutableStateFlow(ForumCatalog.builtInForums)) { custom, builtIn ->
      builtIn + custom
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ForumCatalog.builtInForums)

  val activeForum: StateFlow<MtbForum> = combine(
    prefs.activeForumIdFlow,
    allForums,
  ) { activeId, forums ->
    forums.firstOrNull { it.id == activeId } ?: ForumCatalog.defaultForum()
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ForumCatalog.defaultForum())

  private val _browserState = MutableStateFlow(BrowserUiState())
  val browserState: StateFlow<BrowserUiState> = _browserState.asStateFlow()

  private val _sessionBlockedCount = MutableStateFlow(0)
  private val _lastBlockedHost = MutableStateFlow<String?>(null)

  val adBlockStats: StateFlow<AdBlockStats> = combine(
    prefs.totalAdsBlockedFlow,
    _sessionBlockedCount,
    prefs.adShieldEnabledFlow,
    _lastBlockedHost,
  ) { total, session, enabled, lastHost ->
    AdBlockStats(
      totalBlockedRequests = total,
      sessionBlockedRequests = session,
      adShieldEnabled = enabled,
      lastBlockedHost = lastHost,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdBlockStats())

  val savedItems: StateFlow<List<SavedForumItem>> = prefs.savedItemsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val recentItems: StateFlow<List<SavedForumItem>> = prefs.recentItemsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _webCommands = Channel<WebActionCommand>(Channel.BUFFERED)
  val webCommands: Flow<WebActionCommand> = _webCommands.receiveAsFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  private var hasUserNavigated = false

  init {
    viewModelScope.launch {
      val savedId = prefs.activeForumIdFlow.first()
      val custom = prefs.customForumsFlow.first()
      val forums = ForumCatalog.builtInForums + custom
      val targetForum = forums.firstOrNull { it.id == savedId }
      if (!hasUserNavigated && targetForum != null && targetForum.homeUrl != _browserState.value.currentUrl) {
        openUrlInBrowser(targetForum.homeUrl, targetForum.name, targetForum)
      }
    }
  }

  fun updateForumFilterQuery(query: String) {
    _browserState.update { it.copy(forumFilterQuery = query) }
  }

  fun updateBrowseSearchQuery(query: String) {
    _browserState.update { it.copy(browseSearchQuery = query) }
  }

  fun setAddForumDialogOpen(open: Boolean) {
    _browserState.update { it.copy(isAddForumDialogOpen = open) }
  }

  fun addCustomForum(name: String, homeUrl: String, loginUrl: String?) {
    val cleanName = name.trim()
    val cleanHome = homeUrl.trim()
    if (cleanName.isBlank() || cleanHome.isBlank()) {
      _snackbarEvents.tryEmit("Enter a forum name and URL")
      return
    }
    val forum = ForumCatalog.buildCustomForum(cleanName, cleanHome, loginUrl)
    viewModelScope.launch {
      prefs.addCustomForum(forum)
      prefs.setActiveForumId(forum.id)
      _browserState.update { it.copy(isAddForumDialogOpen = false) }
      _snackbarEvents.tryEmit("Added ${forum.name} to Explore")
    }
  }

  fun removeCustomForum(forumId: String) {
    viewModelScope.launch {
      prefs.removeCustomForum(forumId)
      if (activeForum.value.id == forumId) {
        prefs.setActiveForumId(ForumCatalog.defaultForum().id)
      }
      _snackbarEvents.tryEmit("Removed custom forum")
    }
  }

  fun selectForumAndBrowse(forum: MtbForum) {
    viewModelScope.launch {
      prefs.setActiveForumId(forum.id)
    }
    openUrlInBrowser(forum.homeUrl, forum.name, forum)
  }

  fun selectForumAndLogin(forum: MtbForum) {
    viewModelScope.launch {
      prefs.setActiveForumId(forum.id)
    }
    _browserState.update { it.copy(cleanReaderActive = false) }
    openUrlInBrowser(forum.loginUrl, "Sign In • ${forum.name}", forum)
  }

  fun openUrlInBrowser(url: String, titleHint: String? = null, forumHint: MtbForum? = null) {
    hasUserNavigated = true
    val baseForum = forumHint ?: ForumCatalog.resolveForumForUrl(url, allForums.value) ?: activeForum.value
    val normalized = ForumCatalog.normalizeWebUrl(url, baseForum.homeUrl)
    ForumCatalog.resolveForumForUrl(normalized, allForums.value)?.let { matched ->
      viewModelScope.launch { prefs.setActiveForumId(matched.id) }
    }
    _browserState.update {
      it.copy(
        currentUrl = normalized,
        pageTitle = titleHint?.takeIf { t -> t.isNotBlank() } ?: baseForum.name,
        parsedThread = null,
        parsedForumList = null,
        canReply = false,
        isSecurityChallengeDetected = false,
        lastError = null,
      )
    }
    _webCommands.trySend(WebActionCommand.LoadUrl(normalized))
  }

  fun searchInActiveForum(query: String) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    val forum = activeForum.value
    val searchUrl = ForumCatalog.buildSearchUrl(forum, trimmed)
    openUrlInBrowser(searchUrl, "Search ${forum.name}: $trimmed", forum)
  }

  fun onWebPageStarted(url: String) {
    ForumCatalog.resolveForumForUrl(url, allForums.value)?.let { matched ->
      if (matched.id != activeForum.value.id) {
        viewModelScope.launch { prefs.setActiveForumId(matched.id) }
      }
    }
    _browserState.update { state ->
      val isNewPage = url.substringBefore('#') != state.currentUrl.substringBefore('#')
      state.copy(
        currentUrl = url,
        isLoading = true,
        loadingProgress = 12,
        parsedThread = if (isNewPage) null else state.parsedThread,
        parsedForumList = if (isNewPage) null else state.parsedForumList,
        canReply = if (isNewPage) false else state.canReply,
        isSecurityChallengeDetected = false,
        lastError = null,
      )
    }
  }

  fun onWebProgressChanged(progress: Int) {
    _browserState.update {
      it.copy(
        loadingProgress = progress,
        isLoading = progress < 100,
      )
    }
  }

  fun onWebTitleAndNavUpdated(
    url: String,
    title: String?,
    canGoBack: Boolean,
    canGoForward: Boolean,
  ) {
    val cleanTitle = title
      ?.substringBefore(" | ")
      ?.trim()
      ?.takeIf { it.isNotBlank() && !it.startsWith("http") }

    val isChallenge = isSecurityPage(url, title)
    _browserState.update { state ->
      state.copy(
        currentUrl = url,
        pageTitle = cleanTitle ?: state.pageTitle,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        isSecurityChallengeDetected = state.isSecurityChallengeDetected || isChallenge,
      )
    }
  }

  fun onWebPageFinished(url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
    val isChallenge = isSecurityPage(url, title)
    onWebTitleAndNavUpdated(url, title, canGoBack, canGoForward)
    _browserState.update {
      it.copy(
        isLoading = false,
        loadingProgress = 100,
        isSecurityChallengeDetected = isChallenge,
      )
    }
    val resolvedTitle = _browserState.value.pageTitle
    val isForumContentPage = isThreadUrl(url) || isBoardUrl(url)
    if (isForumContentPage) {
      val matchedForum = ForumCatalog.resolveForumForUrl(url, allForums.value) ?: activeForum.value
      val type = if (isThreadUrl(url)) SavedItemType.THREAD else SavedItemType.FORUM
      viewModelScope.launch {
        prefs.recordHistory(
          SavedForumItem(
            url = url,
            title = resolvedTitle,
            subtitle = if (type == SavedItemType.THREAD) "${matchedForum.name} • Thread" else "${matchedForum.name} • Board",
            forumId = matchedForum.id,
            forumName = matchedForum.name,
            type = type,
            savedAtMillis = System.currentTimeMillis(),
          ),
        )
      }
    }
  }

  fun onChallengeDetected() {
    _browserState.update { it.copy(isSecurityChallengeDetected = true) }
  }

  fun dismissSecurityChallengeBanner() {
    _browserState.update { it.copy(isSecurityChallengeDetected = false) }
  }

  private fun isSecurityPage(url: String, title: String?): Boolean {
    val lowerTitle = title?.lowercase().orEmpty()
    val lowerUrl = url.lowercase()
    return lowerUrl.contains("__cf_chl") ||
      lowerUrl.contains("challenges.cloudflare.com") ||
      lowerUrl.contains("/cdn-cgi/challenge") ||
      lowerTitle.contains("just a moment") ||
      lowerTitle.contains("attention required") ||
      lowerTitle.contains("you have been blocked") ||
      lowerTitle.contains("access denied") ||
      lowerTitle.contains("verify you are human") ||
      lowerTitle.contains("security check") ||
      lowerTitle.contains("checking your browser") ||
      lowerTitle.contains("pardon our interruption") ||
      lowerTitle.contains("bot protection")
  }

  fun onWebError(description: String) {
    _browserState.update { it.copy(isLoading = false, lastError = description) }
  }

  fun onDomExtracted(jsonPayload: String) {
    val parsed = parser.parseBridgePayload(jsonPayload) ?: return
    val hasThreadPosts = parsed.thread?.posts?.isNotEmpty() == true
    val hasForumItems = parsed.forumList != null &&
      (parsed.forumList.threads.isNotEmpty() || parsed.forumList.subforums.isNotEmpty())

    _browserState.update { state ->
      val nextTitle = parsed.thread?.title?.takeIf { it.isNotBlank() }
        ?: parsed.forumList?.title?.takeIf { it.isNotBlank() }
        ?: state.pageTitle
      state.copy(
        pageTitle = nextTitle,
        parsedThread = when {
          hasThreadPosts -> parsed.thread
          hasForumItems -> null
          else -> state.parsedThread
        },
        parsedForumList = when {
          hasThreadPosts -> null
          hasForumItems -> parsed.forumList
          else -> state.parsedForumList
        },
        isLoggedIn = parsed.isLoggedIn,
        canReply = parsed.canReply,
      )
    }
  }

  fun recordBlockedRequest(host: String?, count: Int = 1) {
    _sessionBlockedCount.update { it + count }
    if (!host.isNullOrBlank()) {
      _lastBlockedHost.value = host
    }
    viewModelScope.launch {
      prefs.incrementBlockedAds(count)
    }
  }

  fun toggleAdShield(enabled: Boolean) {
    viewModelScope.launch {
      prefs.setAdShieldEnabled(enabled)
      _webCommands.trySend(WebActionCommand.Reload)
      _snackbarEvents.tryEmit(
        if (enabled) "Ad-Shield enabled — forum ads & trackers blocked"
        else "Ad-Shield paused",
      )
    }
  }

  fun toggleCleanReaderMode() {
    val next = !_browserState.value.cleanReaderActive
    _browserState.update { it.copy(cleanReaderActive = next) }
    if (next) {
      _webCommands.trySend(WebActionCommand.ReextractDom)
    }
  }

  fun setCleanReaderMode(active: Boolean) {
    _browserState.update { it.copy(cleanReaderActive = active) }
    if (active) {
      _webCommands.trySend(WebActionCommand.ReextractDom)
    }
  }

  fun toggleBookmarkCurrent() {
    val state = _browserState.value
    val url = state.currentUrl
    val type = if (isThreadUrl(url) || state.parsedThread != null) SavedItemType.THREAD else SavedItemType.FORUM
    val matchedForum = ForumCatalog.resolveForumForUrl(url, allForums.value) ?: activeForum.value
    val boardOrSubtitle = state.parsedThread?.forumName
      ?.takeIf { it.isNotBlank() }
      ?: if (type == SavedItemType.THREAD) "Thread" else "Board"

    viewModelScope.launch {
      val wasSaved = savedItems.value.any { it.url == url }
      prefs.toggleBookmark(
        SavedForumItem(
          url = url,
          title = state.pageTitle.ifBlank { url },
          subtitle = boardOrSubtitle,
          forumId = matchedForum.id,
          forumName = matchedForum.name,
          type = type,
          savedAtMillis = System.currentTimeMillis(),
        ),
      )
      _snackbarEvents.tryEmit(
        if (wasSaved) "Removed from Saved" else "Saved under ${matchedForum.name}",
      )
    }
  }

  fun removeBookmark(url: String) {
    viewModelScope.launch {
      prefs.removeBookmark(url)
    }
  }

  fun clearHistory() {
    viewModelScope.launch {
      prefs.clearHistory()
      _snackbarEvents.tryEmit("Reading history cleared")
    }
  }

  fun openImageViewer(clickedUrl: String, allUrls: List<String>) {
    val images = if (allUrls.isNotEmpty()) allUrls else listOf(clickedUrl)
    val startIdx = images.indexOf(clickedUrl).coerceAtLeast(0)
    _browserState.update {
      it.copy(
        viewerImages = images,
        viewerStartIndex = startIdx,
        isImageViewerOpen = true,
      )
    }
  }

  fun closeImageViewer() {
    _browserState.update { it.copy(isImageViewerOpen = false) }
  }

  fun openReplySheet() {
    _browserState.update { it.copy(isReplySheetOpen = true) }
  }

  fun closeReplySheet() {
    _browserState.update { it.copy(isReplySheetOpen = false) }
  }

  fun updateReplyDraft(text: String) {
    _browserState.update { it.copy(replyDraft = text) }
  }

  fun submitReplyFromSheet() {
    val text = _browserState.value.replyDraft.trim()
    if (text.isEmpty()) {
      _snackbarEvents.tryEmit("Write a message before posting")
      return
    }
    _browserState.update { it.copy(isReplySheetOpen = false, replyDraft = "") }
    _webCommands.trySend(WebActionCommand.SubmitReply(text))
  }

  fun triggerPhotoUploadOnPage() {
    _webCommands.trySend(WebActionCommand.TriggerAttachmentUpload)
  }

  fun openAdShieldSheet(open: Boolean) {
    _browserState.update { it.copy(isAdShieldSheetOpen = open) }
  }

  fun goBack() = _webCommands.trySend(WebActionCommand.GoBack)
  fun goForward() = _webCommands.trySend(WebActionCommand.GoForward)
  fun reload() = _webCommands.trySend(WebActionCommand.Reload)
  fun clearCookiesAndReload() = _webCommands.trySend(WebActionCommand.ClearCookiesAndReload)

  fun notifyMessage(message: String) {
    _snackbarEvents.tryEmit(message)
  }

  private fun isThreadUrl(url: String): Boolean {
    val lower = url.lowercase()
    return lower.contains("/threads/") ||
      lower.contains("/thread/") ||
      lower.contains("/topic/") ||
      lower.contains("showthread.php") ||
      lower.contains("/forum/discuss/") ||
      lower.contains("listcomments") ||
      lower.contains("threadid=") ||
      lower.contains("?t=")
  }

  private fun isBoardUrl(url: String): Boolean {
    val lower = url.lowercase()
    return lower.contains("/forums/") ||
      lower.contains("/forum/") ||
      lower.contains("listthreads") ||
      lower.contains("forumid=") ||
      lower.contains("forumdisplay.php")
  }
}
