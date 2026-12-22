package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.local.VideoPostEntity
import com.example.data.remote.JhalakCloudRepository
import com.example.data.remote.signOutUser
import com.example.model.FeedFilter
import com.example.model.JhalakTab
import com.example.model.localizePost
import com.example.model.localizeProfile
import com.example.ui.JhalakViewModel
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.JhalakBottomNavBar
import com.example.ui.components.JhalakSideNavRail
import com.example.ui.components.ModerationBottomSheet
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.util.ProvideAppLanguage
import com.example.ui.util.loadSavedLanguage
import com.example.ui.util.saveLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@Composable
fun JhalakApp() {
  val activityContext = LocalContext.current
  val rootScope = rememberCoroutineScope()
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  var authLanguage by remember { mutableStateOf(loadSavedLanguage(activityContext)) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    ProvideAppLanguage(language = authLanguage) {
      AuthScreen(
        language = authLanguage,
        onToggleLanguage = {
          val next = authLanguage.toggled()
          authLanguage = next
          saveLanguage(activityContext, next)
        },
        onAuthSuccess = {
          currentUser = Firebase.auth.currentUser
        },
      )
    }
  } else {
    val uid = user.uid
    val userEmail = user.email
    key(uid) {
      val appContext = activityContext.applicationContext
      val vm: JhalakViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
          initializer {
            val cloudRepo = JhalakCloudRepository(appContext)
            JhalakViewModel(appContext, uid, cloudRepo)
          }
        },
      )
      JhalakSignedInContent(
        vm = vm,
        activityContext = activityContext,
        userEmail = userEmail,
        rootScope = rootScope,
      )
    }
  }
}

@Composable
private fun JhalakSignedInContent(
  vm: JhalakViewModel,
  activityContext: Context,
  userEmail: String?,
  rootScope: kotlinx.coroutines.CoroutineScope,
) {
  val state by vm.uiState.collectAsStateWithLifecycle()
  val credentialManager = remember(activityContext) { CredentialManager.create(activityContext) }

  ProvideAppLanguage(language = state.language) {
    val localizedResources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }

    val createSuccessMsg = stringResource(R.string.create_success)
    val profileUpdatedMsg = stringResource(R.string.profile_updated)
    val postDeletedMsg = stringResource(R.string.post_deleted)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)
    val reportSubmittedMsg = stringResource(R.string.mod_report_submitted)
    val reportFailedMsg = stringResource(R.string.mod_report_failed)
    val deleteReauthMsg = stringResource(R.string.account_delete_reauth)
    val deleteFailedMsg = stringResource(R.string.account_delete_failed)
    val ageIncompleteMsg = stringResource(R.string.age_verify_error_incomplete)
    val ageUnderageMsg = stringResource(R.string.age_verify_error_underage)
    val ageFailedMsg = stringResource(R.string.age_verify_error_failed)

    LaunchedEffect(state.snackbarMessage) {
      val msg = state.snackbarMessage
      if (msg != null) {
        snackbarHostState.showSnackbar(msg)
        vm.clearSnackbar()
      }
    }

    // Handle back button cleanly for overlays and secondary tabs
    BackHandler(enabled = state.viewerPostId != null || state.currentTab != JhalakTab.HOME) {
      if (state.viewerPostId != null) {
        vm.closeViewer()
      } else {
        vm.selectTab(JhalakTab.HOME)
      }
    }

    val sharePost: (VideoPostEntity) -> Unit = { post ->
      vm.recordShare(post.id)
      val displayPost = localizePost(post, state.language)
      val shareText = localizedResources.getString(
        R.string.share_message,
        displayPost.creatorName,
        displayPost.caption,
      )
      launchShareSheet(activityContext, shareText, shareChooserTitle)
    }

    val shareProfile: () -> Unit = {
      val profile = localizeProfile(state.profile, state.language)
      if (profile != null) {
        val text = localizedResources.getString(
          R.string.profile_share_message,
          profile.displayName,
          profile.handle,
        )
        launchShareSheet(activityContext, text, shareChooserTitle)
      }
    }

    val displayAllPosts = remember(state.allPosts, state.language) {
      state.allPosts.map { localizePost(it, state.language) }
    }
    val displayFollowingPosts = remember(state.followingPosts, state.language) {
      state.followingPosts.map { localizePost(it, state.language) }
    }

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianBlack),
    ) {
      val isExpanded = maxWidth >= 600.dp

      if (state.isLoading) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        ) {
          CircularProgressIndicator(color = ElectricCoral)
        }
      } else if (!state.isAgeVerified) {
        AgeVerificationScreen(
          language = state.language,
          isVerifying = state.isVerifyingAge,
          errorMessage = state.ageVerificationError,
          onToggleLanguage = vm::toggleLanguage,
          onClearError = vm::clearAgeVerificationError,
          onSubmitDob = { year, month, day ->
            vm.verifyAge(
              birthYear = year,
              birthMonth = month,
              birthDay = day,
              incompleteMessage = ageIncompleteMsg,
              underageMessage = ageUnderageMsg,
              failedMessage = ageFailedMsg,
            )
          },
          onSignOut = {
            signOutUser(credentialManager = credentialManager, scope = rootScope)
          },
        )
      } else {
        Row(modifier = Modifier.fillMaxSize()) {
          if (isExpanded && state.viewerPostId == null) {
            JhalakSideNavRail(
              currentTab = state.currentTab,
              unreadCount = state.unreadNotificationsCount,
              onSelectTab = vm::selectTab,
            )
          }

          Column(modifier = Modifier.weight(1f).fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
              val activeViewerPostId = state.viewerPostId
              val autoAdvanceBlocked =
                state.activeCommentsPostId != null || state.activeModerationPostId != null
              if (activeViewerPostId != null && displayAllPosts.isNotEmpty()) {
                OverlayReelViewerScreen(
                  posts = displayAllPosts,
                  initialPostId = activeViewerPostId,
                  isMuted = state.isMuted,
                  isAutoAdvanceEnabled = state.isAutoAdvanceEnabled,
                  isAutoAdvanceBlocked = autoAdvanceBlocked,
                  onBack = vm::closeViewer,
                  onToggleMute = vm::toggleMute,
                  onToggleAutoAdvance = vm::toggleAutoAdvance,
                  onToggleLike = vm::toggleLike,
                  onToggleBookmark = vm::toggleBookmark,
                  onToggleFollow = vm::toggleFollow,
                  onOpenComments = vm::openComments,
                  onShare = sharePost,
                  onOpenMore = { post -> vm.openModeration(post.id) },
                  onHashtagClick = { tag ->
                    vm.closeViewer()
                    vm.selectTab(JhalakTab.DISCOVER)
                    vm.commitSearchQuery(tag)
                  },
                )
              } else {
                when (state.currentTab) {
                  JhalakTab.HOME -> {
                    val feedPosts =
                      if (state.feedFilter == FeedFilter.FOLLOWING) displayFollowingPosts else displayAllPosts
                    HomeFeedScreen(
                      posts = feedPosts,
                      feedFilter = state.feedFilter,
                      isMuted = state.isMuted,
                      isAutoAdvanceEnabled = state.isAutoAdvanceEnabled,
                      isAutoAdvanceBlocked = autoAdvanceBlocked,
                      onSelectFilter = vm::selectFeedFilter,
                      onToggleMute = vm::toggleMute,
                      onToggleAutoAdvance = vm::toggleAutoAdvance,
                      onOpenSearch = { vm.selectTab(JhalakTab.DISCOVER) },
                      onToggleLike = vm::toggleLike,
                      onToggleBookmark = vm::toggleBookmark,
                      onToggleFollow = vm::toggleFollow,
                      onOpenComments = vm::openComments,
                      onShare = sharePost,
                      onOpenMore = { post -> vm.openModeration(post.id) },
                      onHashtagClick = { tag ->
                        vm.selectTab(JhalakTab.DISCOVER)
                        vm.commitSearchQuery(tag)
                      },
                    )
                  }

                  JhalakTab.DISCOVER -> {
                    DiscoverScreen(
                      posts = state.allPosts,
                      searchQuery = state.searchQuery,
                      selectedCategory = state.selectedDiscoverCategory,
                      searchHistory = state.searchHistory,
                      onSearchQueryChange = vm::updateSearchQuery,
                      onCommitSearch = vm::commitSearchQuery,
                      onRemoveSearchHistory = vm::removeSearchHistoryItem,
                      onClearSearchHistory = vm::clearSearchHistory,
                      onSelectCategory = vm::selectDiscoverCategory,
                      onOpenPost = vm::openPostInViewer,
                      onToggleLanguage = vm::toggleLanguage,
                    )
                  }

                  JhalakTab.CREATE -> {
                    Box(
                      contentAlignment = Alignment.TopCenter,
                      modifier = Modifier.fillMaxSize(),
                    ) {
                      CreatePostScreen(
                        onPublish = { caption, hashtags, category, soundTitle, artworkKey, mediaUri, isVideoUri ->
                          vm.publishPost(
                            caption = caption,
                            hashtags = hashtags,
                            category = category,
                            soundTitle = soundTitle,
                            artworkKey = artworkKey,
                            mediaUri = mediaUri,
                            isVideoUri = isVideoUri,
                            successMessage = createSuccessMsg,
                          )
                        },
                        onShowError = vm::showMessage,
                        onToggleLanguage = vm::toggleLanguage,
                        modifier = Modifier.widthIn(max = 620.dp),
                      )
                    }
                  }

                  JhalakTab.INBOX -> {
                    Box(
                      contentAlignment = Alignment.TopCenter,
                      modifier = Modifier.fillMaxSize(),
                    ) {
                      InboxScreen(
                        notifications = state.notifications,
                        filter = state.inboxFilter,
                        onSelectFilter = vm::selectInboxFilter,
                        onMarkAllRead = vm::markAllNotificationsRead,
                        onNotificationClick = { notification ->
                          vm.markNotificationRead(notification.id)
                          notification.relatedPostId?.let { vm.openPostInViewer(it) }
                        },
                        onToggleLanguage = vm::toggleLanguage,
                        modifier = Modifier.widthIn(max = 680.dp),
                      )
                    }
                  }

                  JhalakTab.PROFILE -> {
                    Box(
                      contentAlignment = Alignment.TopCenter,
                      modifier = Modifier.fillMaxSize(),
                    ) {
                      ProfileScreen(
                        profile = state.profile,
                        followingCount = state.allPosts
                          .filter { it.isFollowing && !it.isOwnPost }
                          .map { it.creatorHandle }
                          .distinct()
                          .size,
                        ownPosts = state.ownPosts,
                        bookmarkedPosts = state.bookmarkedPosts,
                        likedPosts = state.likedPosts,
                        activeTab = state.profileTab,
                        onSelectTab = vm::selectProfileTab,
                        onOpenPost = vm::openPostInViewer,
                        onDeleteOwnPost = { id -> vm.deletePost(id, postDeletedMsg) },
                        onEditProfile = { name, handle, bio ->
                          vm.saveProfile(name, handle, bio, profileUpdatedMsg)
                        },
                        onShareProfile = shareProfile,
                        onToggleLanguage = vm::toggleLanguage,
                        userEmail = userEmail,
                        isAgeVerified = state.isAgeVerified,
                        blockedUsers = state.blockedUsers,
                        isDeletingAccount = state.isDeletingAccount,
                        onUnblockCreator = { blocked ->
                          vm.unblockCreator(
                            blocked = blocked,
                            successMessage = localizedResources.getString(
                              R.string.mod_unblock_success,
                              blocked.creatorHandle,
                            ),
                          )
                        },
                        onSignOut = {
                          signOutUser(credentialManager = credentialManager, scope = rootScope)
                        },
                        onDeleteAccount = {
                          vm.deleteAccountAndData(
                            reauthMessage = deleteReauthMsg,
                            failureMessage = deleteFailedMsg,
                            onDeleted = {
                              signOutUser(credentialManager = credentialManager, scope = rootScope)
                            },
                          )
                        },
                        modifier = Modifier.widthIn(max = 680.dp),
                      )
                    }
                  }
                }
              }

              // Snackbar overlay
              SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
              ) { data ->
                Snackbar(
                  snackbarData = data,
                  containerColor = ElevatedSlate,
                  contentColor = PureWhite,
                )
              }
            }

            if (!isExpanded && state.viewerPostId == null) {
              JhalakBottomNavBar(
                currentTab = state.currentTab,
                unreadCount = state.unreadNotificationsCount,
                isTransparent = state.currentTab == JhalakTab.HOME,
                onSelectTab = vm::selectTab,
              )
            }
          }
        }
      }

      // Comments modal bottom sheet
      val activePost = state.activeCommentsPost
      if (activePost != null) {
        CommentsBottomSheet(
          commentsCount = activePost.commentsCount,
          comments = state.activeComments,
          onDismiss = vm::closeComments,
          onSubmitComment = { text -> vm.submitComment(activePost.id, text) },
          onToggleCommentLike = vm::toggleCommentLike,
          onDeleteComment = vm::deleteComment,
        )
      }

      // Moderation bottom sheet (Report / Block / Delete Own)
      val modPost = state.activeModerationPost
      if (modPost != null) {
        ModerationBottomSheet(
          post = localizePost(modPost, state.language),
          onDismiss = vm::closeModeration,
          onReportSubmit = { reason, details, alsoBlock ->
            val okMsg = if (alsoBlock) {
              localizedResources.getString(R.string.mod_report_and_block_success, modPost.creatorHandle)
            } else {
              reportSubmittedMsg
            }
            vm.submitReport(
              post = modPost,
              reason = reason,
              details = details,
              alsoBlock = alsoBlock,
              successMessage = okMsg,
              failureMessage = reportFailedMsg,
            )
          },
          onBlockCreator = {
            vm.blockCreator(
              post = modPost,
              successMessage = localizedResources.getString(
                R.string.mod_block_success,
                modPost.creatorHandle,
              ),
            )
          },
          onDeleteOwnPost = if (modPost.isOwnPost) {
            { vm.deletePost(modPost.id, postDeletedMsg) }
          } else {
            null
          },
        )
      }
    }
  }
}

private fun launchShareSheet(context: Context, text: String, chooserTitle: String) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    putExtra(Intent.EXTRA_TEXT, text)
    type = "text/plain"
  }
  val chooser = Intent.createChooser(sendIntent, chooserTitle)
  runCatching { context.startActivity(chooser) }
}
