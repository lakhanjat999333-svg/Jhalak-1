package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.local.VideoPostEntity
import com.example.model.ProfileTab
import com.example.model.formatCompactCount
import com.example.model.localizeProfile
import com.example.ui.components.CreatorAvatarCircle
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.ReelMediaBackground
import com.example.ui.util.LocalAppLanguage
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VividCyan

@Composable
fun ProfileScreen(
  profile: UserProfileEntity?,
  followingCount: Int,
  ownPosts: List<VideoPostEntity>,
  bookmarkedPosts: List<VideoPostEntity>,
  likedPosts: List<VideoPostEntity>,
  activeTab: ProfileTab,
  onSelectTab: (ProfileTab) -> Unit,
  onOpenPost: (Long) -> Unit,
  onDeleteOwnPost: (Long) -> Unit,
  onEditProfile: (String, String, String) -> Unit,
  onShareProfile: () -> Unit,
  onToggleLanguage: () -> Unit,
  userEmail: String? = null,
  isAgeVerified: Boolean = false,
  blockedUsers: List<com.example.data.remote.CloudBlockedUser> = emptyList(),
  isDeletingAccount: Boolean = false,
  onUnblockCreator: (com.example.data.remote.CloudBlockedUser) -> Unit = {},
  onSignOut: () -> Unit = {},
  onDeleteAccount: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val language = LocalAppLanguage.current
  val displayProfile = remember(profile, language) { localizeProfile(profile, language) }
  var showEditDialog by remember { mutableStateOf(false) }
  var showSafetySheet by remember { mutableStateOf(false) }
  var pendingDeletePostId by remember { mutableStateOf<Long?>(null) }

  val totalLikes = remember(profile, ownPosts) {
    (profile?.baseLikesReceived ?: 0L) + ownPosts.sumOf { it.likesCount }
  }
  val totalFollowing = (profile?.followingBaseCount ?: 0L) + followingCount.toLong()
  val displayPosts = when (activeTab) {
    ProfileTab.POSTS -> ownPosts
    ProfileTab.SAVED -> bookmarkedPosts
    ProfileTab.LIKED -> likedPosts
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBlack)
      .windowInsetsPadding(WindowInsets.statusBars),
  ) {
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      contentPadding = PaddingValues(bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      // Profile header section
      item(span = { GridItemSpan(3) }) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = stringResource(R.string.nav_profile),
              style = MaterialTheme.typography.titleLarge,
              color = PureWhite,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              LanguageToggleChip(
                language = language,
                onToggle = onToggleLanguage,
              )
              IconButton(
                onClick = { showSafetySheet = true },
                modifier = Modifier.testTag("profile_safety_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Settings,
                  contentDescription = stringResource(R.string.account_settings_cd),
                  tint = PureWhite,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          val initial = displayProfile?.displayName?.firstOrNull()?.toString() ?: "J"
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(96.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(listOf(VividCyan, ElectricCoral))
              ),
          ) {
            CreatorAvatarCircle(
              initials = initial,
              colorHex = 0xFF1F1F29,
              size = 88.dp,
              showBorder = false,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = displayProfile?.displayName ?: stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            color = PureWhite,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = displayProfile?.handle ?: "@mera_jhalak",
            style = MaterialTheme.typography.titleSmall,
            color = VividCyan,
          )
          if (!displayProfile?.bio.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = displayProfile?.bio.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = CoolSilver,
              textAlign = TextAlign.Center,
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          // Stats row
          Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth(),
          ) {
            ProfileStat(
              value = formatCompactCount(totalFollowing),
              label = stringResource(R.string.profile_stat_following),
            )
            ProfileStat(
              value = formatCompactCount(profile?.followersCount ?: 0L),
              label = stringResource(R.string.profile_stat_followers),
            )
            ProfileStat(
              value = formatCompactCount(totalLikes),
              label = stringResource(R.string.profile_stat_likes),
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          // Action buttons
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Button(
              onClick = { showEditDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = ElevatedSlate,
                contentColor = PureWhite,
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("profile_edit_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.profile_edit),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            OutlinedButton(
              onClick = onShareProfile,
              shape = RoundedCornerShape(14.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("profile_share_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.profile_share),
                color = PureWhite,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Tabs bar
      item(span = { GridItemSpan(3) }) {
        Column {
          HorizontalDivider(color = GlassBorder)
          Row(modifier = Modifier.fillMaxWidth()) {
            ProfileTabItem(
              icon = Icons.Filled.GridOn,
              label = stringResource(R.string.profile_tab_posts),
              selected = activeTab == ProfileTab.POSTS,
              testTag = "profile_tab_posts",
              onClick = { onSelectTab(ProfileTab.POSTS) },
              modifier = Modifier.weight(1f),
            )
            ProfileTabItem(
              icon = Icons.Filled.Bookmark,
              label = stringResource(R.string.profile_tab_saved),
              selected = activeTab == ProfileTab.SAVED,
              testTag = "profile_tab_saved",
              onClick = { onSelectTab(ProfileTab.SAVED) },
              modifier = Modifier.weight(1f),
            )
            ProfileTabItem(
              icon = Icons.Filled.Favorite,
              label = stringResource(R.string.profile_tab_liked),
              selected = activeTab == ProfileTab.LIKED,
              testTag = "profile_tab_liked",
              onClick = { onSelectTab(ProfileTab.LIKED) },
              modifier = Modifier.weight(1f),
            )
          }
          HorizontalDivider(color = GlassBorder)
        }
      }

      // Grid content or empty state
      if (displayPosts.isEmpty()) {
        item(span = { GridItemSpan(3) }) {
          val emptyMsg = when (activeTab) {
            ProfileTab.POSTS -> stringResource(R.string.profile_empty_posts)
            ProfileTab.SAVED -> stringResource(R.string.profile_empty_saved)
            ProfileTab.LIKED -> stringResource(R.string.profile_empty_liked)
          }
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp, horizontal = 24.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.VideoLibrary,
              contentDescription = null,
              tint = MutedAsh,
              modifier = Modifier.size(48.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = emptyMsg,
              style = MaterialTheme.typography.bodyLarge,
              color = CoolSilver,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        items(displayPosts, key = { it.id }) { post ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(0.76f)
              .background(CharcoalSurface)
              .clickable { onOpenPost(post.id) }
              .testTag("profile_grid_post_${post.id}"),
          ) {
            ReelMediaBackground(
              post = post,
              isActive = false,
              isPaused = true,
              isMuted = true,
              animateMotion = false,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f))
                  )
                ),
            )
            if (activeTab == ProfileTab.POSTS && post.isOwnPost) {
              IconButton(
                onClick = { pendingDeletePostId = post.id },
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .size(48.dp)
                  .testTag("profile_delete_post_${post.id}"),
              ) {
                Surface(
                  color = Color.Black.copy(alpha = 0.6f),
                  shape = CircleShape,
                  modifier = Modifier.size(28.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Filled.DeleteOutline,
                      contentDescription = stringResource(R.string.comment_delete),
                      tint = PureWhite,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = formatCompactCount(post.viewsCount),
                color = PureWhite,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }

  if (showEditDialog && profile != null) {
    EditProfileDialog(
      initialName = profile.displayName,
      initialHandle = profile.handle,
      initialBio = profile.bio,
      onDismiss = { showEditDialog = false },
      onSave = { name, handle, bio ->
        onEditProfile(name, handle, bio)
        showEditDialog = false
      },
    )
  }

  pendingDeletePostId?.let { idToDelete ->
    AlertDialog(
      onDismissRequest = { pendingDeletePostId = null },
      containerColor = CharcoalSurface,
      titleContentColor = PureWhite,
      textContentColor = CoolSilver,
      title = { Text(text = stringResource(R.string.delete_confirm_title)) },
      text = { Text(text = stringResource(R.string.delete_confirm_body)) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteOwnPost(idToDelete)
            pendingDeletePostId = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral, contentColor = PureWhite),
        ) {
          Text(text = stringResource(R.string.comment_delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeletePostId = null }) {
          Text(text = stringResource(R.string.profile_cancel), color = CoolSilver)
        }
      },
    )
  }

  if (showSafetySheet) {
    com.example.ui.components.AccountSafetySheet(
      userEmail = userEmail,
      isAgeVerified = isAgeVerified,
      blockedUsers = blockedUsers,
      isDeletingAccount = isDeletingAccount,
      onDismiss = { showSafetySheet = false },
      onUnblockCreator = onUnblockCreator,
      onSignOut = onSignOut,
      onDeleteAccountConfirmed = onDeleteAccount,
    )
  }
}

@Composable
private fun ProfileStat(value: String, label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = PureWhite,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = CoolSilver,
    )
  }
}

@Composable
private fun ProfileTabItem(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .height(52.dp)
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.weight(1f),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = if (selected) PureWhite else MutedAsh,
          modifier = Modifier.size(19.dp),
        )
        Text(
          text = label,
          color = if (selected) PureWhite else MutedAsh,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(2.5.dp)
        .background(if (selected) ElectricCoral else Color.Transparent),
    )
  }
}

@Composable
private fun EditProfileDialog(
  initialName: String,
  initialHandle: String,
  initialBio: String,
  onDismiss: () -> Unit,
  onSave: (String, String, String) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var handle by remember { mutableStateOf(initialHandle) }
  var bio by remember { mutableStateOf(initialBio) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CharcoalSurface,
    titleContentColor = PureWhite,
    title = {
      Text(
        text = stringResource(R.string.profile_edit),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(stringResource(R.string.profile_edit_name)) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VividCyan,
            unfocusedBorderColor = GlassBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            focusedLabelColor = VividCyan,
            unfocusedLabelColor = CoolSilver,
          ),
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_name"),
        )
        OutlinedTextField(
          value = handle,
          onValueChange = { handle = it },
          label = { Text(stringResource(R.string.profile_edit_handle)) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VividCyan,
            unfocusedBorderColor = GlassBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            focusedLabelColor = VividCyan,
            unfocusedLabelColor = CoolSilver,
          ),
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_handle"),
        )
        OutlinedTextField(
          value = bio,
          onValueChange = { bio = it },
          label = { Text(stringResource(R.string.profile_edit_bio)) },
          minLines = 2,
          maxLines = 3,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VividCyan,
            unfocusedBorderColor = GlassBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            focusedLabelColor = VividCyan,
            unfocusedLabelColor = CoolSilver,
          ),
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, handle, bio) },
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral, contentColor = PureWhite),
        modifier = Modifier.testTag("edit_profile_save"),
      ) {
        Text(text = stringResource(R.string.profile_save_changes))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(R.string.profile_cancel), color = CoolSilver)
      }
    },
  )
}
