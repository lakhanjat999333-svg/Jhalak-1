package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CommentEntity
import com.example.data.local.JhalakDatabase
import com.example.data.local.NotificationEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.VideoPostEntity
import com.example.data.remote.CloudBlockedUser
import com.example.data.remote.DeleteAccountResult
import com.example.data.remote.JhalakCloudRepository
import com.example.data.remote.ReportReason
import com.example.data.repository.JhalakRepository
import com.example.model.AppLanguage
import com.example.model.FeedFilter
import com.example.model.InboxFilter
import com.example.model.JhalakTab
import com.example.model.JhalakUiState
import com.example.model.ProfileTab
import com.example.ui.util.loadSavedLanguage
import com.example.ui.util.saveLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class JhalakViewModel(
  private val appContext: Context,
  private val currentUserId: String,
  private val cloudRepository: JhalakCloudRepository,
) : ViewModel() {
  private val repository: JhalakRepository

  private val appLanguage = MutableStateFlow(loadSavedLanguage(appContext))
  private val currentTab = MutableStateFlow(JhalakTab.HOME)
  private val feedFilter = MutableStateFlow(FeedFilter.FOR_YOU)
  private val isMuted = MutableStateFlow(false)
  private val isAutoAdvanceEnabled = MutableStateFlow(true)
  private val searchQuery = MutableStateFlow("")
  private val selectedDiscoverCategory = MutableStateFlow("सभी")
  private val inboxFilter = MutableStateFlow(InboxFilter.ALL)
  private val profileTab = MutableStateFlow(ProfileTab.POSTS)
  private val activeCommentsPostId = MutableStateFlow<Long?>(null)
  private val activeModerationPostId = MutableStateFlow<Long?>(null)
  private val isDeletingAccount = MutableStateFlow(false)
  private val isAgeVerified = MutableStateFlow(false)
  private val verifiedBirthYear = MutableStateFlow<Int?>(null)
  private val isVerifyingAge = MutableStateFlow(false)
  private val ageVerificationError = MutableStateFlow<String?>(null)
  private val viewerPostId = MutableStateFlow<Long?>(null)
  private val snackbarMessage = MutableStateFlow<String?>(null)
  private val isReady = MutableStateFlow(false)

  init {
    val db = JhalakDatabase.getInstance(appContext)
    repository = JhalakRepository(db.jhalakDao())

    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        repository.ensureSeeded()
        val user = Firebase.auth.currentUser
        val initialProfile = UserProfileEntity(
          id = 1,
          displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: "मेरा स्टूडियो",
          handle = "@mera_jhalak",
          bio = "क्रिएटर • शॉर्ट वीडियो, यात्रा और संगीत के पल ✨",
          followersCount = 1_240L,
          followingBaseCount = 18L,
          baseLikesReceived = 8_420L,
        )
        // Ensure cloud profile doc exists and hydrate local display profile + age verification
        val cloudResult = cloudRepository.ensureProfileExists(initialProfile)
        cloudResult.getOrNull()?.let { cloudProfile ->
          isAgeVerified.value = cloudProfile.ageVerified
          verifiedBirthYear.value = cloudProfile.birthYear?.toInt()
          repository.upsertProfileRaw(
            UserProfileEntity(
              id = 1,
              displayName = cloudProfile.displayName.ifBlank { initialProfile.displayName },
              handle = cloudProfile.handle.ifBlank { initialProfile.handle },
              bio = cloudProfile.bio,
              followersCount = cloudProfile.followersCount,
              followingBaseCount = cloudProfile.followingBaseCount,
              baseLikesReceived = cloudProfile.baseLikesReceived,
            )
          )
        }
      }
      isReady.value = true
    }
  }

  private val cloudProfileFlow = cloudRepository.observeUserProfile()
    .catch { error ->
      handleCloudFlowError("profile", error)
      emit(null)
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = null,
    )

  private val blockedUsersFlow = cloudRepository.observeBlockedUsers()
    .catch { error ->
      handleCloudFlowError("blockedUsers", error)
      emit(emptyList())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyList(),
    )

  private fun handleCloudFlowError(label: String, error: Throwable) {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    if (Firebase.auth.currentUser?.uid == currentUserId) {
      Log.w("JhalakCloud", "Stream error ($label): ${(firestoreError ?: error).message}")
    }
  }

  private val activeCommentsFlow =
    activeCommentsPostId.flatMapLatest { postId ->
      if (postId == null) flowOf(emptyList()) else repository.observeComments(postId)
    }

  private val dbBundleFlow =
    combine(
      combine(
        repository.allPosts,
        repository.followingPosts,
        repository.ownPosts,
        repository.bookmarkedPosts,
        repository.likedPosts,
      ) { all, following, own, bookmarked, liked ->
        PostsBundle(all, following, own, bookmarked, liked)
      },
      blockedUsersFlow,
    ) { posts, blocked ->
      val blockedHandles = blocked.map { it.creatorHandle.lowercase() }.toSet()
      val visibleAll = if (blockedHandles.isEmpty()) posts.all else {
        posts.all.filter { it.isOwnPost || it.creatorHandle.lowercase() !in blockedHandles }
      }
      val visibleFollowing = if (blockedHandles.isEmpty()) posts.following else {
        posts.following.filter { it.isOwnPost || it.creatorHandle.lowercase() !in blockedHandles }
      }
      val visibleBookmarked = if (blockedHandles.isEmpty()) posts.bookmarked else {
        posts.bookmarked.filter { it.isOwnPost || it.creatorHandle.lowercase() !in blockedHandles }
      }
      val visibleLiked = if (blockedHandles.isEmpty()) posts.liked else {
        posts.liked.filter { it.isOwnPost || it.creatorHandle.lowercase() !in blockedHandles }
      }
      Pair(
        PostsBundle(visibleAll, visibleFollowing, posts.own, visibleBookmarked, visibleLiked),
        blocked,
      )
    }

  private val metaBundleFlow =
    combine(
      repository.notifications,
      combine(repository.profile, cloudProfileFlow) { localProfile, cloudProfile ->
        if (cloudProfile != null) {
          UserProfileEntity(
            id = 1,
            displayName = cloudProfile.displayName.ifBlank { localProfile?.displayName ?: "Jhalak Creator" },
            handle = cloudProfile.handle.ifBlank { localProfile?.handle ?: "@jhalak_user" },
            bio = cloudProfile.bio,
            followersCount = cloudProfile.followersCount,
            followingBaseCount = cloudProfile.followingBaseCount,
            baseLikesReceived = cloudProfile.baseLikesReceived,
          )
        } else {
          localProfile
        }
      },
      repository.searchHistory,
      activeCommentsFlow,
      isReady,
    ) { notifications, profile, history, comments, ready ->
      MetaBundle(notifications, profile, history, comments, ready)
    }

  private val ageBundleFlow =
    combine(isAgeVerified, verifiedBirthYear, isVerifyingAge, ageVerificationError) { verified, year, verifying, err ->
      AgeBundle(verified, year, verifying, err)
    }

  private val controlsBundleFlow =
    combine(
      combine(appLanguage, currentTab, feedFilter, isMuted, isAutoAdvanceEnabled) { lang, tab, filter, muted, autoNext ->
        NavControls(lang, tab, filter, muted, autoNext)
      },
      combine(searchQuery, selectedDiscoverCategory) { query, cat ->
        query to cat
      },
      combine(
        inboxFilter,
        profileTab,
        activeCommentsPostId,
        viewerPostId,
        snackbarMessage,
      ) { inFilter, pTab, cPostId, vPostId, snack ->
        OverlayControls(inFilter, pTab, cPostId, vPostId, snack)
      },
      combine(activeModerationPostId, isDeletingAccount, ageBundleFlow) { modPostId, deleting, age ->
        Triple(modPostId, deleting, age)
      },
    ) { nav, discover, overlay, modAndAge ->
      ControlsBundle(nav, discover, overlay, modAndAge.first, modAndAge.second, modAndAge.third)
    }

  val uiState: StateFlow<JhalakUiState> =
    combine(dbBundleFlow, metaBundleFlow, controlsBundleFlow, cloudProfileFlow) { postsAndBlocked, meta, controls, cloudProfile ->
      val (posts, blocked) = postsAndBlocked
      val resolvedAgeVerified = controls.age.isAgeVerified || (cloudProfile?.ageVerified == true)
      val resolvedBirthYear = controls.age.verifiedBirthYear ?: cloudProfile?.birthYear?.toInt()
      JhalakUiState(
        isLoading = !meta.ready,
        language = controls.nav.language,
        currentTab = controls.nav.tab,
        feedFilter = controls.nav.feedFilter,
        isMuted = controls.nav.isMuted,
        isAutoAdvanceEnabled = controls.nav.isAutoAdvanceEnabled,
        allPosts = posts.all,
        followingPosts = posts.following,
        ownPosts = posts.own,
        bookmarkedPosts = posts.bookmarked,
        likedPosts = posts.liked,
        notifications = meta.notifications,
        profile = meta.profile,
        searchHistory = meta.searchHistory,
        searchQuery = controls.discover.first,
        selectedDiscoverCategory = controls.discover.second,
        inboxFilter = controls.overlay.inboxFilter,
        profileTab = controls.overlay.profileTab,
        activeCommentsPostId = controls.overlay.activeCommentsPostId,
        activeComments = meta.activeComments,
        activeModerationPostId = controls.activeModerationPostId,
        blockedUsers = blocked,
        isDeletingAccount = controls.isDeletingAccount,
        isAgeVerified = resolvedAgeVerified,
        verifiedBirthYear = resolvedBirthYear,
        isVerifyingAge = controls.age.isVerifyingAge,
        ageVerificationError = controls.age.error,
        viewerPostId = controls.overlay.viewerPostId,
        snackbarMessage = controls.overlay.snackbarMessage,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = JhalakUiState(),
    )

  fun selectTab(tab: JhalakTab) {
    currentTab.value = tab
    if (tab != JhalakTab.HOME) {
      viewerPostId.value = null
    }
  }

  fun selectFeedFilter(filter: FeedFilter) {
    feedFilter.value = filter
  }

  fun toggleMute() {
    isMuted.update { !it }
  }

  fun toggleAutoAdvance() {
    isAutoAdvanceEnabled.update { !it }
  }

  fun toggleLanguage() {
    val next = appLanguage.value.toggled()
    appLanguage.value = next
    saveLanguage(appContext, next)
    snackbarMessage.value =
      if (next == AppLanguage.ENGLISH) "Language switched to English" else "भाषा हिंदी में बदल गई"
  }

  fun openPostInViewer(postId: Long) {
    viewerPostId.value = postId
  }

  fun closeViewer() {
    viewerPostId.value = null
  }

  fun toggleLike(post: VideoPostEntity, forceLike: Boolean = false) {
    val raw = uiState.value.allPosts.firstOrNull { it.id == post.id } ?: post
    viewModelScope.launch { repository.toggleLike(raw, forceLike) }
  }

  fun toggleBookmark(post: VideoPostEntity) {
    val raw = uiState.value.allPosts.firstOrNull { it.id == post.id } ?: post
    viewModelScope.launch { repository.toggleBookmark(raw) }
  }

  fun toggleFollow(post: VideoPostEntity) {
    if (post.isOwnPost) return
    viewModelScope.launch { repository.toggleFollow(post.creatorHandle, post.isFollowing) }
  }

  fun recordShare(postId: Long) {
    viewModelScope.launch { repository.incrementShare(postId) }
  }

  fun openComments(postId: Long) {
    activeCommentsPostId.value = postId
  }

  fun closeComments() {
    activeCommentsPostId.value = null
  }

  fun openModeration(postId: Long) {
    activeModerationPostId.value = postId
  }

  fun closeModeration() {
    activeModerationPostId.value = null
  }

  fun submitReport(
    post: VideoPostEntity,
    reason: ReportReason,
    details: String,
    alsoBlock: Boolean = false,
    successMessage: String,
    failureMessage: String,
  ) {
    viewModelScope.launch {
      val result = if (alsoBlock && !post.isOwnPost) {
        cloudRepository.reportAndBlockCreator(
          targetType = "video",
          targetPostId = post.id,
          targetHandle = post.creatorHandle,
          targetName = post.creatorName,
          targetCaption = post.caption,
          reason = reason,
          details = details,
        )
      } else {
        cloudRepository.submitReport(
          targetType = "video",
          targetPostId = post.id,
          targetHandle = post.creatorHandle,
          targetCaption = post.caption,
          reason = reason,
          details = details,
        )
      }
      if (result.isSuccess && alsoBlock && viewerPostId.value == post.id) {
        viewerPostId.value = null
      }
      snackbarMessage.value = if (result.isSuccess) successMessage else failureMessage
    }
  }

  fun blockCreator(post: VideoPostEntity, successMessage: String) {
    if (post.isOwnPost) return
    viewModelScope.launch {
      val result = cloudRepository.blockCreator(post.creatorHandle, post.creatorName)
      if (result.isSuccess) {
        if (viewerPostId.value == post.id) {
          viewerPostId.value = null
        }
        snackbarMessage.value = successMessage
      } else {
        snackbarMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to block creator"
      }
    }
  }

  fun unblockCreator(blocked: CloudBlockedUser, successMessage: String) {
    viewModelScope.launch {
      val result = cloudRepository.unblockCreator(blocked.id)
      if (result.isSuccess) {
        snackbarMessage.value = successMessage
      }
    }
  }

  fun submitComment(postId: Long, text: String) {
    val profile = uiState.value.profile ?: return
    viewModelScope.launch { repository.addComment(postId, text, profile) }
  }

  fun toggleCommentLike(comment: CommentEntity) {
    viewModelScope.launch { repository.toggleCommentLike(comment) }
  }

  fun deleteComment(comment: CommentEntity) {
    viewModelScope.launch { repository.deleteComment(comment) }
  }

  fun updateSearchQuery(query: String) {
    searchQuery.value = query
  }

  fun commitSearchQuery(query: String) {
    searchQuery.value = query
    viewModelScope.launch { repository.saveSearchQuery(query) }
  }

  fun removeSearchHistoryItem(query: String) {
    viewModelScope.launch { repository.removeSearchQuery(query) }
  }

  fun clearSearchHistory() {
    viewModelScope.launch { repository.clearSearchHistory() }
  }

  fun selectDiscoverCategory(category: String) {
    selectedDiscoverCategory.value = category
  }

  fun selectInboxFilter(filter: InboxFilter) {
    inboxFilter.value = filter
  }

  fun markAllNotificationsRead() {
    viewModelScope.launch { repository.markAllNotificationsRead() }
  }

  fun markNotificationRead(id: Long) {
    viewModelScope.launch { repository.markNotificationRead(id) }
  }

  fun selectProfileTab(tab: ProfileTab) {
    profileTab.value = tab
  }

  fun publishPost(
    caption: String,
    hashtags: String,
    category: String,
    soundTitle: String,
    artworkKey: String,
    mediaUri: String?,
    isVideoUri: Boolean,
    successMessage: String,
  ) {
    val profile = uiState.value.profile ?: return
    viewModelScope.launch {
      val createdId = repository.createPost(
        profile = profile,
        caption = caption,
        hashtags = hashtags,
        category = category,
        soundTitle = soundTitle,
        artworkKey = artworkKey,
        mediaUri = mediaUri,
        isVideoUri = isVideoUri,
      )
      repository.getPostById(createdId)?.let { createdPost ->
        cloudRepository.createUserPostWithCount(createdPost)
      }
      snackbarMessage.value = successMessage
      feedFilter.value = FeedFilter.FOR_YOU
      currentTab.value = JhalakTab.HOME
      viewerPostId.value = createdId
    }
  }

  fun deletePost(postId: Long, message: String) {
    viewModelScope.launch {
      repository.deletePost(postId)
      cloudRepository.deleteUserPostWithCount(postId)
      if (viewerPostId.value == postId) {
        viewerPostId.value = null
      }
      if (activeCommentsPostId.value == postId) {
        activeCommentsPostId.value = null
      }
      snackbarMessage.value = message
    }
  }

  fun saveProfile(name: String, handle: String, bio: String, message: String) {
    val current = uiState.value.profile ?: return
    viewModelScope.launch {
      repository.updateProfile(current, name, handle, bio)
      val cleanHandle = if (handle.trim().startsWith("@")) handle.trim() else "@${handle.trim()}"
      cloudRepository.updateProfile(name, cleanHandle, bio)
      snackbarMessage.value = message
    }
  }

  fun deleteAccountAndData(
    reauthMessage: String,
    failureMessage: String,
    onDeleted: () -> Unit,
  ) {
    viewModelScope.launch {
      isDeletingAccount.value = true
      withContext(NonCancellable) {
        when (val result = cloudRepository.deleteAccountAndCloudData()) {
          is DeleteAccountResult.Success -> {
            repository.clearAllLocalData()
            isDeletingAccount.value = false
            onDeleted()
          }
          is DeleteAccountResult.RequiresRecentLogin -> {
            isDeletingAccount.value = false
            snackbarMessage.value = reauthMessage
          }
          is DeleteAccountResult.Failure -> {
            isDeletingAccount.value = false
            snackbarMessage.value = failureMessage
          }
        }
      }
    }
  }

  fun clearAgeVerificationError() {
    ageVerificationError.value = null
  }

  fun verifyAge(
    birthYear: Int?,
    birthMonth: Int?,
    birthDay: Int?,
    incompleteMessage: String,
    underageMessage: String,
    failedMessage: String,
  ) {
    if (birthYear == null || birthMonth == null || birthDay == null) {
      ageVerificationError.value = incompleteMessage
      return
    }
    val today = Calendar.getInstance()
    val maxYear = today.get(Calendar.YEAR)
    if (birthYear !in 1900..maxYear || birthMonth !in 1..12 || birthDay !in 1..31) {
      ageVerificationError.value = incompleteMessage
      return
    }
    // Validate real calendar date (reject e.g. Feb 31 or Apr 31)
    val dob = Calendar.getInstance().apply {
      isLenient = false
      clear()
      set(birthYear, birthMonth - 1, birthDay)
    }
    val validDate = try {
      dob.timeInMillis
      dob.get(Calendar.YEAR) == birthYear &&
        dob.get(Calendar.MONTH) == birthMonth - 1 &&
        dob.get(Calendar.DAY_OF_MONTH) == birthDay
    } catch (_: IllegalArgumentException) {
      false
    }
    if (!validDate || dob.after(today)) {
      ageVerificationError.value = incompleteMessage
      return
    }

    var age = today.get(Calendar.YEAR) - birthYear
    val todayMonth = today.get(Calendar.MONTH) + 1
    val todayDay = today.get(Calendar.DAY_OF_MONTH)
    if (todayMonth < birthMonth || (todayMonth == birthMonth && todayDay < birthDay)) {
      age -= 1
    }
    if (age < 13) {
      ageVerificationError.value = underageMessage
      return
    }

    viewModelScope.launch {
      ageVerificationError.value = null
      isVerifyingAge.value = true
      val result = cloudRepository.saveAgeVerification(birthYear)
      if (result.isSuccess) {
        verifiedBirthYear.value = birthYear
        isAgeVerified.value = true
      } else {
        ageVerificationError.value = failedMessage
      }
      isVerifyingAge.value = false
    }
  }

  fun clearSnackbar() {
    snackbarMessage.value = null
  }

  fun showMessage(msg: String) {
    snackbarMessage.value = msg
  }
}

private data class PostsBundle(
  val all: List<VideoPostEntity>,
  val following: List<VideoPostEntity>,
  val own: List<VideoPostEntity>,
  val bookmarked: List<VideoPostEntity>,
  val liked: List<VideoPostEntity>,
)

private data class MetaBundle(
  val notifications: List<NotificationEntity>,
  val profile: UserProfileEntity?,
  val searchHistory: List<SearchHistoryEntity>,
  val activeComments: List<CommentEntity>,
  val ready: Boolean,
)

private data class NavControls(
  val language: AppLanguage,
  val tab: JhalakTab,
  val feedFilter: FeedFilter,
  val isMuted: Boolean,
  val isAutoAdvanceEnabled: Boolean,
)

private data class OverlayControls(
  val inboxFilter: InboxFilter,
  val profileTab: ProfileTab,
  val activeCommentsPostId: Long?,
  val viewerPostId: Long?,
  val snackbarMessage: String?,
)

private data class AgeBundle(
  val isAgeVerified: Boolean,
  val verifiedBirthYear: Int?,
  val isVerifyingAge: Boolean,
  val error: String?,
)

private data class ControlsBundle(
  val nav: NavControls,
  val discover: Pair<String, String>,
  val overlay: OverlayControls,
  val activeModerationPostId: Long?,
  val isDeletingAccount: Boolean,
  val age: AgeBundle,
)
