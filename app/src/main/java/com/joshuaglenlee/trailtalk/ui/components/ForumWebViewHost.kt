package com.joshuaglenlee.trailtalk.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.webkit.UserAgentMetadata
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.joshuaglenlee.trailtalk.adblock.ForumAdBlocker
import com.joshuaglenlee.trailtalk.data.ForumCatalog
import com.joshuaglenlee.trailtalk.data.MtbForum
import com.joshuaglenlee.trailtalk.viewmodel.WebActionCommand
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun rememberRetainedForumWebView(
  initialUrl: String,
  forums: List<MtbForum>,
  adShieldEnabled: Boolean,
  webCommands: Flow<WebActionCommand>,
  onPageStarted: (String) -> Unit,
  onProgressChanged: (Int) -> Unit,
  onTitleAndNavUpdated: (String, String?, Boolean, Boolean) -> Unit,
  onPageFinished: (String, String?, Boolean, Boolean) -> Unit,
  onWebError: (String) -> Unit,
  onBlockedRequest: (String?, Int) -> Unit,
  onDomExtracted: (String) -> Unit,
  onImageClicked: (String, List<String>) -> Unit,
  onNotifyMessage: (String) -> Unit,
  onChallengeDetected: () -> Unit = {},
): WebView {
  val context = LocalContext.current
  val adShieldAtomic = remember { AtomicBoolean(adShieldEnabled) }
  val forumsRef = remember { AtomicReference(forums) }
  SideEffect {
    adShieldAtomic.set(adShieldEnabled)
    forumsRef.set(forums)
  }

  val currentAdShieldEnabled by rememberUpdatedState(adShieldEnabled)
  val currentOnBlocked by rememberUpdatedState(onBlockedRequest)
  val currentOnDomExtracted by rememberUpdatedState(onDomExtracted)
  val currentOnImageClicked by rememberUpdatedState(onImageClicked)
  val currentOnPageStarted by rememberUpdatedState(onPageStarted)
  val currentOnProgressChanged by rememberUpdatedState(onProgressChanged)
  val currentOnTitleAndNavUpdated by rememberUpdatedState(onTitleAndNavUpdated)
  val currentOnPageFinished by rememberUpdatedState(onPageFinished)
  val currentOnWebError by rememberUpdatedState(onWebError)
  val currentOnNotify by rememberUpdatedState(onNotifyMessage)
  val currentOnChallengeDetected by rememberUpdatedState(onChallengeDetected)

  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

  // Zero-permission Android Photo Picker for single or multi-photo uploads
  val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
  ) { uris ->
    val cb = pendingFileCallback
    pendingFileCallback = null
    if (cb != null) {
      if (uris.isNotEmpty()) {
        cb.onReceiveValue(uris.toTypedArray())
        currentOnNotify("Selected ${uris.size} photo(s) for upload")
      } else {
        cb.onReceiveValue(null)
      }
    }
  }

  val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    val cb = pendingFileCallback
    pendingFileCallback = null
    if (cb != null) {
      if (uri != null) {
        cb.onReceiveValue(arrayOf(uri))
        currentOnNotify("Selected photo for upload")
      } else {
        cb.onReceiveValue(null)
      }
    }
  }

  val mainHandler = remember { Handler(Looper.getMainLooper()) }

  val webView = remember {
    runCatching {
      File(context.cacheDir, "WebView/Default/HTTP Cache/Code Cache/js").mkdirs()
      File(context.cacheDir, "WebView/Default/HTTP Cache/Code Cache/wasm").mkdirs()
      File(context.cacheDir, "WebView/Default/HTTP Cache/Cache_Data").mkdirs()
    }
    WebView(context).apply {
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
      )
      val webViewInstance = this
      val currentMainUrlRef = AtomicReference<String?>(initialUrl)
      val isChallengeInProgress = AtomicBoolean(false)
      CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(webViewInstance, true)
      }
      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowContentAccess = true
        allowFileAccess = false
        useWideViewPort = true
        loadWithOverviewMode = true
        builtInZoomControls = true
        displayZoomControls = false
        javaScriptCanOpenWindowsAutomatically = false
        mediaPlaybackRequiresUserGesture = true
        cacheMode = WebSettings.LOAD_DEFAULT
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        // Remove embedded WebView tokens so Cloudflare/WAF checks treat traffic like standard Chrome Mobile
        val rawUa = userAgentString.orEmpty()
        val chromeUa = rawUa
          .replace("; wv)", ")")
          .replace("Version/4.0 ", "")
        if (chromeUa.isNotBlank() && chromeUa != rawUa) {
          userAgentString = chromeUa
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) {
          runCatching {
            val existing = WebSettingsCompat.getUserAgentMetadata(this)
            val updatedBrands = existing.brandVersionList.map { bv ->
              if (bv.brand.contains("WebView", ignoreCase = true)) {
                UserAgentMetadata.BrandVersion.Builder()
                  .setBrand("Google Chrome")
                  .setMajorVersion(bv.majorVersion)
                  .setFullVersion(bv.fullVersion)
                  .build()
              } else {
                bv
              }
            }
            val updatedMeta = UserAgentMetadata.Builder(existing)
              .setBrandVersionList(updatedBrands)
              .setMobile(true)
              .build()
            WebSettingsCompat.setUserAgentMetadata(this, updatedMeta)
          }
        }
      }

      addJavascriptInterface(
        TrailTalkJsBridge(
          mainHandler = mainHandler,
          isChallengeInProgress = isChallengeInProgress,
          onImageClickedCallback = { clickedUrl, urls -> currentOnImageClicked(clickedUrl, urls) },
          onDomExtractedCallback = { payload -> currentOnDomExtracted(payload) },
          onCosmeticBlockedCallback = { count -> currentOnBlocked("dom-cosmetic", count) },
          onChallengeDetectedCallback = { currentOnChallengeDetected() },
        ),
        "TrailTalkBridge",
      )

      var lastExtractedStage = 0
      var hasCommittedCurrentPage = false

      fun isLikelyChallenge(url: String?, title: String?): Boolean {
        val lowerTitle = title?.lowercase().orEmpty()
        return ForumAdBlocker.isChallengeOrAuthUrl(url) ||
          lowerTitle.contains("just a moment") ||
          lowerTitle.contains("attention required") ||
          lowerTitle.contains("verify you are human") ||
          lowerTitle.contains("security check") ||
          lowerTitle.contains("checking your browser") ||
          lowerTitle.contains("access denied") ||
          lowerTitle.contains("you have been blocked") ||
          lowerTitle.contains("pardon our interruption")
      }

      fun injectAndExtractSimultaneously(view: WebView, url: String?, forceExtract: Boolean) {
        if (isLikelyChallenge(url, view.title)) {
          isChallengeInProgress.set(true)
          currentOnChallengeDetected()
          return
        }
        val flag = if (currentAdShieldEnabled && !isChallengeInProgress.get()) "true" else "false"
        view.evaluateJavascript("window.__trailTalkAdShield = $flag;", null)
        view.evaluateJavascript(ForumAdBlocker.AD_BLOCK_AND_BRIDGE_JS, null)
        if (forceExtract) {
          view.evaluateJavascript("if (window.__trailTalkReextract) window.__trailTalkReextract();", null)
        }
      }

      webViewClient = object : WebViewClient() {
        override fun shouldInterceptRequest(
          view: WebView?,
          request: WebResourceRequest?,
        ): WebResourceResponse? {
          if (request != null &&
            adShieldAtomic.get() &&
            !isChallengeInProgress.get() &&
            !ForumAdBlocker.isChallengeOrAuthUrl(currentMainUrlRef.get()) &&
            ForumAdBlocker.isBlocked(request)
          ) {
            val host = request.url?.host
            mainHandler.post { currentOnBlocked(host, 1) }
            return ForumAdBlocker.createEmptyBlockedResponse(request.url)
          }
          return super.shouldInterceptRequest(view, request)
        }

        override fun shouldOverrideUrlLoading(
          view: WebView?,
          request: WebResourceRequest?,
        ): Boolean {
          val uri = request?.url ?: return false
          val scheme = uri.scheme?.lowercase().orEmpty()
          if (scheme != "http" && scheme != "https") {
            return true
          }
          if (adShieldAtomic.get() && ForumAdBlocker.isBlockedUrl(uri)) {
            currentOnBlocked(uri.host, 1)
            return true
          }
          if (request.isForMainFrame == false) {
            return false
          }
          val host = uri.host?.lowercase().orEmpty()
          return if (ForumCatalog.isInternalNavigationHost(host, forumsRef.get())) {
            false
          } else {
            openInCustomTab(context, uri.toString())
            true
          }
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
          super.onPageStarted(view, url, favicon)
          hasCommittedCurrentPage = false
          lastExtractedStage = 0
          isChallengeInProgress.set(ForumAdBlocker.isChallengeOrAuthUrl(url))
          if (!url.isNullOrBlank()) {
            currentMainUrlRef.set(url)
            currentOnPageStarted(url)
          }
        }

        override fun onPageCommitVisible(view: WebView?, url: String?) {
          super.onPageCommitVisible(view, url)
          hasCommittedCurrentPage = true
          lastExtractedStage = 0
          if (view != null && !url.isNullOrBlank()) {
            currentMainUrlRef.set(url)
          }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
          super.onPageFinished(view, url)
          if (view != null) {
            hasCommittedCurrentPage = true
            val resolvedUrl = url ?: view.url ?: ForumCatalog.defaultForum().homeUrl
            currentMainUrlRef.set(resolvedUrl)
            CookieManager.getInstance().flush()
            injectAndExtractSimultaneously(view, resolvedUrl, forceExtract = true)
            currentOnPageFinished(
              resolvedUrl,
              view.title,
              view.canGoBack(),
              view.canGoForward(),
            )
          }
        }

        override fun onReceivedError(
          view: WebView?,
          request: WebResourceRequest?,
          error: WebResourceError?,
        ) {
          super.onReceivedError(view, request, error)
          if (request?.isForMainFrame == true) {
            currentOnWebError(error?.description?.toString() ?: "Unable to connect to forum")
          }
        }

        override fun onReceivedHttpError(
          view: WebView?,
          request: WebResourceRequest?,
          errorResponse: WebResourceResponse?,
        ) {
          super.onReceivedHttpError(view, request, errorResponse)
          val code = errorResponse?.statusCode ?: 0
          if (request?.isForMainFrame == true && (code == 403 || code == 429 || code == 503)) {
            isChallengeInProgress.set(true)
            mainHandler.post { currentOnChallengeDetected() }
          }
        }

        override fun onReceivedSslError(
          view: WebView?,
          handler: SslErrorHandler?,
          error: SslError?,
        ) {
          handler?.cancel()
          val failingUrl = error?.url
          val mainUrl = view?.url
          val failingHost = failingUrl?.let { runCatching { it.toUri().host?.lowercase() }.getOrNull() }.orEmpty()
          val isForumHost = ForumCatalog.resolveForumForUrl(failingUrl.orEmpty(), forumsRef.get()) != null
          val isLikelyMainFrame = failingUrl == null ||
            mainUrl == null ||
            failingUrl == mainUrl ||
            ((isForumHost || failingHost.isNotBlank()) &&
              !failingUrl.endsWith(".js") &&
              !failingUrl.endsWith(".css") &&
              !failingUrl.endsWith(".png") &&
              !failingUrl.endsWith(".jpg") &&
              !failingUrl.endsWith(".webp"))
          if (isLikelyMainFrame) {
            val reason = when (error?.primaryError) {
              SslError.SSL_EXPIRED -> "Certificate expired — check device date/time"
              SslError.SSL_NOTYETVALID -> "Certificate not yet valid — check device date/time"
              SslError.SSL_IDMISMATCH -> "Certificate hostname mismatch"
              SslError.SSL_UNTRUSTED -> "Untrusted certificate authority"
              else -> "SSL handshake failed"
            }
            currentOnWebError(reason)
          }
        }
      }

      webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
          currentOnProgressChanged(newProgress)
          val resolvedUrl = view?.url?.takeIf { it.isNotBlank() }
          if (view != null && resolvedUrl != null) {
            if (hasCommittedCurrentPage) {
              val stage = when {
                newProgress >= 90 -> 3
                newProgress >= 60 -> 2
                newProgress >= 35 -> 1
                else -> 0
              }
              if (stage > lastExtractedStage) {
                lastExtractedStage = stage
                injectAndExtractSimultaneously(view, resolvedUrl, forceExtract = stage >= 2)
              }
            }
            if (newProgress >= 45) {
              currentOnTitleAndNavUpdated(
                resolvedUrl,
                view.title,
                view.canGoBack(),
                view.canGoForward(),
              )
            }
          }
        }

        override fun onShowFileChooser(
          webView: WebView?,
          filePathCallback: ValueCallback<Array<Uri>>?,
          fileChooserParams: FileChooserParams?,
        ): Boolean {
          pendingFileCallback?.onReceiveValue(null)
          pendingFileCallback = filePathCallback
          val allowMultiple = fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
          val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          runCatching {
            if (allowMultiple) {
              multiPhotoPickerLauncher.launch(request)
            } else {
              singlePhotoPickerLauncher.launch(request)
            }
          }.onFailure {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            currentOnNotify("Unable to open photo picker")
          }
          return true
        }
      }

    }
  }

  val hasStartedLoad = remember { AtomicBoolean(false) }

  LaunchedEffect(webView) {
    if (!hasStartedLoad.get() && webView.url == null) {
      webView.post {
        if (!hasStartedLoad.getAndSet(true) && webView.url == null) {
          webView.loadUrl(initialUrl)
        }
      }
    }
  }

  LaunchedEffect(webCommands) {
    webCommands.collect { command ->
      when (command) {
        is WebActionCommand.LoadUrl -> {
          hasStartedLoad.set(true)
          if (webView.url != command.url) {
            webView.loadUrl(command.url)
          }
        }
        WebActionCommand.GoBack -> if (webView.canGoBack()) webView.goBack()
        WebActionCommand.GoForward -> if (webView.canGoForward()) webView.goForward()
        WebActionCommand.Reload -> webView.reload()
        WebActionCommand.ClearCookiesAndReload -> {
          CookieManager.getInstance().removeAllCookies {
            CookieManager.getInstance().flush()
            mainHandler.post { webView.reload() }
          }
        }
        WebActionCommand.ReextractDom -> {
          webView.evaluateJavascript("if (window.__trailTalkReextract) window.__trailTalkReextract();", null)
        }
        is WebActionCommand.SubmitReply -> {
          val escaped = JSONObject.quote(command.text)
          webView.evaluateJavascript(
            "window.__trailTalkSubmitReply ? window.__trailTalkSubmitReply($escaped) : 'no_bridge';",
          ) { result ->
            val safe = result.orEmpty()
            when {
              safe.contains("submitted") -> currentOnNotify("Reply submitted")
              safe.contains("no_form") -> currentOnNotify("Sign in to this forum first to post replies")
              else -> currentOnNotify("Scroll down to the quick-reply box to finish posting")
            }
          }
        }
        WebActionCommand.TriggerAttachmentUpload -> {
          webView.evaluateJavascript(
            "window.__trailTalkTriggerAttach ? window.__trailTalkTriggerAttach() : 'not_found';",
          ) { result ->
            if (result.orEmpty().contains("not_found")) {
              currentOnNotify("Open a thread reply box or sign in to upload photos")
            }
          }
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      pendingFileCallback?.onReceiveValue(null)
      pendingFileCallback = null
      webView.destroy()
    }
  }

  return webView
}

@Composable
fun ForumWebViewContainer(
  webView: WebView,
  isVisible: Boolean = true,
  modifier: Modifier = Modifier,
) {
  AndroidView(
    factory = {
      (webView.parent as? ViewGroup)?.removeView(webView)
      webView.visibility = if (isVisible) View.VISIBLE else View.INVISIBLE
      webView
    },
    update = { view ->
      val target = if (isVisible) View.VISIBLE else View.INVISIBLE
      if (view.visibility != target) {
        view.visibility = target
      }
    },
    modifier = modifier,
  )
}

fun openInCustomTab(context: Context, url: String, toolbarColorArgb: Int? = null) {
  val uri = url.toUri()
  runCatching {
    val builder = CustomTabsIntent.Builder()
      .setShowTitle(true)
    if (toolbarColorArgb != null) {
      builder.setDefaultColorSchemeParams(
        CustomTabColorSchemeParams.Builder()
          .setToolbarColor(toolbarColorArgb)
          .build(),
      )
    }
    builder.build().launchUrl(context, uri)
  }.onFailure {
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
  }
}

private class TrailTalkJsBridge(
  private val mainHandler: Handler,
  private val isChallengeInProgress: AtomicBoolean,
  private val onImageClickedCallback: (String, List<String>) -> Unit,
  private val onDomExtractedCallback: (String) -> Unit,
  private val onCosmeticBlockedCallback: (Int) -> Unit,
  private val onChallengeDetectedCallback: () -> Unit,
) {
  @JavascriptInterface
  fun onImageClicked(clickedUrl: String, allUrlsJson: String) {
    mainHandler.post {
      val urls = runCatching {
        val arr = JSONArray(allUrlsJson)
        buildList {
          for (i in 0 until arr.length()) {
            val u = arr.optString(i)
            if (u.isNotBlank()) add(u)
          }
        }
      }.getOrDefault(listOf(clickedUrl))
      onImageClickedCallback(clickedUrl, urls)
    }
  }

  @JavascriptInterface
  fun onPageParsed(jsonPayload: String) {
    mainHandler.post {
      onDomExtractedCallback(jsonPayload)
    }
  }

  @JavascriptInterface
  fun onCosmeticBlocked(count: Int) {
    mainHandler.post {
      onCosmeticBlockedCallback(count)
    }
  }

  @JavascriptInterface
  fun onChallengeDetected() {
    isChallengeInProgress.set(true)
    mainHandler.post {
      onChallengeDetectedCallback()
    }
  }
}
