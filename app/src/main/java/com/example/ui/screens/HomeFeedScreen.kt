package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VideoPostEntity
import com.example.model.FeedFilter
import com.example.ui.components.ReelPlayerItem
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VividCyan
import kotlinx.coroutines.launch

@Composable
fun HomeFeedScreen(
  posts: List<VideoPostEntity>,
  feedFilter: FeedFilter,
  isMuted: Boolean,
  isAutoAdvanceEnabled: Boolean,
  isAutoAdvanceBlocked: Boolean,
  onSelectFilter: (FeedFilter) -> Unit,
  onToggleMute: () -> Unit,
  onToggleAutoAdvance: () -> Unit,
  onOpenSearch: () -> Unit,
  onToggleLike: (VideoPostEntity, Boolean) -> Unit,
  onToggleBookmark: (VideoPostEntity) -> Unit,
  onToggleFollow: (VideoPostEntity) -> Unit,
  onOpenComments: (Long) -> Unit,
  onShare: (VideoPostEntity) -> Unit,
  onOpenMore: (VideoPostEntity) -> Unit = {},
  onHashtagClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
    if (posts.isEmpty()) {
      EmptyFollowingState(
        onExploreForYou = { onSelectFilter(FeedFilter.FOR_YOU) },
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { posts.size },
      )
      val scope = rememberCoroutineScope()

      VerticalPager(
        state = pagerState,
        key = { index -> posts[index].id },
        modifier = Modifier.fillMaxSize().testTag("home_vertical_pager"),
      ) { pageIndex ->
        val post = posts[pageIndex]
        ReelPlayerItem(
          post = post,
          isActive = pagerState.currentPage == pageIndex,
          isMuted = isMuted,
          autoAdvanceEnabled = isAutoAdvanceEnabled,
          isAutoAdvanceBlocked = isAutoAdvanceBlocked,
          onVideoCompleted = {
            if (pagerState.currentPage == pageIndex && posts.size > 1) {
              val nextPage = if (pageIndex < posts.lastIndex) pageIndex + 1 else 0
              scope.launch {
                pagerState.animateScrollToPage(nextPage)
              }
            }
          },
          onToggleLike = { forceLike -> onToggleLike(post, forceLike) },
          onToggleBookmark = { onToggleBookmark(post) },
          onToggleFollow = { onToggleFollow(post) },
          onOpenComments = { onOpenComments(post.id) },
          onShare = { onShare(post) },
          onOpenMore = { onOpenMore(post) },
          onHashtagClick = onHashtagClick,
        )
      }
    }

    // Top overlay bar: Mute | Following / For You | Auto-Next & Search
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
      IconButton(
        onClick = onToggleMute,
        modifier = Modifier
          .align(Alignment.CenterStart)
          .testTag("feed_mute_button"),
      ) {
        Icon(
          imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
          contentDescription = stringResource(if (isMuted) R.string.action_unmute else R.string.action_mute),
          tint = PureWhite,
          modifier = Modifier.size(24.dp),
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.align(Alignment.Center),
      ) {
        FeedTabPill(
          label = stringResource(R.string.tab_following),
          selected = feedFilter == FeedFilter.FOLLOWING,
          testTag = "feed_tab_following",
          onClick = { onSelectFilter(FeedFilter.FOLLOWING) },
        )
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(14.dp)
            .background(PureWhite.copy(alpha = 0.35f)),
        )
        FeedTabPill(
          label = stringResource(R.string.tab_for_you),
          selected = feedFilter == FeedFilter.FOR_YOU,
          testTag = "feed_tab_for_you",
          onClick = { onSelectFilter(FeedFilter.FOR_YOU) },
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.align(Alignment.CenterEnd),
      ) {
        IconButton(
          onClick = onToggleAutoAdvance,
          modifier = Modifier.testTag("feed_auto_next_button"),
        ) {
          Icon(
            imageVector = if (isAutoAdvanceEnabled) Icons.Filled.SkipNext else Icons.Filled.RepeatOne,
            contentDescription = stringResource(
              if (isAutoAdvanceEnabled) R.string.action_auto_next_on else R.string.action_auto_next_off
            ),
            tint = if (isAutoAdvanceEnabled) VividCyan else PureWhite.copy(alpha = 0.72f),
            modifier = Modifier.size(24.dp),
          )
        }
        IconButton(
          onClick = onOpenSearch,
          modifier = Modifier.testTag("feed_search_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = stringResource(R.string.nav_discover),
            tint = PureWhite,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}

@Composable
fun OverlayReelViewerScreen(
  posts: List<VideoPostEntity>,
  initialPostId: Long,
  isMuted: Boolean,
  isAutoAdvanceEnabled: Boolean,
  isAutoAdvanceBlocked: Boolean,
  onBack: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleAutoAdvance: () -> Unit,
  onToggleLike: (VideoPostEntity, Boolean) -> Unit,
  onToggleBookmark: (VideoPostEntity) -> Unit,
  onToggleFollow: (VideoPostEntity) -> Unit,
  onOpenComments: (Long) -> Unit,
  onShare: (VideoPostEntity) -> Unit,
  onOpenMore: (VideoPostEntity) -> Unit = {},
  onHashtagClick: (String) -> Unit,
) {
  val initialIndex = posts.indexOfFirst { it.id == initialPostId }.coerceAtLeast(0)
  val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { posts.size })
  val scope = rememberCoroutineScope()

  Box(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
    VerticalPager(
      state = pagerState,
      key = { index -> posts[index].id },
      modifier = Modifier.fillMaxSize(),
    ) { pageIndex ->
      val post = posts[pageIndex]
      ReelPlayerItem(
        post = post,
        isActive = pagerState.currentPage == pageIndex,
        isMuted = isMuted,
        autoAdvanceEnabled = isAutoAdvanceEnabled,
        isAutoAdvanceBlocked = isAutoAdvanceBlocked,
        onVideoCompleted = {
          if (pagerState.currentPage == pageIndex && posts.size > 1) {
            val nextPage = if (pageIndex < posts.lastIndex) pageIndex + 1 else 0
            scope.launch {
              pagerState.animateScrollToPage(nextPage)
            }
          }
        },
        onToggleLike = { forceLike -> onToggleLike(post, forceLike) },
        onToggleBookmark = { onToggleBookmark(post) },
        onToggleFollow = { onToggleFollow(post) },
        onOpenComments = { onOpenComments(post.id) },
        onShare = { onShare(post) },
        onOpenMore = { onOpenMore(post) },
        onHashtagClick = onHashtagClick,
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("viewer_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = stringResource(R.string.back),
          tint = PureWhite,
          modifier = Modifier.size(26.dp),
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onToggleAutoAdvance,
          modifier = Modifier.testTag("viewer_auto_next_button"),
        ) {
          Icon(
            imageVector = if (isAutoAdvanceEnabled) Icons.Filled.SkipNext else Icons.Filled.RepeatOne,
            contentDescription = stringResource(
              if (isAutoAdvanceEnabled) R.string.action_auto_next_on else R.string.action_auto_next_off
            ),
            tint = if (isAutoAdvanceEnabled) VividCyan else PureWhite.copy(alpha = 0.72f),
            modifier = Modifier.size(24.dp),
          )
        }
        IconButton(
          onClick = onToggleMute,
          modifier = Modifier.testTag("viewer_mute_button"),
        ) {
          Icon(
            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = stringResource(if (isMuted) R.string.action_unmute else R.string.action_mute),
            tint = PureWhite,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun FeedTabPill(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 8.dp)
      .testTag(testTag),
  ) {
    Text(
      text = label,
      color = if (selected) PureWhite else PureWhite.copy(alpha = 0.68f),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
    )
    Spacer(modifier = Modifier.height(3.dp))
    Box(
      modifier = Modifier
        .width(26.dp)
        .height(3.dp)
        .clip(RoundedCornerShape(2.dp))
        .background(if (selected) PureWhite else Color.Transparent),
    )
  }
}

@Composable
private fun EmptyFollowingState(
  onExploreForYou: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier.padding(32.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.Explore,
      contentDescription = null,
      tint = ElectricCoral,
      modifier = Modifier.size(56.dp),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(R.string.empty_following_title),
      style = MaterialTheme.typography.headlineSmall,
      color = PureWhite,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.empty_following_subtitle),
      style = MaterialTheme.typography.bodyLarge,
      color = CoolSilver,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(
      onClick = onExploreForYou,
      colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral, contentColor = PureWhite),
      shape = RoundedCornerShape(24.dp),
      modifier = Modifier.height(48.dp),
    ) {
      Text(
        text = stringResource(R.string.action_explore_for_you),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}
