package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.VideoPostEntity
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VividCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun resolveDrawableRes(artworkKey: String): Int? = when (artworkKey) {
  "dance" -> R.drawable.img_reel_dance
  "food" -> R.drawable.img_reel_food
  "travel" -> R.drawable.img_reel_travel
  "music" -> R.drawable.img_reel_music
  else -> null
}

@Composable
fun ReelMediaBackground(
  post: VideoPostEntity,
  isActive: Boolean,
  isPaused: Boolean,
  isMuted: Boolean,
  modifier: Modifier = Modifier,
  animateMotion: Boolean = true,
  autoAdvanceEnabled: Boolean = true,
  onVideoCompleted: () -> Unit = {},
  onVideoProgress: ((Float) -> Unit)? = null,
) {
  val context = LocalContext.current

  if (post.isVideoUri && !post.mediaUri.isNullOrBlank() && animateMotion) {
    var mediaPlayerRef by remember(post.mediaUri) { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember(post.mediaUri) { mutableStateOf<VideoView?>(null) }
    var isPrepared by remember(post.mediaUri) { mutableStateOf(false) }
    val latestOnComplete by androidx.compose.runtime.rememberUpdatedState(onVideoCompleted)
    val latestAutoAdvance by androidx.compose.runtime.rememberUpdatedState(autoAdvanceEnabled)
    val latestIsActive by androidx.compose.runtime.rememberUpdatedState(isActive)
    val latestIsPaused by androidx.compose.runtime.rememberUpdatedState(isPaused)
    val latestIsMuted by androidx.compose.runtime.rememberUpdatedState(isMuted)
    val latestOnProgress by androidx.compose.runtime.rememberUpdatedState(onVideoProgress)

    LaunchedEffect(isMuted, mediaPlayerRef) {
      val vol = if (isMuted) 0f else 1f
      runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    LaunchedEffect(autoAdvanceEnabled, mediaPlayerRef) {
      runCatching { mediaPlayerRef?.isLooping = !autoAdvanceEnabled }
    }

    // Track actual VideoView progress while playing
    LaunchedEffect(isActive, isPaused, isPrepared, videoViewRef) {
      val view = videoViewRef ?: return@LaunchedEffect
      if (!isActive || isPaused || !isPrepared) return@LaunchedEffect
      while (true) {
        kotlinx.coroutines.delay(150L)
        val duration = runCatching { view.duration }.getOrDefault(0)
        if (duration > 0) {
          val pos = runCatching { view.currentPosition }.getOrDefault(0)
          latestOnProgress?.invoke((pos.toFloat() / duration.toFloat()).coerceIn(0f, 1f))
        }
      }
    }

    Box(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
      AndroidView(
        factory = { ctx ->
          VideoView(ctx).apply {
            videoViewRef = this
            setOnPreparedListener { mp ->
              isPrepared = true
              mediaPlayerRef = mp
              mp.isLooping = !latestAutoAdvance
              val vol = if (latestIsMuted) 0f else 1f
              runCatching { mp.setVolume(vol, vol) }
              if (latestIsActive && !latestIsPaused) {
                runCatching { start() }
              }
            }
            setOnCompletionListener {
              if (latestAutoAdvance && latestIsActive) {
                latestOnProgress?.invoke(1f)
                latestOnComplete()
              } else if (latestIsActive && !latestIsPaused) {
                runCatching {
                  seekTo(0)
                  start()
                }
              }
            }
            setOnErrorListener { _, _, _ ->
              isPrepared = false
              true
            }
            // Defer URI attachment until after initial frame/window sync to prevent SurfaceSyncGroup timeouts
            post {
              if (isAttachedToWindow) {
                runCatching { setVideoURI(Uri.parse(post.mediaUri)) }
              }
            }
          }
        },
        update = { view ->
          videoViewRef = view
          if (isPrepared) {
            val vol = if (isMuted) 0f else 1f
            runCatching {
              mediaPlayerRef?.setVolume(vol, vol)
              mediaPlayerRef?.isLooping = !autoAdvanceEnabled
            }
            if (isActive && !isPaused) {
              if (!view.isPlaying) runCatching { view.start() }
            } else {
              if (view.isPlaying) runCatching { view.pause() }
            }
          }
        },
        onRelease = { view ->
          isPrepared = false
          runCatching { view.stopPlayback() }
        },
        modifier = Modifier.fillMaxSize(),
      )
    }

    DisposableEffect(post.mediaUri) {
      onDispose {
        isPrepared = false
        mediaPlayerRef = null
        videoViewRef = null
      }
    }
    return
  }

  // Smooth Ken Burns cinema motion for active non-video reels
  val motionProgress =
    if (animateMotion && isActive && !isPaused) {
      val transition = rememberInfiniteTransition(label = "ken_burns_${post.id}")
      val anim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 12_000, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
        label = "kb_progress",
      )
      anim
    } else {
      0.3f
    }

  val scale = if (animateMotion) 1.03f + (motionProgress * 0.09f) else 1f
  val translateX = if (animateMotion) (motionProgress - 0.5f) * 26f else 0f
  val translateY = if (animateMotion) (0.5f - motionProgress) * 18f else 0f

  val drawableRes = resolveDrawableRes(post.artworkKey)

  Box(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
    when {
      !post.mediaUri.isNullOrBlank() && !post.isVideoUri -> {
        AsyncImage(
          model = ImageRequest.Builder(context)
            .data(Uri.parse(post.mediaUri))
            .crossfade(true)
            .build(),
          contentDescription = post.caption,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = translateX
              translationY = translateY
            },
        )
      }
      drawableRes != null -> {
        Image(
          painter = painterResource(id = drawableRes),
          contentDescription = post.caption,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = translateX
              translationY = translateY
            },
        )
      }
      post.artworkKey == "synth" -> {
        SynthwaveReelCanvas(
          phase = if (animateMotion && isActive && !isPaused) motionProgress else 0.25f,
          modifier = Modifier.fillMaxSize(),
        )
      }
      else -> {
        HimalayanStarsReelCanvas(
          phase = if (animateMotion && isActive && !isPaused) motionProgress else 0.35f,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}

@Composable
private fun SynthwaveReelCanvas(phase: Float, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.52f

    // Night-to-magenta sky
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          Color(0xFF0A061A),
          Color(0xFF210B3D),
          Color(0xFF5D1351),
          Color(0xFFFF2D55),
        ),
        startY = 0f,
        endY = horizonY,
      )
    )

    // Glowing retro sun
    val sunCenter = Offset(w * 0.5f, horizonY - h * 0.08f)
    val sunRadius = w * 0.28f
    drawCircle(
      brush = Brush.verticalGradient(
        colors = listOf(SaffronGold, ElectricCoral, Color(0xFFB5179E)),
        startY = sunCenter.y - sunRadius,
        endY = sunCenter.y + sunRadius,
      ),
      radius = sunRadius,
      center = sunCenter,
    )

    // Sun slice bars
    for (i in 0..4) {
      val sliceY = sunCenter.y + (i * sunRadius * 0.17f)
      drawRect(
        color = Color(0xFF210B3D),
        topLeft = Offset(sunCenter.x - sunRadius, sliceY),
        size = androidx.compose.ui.geometry.Size(sunRadius * 2f, sunRadius * 0.045f + i * 1.6f),
      )
    }

    // Ground plane
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF190A2E), Color(0xFF09090D)),
        startY = horizonY,
        endY = h,
      ),
      topLeft = Offset(0f, horizonY),
      size = androidx.compose.ui.geometry.Size(w, h - horizonY),
    )

    // Perspective vertical neon grid lines
    val vanish = Offset(w * 0.5f, horizonY)
    for (i in -6..6) {
      val bottomX = w * 0.5f + i * (w * 0.22f)
      drawLine(
        color = VividCyan.copy(alpha = 0.55f),
        start = vanish,
        end = Offset(bottomX, h),
        strokeWidth = 2.5f,
      )
    }

    // Moving horizontal neon grid lines
    val lineCount = 12
    for (i in 0 until lineCount) {
      val t = ((i + phase * 3f) % lineCount) / lineCount.toFloat()
      val eased = t * t
      val y = horizonY + eased * (h - horizonY)
      drawLine(
        color = ElectricCoral.copy(alpha = 0.25f + eased * 0.65f),
        start = Offset(0f, y),
        end = Offset(w, y),
        strokeWidth = 1.8f + eased * 2.5f,
      )
    }

    // Subtle floating audio visualizer glow orbs
    for (i in 0..10) {
      val angle = (phase * 2f * PI + i * 0.65).toFloat()
      val ox = w * (0.1f + (i * 0.085f))
      val oy = h * (0.14f + 0.08f * sin(angle))
      drawCircle(
        color = if (i % 2 == 0) VividCyan.copy(alpha = 0.35f) else SaffronGold.copy(alpha = 0.3f),
        radius = 4f + 3f * cos(angle).coerceAtLeast(0f),
        center = Offset(ox, oy),
      )
    }
  }
}

@Composable
private fun HimalayanStarsReelCanvas(phase: Float, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Deep alpine night sky
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          Color(0xFF030712),
          Color(0xFF0A192F),
          Color(0xFF10375C),
          Color(0xFF1E3A5F),
        ),
        startY = 0f,
        endY = h,
      )
    )

    // Soft aurora arc
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0x4420E399), Color(0x2200E5FF), Color.Transparent),
        center = Offset(w * (0.35f + phase * 0.28f), h * 0.26f),
        radius = w * 0.65f,
      ),
      radius = w * 0.65f,
      center = Offset(w * (0.35f + phase * 0.28f), h * 0.26f),
    )

    // Crescent moon glow
    val moonCenter = Offset(w * 0.78f, h * 0.19f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0x88FFF8DC), Color.Transparent),
        center = moonCenter,
        radius = w * 0.18f,
      ),
      radius = w * 0.18f,
      center = moonCenter,
    )
    drawCircle(
      color = Color(0xFFFFFBEB),
      radius = w * 0.055f,
      center = moonCenter,
    )
    drawCircle(
      color = Color(0xFF0A192F),
      radius = w * 0.048f,
      center = Offset(moonCenter.x - w * 0.018f, moonCenter.y - w * 0.008f),
    )

    // Twinkling stars
    val starSeeds = listOf(
      0.08f to 0.09f, 0.18f to 0.16f, 0.29f to 0.08f, 0.41f to 0.14f,
      0.55f to 0.07f, 0.64f to 0.22f, 0.88f to 0.11f, 0.12f to 0.29f,
      0.26f to 0.24f, 0.48f to 0.28f, 0.72f to 0.31f, 0.85f to 0.27f,
      0.16f to 0.39f, 0.36f to 0.36f, 0.59f to 0.38f, 0.91f to 0.35f,
      0.06f to 0.21f, 0.44f to 0.19f, 0.67f to 0.12f, 0.94f to 0.22f,
    )
    starSeeds.forEachIndexed { idx, (sx, sy) ->
      val twinkle = 0.35f + 0.65f * ((sin(phase * 2f * PI + idx * 1.4).toFloat() + 1f) / 2f)
      drawCircle(
        color = Color.White.copy(alpha = twinkle),
        radius = if (idx % 3 == 0) 3.8f else 2.3f,
        center = Offset(w * sx, h * sy),
      )
    }

    // Back mountain range
    val backPeaks = Path().apply {
      moveTo(0f, h * 0.62f)
      lineTo(w * 0.18f, h * 0.48f)
      lineTo(w * 0.36f, h * 0.58f)
      lineTo(w * 0.58f, h * 0.43f)
      lineTo(w * 0.78f, h * 0.55f)
      lineTo(w, h * 0.46f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
    drawPath(backPeaks, color = Color(0xFF0E213A))

    // Front silhouette mountain range
    val frontPeaks = Path().apply {
      moveTo(0f, h * 0.68f)
      lineTo(w * 0.24f, h * 0.55f)
      lineTo(w * 0.47f, h * 0.67f)
      lineTo(w * 0.71f, h * 0.53f)
      lineTo(w, h * 0.66f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
    drawPath(frontPeaks, color = Color(0xFF070B14))

    // Warm glowing campfire tent dot
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(SaffronGold.copy(alpha = 0.85f), Color.Transparent),
        center = Offset(w * 0.48f, h * 0.68f),
        radius = 48f,
      ),
      radius = 48f,
      center = Offset(w * 0.48f, h * 0.68f),
    )
    drawCircle(
      color = Color(0xFFFFF0A6),
      radius = 7f,
      center = Offset(w * 0.48f, h * 0.68f),
    )
  }
}
