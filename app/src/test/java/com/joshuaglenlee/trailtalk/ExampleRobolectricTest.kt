package com.joshuaglenlee.trailtalk

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.joshuaglenlee.trailtalk.adblock.ForumAdBlocker
import com.joshuaglenlee.trailtalk.data.ForumCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun appNameIsTrailTalk() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("TrailTalk", appName)
  }

  @Test
  fun customForumResolvesByUrlAndSearchTemplateBuilds() {
    val custom = ForumCatalog.buildCustomForum(
      name = "Trail Crew",
      homeUrl = "trailcrew.example.org/forum",
      loginUrl = null,
    )
    assertEquals("https://trailcrew.example.org/forum", custom.homeUrl)
    assertEquals("https://trailcrew.example.org/login/", custom.loginUrl)

    val forums = ForumCatalog.builtInForums + custom
    val resolved = ForumCatalog.resolveForumName(
      url = "https://trailcrew.example.org/forum/threads/dirt-jump-1/",
      forums = forums,
      fallbackForum = ForumCatalog.defaultForum(),
    )
    assertEquals("Trail Crew", resolved)
  }

  @Test
  fun adBlockerBlocksAdNetworksAndAllowsForumContent() {
    assertTrue(ForumAdBlocker.isBlockedUrl(Uri.parse("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js")))
    assertTrue(ForumAdBlocker.isBlockedUrl(Uri.parse("https://cdn.taboola.com/libtrc/feed.js")))
    assertFalse(ForumAdBlocker.isBlockedUrl(Uri.parse("https://www.mtbr.com/threads/trail-bike.123/")))
    assertFalse(ForumAdBlocker.isBlockedUrl(Uri.parse("https://www.pinkbike.com/forum/")))
  }
}
