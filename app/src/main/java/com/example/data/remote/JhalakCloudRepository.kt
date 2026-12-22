package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.local.VideoPostEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar

sealed class DeleteAccountResult {
  data object Success : DeleteAccountResult()
  data object RequiresRecentLogin : DeleteAccountResult()
  data class Failure(val message: String) : DeleteAccountResult()
}

class JhalakCloudRepository(private val db: FirebaseFirestore) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  companion object {
    const val USER_POSTS_PAGE_SIZE = 20L
    const val BLOCKED_USERS_PAGE_SIZE = 50L
    const val REPORTS_PAGE_SIZE = 20L
    // Matches firestore.rules isBoundedListQuery() cap (<= 100) and stays safely below 500-op WriteBatch limit
    const val BATCH_DELETE_CHUNK_SIZE = 100L
    private const val MAX_COUNT = 1_000_000_000L
  }

  private val auth = Firebase.auth

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  private fun usersCollection() = db.collection("users")
  private fun userDoc(uid: String) = usersCollection().document(uid)
  private fun userPostsCollection(uid: String) = userDoc(uid).collection("userPosts")
  private fun blockedUsersCollection(uid: String) = userDoc(uid).collection("blockedUsers")
  private fun reportsCollection() = db.collection("reports")

  fun observeUserProfile(): Flow<CloudUserProfile?> = flow {
    val uid = requireUserId()
    val path = "users/$uid"
    emitAll(
      userDoc(uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          handleSnapshotError(error, OperationType.GET, path, uid)
          throw error
        }
    )
  }

  fun observeBlockedUsers(limit: Long = BLOCKED_USERS_PAGE_SIZE): Flow<List<CloudBlockedUser>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/blockedUsers"
    val safeLimit = limit.coerceIn(1L, BATCH_DELETE_CHUNK_SIZE)
    emitAll(
      blockedUsersCollection(uid)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(safeLimit)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(CloudBlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          handleSnapshotError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun loadMoreBlockedUsers(
    lastVisible: DocumentSnapshot?,
    pageSize: Long = BLOCKED_USERS_PAGE_SIZE,
  ): Result<PagedResult<CloudBlockedUser>> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/blockedUsers"
    return try {
      val uid = requireUserId()
      val safeLimit = pageSize.coerceIn(1L, BATCH_DELETE_CHUNK_SIZE)
      path = "users/$uid/blockedUsers"
      var query = blockedUsersCollection(uid)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(safeLimit)
      if (lastVisible != null) {
        query = query.startAfter(lastVisible)
      }
      val snapshot = query.get().await()
      val items = snapshot.toObjects(CloudBlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success(
        PagedResult(
          items = items,
          lastVisible = snapshot.documents.lastOrNull(),
          hasMore = snapshot.size().toLong() == safeLimit,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, path)
      Result.failure(e)
    }
  }

  fun observeUserPosts(
    limit: Long = USER_POSTS_PAGE_SIZE,
    category: String? = null,
  ): Flow<List<CloudUserPost>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/userPosts"
    val safeLimit = limit.coerceIn(1L, BATCH_DELETE_CHUNK_SIZE)
    val baseQuery = if (!category.isNullOrBlank()) {
      userPostsCollection(uid)
        .whereEqualTo("category", category)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(safeLimit)
    } else {
      userPostsCollection(uid)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(safeLimit)
    }
    emitAll(
      baseQuery
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(CloudUserPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          handleSnapshotError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun loadMoreUserPosts(
    lastVisible: DocumentSnapshot?,
    category: String? = null,
    pageSize: Long = USER_POSTS_PAGE_SIZE,
  ): Result<PagedResult<CloudUserPost>> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/userPosts"
    return try {
      val uid = requireUserId()
      val safeLimit = pageSize.coerceIn(1L, BATCH_DELETE_CHUNK_SIZE)
      path = "users/$uid/userPosts"
      var query = if (!category.isNullOrBlank()) {
        userPostsCollection(uid)
          .whereEqualTo("category", category)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .limit(safeLimit)
      } else {
        userPostsCollection(uid)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .limit(safeLimit)
      }
      if (lastVisible != null) {
        query = query.startAfter(lastVisible)
      }
      val snapshot = query.get().await()
      val items = snapshot.toObjects(CloudUserPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      Result.success(
        PagedResult(
          items = items,
          lastVisible = snapshot.documents.lastOrNull(),
          hasMore = snapshot.size().toLong() == safeLimit,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, path)
      Result.failure(e)
    }
  }

  fun observeMyReports(limit: Long = REPORTS_PAGE_SIZE): Flow<List<CloudContentReport>> = flow {
    val uid = requireUserId()
    val path = "reports"
    val safeLimit = limit.coerceIn(1L, BATCH_DELETE_CHUNK_SIZE)
    emitAll(
      reportsCollection()
        .whereEqualTo("reporterId", uid)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(safeLimit)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(CloudContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          handleSnapshotError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  private fun handleSnapshotError(
    error: Throwable,
    op: OperationType,
    path: String,
    uid: String,
  ) {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
      handleFirestoreError(exceptionToLog, op, path)
    }
  }

  /**
   * Ensures a cloud profile document exists using at most 1 get() read
   * (no redundant re-fetch after reading or creating).
   */
  suspend fun ensureProfileExists(fallback: UserProfileEntity): Result<CloudUserProfile?> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val user = auth.currentUser
      val ref = userDoc(uid)
      docPath = ref.path
      val existing = ref.get().await()
      if (existing.exists()) {
        return Result.success(
          existing.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
      }
      val rawName = (user?.displayName?.takeIf { it.isNotBlank() } ?: fallback.displayName).trim().take(60)
      val rawHandle = if (!user?.displayName.isNullOrBlank()) {
        "@" + sanitizeFirestoreId(user!!.displayName!!).take(24)
      } else {
        fallback.handle.take(40)
      }
      val cleanHandle = normalizeHandle(rawHandle)
      val photoUrl = user?.photoUrl?.toString()?.take(500)
      val followers = fallback.followersCount.coerceIn(0L, MAX_COUNT)
      val followingBase = fallback.followingBaseCount.coerceIn(0L, MAX_COUNT)
      val baseLikes = fallback.baseLikesReceived.coerceIn(0L, MAX_COUNT)
      val payload = mapOf(
        "userId" to uid,
        "displayName" to rawName.ifEmpty { "Jhalak Creator" },
        "handle" to cleanHandle,
        "bio" to fallback.bio.take(300),
        "photoUrl" to photoUrl,
        "followersCount" to followers,
        "followingBaseCount" to followingBase,
        "baseLikesReceived" to baseLikes,
        "postsCount" to 0L,
        "ageVerified" to false,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      ref.set(payload).await()
      Result.success(
        CloudUserProfile(
          id = uid,
          userId = uid,
          displayName = rawName.ifEmpty { "Jhalak Creator" },
          handle = cleanHandle,
          bio = fallback.bio.take(300),
          photoUrl = photoUrl,
          followersCount = followers,
          followingBaseCount = followingBase,
          baseLikesReceived = baseLikes,
          postsCount = 0L,
          ageVerified = false,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateProfile(displayName: String, handle: String, bio: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val ref = userDoc(uid)
      docPath = ref.path
      val cleanName = displayName.trim().ifEmpty { "Jhalak Creator" }.take(60)
      val cleanHandle = normalizeHandle(handle)
      val cleanBio = bio.trim().take(300)
      ref.update(
        mapOf(
          "displayName" to cleanName,
          "handle" to cleanHandle,
          "bio" to cleanBio,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Saves one-time 13+ age verification result onto the owner's profile document.
   */
  suspend fun saveAgeVerification(birthYear: Int): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val maxBirthYear = Calendar.getInstance().get(Calendar.YEAR) - 13
      if (birthYear !in 1900..maxBirthYear) {
        return Result.failure(IllegalArgumentException("User must be at least 13 years old."))
      }
      val ref = userDoc(uid)
      docPath = ref.path
      ref.update(
        mapOf(
          "birthYear" to birthYear.toLong(),
          "ageVerified" to true,
          "ageVerifiedAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Atomically creates a user post and increments users/{uid}.postsCount in one WriteBatch.
   */
  suspend fun createUserPostWithCount(post: VideoPostEntity): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/userPosts/post_${post.id}"
    return try {
      val uid = requireUserId()
      val docId = "post_${post.id.coerceAtLeast(1L)}"
      val postRef = userPostsCollection(uid).document(docId)
      val profileRef = userDoc(uid)
      docPath = postRef.path
      val safeHandle = normalizeHandle(post.creatorHandle)
      val payload = mapOf(
        "userId" to uid,
        "localPostId" to post.id.coerceAtLeast(0L),
        "creatorName" to post.creatorName.trim().ifEmpty { "Jhalak Creator" }.take(60),
        "creatorHandle" to safeHandle,
        "caption" to post.caption.trim().ifEmpty { "Jhalak clip" }.take(500),
        "hashtags" to post.hashtags.trim().take(200),
        "category" to post.category.trim().ifEmpty { "डांस" }.take(40),
        "soundTitle" to post.soundTitle.trim().ifEmpty { "Original Sound" }.take(100),
        "artworkKey" to post.artworkKey.trim().ifEmpty { "dance" }.take(40),
        "mediaUri" to post.mediaUri?.take(500),
        "videoUri" to post.isVideoUri,
        "durationSeconds" to post.durationSeconds.toLong().coerceIn(1L, 600L),
        "likesCount" to post.likesCount.coerceIn(0L, MAX_COUNT),
        "commentsCount" to post.commentsCount.toLong().coerceIn(0L, MAX_COUNT),
        "bookmarksCount" to post.bookmarksCount.coerceIn(0L, MAX_COUNT),
        "sharesCount" to post.sharesCount.coerceIn(0L, MAX_COUNT),
        "viewsCount" to post.viewsCount.coerceIn(0L, MAX_COUNT),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      val batch = db.batch()
      batch.set(postRef, payload)
      batch.update(
        profileRef,
        mapOf(
          "postsCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Atomically deletes a user post and decrements users/{uid}.postsCount without going below 0.
   */
  suspend fun deleteUserPostWithCount(localPostId: Long): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/userPosts/post_$localPostId"
    return try {
      val uid = requireUserId()
      val postRef = userPostsCollection(uid).document("post_${localPostId.coerceAtLeast(1L)}")
      val profileRef = userDoc(uid)
      docPath = postRef.path
      db.runTransaction { transaction ->
        val postSnap = transaction.get(postRef)
        val profileSnap = transaction.get(profileRef)
        if (postSnap.exists()) {
          transaction.delete(postRef)
          if (profileSnap.exists()) {
            val currentCount = profileSnap.getLong("postsCount") ?: 0L
            val nextCount = (currentCount - 1L).coerceAtLeast(0L)
            transaction.update(
              profileRef,
              mapOf(
                "postsCount" to nextCount,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
          }
        }
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Idempotent block write compatible with immutable blockedUsers security rules (update denied).
   */
  suspend fun blockCreator(creatorHandle: String, creatorName: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/blockedUsers"
    return try {
      val uid = requireUserId()
      val blockedId = sanitizeFirestoreId(creatorHandle)
      val ref = blockedUsersCollection(uid).document(blockedId)
      docPath = ref.path
      if (ref.get().await().exists()) {
        return Result.success(Unit)
      }
      ref.set(buildBlockedPayload(uid, creatorHandle, creatorName)).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun unblockCreator(blockedId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/blockedUsers/$blockedId"
    return try {
      val uid = requireUserId()
      val ref = blockedUsersCollection(uid).document(blockedId)
      docPath = ref.path
      ref.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun submitReport(
    targetType: String,
    targetPostId: Long?,
    targetHandle: String,
    targetCaption: String,
    reason: ReportReason,
    details: String,
  ): Result<Unit> {
    var docPath = "reports"
    return try {
      val uid = requireUserId()
      val ref = reportsCollection().document()
      docPath = ref.path
      val payload = buildReportPayload(uid, targetType, targetPostId, targetHandle, targetCaption, reason, details)
      ref.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Atomically submits a moderation report and blocks the creator in a single WriteBatch.
   */
  suspend fun reportAndBlockCreator(
    targetType: String,
    targetPostId: Long?,
    targetHandle: String,
    targetName: String,
    targetCaption: String,
    reason: ReportReason,
    details: String,
  ): Result<Unit> {
    var docPath = "reports"
    return try {
      val uid = requireUserId()
      val reportRef = reportsCollection().document()
      val blockedId = sanitizeFirestoreId(targetHandle)
      val blockedRef = blockedUsersCollection(uid).document(blockedId)
      docPath = reportRef.path
      val alreadyBlocked = blockedRef.get().await().exists()
      val batch = db.batch()
      batch.set(
        reportRef,
        buildReportPayload(uid, targetType, targetPostId, targetHandle, targetCaption, reason, details),
      )
      if (!alreadyBlocked) {
        batch.set(blockedRef, buildBlockedPayload(uid, targetHandle, targetName))
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Deletes all user-owned collections in bounded chunks (<= 100 docs) using WriteBatch,
   * then deletes the profile document and Firebase Auth account.
   */
  suspend fun deleteAccountAndCloudData(): DeleteAccountResult {
    val user = auth.currentUser ?: return DeleteAccountResult.Failure("Not signed in")
    val uid = user.uid
    return try {
      deleteQueryInBatches(userPostsCollection(uid).limit(BATCH_DELETE_CHUNK_SIZE))
      deleteQueryInBatches(blockedUsersCollection(uid).limit(BATCH_DELETE_CHUNK_SIZE))
      deleteQueryInBatches(
        reportsCollection()
          .whereEqualTo("reporterId", uid)
          .limit(BATCH_DELETE_CHUNK_SIZE)
      )
      userDoc(uid).delete().await()
      user.delete().await()
      DeleteAccountResult.Success
    } catch (e: CancellationException) {
      throw e
    } catch (e: FirebaseAuthRecentLoginRequiredException) {
      Log.w("Auth", "Recent login required to delete account: ${e.message}")
      DeleteAccountResult.RequiresRecentLogin
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "users/$uid")
      DeleteAccountResult.Failure(e.localizedMessage ?: "Account deletion failed")
    }
  }

  private suspend fun deleteQueryInBatches(query: Query) {
    while (true) {
      val snapshot = query.get().await()
      if (snapshot.isEmpty) break
      val batch = db.batch()
      for (doc in snapshot.documents) {
        batch.delete(doc.reference)
      }
      batch.commit().await()
      if (snapshot.size().toLong() < BATCH_DELETE_CHUNK_SIZE) break
    }
  }

  private fun normalizeHandle(raw: String): String {
    val trimmed = raw.trim().let { if (it.startsWith("@")) it else "@$it" }.take(40)
    return if (trimmed.length < 2) "@jhalak_user" else trimmed
  }

  private fun buildBlockedPayload(uid: String, creatorHandle: String, creatorName: String): Map<String, Any> {
    val safeHandle = normalizeHandle(creatorHandle)
    return mapOf(
      "userId" to uid,
      "creatorHandle" to safeHandle,
      "creatorName" to creatorName.trim().ifEmpty { safeHandle }.take(60),
      "createdAt" to FieldValue.serverTimestamp(),
    )
  }

  private fun buildReportPayload(
    uid: String,
    targetType: String,
    targetPostId: Long?,
    targetHandle: String,
    targetCaption: String,
    reason: ReportReason,
    details: String,
  ): Map<String, Any> {
    val safeType = if (targetType == "creator") "creator" else "video"
    return mapOf(
      "reporterId" to uid,
      "targetType" to safeType,
      "targetPostId" to targetPostId?.coerceAtLeast(0L),
      "targetHandle" to targetHandle.trim().ifEmpty { "@unknown" }.take(60),
      "targetCaption" to targetCaption.trim().take(400),
      "reason" to reason.key,
      "details" to details.trim().take(500),
      "status" to "pending",
      "createdAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
  }
}
