package com.example.model

import androidx.compose.runtime.Immutable
import com.example.data.local.CommentEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.VideoPostEntity

enum class AppLanguage(val code: String, val nativeLabel: String, val shortBadge: String) {
  HINDI("hi", "हिंदी", "हि"),
  ENGLISH("en", "English", "EN");

  fun toggled(): AppLanguage = if (this == HINDI) ENGLISH else HINDI

  companion object {
    fun fromCode(code: String?): AppLanguage =
      if (code == ENGLISH.code) ENGLISH else HINDI
  }
}

enum class JhalakTab {
  HOME,
  DISCOVER,
  CREATE,
  INBOX,
  PROFILE,
}

enum class FeedFilter {
  FOLLOWING,
  FOR_YOU,
}

enum class InboxFilter {
  ALL,
  LIKE,
  COMMENT,
  FOLLOW,
}

enum class ProfileTab {
  POSTS,
  SAVED,
  LIKED,
}

@Immutable
data class StudioSound(
  val id: String,
  val titleHi: String,
  val titleEn: String,
  val artist: String,
) {
  fun label(language: AppLanguage): String = if (language == AppLanguage.ENGLISH) titleEn else titleHi
}

@Immutable
data class StudioBackdrop(
  val key: String,
  val labelHi: String,
  val labelEn: String,
) {
  fun label(language: AppLanguage): String = if (language == AppLanguage.ENGLISH) labelEn else labelHi
}

object JhalakCatalog {
  // Canonical category keys stored in Room match the initial Hindi seed values so existing data stays compatible
  val categories = listOf("सभी", "डांस", "फ़ूड", "ट्रैवल", "म्यूज़िक", "लाइफ़स्टाइल")
  val createCategories = listOf("डांस", "फ़ूड", "ट्रैवल", "म्यूज़िक", "लाइफ़स्टाइल")

  private val categoryEnMap = mapOf(
    "सभी" to "All",
    "डांस" to "Dance",
    "फ़ूड" to "Food",
    "ट्रैवल" to "Travel",
    "म्यूज़िक" to "Music",
    "लाइफ़स्टाइल" to "Lifestyle",
  )

  fun categoryLabel(key: String, language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) categoryEnMap[key] ?: key else key

  fun trendingTags(language: AppLanguage): List<String> =
    if (language == AppLanguage.ENGLISH) {
      listOf("#Dance", "#DelhiChaat", "#Jaipur", "#Acoustic", "#LoFi", "#Himalayas")
    } else {
      listOf("#डांस", "#दिल्लीचाट", "#जयपुर", "#अकौस्टिक", "#लोफाई", "#हिमालय")
    }

  fun quickHashtags(language: AppLanguage): List<String> =
    if (language == AppLanguage.ENGLISH) {
      listOf("#Trending", "#Dance", "#Travel", "#Music", "#Food", "#DesiVibe")
    } else {
      listOf("#ट्रेंडिंग", "#डांस", "#ट्रैवल", "#म्यूज़िक", "#फ़ूड", "#देसीवाइब")
    }

  val sounds = listOf(
    StudioSound("s1", "रात की बीट (Remix)", "Night Beat (Remix)", "DJ Aarav"),
    StudioSound("s2", "केसरिया हवा · Lo-Fi", "Saffron Breeze · Lo-Fi", "Kavya Sound"),
    StudioSound("s3", "तारों के नीचे · Acoustic", "Under the Stars · Acoustic", "Tara Live"),
    StudioSound("s4", "Midnight Synth Drive", "Midnight Synth Drive", "Rahul Beats"),
    StudioSound("s5", "चटपटी शाम · Funk", "Spicy Evening · Funk", "Studio Mix"),
  )

  val backdrops = listOf(
    StudioBackdrop("dance", "मुंबई नियॉन", "Mumbai Neon"),
    StudioBackdrop("travel", "जयपुर शाम", "Jaipur Dusk"),
    StudioBackdrop("food", "फ़ूड स्टूडियो", "Food Studio"),
    StudioBackdrop("music", "छत संगीत", "Rooftop Music"),
    StudioBackdrop("synth", "सिंथवेव", "Synthwave"),
    StudioBackdrop("stars", "हिमालय तारे", "Himalayan Stars"),
  )
}

@Immutable
data class JhalakUiState(
  val isLoading: Boolean = true,
  val language: AppLanguage = AppLanguage.HINDI,
  val currentTab: JhalakTab = JhalakTab.HOME,
  val feedFilter: FeedFilter = FeedFilter.FOR_YOU,
  val isMuted: Boolean = false,
  val isAutoAdvanceEnabled: Boolean = true,
  val allPosts: List<VideoPostEntity> = emptyList(),
  val followingPosts: List<VideoPostEntity> = emptyList(),
  val ownPosts: List<VideoPostEntity> = emptyList(),
  val bookmarkedPosts: List<VideoPostEntity> = emptyList(),
  val likedPosts: List<VideoPostEntity> = emptyList(),
  val notifications: List<NotificationEntity> = emptyList(),
  val profile: UserProfileEntity? = null,
  val searchHistory: List<SearchHistoryEntity> = emptyList(),
  val searchQuery: String = "",
  val selectedDiscoverCategory: String = "सभी",
  val inboxFilter: InboxFilter = InboxFilter.ALL,
  val profileTab: ProfileTab = ProfileTab.POSTS,
  val activeCommentsPostId: Long? = null,
  val activeComments: List<CommentEntity> = emptyList(),
  val activeModerationPostId: Long? = null,
  val blockedUsers: List<com.example.data.remote.CloudBlockedUser> = emptyList(),
  val isDeletingAccount: Boolean = false,
  val isAgeVerified: Boolean = false,
  val verifiedBirthYear: Int? = null,
  val isVerifyingAge: Boolean = false,
  val ageVerificationError: String? = null,
  val viewerPostId: Long? = null,
  val snackbarMessage: String? = null,
) {
  val unreadNotificationsCount: Int
    get() = notifications.count { !it.isRead }

  val activeCommentsPost: VideoPostEntity?
    get() = activeCommentsPostId?.let { id -> allPosts.firstOrNull { it.id == id } }

  val activeModerationPost: VideoPostEntity?
    get() = activeModerationPostId?.let { id -> allPosts.firstOrNull { it.id == id } }
}

fun formatCompactCount(count: Long): String {
  return when {
    count >= 1_000_000L -> String.format("%.1fM", count / 1_000_000.0).replace(".0M", "M")
    count >= 1_000L -> String.format("%.1fK", count / 1_000.0).replace(".0K", "K")
    else -> count.toString()
  }
}

fun formatRelativeTime(
  timestampMillis: Long,
  language: AppLanguage,
  nowMillis: Long = System.currentTimeMillis(),
): String {
  val diffSec = ((nowMillis - timestampMillis) / 1000L).coerceAtLeast(0L)
  return if (language == AppLanguage.ENGLISH) {
    when {
      diffSec < 60L -> "Just now"
      diffSec < 3600L -> "${diffSec / 60L}m ago"
      diffSec < 86_400L -> "${diffSec / 3600L}h ago"
      else -> "${diffSec / 86_400L}d ago"
    }
  } else {
    when {
      diffSec < 60L -> "अभी"
      diffSec < 3600L -> "${diffSec / 60L} मि॰ पहले"
      diffSec < 86_400L -> "${diffSec / 3600L} घं॰ पहले"
      else -> "${diffSec / 86_400L} दि॰ पहले"
    }
  }
}

// Localize built-in sample content cleanly when user switches to English (user-authored content stays untouched)
fun localizePost(post: VideoPostEntity, language: AppLanguage): VideoPostEntity {
  if (language == AppLanguage.HINDI || post.isOwnPost) return post
  return when (post.creatorHandle) {
    "@aarav_moves" -> post.copy(
      creatorName = "Aarav Mehta",
      caption = "New street dance combo in Mumbai rain and night lights! How was that freeze?",
      hashtags = "#Dance #Mumbai #StreetStyle #Trending",
      soundTitle = "Original Sound · Night Beat (Remix)",
    )
    "@swad_ki_gali" -> post.copy(
      creatorName = "Swad Ki Gali",
      caption = "Old Delhi style sizzling masala chaat and smoky tandoori tikka — ultimate 10 PM craving!",
      hashtags = "#Food #DelhiChaat #StreetFood #Flavor",
      soundTitle = "Spicy Evening · Acoustic Vibes",
    )
    "@kavya_safar" -> post.copy(
      creatorName = "Kavya Safar",
      caption = "Jaipur's Hawa Mahal glowing in golden hour sunset — every window hides a story.",
      hashtags = "#Travel #Jaipur #Rajasthan #Sunset",
      soundTitle = "Saffron Breeze · Lo-Fi Instrument",
    )
    "@tara_unplugged" -> post.copy(
      creatorName = "Tara Unplugged",
      caption = "Warm rooftop lights, acoustic guitar chords, and a brand-new original — stay till the end!",
      hashtags = "#Music #Acoustic #Indie #Evening",
      soundTitle = "Original Sound · Under the Stars",
    )
    "@rahul_beats" -> post.copy(
      creatorName = "Rahul Beats",
      caption = "Late-night coding and synthwave lo-fi drive — put on your headphones and feel it!",
      hashtags = "#Music #LoFi #NightVibe #Tech",
      soundTitle = "Midnight Drive · Synth Mix",
    )
    "@pahadi_diary" -> post.copy(
      creatorName = "Pahadi Diary",
      caption = "Silent Himalayan night under thousands of twinkling stars — a calm escape from city rush.",
      hashtags = "#Travel #Himalayas #Stars #Peace",
      soundTitle = "Mountain Breeze · Ambient Piano",
    )
    else -> post
  }
}

fun localizeNotification(notification: NotificationEntity, language: AppLanguage): NotificationEntity {
  if (language == AppLanguage.HINDI) return notification
  return when (notification.actorHandle) {
    "@aarav_moves" -> notification.copy(
      actorName = "Aarav Mehta",
      message = "liked your profile and latest clip.",
    )
    "@kavya_safar" -> notification.copy(
      actorName = "Kavya Safar",
      message = "commented: \"Let's shoot together on the next trip!\"",
    )
    "@swad_ki_gali" -> notification.copy(
      actorName = "Swad Ki Gali",
      message = "started following you.",
    )
    "@tara_unplugged" -> notification.copy(
      actorName = "Tara Unplugged",
      message = "and 12 others liked your Jhalak.",
    )
    "@pahadi_diary" -> notification.copy(
      actorName = "Pahadi Diary",
      message = "followed you.",
    )
    "@jhalak_app" -> notification.copy(
      actorName = "Jhalak Studio",
      message = "Your new clip is now live on the feed!",
    )
    else -> notification
  }
}

fun localizeComment(comment: CommentEntity, language: AppLanguage): CommentEntity {
  if (language == AppLanguage.HINDI || comment.isOwnComment) return comment
  return when (comment.authorHandle) {
    "@nidhi_s" -> comment.copy(authorName = "Nidhi Sharma", text = "Whoa! That freeze move was unreal 🔥🔥")
    "@kabir_v" -> comment.copy(authorName = "Kabir Verma", text = "Mumbai rain hits completely different bro!")
    "@simran_k" -> comment.copy(authorName = "Simran Kaur", text = "Making a reel on this beat too ✨")
    "@rohit_foodie" -> comment.copy(authorName = "Rohit Gupta", text = "Now I'm starving at midnight watching this 😂")
    "@anjali_j" -> comment.copy(authorName = "Anjali Jain", text = "Please share the exact shop location!")
    "@vikas_travels" -> comment.copy(authorName = "Vikas Joshi", text = "Jaipur looks like pure magic at sunset.")
    "@priya_p" -> comment.copy(authorName = "Priya Patel", text = "Incredible cinematic editing!")
    "@sameer_music" -> comment.copy(authorName = "Sameer Khan", text = "Such a soothing voice — full song when?")
    "@megha_r" -> comment.copy(authorName = "Megha Rai", text = "Fairy lights + guitar = perfect evening ❤️")
    "@dev_codes" -> comment.copy(authorName = "Dev Malik", text = "Perfect vibe for late-night coding!")
    "@ritu_s" -> comment.copy(authorName = "Ritu Singh", text = "Makes me want to pack up for the mountains right now.")
    else -> comment
  }
}

fun localizeProfile(profile: UserProfileEntity?, language: AppLanguage): UserProfileEntity? {
  if (profile == null || language == AppLanguage.HINDI) return profile
  val name = if (profile.displayName == "मेरा स्टूडियो") "My Studio" else profile.displayName
  val bio = if (profile.bio == "क्रिएटर • शॉर्ट वीडियो, यात्रा और संगीत के पल ✨") {
    "Creator • Short videos, travel & music moments ✨"
  } else {
    profile.bio
  }
  return profile.copy(displayName = name, bio = bio)
}
