package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.VideoPostEntity
import com.example.model.formatCompactCount
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VividCyan
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class HeartBurst(
  val id: Long,
  val offset: Offset,
)

@Composable
fun ReelPlayerItem(
  post: VideoPostEntity,
  isActive: Boolean,
  isMuted: Boolean,
  autoAdvanceEnabled: Boolean = true,
  isAutoAdvanceBlocked: Boolean = false,
  onVideoCompleted: () -> Unit = {},
  onToggleLike: (Boolean) -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleFollow: () -> Unit,
  onOpenComments: () -> Unit,
  onShare: () -> Unit,
  onOpenMore: () -> Unit = {},
  onHashtagClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  val density = LocalDensity.current

  var isPaused by remember(post.id) { mutableStateOf(false) }
  var progress by remember(post.id) { mutableFloatStateOf(0f) }
  var heartBurst by remember(post.id) { mutableStateOf<HeartBurst?>(null) }
  var barWidthPx by remember { mutableFloatStateOf(1f) }
  var completionFired by remember(post.id, isActive) { mutableStateOf(false) }

  val isRealVideo = post.isVideoUri && !post.mediaUri.isNullOrBlank()
  val latestOnComplete by androidx.compose.runtime.rememberUpdatedState(onVideoCompleted)

  // Reset pause when page scrolls away
  LaunchedEffect(isActive) {
    if (!isActive) {
      isPaused = false
      progress = 0f
      completionFired = false
    }
  }

  // Smooth playback progress for bundled/animated reels and auto-advance on completion
  LaunchedEffect(isActive, isPaused, isAutoAdvanceBlocked, autoAdvanceEnabled, post.durationSeconds, isRealVideo) {
    if (!isActive || isPaused || isRealVideo) return@LaunchedEffect
    val stepMs = 100L
    val delta = stepMs.toFloat() / (post.durationSeconds.coerceAtLeast(8) * 1000f)
    while (true) {
      delay(stepMs)
      val next = progress + delta
      if (next >= 1f) {
        if (autoAdvanceEnabled && !isAutoAdvanceBlocked && !completionFired) {
          completionFired = true
          progress = 1f
          latestOnComplete()
          break
        } else {
          progress = 0f
        }
      } else {
        progress = next
      }
    }
  }

  val likeScale by animateFloatAsState(
    targetValue = if (post.isLiked) 1.18f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "like_scale",
  )

  val textShadow = Shadow(
    color = Color.Black.copy(alpha = 0.72f),
    offset = Offset(0f, 2f),
    blurRadius = 8f,
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBlack)
      .pointerInput(post.id) {
        detectTapGestures(
          onTap = { isPaused = !isPaused },
          onDoubleTap = { tapOffset ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleLike(true)
            val burstId = System.currentTimeMillis()
            heartBurst = HeartBurst(burstId, tapOffset)
            scope.launch {
              delay(750L)
              if (heartBurst?.id == burstId) {
                heartBurst = null
              }
            }
          },
        )
      }
      .testTag("reel_item_${post.id}"),
  ) {
    // Full-bleed video / animated cinema background
    ReelMediaBackground(
      post = post,
      isActive = isActive,
      isPaused = isPaused,
      isMuted = isMuted,
      autoAdvanceEnabled = autoAdvanceEnabled && !isAutoAdvanceBlocked,
      onVideoCompleted = {
        if (!completionFired && autoAdvanceEnabled && !isAutoAdvanceBlocked) {
          completionFired = true
          latestOnComplete()
        }
      },
      onVideoProgress = { realProgress ->
        progress = realProgress
      },
      modifier = Modifier.fillMaxSize(),
    )

    // Top scrim for tab readability
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)
        .align(Alignment.TopCenter)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
          )
        ),
    )

    // Bottom scrim for metadata & action rail readability
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(290.dp)
        .align(Alignment.BottomCenter)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f), Color.Black.copy(alpha = 0.88f))
          )
        ),
    )

    // Side Jhalak watermark logo on the video frame
    JhalakVideoWatermark(
      creatorHandle = post.creatorHandle,
      compact = false,
      isPulsing = isActive && !isPaused,
      modifier = Modifier
        .align(Alignment.TopStart)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(top = 66.dp, start = 12.dp),
    )

    // Center Play indicator when paused
    AnimatedVisibility(
      visible = isPaused,
      enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.8f),
      exit = fadeOut(tween(150)) + scaleOut(targetScale = 1.1f),
      modifier = Modifier.align(Alignment.Center),
    ) {
      Surface(
        color = Color.Black.copy(alpha = 0.48f),
        shape = CircleShape,
        modifier = Modifier.size(78.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.action_play),
            tint = PureWhite.copy(alpha = 0.92f),
            modifier = Modifier.size(44.dp),
          )
        }
      }
    }

    // Double-tap bursting heart at exact tap position
    heartBurst?.let { burst ->
      FloatingBurstHeart(
        origin = burst.offset,
        sizePx = with(density) { 104.dp.toPx() },
      )
    }

    // Bottom-left metadata column
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(start = 16.dp, end = 86.dp, bottom = 22.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = post.creatorHandle,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            shadow = textShadow,
          ),
          color = PureWhite,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (post.isVerified) {
          Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = VividCyan,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = post.caption,
        style = MaterialTheme.typography.bodyLarge.copy(shadow = textShadow),
        color = PureWhite.copy(alpha = 0.96f),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      if (post.hashtags.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          post.hashtags
            .split(" ")
            .filter { it.isNotBlank() }
            .take(3)
            .forEach { tag ->
              Text(
                text = tag,
                color = VividCyan,
                style = MaterialTheme.typography.labelLarge.copy(shadow = textShadow),
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { onHashtagClick(tag) },
              )
            }
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
          .clip(RoundedCornerShape(20.dp))
          .background(Color.Black.copy(alpha = 0.34f))
          .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.MusicNote,
          contentDescription = null,
          tint = PureWhite,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = post.soundTitle,
          color = PureWhite,
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          modifier = Modifier.width(170.dp).basicMarquee(),
        )
      }
    }

    // Right-side vertical action rail
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 10.dp, bottom = 20.dp),
    ) {
      // Creator avatar + Follow badge
      Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
          .height(58.dp)
          .width(52.dp)
          .clickable(enabled = !post.isOwnPost) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleFollow()
          }
          .testTag("reel_follow_${post.id}"),
      ) {
        CreatorAvatarCircle(
          initials = post.creatorInitials,
          colorHex = post.creatorAvatarColorHex,
          size = 46.dp,
          modifier = Modifier.align(Alignment.TopCenter),
        )
        if (!post.isOwnPost) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(if (post.isFollowing) PureWhite else ElectricCoral)
              .border(1.5.dp, ObsidianBlack, CircleShape),
          ) {
            Icon(
              imageVector = if (post.isFollowing) Icons.Filled.Check else Icons.Filled.Add,
              contentDescription = stringResource(
                if (post.isFollowing) R.string.action_following else R.string.action_follow
              ),
              tint = if (post.isFollowing) ObsidianBlack else PureWhite,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }

      // Like button
      ReelActionItem(
        countText = formatCompactCount(post.likesCount),
        testTag = "reel_like_${post.id}",
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onToggleLike(false)
        },
      ) {
        Icon(
          imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = stringResource(R.string.action_like),
          tint = if (post.isLiked) ElectricCoral else PureWhite,
          modifier = Modifier.size(30.dp).scale(likeScale),
        )
      }

      // Comment button
      ReelActionItem(
        countText = formatCompactCount(post.commentsCount.toLong()),
        testTag = "reel_comment_${post.id}",
        onClick = onOpenComments,
      ) {
        Icon(
          imageVector = Icons.Filled.ChatBubble,
          contentDescription = stringResource(R.string.action_comment),
          tint = PureWhite,
          modifier = Modifier.size(28.dp),
        )
      }

      // Bookmark button
      ReelActionItem(
        countText = formatCompactCount(post.bookmarksCount),
        testTag = "reel_bookmark_${post.id}",
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onToggleBookmark()
        },
      ) {
        Icon(
          imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
          contentDescription = stringResource(R.string.action_bookmark),
          tint = if (post.isBookmarked) SaffronGold else PureWhite,
          modifier = Modifier.size(28.dp),
        )
      }

      // Share button
      ReelActionItem(
        countText = formatCompactCount(post.sharesCount),
        testTag = "reel_share_${post.id}",
        onClick = onShare,
      ) {
        Icon(
          imageVector = Icons.Filled.Share,
          contentDescription = stringResource(R.string.action_share),
          tint = PureWhite,
          modifier = Modifier.size(26.dp),
        )
      }

      // More options (Report / Block / Delete)
      IconButton(
        onClick = onOpenMore,
        modifier = Modifier
          .size(48.dp)
          .testTag("reel_more_${post.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.MoreVert,
          contentDescription = stringResource(R.string.action_more),
          tint = PureWhite.copy(alpha = 0.92f),
          modifier = Modifier.size(24.dp),
        )
      }

      // Spinning vinyl sound disc
      SpinningVinylDisc(
        isSpinning = isActive && !isPaused,
        accentColorHex = post.creatorAvatarColorHex,
      )
    }

    // Thin interactive progress scrubber bar along bottom edge
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(14.dp)
        .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
        .pointerInput(post.id) {
          detectHorizontalDragGestures { change, _ ->
            change.consume()
            progress = (change.position.x / barWidthPx).coerceIn(0f, 1f)
          }
        },
      contentAlignment = Alignment.BottomStart,
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp)
          .background(PureWhite.copy(alpha = 0.25f)),
      )
      Box(
        modifier = Modifier
          .fillMaxWidth(progress)
          .height(2.5.dp)
          .background(
            Brush.horizontalGradient(listOf(VividCyan, ElectricCoral))
          ),
      )
    }
  }
}

@Composable
private fun ReelActionItem(
  countText: String,
  testTag: String,
  onClick: () -> Unit,
  iconContent: @Composable () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.testTag(testTag),
  ) {
    IconButton(
      onClick = onClick,
      modifier = Modifier.size(48.dp),
    ) {
      iconContent()
    }
    Text(
      text = countText,
      color = PureWhite,
      style = MaterialTheme.typography.labelMedium.copy(
        shadow = Shadow(
          color = Color.Black.copy(alpha = 0.7f),
          offset = Offset(0f, 1f),
          blurRadius = 6f,
        )
      ),
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      modifier = Modifier.offset(y = (-6).dp),
    )
  }
}

@Composable
private fun FloatingBurstHeart(
  origin: Offset,
  sizePx: Float,
) {
  val anim = remember { Animatable(0f) }
  LaunchedEffect(origin) {
    anim.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 700, easing = LinearEasing),
    )
  }
  val t = anim.value
  val scale = if (t < 0.25f) 0.3f + (t / 0.25f) * 1.15f else 1.45f - ((t - 0.25f) * 0.25f)
  val alpha = if (t < 0.45f) 1f else (1f - (t - 0.45f) / 0.55f).coerceIn(0f, 1f)
  val riseY = -t * 140f

  Icon(
    imageVector = Icons.Filled.Favorite,
    contentDescription = null,
    tint = ElectricCoral,
    modifier = Modifier
      .offset {
        IntOffset(
          x = (origin.x - sizePx / 2f).roundToInt(),
          y = (origin.y - sizePx / 2f + riseY).roundToInt(),
        )
      }
      .size(104.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
        rotationZ = -12f
      },
  )
}
