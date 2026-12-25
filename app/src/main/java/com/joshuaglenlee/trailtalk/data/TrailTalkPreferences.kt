package com.joshuaglenlee.trailtalk.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "trailtalk_prefs")

class TrailTalkPreferences(private val context: Context) {

  private object Keys {
    val AD_SHIELD_ENABLED = booleanPreferencesKey("ad_shield_enabled")
    val TOTAL_ADS_BLOCKED = longPreferencesKey("total_ads_blocked")
    val ACTIVE_FORUM_ID = stringPreferencesKey("active_forum_id")
    val CUSTOM_FORUMS_JSON = stringPreferencesKey("custom_forums_json")
    val SAVED_ITEMS_JSON = stringPreferencesKey("saved_items_json")
    val RECENT_ITEMS_JSON = stringPreferencesKey("recent_items_json")
  }

  val adShieldEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
    prefs[Keys.AD_SHIELD_ENABLED] ?: true
  }

  val totalAdsBlockedFlow: Flow<Long> = context.dataStore.data.map { prefs ->
    prefs[Keys.TOTAL_ADS_BLOCKED] ?: 0L
  }

  val activeForumIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
    prefs[Keys.ACTIVE_FORUM_ID] ?: ForumCatalog.defaultForum().id
  }

  val customForumsFlow: Flow<List<MtbForum>> = context.dataStore.data.map { prefs ->
    decodeCustomForums(prefs[Keys.CUSTOM_FORUMS_JSON])
  }

  val savedItemsFlow: Flow<List<SavedForumItem>> = context.dataStore.data.map { prefs ->
    decodeItems(prefs[Keys.SAVED_ITEMS_JSON])
  }

  val recentItemsFlow: Flow<List<SavedForumItem>> = context.dataStore.data.map { prefs ->
    decodeItems(prefs[Keys.RECENT_ITEMS_JSON])
  }

  suspend fun setAdShieldEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.AD_SHIELD_ENABLED] = enabled
    }
  }

  suspend fun setActiveForumId(forumId: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ACTIVE_FORUM_ID] = forumId
    }
  }

  suspend fun addCustomForum(forum: MtbForum) {
    context.dataStore.edit { prefs ->
      val current = decodeCustomForums(prefs[Keys.CUSTOM_FORUMS_JSON]).toMutableList()
      current.removeAll { it.host.equals(forum.host, ignoreCase = true) }
      current.add(forum)
      prefs[Keys.CUSTOM_FORUMS_JSON] = encodeCustomForums(current)
    }
  }

  suspend fun removeCustomForum(forumId: String) {
    context.dataStore.edit { prefs ->
      val current = decodeCustomForums(prefs[Keys.CUSTOM_FORUMS_JSON]).filterNot { it.id == forumId }
      prefs[Keys.CUSTOM_FORUMS_JSON] = encodeCustomForums(current)
    }
  }

  suspend fun incrementBlockedAds(count: Int = 1) {
    if (count <= 0) return
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.TOTAL_ADS_BLOCKED] ?: 0L
      prefs[Keys.TOTAL_ADS_BLOCKED] = current + count
    }
  }

  suspend fun toggleBookmark(item: SavedForumItem): Boolean {
    var added = false
    context.dataStore.edit { prefs ->
      val current = decodeItems(prefs[Keys.SAVED_ITEMS_JSON]).toMutableList()
      val existingIndex = current.indexOfFirst { it.url == item.url }
      if (existingIndex >= 0) {
        current.removeAt(existingIndex)
        added = false
      } else {
        current.add(0, item)
        added = true
      }
      prefs[Keys.SAVED_ITEMS_JSON] = encodeItems(current.take(80))
    }
    return added
  }

  suspend fun removeBookmark(url: String) {
    context.dataStore.edit { prefs ->
      val current = decodeItems(prefs[Keys.SAVED_ITEMS_JSON]).filterNot { it.url == url }
      prefs[Keys.SAVED_ITEMS_JSON] = encodeItems(current)
    }
  }

  suspend fun recordHistory(item: SavedForumItem) {
    if (item.url.isBlank() || item.title.isBlank()) return
    context.dataStore.edit { prefs ->
      val current = decodeItems(prefs[Keys.RECENT_ITEMS_JSON]).toMutableList()
      current.removeAll { it.url == item.url }
      current.add(0, item)
      prefs[Keys.RECENT_ITEMS_JSON] = encodeItems(current.take(25))
    }
  }

  suspend fun clearHistory() {
    context.dataStore.edit { prefs ->
      prefs[Keys.RECENT_ITEMS_JSON] = "[]"
    }
  }

  private fun decodeCustomForums(raw: String?): List<MtbForum> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          add(
            MtbForum(
              id = obj.optString("id"),
              name = obj.optString("name"),
              host = obj.optString("host"),
              homeUrl = obj.optString("homeUrl"),
              loginUrl = obj.optString("loginUrl"),
              searchUrlTemplate = obj.optString("searchUrlTemplate").takeIf { it.isNotBlank() },
              platformTag = obj.optString("platformTag", "Custom Forum"),
              description = obj.optString("description"),
              isCustom = true,
            ),
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeCustomForums(forums: List<MtbForum>): String {
    val arr = JSONArray()
    forums.forEach { f ->
      arr.put(
        JSONObject().apply {
          put("id", f.id)
          put("name", f.name)
          put("host", f.host)
          put("homeUrl", f.homeUrl)
          put("loginUrl", f.loginUrl)
          put("searchUrlTemplate", f.searchUrlTemplate.orEmpty())
          put("platformTag", f.platformTag)
          put("description", f.description)
        },
      )
    }
    return arr.toString()
  }

  private fun decodeItems(raw: String?): List<SavedForumItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          val url = obj.optString("url")
          val typeName = obj.optString("type", SavedItemType.THREAD.name)
          val type = runCatching { SavedItemType.valueOf(typeName) }.getOrDefault(SavedItemType.THREAD)
          val fallbackForumName = ForumCatalog.resolveForumName(
            url = url,
            forums = ForumCatalog.builtInForums,
            fallbackForum = ForumCatalog.defaultForum(),
          )
          add(
            SavedForumItem(
              url = url,
              title = obj.optString("title"),
              subtitle = obj.optString("subtitle"),
              forumId = obj.optString("forumId").ifBlank { fallbackForumName.lowercase() },
              forumName = obj.optString("forumName").ifBlank { fallbackForumName },
              type = type,
              savedAtMillis = obj.optLong("savedAtMillis", 0L),
            ),
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeItems(items: List<SavedForumItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
      arr.put(
        JSONObject().apply {
          put("url", item.url)
          put("title", item.title)
          put("subtitle", item.subtitle)
          put("forumId", item.forumId)
          put("forumName", item.forumName)
          put("type", item.type.name)
          put("savedAtMillis", item.savedAtMillis)
        },
      )
    }
    return arr.toString()
  }
}
