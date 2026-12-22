package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_posts")
data class VideoPostEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val creatorName: String,
  val creatorHandle: String,
  val creatorAvatarColorHex: Long,
  val creatorInitials: String,
  val isVerified: Boolean = false,
  val isFollowing: Boolean = false,
  val isOwnPost: Boolean = false,
  val caption: String,
  val hashtags: String, // space-separated e.g. "#डांस #मुंबई #ट्रेंडिंग"
  val category: String,
  val soundTitle: String,
  val artworkKey: String, // "dance", "food", "travel", "music", "synth", "stars", or "uri"
  val mediaUri: String? = null,
  val isVideoUri: Boolean = false,
  val durationSeconds: Int = 18,
  val likesCount: Long = 0,
  val isLiked: Boolean = false,
  val commentsCount: Int = 0,
  val bookmarksCount: Long = 0,
  val isBookmarked: Boolean = false,
  val sharesCount: Long = 0,
  val viewsCount: Long = 0,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "comments")
data class CommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val postId: Long,
  val authorName: String,
  val authorHandle: String,
  val avatarColorHex: Long,
  val avatarInitials: String,
  val text: String,
  val likesCount: Int = 0,
  val isLiked: Boolean = false,
  val isOwnComment: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: String, // "like", "comment", "follow"
  val actorName: String,
  val actorHandle: String,
  val avatarColorHex: Long,
  val avatarInitials: String,
  val message: String,
  val relatedPostId: Long? = null,
  val isRead: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val displayName: String,
  val handle: String,
  val bio: String,
  val followersCount: Long,
  val followingBaseCount: Long,
  val baseLikesReceived: Long,
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
  @PrimaryKey val query: String,
  val searchedAt: Long = System.currentTimeMillis(),
)
