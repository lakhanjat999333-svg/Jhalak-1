package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val handle: String = "",
  val bio: String = "",
  val photoUrl: String? = null,
  val followersCount: Long = 0L,
  val followingBaseCount: Long = 0L,
  val baseLikesReceived: Long = 0L,
  val postsCount: Long = 0L,
  val birthYear: Long? = null,
  val ageVerified: Boolean = false,
  @ServerTimestamp val ageVerifiedAt: Timestamp? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class PagedResult<T>(
  val items: List<T>,
  val lastVisible: DocumentSnapshot?,
  val hasMore: Boolean,
)

@Keep
@IgnoreExtraProperties
data class CloudUserPost(
  @DocumentId val id: String = "",
  val userId: String = "",
  val localPostId: Long = 0L,
  val creatorName: String = "",
  val creatorHandle: String = "",
  val caption: String = "",
  val hashtags: String = "",
  val category: String = "",
  val soundTitle: String = "",
  val artworkKey: String = "dance",
  val mediaUri: String? = null,
  val videoUri: Boolean = false,
  val durationSeconds: Long = 20L,
  val likesCount: Long = 0L,
  val commentsCount: Long = 0L,
  val bookmarksCount: Long = 0L,
  val sharesCount: Long = 0L,
  val viewsCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudBlockedUser(
  @DocumentId val id: String = "",
  val userId: String = "",
  val creatorHandle: String = "",
  val creatorName: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudContentReport(
  @DocumentId val id: String = "",
  val reporterId: String = "",
  val targetType: String = "video",
  val targetPostId: Long? = null,
  val targetHandle: String = "",
  val targetCaption: String = "",
  val reason: String = "inappropriate",
  val details: String = "",
  val status: String = "pending",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

enum class ReportReason(val key: String) {
  SPAM("spam"),
  HARASSMENT("harassment"),
  INAPPROPRIATE("inappropriate"),
  COPYRIGHT("copyright"),
  OTHER("other");

  companion object {
    fun fromKey(raw: String?): ReportReason =
      enumValues<ReportReason>().firstOrNull { it.key == raw } ?: OTHER
  }
}

fun sanitizeFirestoreId(raw: String): String {
  val cleaned = raw
    .trim()
    .lowercase()
    .removePrefix("@")
    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    .trim('_')
  return cleaned.ifEmpty { "item_${raw.hashCode().toUInt()}" }.take(100)
}
