package com.joshuaglenlee.trailtalk.data

import androidx.core.net.toUri
import java.net.URLEncoder

object ForumCatalog {

  val builtInForums: List<MtbForum> = listOf(
    MtbForum(
      id = "mtbr",
      name = "MTBR",
      host = "mtbr.com",
      homeUrl = "https://www.mtbr.com/forums/",
      loginUrl = "https://www.mtbr.com/login/",
      searchUrlTemplate = "https://www.mtbr.com/search/?q={query}&t=post&o=relevance",
      platformTag = "Reviews & Tech",
      description = "Bike reviews, suspension wrenching, trail reports & brand boards.",
    ),
    MtbForum(
      id = "pinkbike",
      name = "Pinkbike Forum",
      host = "pinkbike.com",
      homeUrl = "https://www.pinkbike.com/forum/",
      loginUrl = "https://www.pinkbike.com/user/login/",
      searchUrlTemplate = "https://www.pinkbike.com/forum/search/?q={query}",
      platformTag = "Enduro, DH & Trail",
      description = "Global downhill, enduro racing, bike builds & buy/sell discussions.",
    ),
    MtbForum(
      id = "singletrack",
      name = "Singletrack World",
      host = "singletrackworld.com",
      homeUrl = "https://singletrackworld.com/forum/",
      loginUrl = "https://singletrackworld.com/wp-login.php",
      searchUrlTemplate = "https://singletrackworld.com/?s={query}",
      platformTag = "UK Trail & Chat",
      description = "UK mountain biking forum covering trails, gear, and gravel.",
    ),
    MtbForum(
      id = "emtb",
      name = "EMTB Forums",
      host = "emtbforums.com",
      homeUrl = "https://www.emtbforums.com/forums/",
      loginUrl = "https://www.emtbforums.com/login/",
      searchUrlTemplate = "https://www.emtbforums.com/search/?q={query}",
      platformTag = "Electric MTB",
      description = "Dedicated e-mountain bike motors, batteries, and trail riding.",
    ),
    MtbForum(
      id = "vitalmtb",
      name = "Vital MTB",
      host = "vitalmtb.com",
      homeUrl = "https://www.vitalmtb.com/forums/VitalMTB/The-Hub,2",
      loginUrl = "https://www.vitalmtb.com/forums/VitalMTB/The-Hub,2",
      searchUrlTemplate = "https://www.vitalmtb.com/search?q={query}",
      platformTag = "Gear & Racing",
      description = "Pro pit rumors, bike checks, and rider discussions.",
    ),
    MtbForum(
      id = "bikeforums_mtb",
      name = "BikeForums MTB",
      host = "bikeforums.net",
      homeUrl = "https://www.bikeforums.net/mountain-biking/",
      loginUrl = "https://www.bikeforums.net/login.php",
      searchUrlTemplate = "https://www.bikeforums.net/search.php?q={query}",
      platformTag = "XC & General",
      description = "Long-running mountain biking, cross-country, and trail mechanics board.",
    ),
    MtbForum(
      id = "rotorburn",
      name = "Rotorburn",
      host = "rotorburn.com",
      homeUrl = "https://www.rotorburn.com/forums/index.php",
      loginUrl = "https://www.rotorburn.com/forums/index.php?login/",
      searchUrlTemplate = "https://www.rotorburn.com/forums/index.php?search/",
      platformTag = "Australian MTB",
      description = "Australia's community for trail riding, gravity, and bike builds.",
    ),
    MtbForum(
      id = "retrobike",
      name = "Retrobike MTB",
      host = "retrobike.co.uk",
      homeUrl = "https://www.retrobike.co.uk/forums/",
      loginUrl = "https://www.retrobike.co.uk/forums/login/",
      searchUrlTemplate = "https://www.retrobike.co.uk/forums/search/?q={query}",
      platformTag = "Classic & Vintage",
      description = "Restoration, classic steel/titanium frames, and vintage MTB parts.",
    ),
    MtbForum(
      id = "nsmb",
      name = "NSMB",
      host = "nsmb.com",
      homeUrl = "https://nsmb.com/",
      loginUrl = "https://nsmb.com/wp-login.php",
      searchUrlTemplate = "https://nsmb.com/?s={query}",
      platformTag = "North Shore & Freeride",
      description = "Pacific Northwest freeride, trail advocacy, and gear talk.",
    ),
  )

  private val authAndChallengeHosts = listOf(
    "verticalscope.com",
    "fora.com",
    "forabackend.com",
    "outsideonline.com",
    "pinkbike.org",
    "trailforks.com",
    "vitalmedianet.com",
    "vitalmx.com",
    "vitalbmx.com",
    "internetbrands.com",
    "disqus.com",
    "auth0.com",
    "cloudflare.com",
    "cloudflare.net",
    "challenges.cloudflare.com",
    "hcaptcha.com",
    "recaptcha.net",
    "gstatic.com",
    "accounts.google.com",
    "appleid.apple.com",
    "github.com",
    "gravatar.com",
    "wordpress.com",
  )

  fun defaultForum(): MtbForum = builtInForums.first()

  fun normalizeWebUrl(raw: String, fallbackBaseUrl: String = defaultForum().homeUrl): String {
    val trimmed = raw.trim()
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
      return trimmed
    }
    if (trimmed.startsWith("//")) {
      return "https:$trimmed"
    }
    if (trimmed.startsWith("/")) {
      val baseUri = fallbackBaseUrl.toUri()
      val scheme = baseUri.scheme ?: "https"
      val authority = baseUri.authority ?: defaultForum().host
      return "$scheme://$authority$trimmed"
    }
    return "https://$trimmed"
  }

  fun extractCleanHost(url: String): String {
    val host = runCatching { url.toUri().host?.lowercase() }.getOrNull().orEmpty()
    return host.removePrefix("www.")
  }

  fun resolveForumForUrl(url: String, forums: List<MtbForum>): MtbForum? {
    val cleanHost = extractCleanHost(url)
    if (cleanHost.isBlank()) return null
    return forums.firstOrNull { forum ->
      val fHost = forum.host.lowercase().removePrefix("www.")
      cleanHost == fHost || cleanHost.endsWith(".$fHost")
    }
  }

  fun resolveForumName(url: String, forums: List<MtbForum>, fallbackForum: MtbForum): String {
    val matched = resolveForumForUrl(url, forums)
    if (matched != null) return matched.name
    val cleanHost = extractCleanHost(url)
    return cleanHost.ifBlank { fallbackForum.name }
  }

  fun isInternalNavigationHost(host: String, forums: List<MtbForum>): Boolean {
    val lower = host.lowercase()
    val matchesForum = forums.any { forum ->
      val fHost = forum.host.lowercase().removePrefix("www.")
      lower == fHost || lower.endsWith(".$fHost")
    }
    if (matchesForum) return true
    return authAndChallengeHosts.any { allowed ->
      lower == allowed || lower.endsWith(".$allowed")
    }
  }

  fun buildSearchUrl(forum: MtbForum, query: String): String {
    val encoded = URLEncoder.encode(query.trim(), "UTF-8")
    val template = forum.searchUrlTemplate
    return if (!template.isNullOrBlank() && template.contains("{query}")) {
      template.replace("{query}", encoded)
    } else {
      val base = forum.homeUrl.trimEnd('/')
      "$base/search/?q=$encoded"
    }
  }

  fun buildCustomForum(name: String, homeUrl: String, loginUrl: String?): MtbForum {
    val normalizedHome = normalizeWebUrl(homeUrl)
    val cleanHost = extractCleanHost(normalizedHome).ifBlank { "forum" }
    val normalizedLogin = loginUrl?.trim()?.takeIf { it.isNotBlank() }?.let {
      normalizeWebUrl(it, normalizedHome)
    } ?: run {
      val uri = normalizedHome.toUri()
      "${uri.scheme ?: "https"}://${uri.authority ?: cleanHost}/login/"
    }
    return MtbForum(
      id = "custom_${cleanHost}_${System.currentTimeMillis()}",
      name = name.trim(),
      host = cleanHost,
      homeUrl = normalizedHome,
      loginUrl = normalizedLogin,
      searchUrlTemplate = null,
      platformTag = "Custom Forum",
      description = cleanHost,
      isCustom = true,
    )
  }

  fun isThreadUrl(url: String): Boolean {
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

  fun isBoardUrl(url: String): Boolean {
    val lower = url.lowercase()
    return lower.contains("/forums/") ||
      lower.contains("/forum/") ||
      lower.contains("listthreads") ||
      lower.contains("forumid=") ||
      lower.contains("forumdisplay.php")
  }
}
