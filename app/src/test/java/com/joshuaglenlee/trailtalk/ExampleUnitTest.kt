package com.joshuaglenlee.trailtalk

import com.joshuaglenlee.trailtalk.adblock.ForumAdBlocker
import com.joshuaglenlee.trailtalk.data.ForumCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun builtInCatalogContainsMajorMtbForumsAndValidUrls() {
    val forums = ForumCatalog.builtInForums
    val ids = forums.map { it.id }
    assertTrue(ids.contains("mtbr"))
    assertTrue(ids.contains("pinkbike"))
    assertTrue(ids.contains("singletrack"))
    assertTrue(ids.contains("emtb"))
    assertTrue(ids.contains("vitalmtb"))

    val vital = forums.first { it.id == "vitalmtb" }
    assertEquals("https://www.vitalmtb.com/forums/VitalMTB/The-Hub,2", vital.homeUrl)

    val retrobike = forums.first { it.id == "retrobike" }
    assertEquals("https://www.retrobike.co.uk/forums/login/", retrobike.loginUrl)
  }

  @Test
  fun internalHostAllowsBuiltInForumsAndSsoChallengeHosts() {
    val forums = ForumCatalog.builtInForums
    assertTrue(ForumCatalog.isInternalNavigationHost("www.pinkbike.com", forums))
    assertTrue(ForumCatalog.isInternalNavigationHost("login.outsideonline.com", forums))
    assertTrue(ForumCatalog.isInternalNavigationHost("ep1.pinkbike.org", forums))
    assertTrue(ForumCatalog.isInternalNavigationHost("www.mtbr.com", forums))
    assertTrue(ForumCatalog.isInternalNavigationHost("singletrackworld.com", forums))
    assertTrue(ForumCatalog.isInternalNavigationHost("challenges.cloudflare.com", forums))
    assertFalse(ForumCatalog.isInternalNavigationHost("external-shop.example.org", forums))
  }

  @Test
  fun challengeAndAuthUrlsBypassAdBlocking() {
    assertTrue(ForumAdBlocker.isChallengeOrAuthUrl("https://challenges.cloudflare.com/turnstile/v0/api.js"))
    assertTrue(ForumAdBlocker.isChallengeOrAuthUrl("https://www.pinkbike.com/forum/?__cf_chl_tk=abc"))
    assertTrue(ForumAdBlocker.isChallengeOrAuthUrl("https://login.outsideonline.com/login"))
    assertFalse(ForumAdBlocker.isChallengeOrAuthUrl("https://www.pinkbike.com/forum/"))
  }

  @Test
  fun buildSearchUrlFormatsActiveForumQuery() {
    val pinkbike = ForumCatalog.builtInForums.first { it.id == "pinkbike" }
    val url = ForumCatalog.buildSearchUrl(pinkbike, "suspension setup")
    assertEquals("https://www.pinkbike.com/forum/search/?q=suspension+setup", url)
  }

  @Test
  fun readerBridgeSupportsAllMtbForumsAndGatesPinkbikeAndReply() {
    val js = ForumAdBlocker.AD_BLOCK_AND_BRIDGE_JS
    assertFalse(js.contains("[class*=\"ad-container\"]"))
    assertFalse(js.contains("[class*=\"ad-wrapper\"]"))
    assertFalse(js.contains(".p-body-sidebar [class*=\"ad\"]"))
    assertTrue(js.contains("findPinkbikePostNodes"))
    assertTrue(js.contains("isPinkbikeThreadUrl"))
    assertTrue(js.contains("isPinkbikeBoardUrl"))
    assertTrue(js.contains("onChallengeDetected"))
    assertTrue(js.contains("discussionListItem")) // Rotorburn XF1
    assertTrue(js.contains("post_message_")) // BikeForums vBulletin
    assertTrue(js.contains("isBikeForums")) // BikeForums fallback
    assertTrue(js.contains("bbp-reply-content")) // Singletrack World bbPress
    assertTrue(js.contains("entry-content")) // NSMB WordPress
    assertTrue(js.contains("detectLoggedIn"))
    assertTrue(js.contains("detectCanReply"))
    assertTrue(js.contains("DOMContentLoaded"))
  }
}
