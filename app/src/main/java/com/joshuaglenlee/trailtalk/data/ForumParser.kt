package com.joshuaglenlee.trailtalk.data

import org.json.JSONObject

class ForumParser {

  fun parseBridgePayload(jsonString: String): ParsedBridgeResult? {
    return runCatching {
      val obj = JSONObject(jsonString)
      val kind = obj.optString("kind")
      val isLoggedIn = obj.optBoolean("isLoggedIn", false)
      val canReply = obj.optBoolean("canReply", false)

      if (kind == "thread") {
        val postsArray = obj.optJSONArray("posts")
        val posts = mutableListOf<ForumPost>()
        if (postsArray != null) {
          for (i in 0 until postsArray.length()) {
            val p = postsArray.getJSONObject(i)
            val imgsArr = p.optJSONArray("imageUrls")
            val imgs = mutableListOf<String>()
            if (imgsArr != null) {
              for (j in 0 until imgsArr.length()) {
                val u = imgsArr.optString(j)
                if (u.isNotBlank()) imgs.add(u)
              }
            }
            posts.add(
              ForumPost(
                id = p.optString("id", "post-$i"),
                author = p.optString("author", "Rider"),
                avatarUrl = p.optString("avatarUrl").takeIf { it.isNotBlank() && it != "null" },
                timestamp = p.optString("timestamp"),
                postNumber = p.optString("postNumber"),
                bodyText = p.optString("bodyText"),
                quoteAuthor = p.optString("quoteAuthor").takeIf { it.isNotBlank() && it != "null" },
                quoteText = p.optString("quoteText").takeIf { it.isNotBlank() && it != "null" },
                imageUrls = imgs,
              ),
            )
          }
        }
        val thread = ThreadPageData(
          title = obj.optString("title", "Forum Thread"),
          url = obj.optString("url"),
          forumName = obj.optString("forumName", "MTB Forum"),
          currentPage = obj.optInt("currentPage", 1),
          totalPages = obj.optInt("totalPages", 1),
          prevPageUrl = obj.optString("prevPageUrl").takeIf { it.isNotBlank() && it != "null" },
          nextPageUrl = obj.optString("nextPageUrl").takeIf { it.isNotBlank() && it != "null" },
          posts = posts,
          canReply = canReply,
          isLoggedIn = isLoggedIn,
        )
        ParsedBridgeResult(thread = thread, forumList = null, isLoggedIn = isLoggedIn, canReply = canReply)
      } else {
        val subArr = obj.optJSONArray("subforums")
        val subs = mutableListOf<ForumBoard>()
        if (subArr != null) {
          for (i in 0 until subArr.length()) {
            val s = subArr.getJSONObject(i)
            subs.add(
              ForumBoard(
                id = s.optString("id"),
                name = s.optString("name"),
                description = s.optString("description"),
                url = s.optString("url"),
                threadCountLabel = s.optString("threadCountLabel"),
              ),
            )
          }
        }
        val thrArr = obj.optJSONArray("threads")
        val threads = mutableListOf<ForumThread>()
        if (thrArr != null) {
          for (i in 0 until thrArr.length()) {
            val t = thrArr.getJSONObject(i)
            threads.add(
              ForumThread(
                id = t.optString("id"),
                title = t.optString("title"),
                url = t.optString("url"),
                author = t.optString("author", "Rider"),
                replyCount = t.optString("replyCount", "0"),
                lastPostTime = t.optString("lastPostTime"),
                isSticky = t.optBoolean("isSticky", false),
              ),
            )
          }
        }
        val list = ForumListPageData(
          title = obj.optString("title", "MTB Forums"),
          url = obj.optString("url"),
          subforums = subs,
          threads = threads,
          currentPage = obj.optInt("currentPage", 1),
          totalPages = obj.optInt("totalPages", 1),
          prevPageUrl = obj.optString("prevPageUrl").takeIf { it.isNotBlank() && it != "null" },
          nextPageUrl = obj.optString("nextPageUrl").takeIf { it.isNotBlank() && it != "null" },
        )
        ParsedBridgeResult(thread = null, forumList = list, isLoggedIn = isLoggedIn, canReply = canReply)
      }
    }.getOrNull()
  }
}

data class ParsedBridgeResult(
  val thread: ThreadPageData?,
  val forumList: ForumListPageData?,
  val isLoggedIn: Boolean,
  val canReply: Boolean,
)
