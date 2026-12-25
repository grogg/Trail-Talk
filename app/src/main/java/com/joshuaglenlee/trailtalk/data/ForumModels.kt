package com.joshuaglenlee.trailtalk.data

enum class SavedItemType {
  FORUM,
  THREAD,
}

data class MtbForum(
  val id: String,
  val name: String,
  val host: String,
  val homeUrl: String,
  val loginUrl: String,
  val searchUrlTemplate: String?,
  val platformTag: String,
  val description: String,
  val isCustom: Boolean = false,
)

data class ForumBoard(
  val id: String,
  val name: String,
  val description: String,
  val url: String,
  val threadCountLabel: String = "",
)

data class ForumThread(
  val id: String,
  val title: String,
  val url: String,
  val author: String,
  val replyCount: String,
  val lastPostTime: String,
  val isSticky: Boolean = false,
)

data class ForumPost(
  val id: String,
  val author: String,
  val avatarUrl: String?,
  val timestamp: String,
  val postNumber: String,
  val bodyText: String,
  val quoteAuthor: String? = null,
  val quoteText: String? = null,
  val imageUrls: List<String> = emptyList(),
)

data class ThreadPageData(
  val title: String,
  val url: String,
  val forumName: String,
  val currentPage: Int,
  val totalPages: Int,
  val prevPageUrl: String? = null,
  val nextPageUrl: String? = null,
  val posts: List<ForumPost>,
  val canReply: Boolean = false,
  val isLoggedIn: Boolean = false,
)

data class ForumListPageData(
  val title: String,
  val url: String,
  val subforums: List<ForumBoard>,
  val threads: List<ForumThread>,
  val currentPage: Int,
  val totalPages: Int,
  val prevPageUrl: String? = null,
  val nextPageUrl: String? = null,
)

data class SavedForumItem(
  val url: String,
  val title: String,
  val subtitle: String,
  val forumId: String,
  val forumName: String,
  val type: SavedItemType,
  val savedAtMillis: Long,
)

data class AdBlockStats(
  val totalBlockedRequests: Long = 0L,
  val sessionBlockedRequests: Int = 0,
  val adShieldEnabled: Boolean = true,
  val lastBlockedHost: String? = null,
)
