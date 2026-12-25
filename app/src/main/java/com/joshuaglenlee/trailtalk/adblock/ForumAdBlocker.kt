package com.joshuaglenlee.trailtalk.adblock

import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object ForumAdBlocker {

  private val blockedDomains: Set<String> = hashSetOf(
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "googletagservices.com",
    "adservice.google.com",
    "adservice.google.ca",
    "adservice.google.co.uk",
    "pagead2.googlesyndication.com",
    "tpc.googlesyndication.com",
    "fundingchoicesmessages.google.com",
    "amazon-adsystem.com",
    "aps.amazon.com",
    "adnxs.com",
    "appnexus.com",
    "rubiconproject.com",
    "pubmatic.com",
    "openx.net",
    "casalemedia.com",
    "indexww.com",
    "lijit.com",
    "sovrn.com",
    "sharethrough.com",
    "triplelift.com",
    "3lift.com",
    "33across.com",
    "teads.tv",
    "criteo.com",
    "criteo.net",
    "mediavine.com",
    "adthrive.com",
    "raptive.com",
    "yieldmo.com",
    "bidswitch.net",
    "adsrvr.org",
    "smartadserver.com",
    "gumgum.com",
    "kargo.com",
    "sonobi.com",
    "contextweb.com",
    "undertone.com",
    "medianet.com",
    "media.net",
    "adform.net",
    "adroll.com",
    "advertising.com",
    "aimatch.com",
    "atwola.com",
    "betrad.com",
    "bounceexchange.com",
    "buysellads.com",
    "carbonads.net",
    "clicktale.net",
    "conversantmedia.com",
    "dotomi.com",
    "ebdr2.com",
    "flashtalking.com",
    "innovid.com",
    "integralads.com",
    "adsafeprotected.com",
    "moatads.com",
    "doubleverify.com",
    "serving-sys.com",
    "sizmek.com",
    "tremorhub.com",
    "zergnet.com",
    "nativo.com",
    "ntv.io",
    "postrelease.com",
    "polar.me",
    "mediavoice.com",
    "taboola.com",
    "outbrain.com",
    "zemanta.com",
    "revcontent.com",
    "mgid.com",
    "viglink.com",
    "skimresources.com",
    "skimlinks.com",
    "monetizer101.com",
    "narrativ.com",
    "bam-x.com",
    "howl.me",
    "connatix.com",
    "primis.tech",
    "aniview.com",
    "anyclip.com",
    "jwpltx.com",
    "spotxchange.com",
    "spotx.tv",
    "springserve.com",
    "imasdk.googleapis.com",
    "brid.tv",
    "vidazoo.com",
    "ex.co",
    "stickyadstv.com",
    "google-analytics.com",
    "googletagmanager.com",
    "scorecardresearch.com",
    "quantserve.com",
    "comscore.com",
    "chartbeat.com",
    "chartbeat.net",
    "hotjar.com",
    "newrelic.com",
    "nr-data.net",
    "segment.io",
    "segment.com",
    "mixpanel.com",
    "branch.io",
    "appsflyer.com",
    "connect.facebook.net",
    "ads-twitter.com",
    "analytics.twitter.com",
    "bat.bing.com",
    "imrworldwide.com",
    "bluekai.com",
    "demdex.net",
    "omtrdc.net",
    "krxd.net",
    "rlcdn.com",
    "tapad.com",
    "agkn.com",
    "exelator.com",
    "eyeota.net",
    "id5-sync.com",
    "crwdcntrl.net",
    "pippio.com",
    "liveramp.com",
    "permutive.com",
    "permutive.app",
    "prebid.org",
    "adlightning.com",
    "confiant-integrations.net",
    "geoedge.be",
    "clean.gg",
    "btloader.com",
    "fullstory.com",
    "clarity.ms",
    "mouseflow.com",
    "heapanalytics.com",
    "amplitude.com",
    "optimizely.com",
    "licdn.com",
    "sc-static.net",
    "htlbid.com",
    "bidtellect.com",
    "districtm.io",
    "yieldlab.net",
    "emxdgt.com",
    "lkqd.net",
    "shareaholic.com",
    "addthis.com",
    "addtoany.com",
  )

  private val blockedPathKeywords = listOf(
    "/pagead/",
    "/gpt/pubads",
    "/gampad/",
    "/adserver",
    "/adunit",
    "/ad_slot",
    "/ad-slot",
    "/prebid",
    "/pbjs",
    "/hb_config",
    "adsbygoogle",
    "/taboola",
    "/outbrain",
    "/doubleclick",
    "/openrtb",
    "/bidder",
    "/ad-delivery",
    "/sponsored-content",
    "/vs-ads/",
    "/fora-ads/",
    "amazon-adsystem",
    "googlesyndication",
  )

  private val challengeKeywords = listOf(
    "challenges.cloudflare.com",
    "__cf_chl",
    "/cdn-cgi/challenge",
    "/cdn-cgi/l/",
    "hcaptcha.com",
    "recaptcha.net",
    "google.com/recaptcha",
    "turnstile",
    "outsideonline.com",
    "auth0.com",
  )

  fun isChallengeOrAuthUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val lower = url.lowercase()
    return challengeKeywords.any { lower.contains(it) }
  }

  fun isBlocked(request: WebResourceRequest): Boolean {
    val uri = request.url ?: return false
    if (request.isForMainFrame) return false
    val urlStr = uri.toString()
    if (isChallengeOrAuthUrl(urlStr)) return false
    val referer = request.requestHeaders?.get("Referer") ?: request.requestHeaders?.get("referer")
    if (isChallengeOrAuthUrl(referer)) return false
    return isBlockedUrl(uri)
  }

  fun isBlockedUrl(uri: Uri): Boolean {
    val scheme = uri.scheme?.lowercase() ?: return false
    if (scheme != "http" && scheme != "https") return false

    val host = uri.host?.lowercase() ?: return false
    if (isChallengeOrAuthUrl(host) || isChallengeOrAuthUrl(uri.toString())) return false
    if (matchesBlockedDomain(host)) return true

    val pathAndQuery = (uri.encodedPath.orEmpty() + "?" + uri.encodedQuery.orEmpty()).lowercase()
    return blockedPathKeywords.any { keyword -> pathAndQuery.contains(keyword) }
  }

  private fun matchesBlockedDomain(host: String): Boolean {
    var current = host
    while (current.isNotEmpty()) {
      if (blockedDomains.contains(current)) return true
      val dotIndex = current.indexOf('.')
      if (dotIndex < 0) break
      current = current.substring(dotIndex + 1)
    }
    return false
  }

  private val TRANSPARENT_GIF_BYTES = byteArrayOf(
    0x47, 0x49, 0x46, 0x38, 0x39, 0x61, 0x01, 0x00, 0x01, 0x00,
    0x80.toByte(), 0x00, 0x00, 0x00, 0x00, 0x00, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(),
    0x21, 0xF9.toByte(), 0x04, 0x01, 0x00, 0x00, 0x00, 0x00, 0x2C, 0x00,
    0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x02, 0x02,
    0x44, 0x01, 0x00, 0x3B,
  )

  fun createEmptyBlockedResponse(uri: Uri?): WebResourceResponse {
    val path = uri?.encodedPath?.lowercase().orEmpty()
    val isImage = path.endsWith(".png") ||
      path.endsWith(".jpg") ||
      path.endsWith(".jpeg") ||
      path.endsWith(".gif") ||
      path.endsWith(".webp")
    val mimeType = when {
      path.endsWith(".js") -> "application/javascript"
      path.endsWith(".css") -> "text/css"
      path.endsWith(".json") -> "application/json"
      isImage -> "image/gif"
      else -> "text/plain"
    }
    val headers = mapOf(
      "Access-Control-Allow-Origin" to "*",
      "Cache-Control" to "no-store",
    )
    return WebResourceResponse(
      mimeType,
      "utf-8",
      200,
      "OK",
      headers,
      ByteArrayInputStream(if (isImage) TRANSPARENT_GIF_BYTES else ByteArray(0)),
    )
  }

  val AD_BLOCK_AND_BRIDGE_JS: String = """
    (function() {
      function isChallengeDom() {
        var pageTitle = (document.title || '').toLowerCase();
        var bodyTxt = document.body ? (document.body.innerText || '').slice(0, 600).toLowerCase() : '';
        var detected = pageTitle.indexOf('just a moment') >= 0 ||
          pageTitle.indexOf('attention required') >= 0 ||
          pageTitle.indexOf('verify you are human') >= 0 ||
          pageTitle.indexOf('security check') >= 0 ||
          pageTitle.indexOf('checking your browser') >= 0 ||
          pageTitle.indexOf('access denied') >= 0 ||
          pageTitle.indexOf('you have been blocked') >= 0 ||
          pageTitle.indexOf('pardon our interruption') >= 0 ||
          bodyTxt.indexOf('enable javascript and cookies to continue') >= 0 ||
          bodyTxt.indexOf('sorry, you have been blocked') >= 0 ||
          bodyTxt.indexOf('verify you are human') >= 0 ||
          !!document.querySelector('#challenge-running, #challenge-form, #cf-wrapper, #cf-challenge-running, .cf-turnstile, .cf-browser-verification, input[name="cf-turnstile-response"], iframe[src*="challenges.cloudflare.com"], iframe[src*="hcaptcha.com"], iframe[src*="recaptcha"], .g-recaptcha, .h-captcha, #px-captcha, iframe[src*="captcha-delivery.com"]');
        if (detected && !window.__trailTalkChallengeNotified) {
          window.__trailTalkChallengeNotified = true;
          if (window.TrailTalkBridge && window.TrailTalkBridge.onChallengeDetected) {
            window.TrailTalkBridge.onChallengeDetected();
          }
        }
        return detected;
      }

      if (isChallengeDom()) {
        var existingCss = document.getElementById('trailtalk-adblock-css');
        if (existingCss && existingCss.parentNode) existingCss.parentNode.removeChild(existingCss);
        return;
      }
      if (window.__trailTalkInjected) return;
      window.__trailTalkInjected = true;

      var css = `
        ins.adsbygoogle,
        [id^="google_ads_"],
        [id^="div-gpt-ad"],
        [id*="taboola"],
        [class*="taboola"],
        [id*="outbrain"],
        [class*="outbrain"],
        .ad-slot,
        [class^="ad-"],
        [class*=" ad-"],
        .adSlot,
        .adBanner,
        .adContainer,
        .adWrapper,
        .sticky-ad,
        .stickyAd,
        .vs-ad,
        [class*=" vs-ad"],
        .fora-ad,
        [class*=" fora-ad"],
        [data-ad-unit],
        [data-ad-slot],
        [data-google-query-id],
        [data-widget-key*="ad_"],
        [data-widget-key*="ads"],
        .advertisement,
        .sponsored-link,
        .sponsored-post,
        .p-body-sidebar .advertisement,
        .p-body-sidebar [data-ad-unit],
        .p-body-sidebar [id^="div-gpt-ad"],
        .california-notice-banner,
        iframe[src*="doubleclick"],
        iframe[src*="googlesyndication"],
        iframe[src*="amazon-adsystem"],
        iframe[src*="taboola"],
        iframe[src*="outbrain"],
        iframe[src*="connatix"],
        iframe[src*="primis"],
        div[aria-label="Advertisement"],
        div[aria-label="Sponsored"] {
          display: none !important;
          visibility: hidden !important;
          height: 0 !important;
          min-height: 0 !important;
          max-height: 0 !important;
          margin: 0 !important;
          padding: 0 !important;
          overflow: hidden !important;
          pointer-events: none !important;
        }
        body {
          padding-bottom: 72px !important;
        }
      `;

      function injectStyles() {
        if (isChallengeDom()) {
          var existingCss = document.getElementById('trailtalk-adblock-css');
          if (existingCss && existingCss.parentNode) existingCss.parentNode.removeChild(existingCss);
          return;
        }
        if (window.__trailTalkAdShield === false) return;
        if (!document.head) return;
        if (document.getElementById('trailtalk-adblock-css')) return;
        var style = document.createElement('style');
        style.id = 'trailtalk-adblock-css';
        style.type = 'text/css';
        style.appendChild(document.createTextNode(css));
        document.head.appendChild(style);
      }

      var adSelectors = [
        'ins.adsbygoogle',
        '[id^="google_ads_"]',
        '[id^="div-gpt-ad"]',
        '[id*="taboola"]',
        '[class*="taboola"]',
        '[id*="outbrain"]',
        '[class*="outbrain"]',
        '.ad-slot',
        '.adSlot',
        '.ad-banner',
        '.adBanner',
        '.ad-wrapper',
        '.adWrapper',
        '.ad-container',
        '.adContainer',
        '.sticky-ad',
        '.stickyAd',
        '.vs-ad',
        '.fora-ad',
        '[data-ad-unit]',
        '[data-ad-slot]',
        '[data-google-query-id]',
        '.advertisement',
        'div[aria-label="Advertisement"]'
      ].join(',');

      function readText(el) {
        if (!el) return '';
        var t = (el.innerText && el.innerText.trim()) ? el.innerText : (el.textContent || '');
        return t.replace(/\u00a0/g, ' ').replace(/[ \t]+\n/g, '\n').replace(/\n{3,}/g, '\n\n').trim();
      }

      function scrubAds() {
        if (isChallengeDom()) return;
        if (window.__trailTalkAdShield === false) return;
        try {
          var nodes = document.querySelectorAll(adSelectors);
          var removed = 0;
          nodes.forEach(function(el) {
            if (el.getAttribute('data-tt-removed') !== '1') {
              el.setAttribute('data-tt-removed', '1');
              el.style.setProperty('display', 'none', 'important');
              removed++;
            }
          });
          document.querySelectorAll('div, section, aside').forEach(function(el) {
            if (el.children.length <= 2) {
              var txt = readText(el).toUpperCase();
              if (txt === 'ADVERTISEMENT') {
                el.style.setProperty('display', 'none', 'important');
              }
            }
          });
          if (removed > 0 && window.TrailTalkBridge && window.TrailTalkBridge.onCosmeticBlocked) {
            window.TrailTalkBridge.onCosmeticBlocked(removed);
          }
        } catch (e) {}
      }

      function absolutizeUrl(u) {
        if (!u) return '';
        if (u.startsWith('http://') || u.startsWith('https://')) return u;
        if (u.startsWith('//')) return window.location.protocol + u;
        try { return new URL(u, window.location.origin).href; } catch (e) { return u; }
      }

      var imgSelector = '.message-body img, .bbWrapper img, .messageText img, .postcontent img, .attachmentList img, .lbContainer img, .forum-post img, .bbp-reply-content img, .com-text img, .commenttext img, .comment-text img, .comment-body img, .comment-content img, .entry-content img, .fcomment img, .pp-comment img, .pb-comment img, .js-post__content-text img, article img';

      function getImgSrc(img) {
        return img.getAttribute('data-src') ||
          img.getAttribute('data-original') ||
          img.getAttribute('data-lazy') ||
          img.getAttribute('src') || '';
      }

      function isContentImage(img) {
        var src = getImgSrc(img);
        if (!src || src.startsWith('data:')) return false;
        var lower = src.toLowerCase();
        if (lower.indexOf('smilie') >= 0 ||
            lower.indexOf('emoticon') >= 0 ||
            lower.indexOf('emoji') >= 0 ||
            lower.indexOf('avatar') >= 0 ||
            (lower.indexOf('/u/') >= 0 && lower.indexOf('user') >= 0) ||
            lower.indexOf('sprite') >= 0 ||
            lower.indexOf('spacer.') >= 0 ||
            lower.indexOf('blank.gif') >= 0 ||
            lower.indexOf('rating') >= 0) {
          return false;
        }
        var w = img.naturalWidth || parseInt(img.getAttribute('width') || '0', 10) || 0;
        var h = img.naturalHeight || parseInt(img.getAttribute('height') || '0', 10) || 0;
        if (w > 0 && w < 55 && h > 0 && h < 55) return false;
        return true;
      }

      function collectThreadImages() {
        var urls = [];
        var seen = {};
        document.querySelectorAll(imgSelector).forEach(function(img) {
          if (!isContentImage(img)) return;
          var src = getImgSrc(img);
          var parentLink = img.closest('a.js-lbImage, a[href*="/attachments/"], a[href$=".jpg"], a[href$=".jpeg"], a[href$=".png"], a[href$=".webp"]');
          var full = parentLink ? (parentLink.getAttribute('href') || src) : src;
          var abs = absolutizeUrl(full);
          if (abs && !seen[abs]) {
            seen[abs] = true;
            urls.push(abs);
          }
        });
        return urls;
      }

      function bindImageViewer() {
        if (window.__trailTalkImgBound) return;
        window.__trailTalkImgBound = true;
        document.addEventListener('click', function(e) {
          var img = e.target && e.target.closest ? e.target.closest(imgSelector) : null;
          if (!img || !isContentImage(img)) return;
          var src = getImgSrc(img);
          var parentLink = img.closest('a.js-lbImage, a[href*="/attachments/"], a[href$=".jpg"], a[href$=".jpeg"], a[href$=".png"], a[href$=".webp"]');
          var full = absolutizeUrl(parentLink ? (parentLink.getAttribute('href') || src) : src);
          var all = collectThreadImages();
          if (full && window.TrailTalkBridge && window.TrailTalkBridge.onImageClicked) {
            e.preventDefault();
            e.stopPropagation();
            window.TrailTalkBridge.onImageClicked(full, JSON.stringify(all));
          }
        }, true);
      }

      function parsePagination(currentUrl) {
        var currentPageEl = document.querySelector(
          '.pageNav-page--current, .PageNav a.currentPage, .page-numbers.current, .pp-paging .active, .pp-paging .selected, .paging .current, .paging strong, .pagination .active, .pagenav td.alt2 strong, [aria-current="page"]'
        );
        var currentPage = currentPageEl ? (parseInt(readText(currentPageEl), 10) || 1) : 1;
        var pageMatch = currentUrl.match(/[?&](?:pagenum|page)=(\d+)/i);
        if (pageMatch && currentPage === 1) {
          currentPage = parseInt(pageMatch[1], 10) || 1;
        }
        var totalPages = currentPage;
        document.querySelectorAll('.pageNav-main a, .PageNav nav a, .pp-paging a, .paging a, .pagination a, .pagenav a, .bbp-pagination-links a, a[href*="pagenum="], a[href*="page="]').forEach(function(a) {
          var num = parseInt(readText(a), 10);
          if (!isNaN(num) && num > totalPages && num < 50000) {
            totalPages = num;
          }
        });

        var prevEl = document.querySelector('a.pageNav-jump--prev, a.PageNavPrev, a.prev, a[rel="prev"]');
        var nextEl = document.querySelector('a.pageNav-jump--next, a.PageNavNext, a.next, a[rel="next"]');
        if (!prevEl || !nextEl) {
          document.querySelectorAll('.pp-paging a, .paging a, .pagination a, .pageNav a, .PageNav a, .pagenav a, .bbp-pagination-links a').forEach(function(a) {
            var txt = readText(a).toLowerCase();
            if (!prevEl && (txt === 'prev' || txt === 'previous' || txt === '<' || txt === '«' || txt.indexOf('prev') === 0)) {
              prevEl = a;
            } else if (!nextEl && (txt === 'next' || txt === '>' || txt === '»' || txt.indexOf('next') === 0)) {
              nextEl = a;
            }
          });
        }
        return {
          currentPage: currentPage,
          totalPages: totalPages,
          prevPageUrl: prevEl ? absolutizeUrl(prevEl.getAttribute('href')) : null,
          nextPageUrl: nextEl ? absolutizeUrl(nextEl.getAttribute('href')) : null
        };
      }

      function findPinkbikePostNodes() {
        var candidates = [];
        var raw = document.querySelectorAll(
          '.pp-comment, .pb-comment, .fcomment, .forum-comment, .comment-box, .comment-item, [data-comment-id], div[id^="comment"], li[id^="comment"], tr[id^="comment"], div[id^="c"], tr[id^="c"]'
        );
        raw.forEach(function(el) {
          var eid = (el.getAttribute('id') || '').toLowerCase();
          if (eid) {
            if (/^(comment[-_]?(form|list|wrapper|container|count|box)|morecomments)/.test(eid)) return;
            if (eid.charAt(0) === 'c' && eid.indexOf('comment') !== 0 && !/^c[-_]?\d+$/.test(eid)) return;
          }
          if (el.querySelector('.pp-comment, .pb-comment, .fcomment, .comment-box, .comment-item, [data-comment-id]')) return;
          candidates.push(el);
        });

        if (candidates.length === 0) {
          var bodyBlocks = document.querySelectorAll('.com-text, .commenttext, .comment-text, .comment-body, .pb-comment-text, .fcomment-body, .post-text, .message-text');
          var seenRows = [];
          bodyBlocks.forEach(function(b) {
            var row = b.closest('tr, li, article, [data-comment-id], .pp-comment, .pb-comment, .fcomment, .comment-box, .comment-item, div.comment') || b.parentElement;
            if (row && seenRows.indexOf(row) < 0 && row.querySelectorAll('.com-text, .commenttext, .comment-text, .comment-body').length <= 1) {
              seenRows.push(row);
              candidates.push(row);
            }
          });
        }

        if (candidates.length === 0) {
          var root = document.querySelector('main, #content, .content, #cs-content, form') || document.body;
          if (root) {
            var allAuthorLinks = root.querySelectorAll('a[href*="/u/"]');
            var seenFallback = [];
            allAuthorLinks.forEach(function(uLink) {
              if (uLink.closest('header, nav, footer, .header, .navbar, .pp-paging, .paging')) return;
              var uname = readText(uLink);
              if (!uname || uname.length < 2) return;
              var box = uLink.closest('tr, li, article, [data-comment-id], .comment, [class*="comment"], div.row') || uLink.parentElement;
              if (!box || seenFallback.indexOf(box) >= 0) return;
              if (box.querySelectorAll('a[href*="/u/"]').length > 4) return;
              var boxTxt = readText(box);
              if (boxTxt.length >= uname.length + 16) {
                seenFallback.push(box);
                candidates.push(box);
              }
            });
          }
        }
        return candidates;
      }

      function detectLoggedIn() {
        if (document.documentElement && document.documentElement.getAttribute('data-logged-in') === 'true') return true;
        if (document.body && document.body.classList && document.body.classList.contains('logged-in')) return true;
        if (document.querySelector('.p-navgroup--member .p-navgroup-link--user, .visitorTabs .navTab.account, #wp-admin-bar-my-account, a[href*="/user/logout"], a[href*="login.php?do=logout"], a.LogOut, .avatar[data-user-id]:not([data-user-id="0"])')) {
          return true;
        }
        var logoutLinks = document.querySelectorAll('a[href*="/logout"], a[href*="action=logout"]');
        for (var i = 0; i < logoutLinks.length; i++) {
          if (logoutLinks[i].offsetParent !== null) return true;
        }
        return false;
      }

      function detectCanReply() {
        var form = document.querySelector(
          'form[action*="/add-reply"], form[action*="addcomment"], form[action*="newreply"], form[action*="do=postreply"], form.js-quickReply, form#quick_reply, form#QuickReply, form#new-post, form#commentform'
        );
        if (form) {
          var ta = form.querySelector('textarea:not([disabled]), .fr-element[contenteditable="true"], [contenteditable="true"]');
          if (ta) return true;
        }
        var specificTa = document.querySelector(
          'textarea[name="message"]:not([disabled]), textarea[name="comment"]:not([disabled]), #bbp_reply_content:not([disabled]), #vB_Editor_QR_textarea:not([disabled])'
        );
        return !!specificTa;
      }

      function emitPayload(payload, force) {
        var json = JSON.stringify(payload);
        if (!force && window.__trailTalkLastSig === json) return;
        window.__trailTalkLastSig = json;
        if (window.TrailTalkBridge && window.TrailTalkBridge.onPageParsed) {
          window.TrailTalkBridge.onPageParsed(json);
        }
      }

      function isUtilityLink(href, txt) {
        if (!href || !txt || txt.length < 4) return true;
        if (txt.length > 220) return true;
        if (/^\d[\d,]*$/.test(txt)) return true;
        if (/^(next|prev|previous|last|first|home|login|log in|sign in|register|sign up|search|forums?|reply|quote|edit|delete|report|share|subscribe|>>|<<)$/i.test(txt)) return true;
        var l = href.toLowerCase();
        if (l.indexOf('javascript:') === 0 || l.indexOf('#') === 0) return true;
        if (/\/(login|register|signup|logout|search|members|profile|u\/|user\/|privacy|terms|contact|help|faq|cookie|tag\/|tags\/)/.test(l)) return true;
        if (/[?&](?:pagenum|page|sort|order|filter)=/.test(l) && txt.length < 18) return true;
        return false;
      }

      function pickTitle() {
        var candidates = document.querySelectorAll('h1.p-title-value, .titleBar h1, h1.entry-title, h1.threadtitle, h1.forum-title, main h1, #content h1, article h1, h1');
        for (var i = 0; i < candidates.length; i++) {
          if (candidates[i].closest('header, nav, .header, .navbar, .logo')) continue;
          var t = readText(candidates[i]);
          if (t && t.length >= 2) return t;
        }
        return (document.title || '').replace(/\s*[-|]\s*(Pinkbike|MTBR|Vital MTB|Singletrack|BikeForums|Rotorburn|NSMB).*$/i, '').trim() || document.title || 'MTB Forum';
      }

      function extractPageData(force) {
        try {
          if (isChallengeDom()) return;

          var url = window.location.href;
          var lowerUrl = url.toLowerCase();
          var host = window.location.hostname.toLowerCase();
          var isPinkbike = host.indexOf('pinkbike.com') >= 0;
          var isPinkbikeThreadUrl = isPinkbike && (lowerUrl.indexOf('listcomments') >= 0 || lowerUrl.indexOf('threadid=') >= 0 || lowerUrl.indexOf('/forum/discuss/') >= 0);
          var isPinkbikeBoardUrl = isPinkbike && !isPinkbikeThreadUrl && (lowerUrl.indexOf('listthreads') >= 0 || lowerUrl.indexOf('forumid=') >= 0);
          var isVitalMtb = host.indexOf('vitalmtb.com') >= 0;
          var isBikeForums = host.indexOf('bikeforums.net') >= 0;
          var isNsmb = host.indexOf('nsmb.com') >= 0;

          var title = pickTitle();
          var loggedIn = detectLoggedIn();
          var canReply = detectCanReply();

          // 1. Thread posts: XenForo 1 & 2, vBulletin 3/4/5, bbPress, Discourse, VitalMTB, Pinkbike, WordPress comments
          var postEls = Array.prototype.slice.call(document.querySelectorAll(
            'article.message--post, article.message[data-content^="post-"], ol#messageList li.message, li.message[id^="post-"], li.postcontainer, li.postbitlegacy, div.postbitlegacy, table[id^="post"][class*="tborder"], div[id^="post"].postbit, div[id^="post"]:not([id^="post_message_"]), article.postbit, .b-post, .js-post, .forum-post, div.type-reply, li.bbp-reply, .topic-post, ol.comment-list > li.comment, ul.comment-list > li.comment, .comments-area li.comment'
          ));
          if (postEls.length === 0) {
            var vbMessages = document.querySelectorAll('div[id^="post_message_"], div.postbody, td[id^="td_post_"]');
            if (vbMessages.length > 0) {
              vbMessages.forEach(function(m) {
                var parent = m.parentElement || m;
                var box = parent.closest('table[id^="post"], li.postcontainer, li.postbitlegacy, div.postbitlegacy, li[id^="post"], div[id^="post"]:not([id^="post_message_"]), article, tr') || parent;
                if (box && postEls.indexOf(box) < 0) postEls.push(box);
              });
            }
          }
          if (postEls.length === 0) {
            var bbpContents = document.querySelectorAll('.bbp-reply-content');
            if (bbpContents.length > 0) {
              bbpContents.forEach(function(b) {
                var box = b.closest('li, div.type-reply, div.hentry, tr, article') || b.parentElement;
                if (box && postEls.indexOf(box) < 0) postEls.push(box);
              });
            }
          }
          if (postEls.length === 0 && isPinkbikeThreadUrl) {
            postEls = findPinkbikePostNodes();
          }
          if (postEls.length === 0 && !isPinkbike && (isVitalMtb || lowerUrl.indexOf('/forums/') >= 0)) {
            var vitalNodes = document.querySelectorAll('.forum-topic, .topic-post, div[id^="comment-"], li[id^="comment-"], article[id^="comment-"], .comment-item, .forum-comment');
            vitalNodes.forEach(function(n) {
              var nid = (n.getAttribute('id') || '').toLowerCase();
              if (/^comment[-_](form|list|wrapper|container|count|box)$/.test(nid)) return;
              postEls.push(n);
            });
          }

          // NSMB / WordPress single article + comments
          var wpArticleContent = isNsmb ? document.querySelector('article .entry-content, .single-post .entry-content, .post-content') : null;
          if (postEls.length === 0 && wpArticleContent && document.querySelector('body.single, body.single-post, .single-post')) {
            var artRoot = wpArticleContent.closest('article, .post, main') || wpArticleContent;
            postEls.push(artRoot);
          }

          if (postEls.length > 0) {
            var posts = [];
            postEls.forEach(function(postEl) {
              var id = postEl.getAttribute('data-content') ||
                postEl.getAttribute('data-comment-id') ||
                postEl.getAttribute('id') ||
                ('post-' + posts.length);

              var authorEl = postEl.querySelector(
                '.message-name, .userText a.username, a.username, .username, .bigusername, .author-name, .bbp-author-name, .poster, .b-userinfo__details a, .comment-author .fn, .comment-author a, [rel="author"]'
              );
              if (!authorEl) {
                var uLinks = postEl.querySelectorAll('a[href*="/u/"], a[href*="/members/"], a[href*="/member.php"], a[href*="/user/"]');
                for (var ui = 0; ui < uLinks.length; ui++) {
                  if (readText(uLinks[ui]).length > 0) {
                    authorEl = uLinks[ui];
                    break;
                  }
                }
              }
              var author = postEl.getAttribute('data-author') || (authorEl ? readText(authorEl) : '');
              if (!author) author = 'Rider';

              var avatarImg = postEl.querySelector(
                '.message-avatar img, .avatarHolder img, .avatar img, .bbp-author-avatar img, .postuseravatar img, a[href*="/u/"] img, img[src*="avatar"]'
              );
              var avatarUrl = avatarImg ? absolutizeUrl(getImgSrc(avatarImg)) : null;

              var timeEl = postEl.querySelector('time, abbr.DateTime, .DateTime, .postdate, .bbp-reply-post-date, .com-date, .comment-metadata a, .date, .time');
              var timestamp = timeEl ? readText(timeEl) : '';

              var postNumEl = postEl.querySelector('.message-attribution-opposite a:last-child, .messageDetails a.postNumber, .postcounter, .bbp-reply-permalink, a[href*="#c"], a[href*="#comment"]');
              var postNum = postNumEl ? readText(postNumEl) : '';

              var quoteBlock = postEl.querySelector('.bbCodeBlock--quote, .bbCodeQuote, .quote_container, .fquote, .quote, blockquote');
              var quoteAuthor = null;
              var quoteText = null;
              if (quoteBlock) {
                var qaEl = quoteBlock.querySelector('.bbCodeBlock-title, .attribution, cite, .quote-author');
                var qa = quoteBlock.getAttribute('data-quote') || quoteBlock.getAttribute('data-author') || (qaEl ? readText(qaEl).replace(/said:|wrote:/i, '').trim() : '');
                var qt = quoteBlock.querySelector('.bbCodeBlock-expandContent, .bbCodeBlock-content, .quoteContainer, .message, .quote-text') || quoteBlock;
                quoteAuthor = qa || null;
                quoteText = qt ? readText(qt) : null;
              }

              var bodyEl = postEl.querySelector(
                '.message-body .bbWrapper, .message-body, .messageContent .messageText, blockquote.messageText, .postcontent, div[id^="post_message_"], .bbp-reply-content, .js-post__content-text, .com-text, .commenttext, .comment-text, .comment-content, .comment-body, .pb-comment-text, .fcomment-body, .post-body, .entry-content'
              ) || postEl;
              var bodyClone = bodyEl.cloneNode(true);
              bodyClone.querySelectorAll('.bbCodeBlock--quote, .bbCodeQuote, .quote_container, .fquote, .quote, blockquote, script, style, form').forEach(function(q) { q.remove(); });
              if (bodyEl === postEl) {
                bodyClone.querySelectorAll('.message-user, .messageUserInfo, .message-avatar, .avatar, .comment-username, .com-date, .comment-date, .date, .time, time, .postcounter, .comment-actions, .comment-tools, .vote-up, .vote-down, .score, .points, button, .button, .actions, [class*="reply"], [class*="vote"], [class*="like"]').forEach(function(m) { m.remove(); });
                if (authorEl) {
                  bodyClone.querySelectorAll('a[href*="/u/"]').forEach(function(a) {
                    if (readText(a) === author) a.remove();
                  });
                }
              }
              var bodyText = readText(bodyClone);

              var imgs = [];
              var imgSeen = {};
              postEl.querySelectorAll('img').forEach(function(im) {
                if (avatarImg && im === avatarImg) return;
                if (im.closest('.message-avatar, .avatarHolder, .avatar, .bbp-author-avatar, .bbCodeBlock--quote, .bbCodeQuote, blockquote, .fquote')) return;
                if (!isContentImage(im)) return;
                var s = getImgSrc(im);
                var pl = im.closest('a.js-lbImage, a[href*="/attachments/"], a[href*="/photo/"], a[href$=".jpg"], a[href$=".jpeg"], a[href$=".png"], a[href$=".webp"]');
                var full = absolutizeUrl(pl && /\.(jpe?g|png|webp|gif)(\?|$)/i.test(pl.getAttribute('href') || '') ? pl.getAttribute('href') : s);
                if (full && !imgSeen[full]) {
                  imgSeen[full] = true;
                  imgs.push(full);
                }
              });

              var looksLikeNumberOnly = !quoteText && imgs.length === 0 && (/^[\d,\s]+$/.test(bodyText) || /^\d[\d,]*\s*(posts?|replies|comments?|views?)$/i.test(bodyText));
              var looksLikeStatRow = author === 'Rider' && !quoteText && imgs.length === 0 && bodyText.length < 14 && !/[a-z]{3,}/i.test(bodyText);
              if (!looksLikeNumberOnly && !looksLikeStatRow && (bodyText || imgs.length > 0)) {
                posts.push({
                  id: id,
                  author: author,
                  avatarUrl: avatarUrl,
                  timestamp: timestamp,
                  postNumber: postNum,
                  bodyText: bodyText,
                  quoteAuthor: quoteAuthor,
                  quoteText: quoteText,
                  imageUrls: imgs
                });
              }
            });

            if (posts.length > 0) {
              var breadcrumb = document.querySelectorAll('.p-breadcrumbs li a span, .breadcrumb a, .crumbs a, .bbp-breadcrumb a, .breadcrumbs a, .pp-breadcrumbs a, nav[aria-label*="breadcrumb" i] a');
              var forumName = breadcrumb.length > 0 ? readText(breadcrumb[breadcrumb.length - 1]) : host.replace(/^www\./, '');
              var pg = parsePagination(url);

              var payload = {
                kind: 'thread',
                title: title,
                url: url,
                forumName: forumName,
                currentPage: pg.currentPage,
                totalPages: pg.totalPages,
                prevPageUrl: pg.prevPageUrl,
                nextPageUrl: pg.nextPageUrl,
                canReply: canReply,
                isLoggedIn: loggedIn,
                posts: posts
              };
              emitPayload(payload, force);
              return;
            }
          }

          if (isPinkbikeThreadUrl) {
            return;
          }

          // 2. Forum boards & subforums (XenForo 1 & 2, vBulletin 3/4/5, bbPress)
          var subforums = [];
          var seenBoards = {};
          document.querySelectorAll(
            '.node--forum, .node--category .node-body, .node.forum .nodeInfo, .nodeInfo.forumNodeInfo, .forumbit_post, tr[id^="forum"], tbody[id^="collapseobj_forumbit"] tr, ul.bbp-forums li.bbp-body ul.forum, .bbp-forums .type-forum'
          ).forEach(function(node) {
            var link = node.querySelector('.node-title a, h3.nodeTitle a, .nodeTitle a, .forumtitle a, a.bbp-forum-title, a[href*="forumdisplay.php"]');
            if (!link) return;
            var href = absolutizeUrl(link.getAttribute('href'));
            var name = readText(link);
            var descEl = node.querySelector('.node-description, .nodeDescription, .forumdescription, .bbp-forum-content');
            var desc = descEl ? readText(descEl) : '';
            var metaEl = node.querySelector('.node-stats, .nodeStats, .forumstats, .bbp-forum-topic-count');
            var meta = metaEl ? readText(metaEl).replace(/\s+/g, ' ') : '';
            if (href && name && !seenBoards[href]) {
              seenBoards[href] = true;
              subforums.push({ id: href, name: name, description: desc, url: href, threadCountLabel: meta });
            }
          });

          if (subforums.length === 0 && !isPinkbikeBoardUrl) {
            var bbpLinks = document.querySelectorAll('a.bbp-forum-title, a[href*="/forum/listthreads/"], a[href*="forumid="]');
            bbpLinks.forEach(function(link) {
              if (link.closest('header, nav, footer, .header, .navbar, .nav, .breadcrumbs, .pp-breadcrumbs, .breadcrumb')) return;
              var href = absolutizeUrl(link.getAttribute('href'));
              var name = readText(link);
              if (!href || !name || name.length < 2 || href === url || seenBoards[href]) return;
              var row = link.closest('tr, li, ul.forum, .forum-row, .board-row, [class*="forum"]');
              var desc = '';
              var meta = '';
              if (row) {
                var descEl = row.querySelector('.description, .forum-description, .bbp-forum-content, small');
                if (descEl && !descEl.contains(link)) desc = readText(descEl);
                var cells = row.querySelectorAll('td');
                if (cells.length >= 2) {
                  var parts = [];
                  for (var ci = 1; ci < cells.length; ci++) {
                    var ct = readText(cells[ci]).replace(/\s+/g, ' ');
                    if (ct && ct !== name && ct.length < 40) parts.push(ct);
                  }
                  meta = parts.join(' • ');
                }
              }
              seenBoards[href] = true;
              subforums.push({ id: href, name: name, description: desc, url: href, threadCountLabel: meta });
            });
          }

          // 3. Threads list (XenForo 1 & 2, vBulletin 3/4/5, IB, bbPress)
          var threads = [];
          var seenThreads = {};
          document.querySelectorAll(
            '.structItem--thread, li.discussionListItem, li.threadbit, tr.threadbit, div.threadbit, tbody[id^="threadbits"] tr, tr[id^="thread_"], div[id^="thread_"], .trow, ul.bbp-topics ul.topic, .bbp-topics .type-topic, tr.forum-thread, .b-topic-list__item, .topic-item'
          ).forEach(function(item) {
            var titleLink = item.querySelector(
              '.structItem-title a[data-tp-primary], .structItem-title a:not(.labelLink), h3.title a.PreviewTooltip, h3.title a:not(.unreadLink):not(.labelLink), a[id^="thread_title_"], a[href*="showthread.php"], a.title, .threadtitle a, a.bbp-topic-permalink, td.topic a, a.topic-title'
            );
            if (!titleLink) return;
            var href = absolutizeUrl(titleLink.getAttribute('href'));
            var tTitle = readText(titleLink);
            if (!href || !tTitle || seenThreads[href]) return;
            var authorEl = item.querySelector('.structItem-minor .username, .posterDate a.username, .username, .bbp-author-name, .author, a[href*="member.php"], a[href*="/members/"]');
            var author = (authorEl && authorEl !== titleLink) ? readText(authorEl) : '';
            var replyEl = item.querySelector('.structItem-cell--meta dd, .stats .major dd, .threadstats li, .bbp-topic-reply-count, .replies');
            var replies = replyEl ? readText(replyEl).replace(/\D+/g, '') : '0';
            var timeEl = item.querySelector('.structItem-cell--latest time, .lastPostInfo .DateTime, time.structItem-latestDate, .bbp-topic-freshness a, time, .lastpostdate');
            var time = timeEl ? readText(timeEl) : '';
            var sticky = item.classList.contains('is-sticky') || item.classList.contains('sticky') || !!item.querySelector('.structItem-status--sticky');
            seenThreads[href] = true;
            threads.push({ id: href, title: tTitle, url: href, author: author, replyCount: replies || '0', lastPostTime: time, isSticky: sticky });
          });

          // BikeForums / vBulletin direct thread links fallback (responsive IB skins without <table> or .threadbit)
          if (threads.length === 0 && (!isPinkbike || isPinkbikeBoardUrl)) {
            var vbLinks = document.querySelectorAll(
              isBikeForums
                ? 'a[id^="thread_title_"], a[href*="showthread.php"], main a[href*="/mountain-biking/"][href$=".html"], #content a[href*="/mountain-biking/"][href$=".html"], a[href$=".html"]'
                : 'a[id^="thread_title_"], a[href*="showthread.php"]'
            );
            vbLinks.forEach(function(link) {
              if (link.closest('header, nav, footer, aside, .sidebar, .pagenav, .pagination, [class*="breadcrumb"]')) return;
              var href = absolutizeUrl(link.getAttribute('href'));
              var tTitle = readText(link);
              if (isUtilityLink(href, tTitle) || seenThreads[href] || seenBoards[href]) return;
              if (isBikeForums && href.indexOf('mountain-biking') < 0 && href.indexOf('showthread.php') < 0) return;
              if (href === url || href === url + '/') return;
              var row = link.closest('tr, li, article, .trow, .threadbit, [id^="thread_"], [class*="thread"], [class*="topic"], [class*="row"], div.alt1, div.alt2') || link.parentElement;
              var author = '';
              var replies = '0';
              var time = '';
              if (row) {
                var aEl = row.querySelector('a[href*="member.php"], a[href*="/members/"], .username, .author');
                if (aEl && aEl !== link) author = readText(aEl);
                var tEl = row.querySelector('time, .date, .time, .lastpostdate');
                if (tEl) time = readText(tEl);
                var cells = row.querySelectorAll('td');
                if (cells.length >= 2) {
                  for (var ci = 1; ci < cells.length; ci++) {
                    var ct = readText(cells[ci]).replace(/\s+/g, ' ');
                    if (/^\d[\d,]*$/.test(ct) && replies === '0') replies = ct;
                  }
                }
              }
              seenThreads[href] = true;
              threads.push({
                id: href,
                title: tTitle,
                url: href,
                author: author,
                replyCount: replies,
                lastPostTime: time,
                isSticky: false
              });
            });
          }

          // Pinkbike thread list links (only on thread list boards, OR directory if no boards matched)
          if (threads.length === 0 && isPinkbike && (isPinkbikeBoardUrl || subforums.length === 0)) {
            var pbById = {};
            var pbOrder = [];
            document.querySelectorAll('a[href*="listcomments"], a[href*="threadid="], a[href*="/forum/discuss/"]').forEach(function(link) {
              if (link.closest('header, nav, footer, .pp-paging, .paging, .pagination, [class*="paging"], [class*="pagination"]')) return;
              var tTitle = readText(link);
              if (!tTitle || tTitle.length < 3 || /^\d[\d,]*(\s*(posts?|replies|comments?|views?))?$/i.test(tTitle) || /^(next|prev|previous|last|first|last post|latest|view|>>|<<)$/i.test(tTitle)) return;
              var href = absolutizeUrl(link.getAttribute('href'));
              if (!href) return;
              var tidMatch = href.match(/threadid=(\d+)/i);
              var canonicalKey = tidMatch ? ('pb-thread-' + tidMatch[1]) : href.replace(/&pagenum=\d+/i, '').replace(/#.*$/, '');

              var row = link.closest('tr, li, article, [class*="thread"], [class*="topic"], [class*="row"]');
              var td = link.closest('td');
              var inFirstTd = !!(td && row && td === row.querySelector('td'));
              var prev = pbById[canonicalKey];
              if (prev) {
                var shouldReplace = (!prev.inFirstTd && inFirstTd) ||
                  (prev.inFirstTd === inFirstTd && tTitle.length > prev.title.length && href.indexOf('#') < 0);
                if (!shouldReplace) return;
              } else {
                pbOrder.push(canonicalKey);
              }

              var author = '';
              var replies = '0';
              var time = '';
              var sticky = false;
              if (row) {
                var aLink = row.querySelector('a[href*="/u/"], .author, .username');
                if (aLink && aLink !== link) {
                  var aTxt = readText(aLink);
                  if (aTxt) author = aTxt;
                }
                var rowCells = row.querySelectorAll('td');
                if (rowCells.length >= 2) {
                  for (var rc = 1; rc < rowCells.length; rc++) {
                    var cTxt = readText(rowCells[rc]).replace(/\s+/g, ' ');
                    if (!cTxt) continue;
                    if (/^\d[\d,]*$/.test(cTxt) && replies === '0') {
                      replies = cTxt;
                    } else if (rc === rowCells.length - 1 && cTxt !== author) {
                      time = cTxt;
                    }
                  }
                } else {
                  var rEl = row.querySelector('.replies, .count, [class*="reply"]');
                  if (rEl) replies = readText(rEl) || '0';
                  var tEl = row.querySelector('time, .date, .time');
                  if (tEl) time = readText(tEl);
                }
                var cls = (typeof row.className === 'string' ? row.className : '').toLowerCase();
                sticky = cls.indexOf('sticky') >= 0 ||
                  !!row.querySelector('[class*="sticky"], [alt*="sticky" i], [title*="sticky" i]');
              }
              pbById[canonicalKey] = {
                id: canonicalKey,
                title: tTitle,
                url: href,
                author: author,
                replyCount: replies,
                lastPostTime: time,
                isSticky: sticky,
                inFirstTd: inFirstTd
              };
            });
            pbOrder.forEach(function(key) {
              var entry = pbById[key];
              threads.push({
                id: entry.id,
                title: entry.title,
                url: entry.url,
                author: entry.author,
                replyCount: entry.replyCount,
                lastPostTime: entry.lastPostTime,
                isSticky: entry.isSticky
              });
            });
          }

          // WordPress / bbPress / VitalMTB / Generic forum list fallback
          if (threads.length === 0 && !(isPinkbike && subforums.length > 0)) {
            var wpArticles = document.querySelectorAll('article, .post, .type-post, .td_module_wrap, .entry');
            wpArticles.forEach(function(art) {
              if (art.closest('header, nav, footer, aside, .sidebar')) return;
              var tLink = art.querySelector('h1 a, h2 a, h3 a, .entry-title a, .post-title a, a.bbp-topic-permalink, a.entry-title, a.post-link');
              if (!tLink) {
                var heading = art.querySelector('h1, h2, h3, .entry-title, .post-title');
                if (heading) tLink = heading.closest('a');
              }
              if (!tLink) return;
              var href = absolutizeUrl(tLink.getAttribute('href'));
              var tTitle = readText(tLink);
              if (isUtilityLink(href, tTitle) || seenThreads[href]) return;
              var authorEl = art.querySelector('.author a, .author, .byline a, [rel="author"], .bbp-author-name');
              var timeEl = art.querySelector('time, .date, .published, .entry-date');
              var replyEl = art.querySelector('.comments-link, .comment-count, .bbp-topic-reply-count');
              seenThreads[href] = true;
              threads.push({
                id: href,
                title: tTitle,
                url: href,
                author: authorEl ? readText(authorEl) : '',
                replyCount: replyEl ? (readText(replyEl).replace(/\D+/g, '') || '0') : '0',
                lastPostTime: timeEl ? readText(timeEl) : '',
                isSticky: false
              });
            });
          }

          if (threads.length === 0 && !(isPinkbike && subforums.length > 0)) {
            var mainRoot = document.querySelector('#bbpress-forums, main, #main, #content, .main-content, .content, #primary') || document.body;
            if (mainRoot) {
              var genericLinks = mainRoot.querySelectorAll(
                'a.bbp-topic-permalink, a[href*="/topic/"], a[href*="/threads/"], a[href*="/thread/"], a[href*="/forums/"], a[href$=".html"], table tbody tr td a, ul li a'
              );
              genericLinks.forEach(function(link) {
                if (link.closest('header, nav, footer, aside, .sidebar, .menu, .paging, .pagination, [class*="paging"], [class*="pagination"], [class*="breadcrumb"]')) return;
                var href = absolutizeUrl(link.getAttribute('href'));
                var tTitle = readText(link);
                if (isUtilityLink(href, tTitle) || seenThreads[href] || seenBoards[href]) return;
                if (href === url || href === url + '/') return;
                try {
                  var linkHost = new URL(href).hostname.toLowerCase();
                  if (linkHost !== host && linkHost.replace(/^www\./, '') !== host.replace(/^www\./, '')) return;
                } catch (e) { return; }

                // Skip short nav/menu links unless inside table row or heading or topic container
                var row = link.closest('tr, li, article, .trow, [class*="topic"], [class*="thread"], [class*="post"], [class*="row"], h2, h3, h4');
                if (!row) return;
                if (isVitalMtb && href.indexOf('/forums/') < 0 && href.indexOf('/reviews/') < 0 && href.indexOf('/news/') < 0) return;

                var author = '';
                var replies = '0';
                var time = '';
                var aEl = row.querySelector('a[href*="/u/"], a[href*="/member"], a[href*="/user"], .author, .username');
                if (aEl && aEl !== link) author = readText(aEl);
                var tEl = row.querySelector('time, .date, .time');
                if (tEl) time = readText(tEl);
                var cells = row.querySelectorAll('td');
                if (cells.length >= 2) {
                  for (var ci = 1; ci < cells.length; ci++) {
                    var ct = readText(cells[ci]).replace(/\s+/g, ' ');
                    if (/^\d[\d,]*$/.test(ct) && replies === '0') replies = ct;
                    else if (!time && ci === cells.length - 1 && ct !== author && ct.length < 40) time = ct;
                  }
                }
                seenThreads[href] = true;
                threads.push({
                  id: href,
                  title: tTitle,
                  url: href,
                  author: author,
                  replyCount: replies,
                  lastPostTime: time,
                  isSticky: false
                });
              });
            }
          }

          var pg2 = parsePagination(url);
          var listPayload = {
            kind: 'forum_list',
            title: title,
            url: url,
            isLoggedIn: loggedIn,
            canReply: canReply,
            currentPage: pg2.currentPage,
            totalPages: pg2.totalPages,
            prevPageUrl: pg2.prevPageUrl,
            nextPageUrl: pg2.nextPageUrl,
            subforums: subforums,
            threads: threads
          };
          emitPayload(listPayload, force);
        } catch (err) {}
      }

      injectStyles();
      scrubAds();
      bindImageViewer();
      extractPageData(false);

      if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function() {
          if (isChallengeDom()) {
            var existingCss = document.getElementById('trailtalk-adblock-css');
            if (existingCss && existingCss.parentNode) existingCss.parentNode.removeChild(existingCss);
            return;
          }
          injectStyles();
          scrubAds();
          extractPageData(false);
        });
      }

      var extractTimer = null;
      var observer = new MutationObserver(function() {
        if (isChallengeDom()) return;
        injectStyles();
        scrubAds();
        if (extractTimer) clearTimeout(extractTimer);
        extractTimer = setTimeout(function() { extractPageData(false); }, 300);
      });
      if (document.documentElement) {
        observer.observe(document.documentElement, { childList: true, subtree: true });
      }
      setTimeout(function() { extractPageData(false); }, 450);
      setTimeout(function() { extractPageData(false); scrubAds(); }, 1100);

      window.__trailTalkReextract = function() { extractPageData(true); };
      window.__trailTalkSubmitReply = function(text) {
        try {
          var form = document.querySelector('form[action*="/add-reply"], form[action*="addcomment"], form[action*="comment"], form.js-quickReply, form#quick_reply, form#new-post, form[action*="reply"]');
          if (!form) {
            var anyTa = document.querySelector('textarea[name="message"], textarea[name="comment"], textarea[name="body"], #bbp_reply_content');
            form = anyTa ? anyTa.closest('form') : null;
          }
          if (!form) return 'no_form';
          var frEditor = form.querySelector('.fr-element.fr-view, [contenteditable="true"]');
          var textarea = form.querySelector('textarea[name="message"], textarea[name="comment"], textarea[name="body"], #bbp_reply_content, textarea');
          if (frEditor) {
            frEditor.focus();
            frEditor.innerHTML = '<p>' + text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/\n/g, '</p><p>') + '</p>';
            frEditor.dispatchEvent(new Event('input', { bubbles: true }));
          }
          if (textarea) {
            textarea.value = text;
            textarea.dispatchEvent(new Event('input', { bubbles: true }));
            textarea.dispatchEvent(new Event('change', { bubbles: true }));
          }
          var submitBtn = form.querySelector('button[type="submit"], input[type="submit"], button.button--icon--reply');
          if (submitBtn) {
            submitBtn.click();
            return 'submitted';
          }
          return 'no_submit';
        } catch (e) {
          return 'error';
        }
      };
      window.__trailTalkTriggerAttach = function() {
        try {
          var attachInput = document.querySelector('form[action*="/add-reply"] input[type="file"], .js-attachmentUpload input[type="file"], input[type="file"]');
          if (attachInput) {
            attachInput.click();
            return 'clicked_input';
          }
          var attachBtn = document.querySelector('a.js-attachmentUpload, button[data-xf-init*="attachment"], a[href*="/attachments/upload"]');
          if (attachBtn) {
            attachBtn.click();
            return 'clicked_btn';
          }
          return 'not_found';
        } catch (e) {
          return 'error';
        }
      };
    })();
  """.trimIndent()
}
