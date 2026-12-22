package com.example.data.repository

import com.example.data.local.CommentEntity
import com.example.data.local.JhalakDao
import com.example.data.local.JhalakSeedData
import com.example.data.local.NotificationEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.VideoPostEntity
import kotlinx.coroutines.flow.Flow

class JhalakRepository(private val dao: JhalakDao) {
  val allPosts: Flow<List<VideoPostEntity>> = dao.observeAllPosts()
  val followingPosts: Flow<List<VideoPostEntity>> = dao.observeFollowingPosts()
  val ownPosts: Flow<List<VideoPostEntity>> = dao.observeOwnPosts()
  val bookmarkedPosts: Flow<List<VideoPostEntity>> = dao.observeBookmarkedPosts()
  val likedPosts: Flow<List<VideoPostEntity>> = dao.observeLikedPosts()
  val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
  val profile: Flow<UserProfileEntity?> = dao.observeProfile()
  val searchHistory: Flow<List<SearchHistoryEntity>> = dao.observeSearchHistory()

  fun observeComments(postId: Long): Flow<List<CommentEntity>> = dao.observeCommentsForPost(postId)

  suspend fun ensureSeeded() {
    if (dao.getPostCount() == 0) {
      val now = System.currentTimeMillis()
      val seedPosts = JhalakSeedData.createInitialPosts(now)
      val insertedIds = mutableListOf<Long>()
      for (post in seedPosts) {
        insertedIds += dao.insertPost(post)
      }
      dao.upsertProfile(JhalakSeedData.createInitialProfile())
      dao.insertComments(JhalakSeedData.createInitialComments(insertedIds, now))
      dao.insertNotifications(JhalakSeedData.createInitialNotifications(insertedIds, now))
      JhalakSeedData.trendingTags.take(3).forEachIndexed { idx, tag ->
        dao.insertSearchQuery(SearchHistoryEntity(query = tag, searchedAt = now - idx * 60_000L))
      }
    }
  }

  suspend fun toggleLike(post: VideoPostEntity, forceLike: Boolean = false) {
    val newLiked = if (forceLike) true else !post.isLiked
    if (newLiked == post.isLiked) return
    val delta = if (newLiked) 1L else -1L
    dao.updatePost(
      post.copy(
        isLiked = newLiked,
        likesCount = (post.likesCount + delta).coerceAtLeast(0L),
      )
    )
  }

  suspend fun toggleBookmark(post: VideoPostEntity) {
    val newBookmarked = !post.isBookmarked
    val delta = if (newBookmarked) 1L else -1L
    dao.updatePost(
      post.copy(
        isBookmarked = newBookmarked,
        bookmarksCount = (post.bookmarksCount + delta).coerceAtLeast(0L),
      )
    )
  }

  suspend fun toggleFollow(creatorHandle: String, currentState: Boolean) {
    dao.updateFollowStatusForCreator(creatorHandle, !currentState)
  }

  suspend fun incrementShare(postId: Long) {
    dao.incrementShares(postId)
  }

  suspend fun addComment(postId: Long, text: String, profile: UserProfileEntity) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val initial = profile.displayName.firstOrNull()?.toString() ?: "मैं"
    dao.insertComment(
      CommentEntity(
        postId = postId,
        authorName = profile.displayName,
        authorHandle = profile.handle,
        avatarColorHex = 0xFFFF2D55,
        avatarInitials = initial,
        text = trimmed,
        isOwnComment = true,
        createdAt = System.currentTimeMillis(),
      )
    )
    dao.adjustCommentsCount(postId, 1)
  }

  suspend fun toggleCommentLike(comment: CommentEntity) {
    val newLiked = !comment.isLiked
    val delta = if (newLiked) 1 else -1
    dao.updateComment(
      comment.copy(
        isLiked = newLiked,
        likesCount = (comment.likesCount + delta).coerceAtLeast(0),
      )
    )
  }

  suspend fun deleteComment(comment: CommentEntity) {
    dao.deleteCommentById(comment.id)
    dao.adjustCommentsCount(comment.postId, -1)
  }

  suspend fun createPost(
    profile: UserProfileEntity,
    caption: String,
    hashtags: String,
    category: String,
    soundTitle: String,
    artworkKey: String,
    mediaUri: String?,
    isVideoUri: Boolean,
  ): Long {
    val initial = profile.displayName.firstOrNull()?.toString() ?: "मैं"
    val postId = dao.insertPost(
      VideoPostEntity(
        creatorName = profile.displayName,
        creatorHandle = profile.handle,
        creatorAvatarColorHex = 0xFFFF2D55,
        creatorInitials = initial,
        isVerified = true,
        isFollowing = true,
        isOwnPost = true,
        caption = caption.trim(),
        hashtags = hashtags.trim(),
        category = category,
        soundTitle = soundTitle,
        artworkKey = artworkKey,
        mediaUri = mediaUri,
        isVideoUri = isVideoUri,
        durationSeconds = 20,
        likesCount = 1,
        isLiked = false,
        commentsCount = 0,
        bookmarksCount = 0,
        sharesCount = 0,
        viewsCount = 12,
        createdAt = System.currentTimeMillis(),
      )
    )
    dao.insertNotification(
      NotificationEntity(
        type = "like",
        actorName = "झलक स्टूडियो",
        actorHandle = "@jhalak_app",
        avatarColorHex = 0xFF00E5FF,
        avatarInitials = "झ",
        message = "आपकी नई झलक अब फ़ीड पर लाइव है!",
        relatedPostId = postId,
        isRead = false,
        createdAt = System.currentTimeMillis(),
      )
    )
    return postId
  }

  suspend fun deletePost(postId: Long) {
    dao.deletePostById(postId)
  }

  suspend fun updateProfile(current: UserProfileEntity, name: String, handle: String, bio: String) {
    val cleanHandle = if (handle.startsWith("@")) handle.trim() else "@${handle.trim()}"
    dao.upsertProfile(
      current.copy(
        displayName = name.trim().ifEmpty { current.displayName },
        handle = cleanHandle.ifEmpty { current.handle },
        bio = bio.trim(),
      )
    )
  }

  suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

  suspend fun markNotificationRead(id: Long) = dao.markNotificationRead(id)

  suspend fun saveSearchQuery(query: String) {
    val trimmed = query.trim()
    if (trimmed.isNotEmpty()) {
      dao.insertSearchQuery(SearchHistoryEntity(query = trimmed, searchedAt = System.currentTimeMillis()))
    }
  }

  suspend fun removeSearchQuery(query: String) = dao.deleteSearchQuery(query)

  suspend fun clearSearchHistory() = dao.clearSearchHistory()

  suspend fun getPostById(postId: Long): VideoPostEntity? = dao.getPostById(postId)

  suspend fun upsertProfileRaw(profile: UserProfileEntity) = dao.upsertProfile(profile)

  suspend fun clearAllLocalData() {
    dao.deleteAllComments()
    dao.deleteAllPosts()
    dao.deleteAllNotifications()
    dao.clearSearchHistory()
    dao.deleteProfile()
  }
}
