package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JhalakDao {
  @Query("SELECT * FROM video_posts ORDER BY createdAt DESC")
  fun observeAllPosts(): Flow<List<VideoPostEntity>>

  @Query("SELECT * FROM video_posts WHERE isFollowing = 1 OR isOwnPost = 1 ORDER BY createdAt DESC")
  fun observeFollowingPosts(): Flow<List<VideoPostEntity>>

  @Query("SELECT * FROM video_posts WHERE isOwnPost = 1 ORDER BY createdAt DESC")
  fun observeOwnPosts(): Flow<List<VideoPostEntity>>

  @Query("SELECT * FROM video_posts WHERE isBookmarked = 1 ORDER BY createdAt DESC")
  fun observeBookmarkedPosts(): Flow<List<VideoPostEntity>>

  @Query("SELECT * FROM video_posts WHERE isLiked = 1 ORDER BY createdAt DESC")
  fun observeLikedPosts(): Flow<List<VideoPostEntity>>

  @Query("SELECT COUNT(*) FROM video_posts")
  suspend fun getPostCount(): Int

  @Query("SELECT * FROM video_posts WHERE id = :postId LIMIT 1")
  suspend fun getPostById(postId: Long): VideoPostEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: VideoPostEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPosts(posts: List<VideoPostEntity>)

  @Update
  suspend fun updatePost(post: VideoPostEntity)

  @Query("UPDATE video_posts SET isFollowing = :isFollowing WHERE creatorHandle = :handle")
  suspend fun updateFollowStatusForCreator(handle: String, isFollowing: Boolean)

  @Query("UPDATE video_posts SET commentsCount = commentsCount + :delta WHERE id = :postId")
  suspend fun adjustCommentsCount(postId: Long, delta: Int)

  @Query("UPDATE video_posts SET sharesCount = sharesCount + 1 WHERE id = :postId")
  suspend fun incrementShares(postId: Long)

  @Query("DELETE FROM video_posts WHERE id = :postId")
  suspend fun deletePostById(postId: Long)

  // Comments
  @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt DESC")
  fun observeCommentsForPost(postId: Long): Flow<List<CommentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComment(comment: CommentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComments(comments: List<CommentEntity>)

  @Update
  suspend fun updateComment(comment: CommentEntity)

  @Query("DELETE FROM comments WHERE id = :commentId")
  suspend fun deleteCommentById(commentId: Long)

  // Notifications
  @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
  fun observeNotifications(): Flow<List<NotificationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotification(notification: NotificationEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotifications(notifications: List<NotificationEntity>)

  @Query("UPDATE notifications SET isRead = 1")
  suspend fun markAllNotificationsRead()

  @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
  suspend fun markNotificationRead(id: Long)

  // Profile
  @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
  fun observeProfile(): Flow<UserProfileEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: UserProfileEntity)

  // Search history
  @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 8")
  fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSearchQuery(entry: SearchHistoryEntity)

  @Query("DELETE FROM search_history WHERE query = :query")
  suspend fun deleteSearchQuery(query: String)

  @Query("DELETE FROM search_history")
  suspend fun clearSearchHistory()

  @Query("DELETE FROM video_posts")
  suspend fun deleteAllPosts()

  @Query("DELETE FROM comments")
  suspend fun deleteAllComments()

  @Query("DELETE FROM notifications")
  suspend fun deleteAllNotifications()

  @Query("DELETE FROM user_profile")
  suspend fun deleteProfile()
}
