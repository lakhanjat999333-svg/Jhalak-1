package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    VideoPostEntity::class,
    CommentEntity::class,
    NotificationEntity::class,
    UserProfileEntity::class,
    SearchHistoryEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class JhalakDatabase : RoomDatabase() {
  abstract fun jhalakDao(): JhalakDao

  companion object {
    @Volatile
    private var INSTANCE: JhalakDatabase? = null

    fun getInstance(context: Context): JhalakDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          JhalakDatabase::class.java,
          "jhalak_reels.db",
        )
          .fallbackToDestructiveMigration(true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}

object JhalakSeedData {
  fun createInitialPosts(now: Long = System.currentTimeMillis()): List<VideoPostEntity> = listOf(
    VideoPostEntity(
      creatorName = "आरव मेहता",
      creatorHandle = "@aarav_moves",
      creatorAvatarColorHex = 0xFFFF2D55,
      creatorInitials = "आ",
      isVerified = true,
      isFollowing = true,
      caption = "मुंबई की बारिश और रात की रोशनी में नया स्ट्रीट डांस कॉम्बो! कैसा लगा फ़्रीज़?",
      hashtags = "#डांस #मुंबई #स्ट्रीटस्टाइल #ट्रेंडिंग",
      category = "डांस",
      soundTitle = "मूल ध्वनि · रात की बीट (Remix)",
      artworkKey = "dance",
      durationSeconds = 22,
      likesCount = 14820,
      commentsCount = 3,
      bookmarksCount = 2140,
      sharesCount = 684,
      viewsCount = 182400,
      createdAt = now - 60_000L * 15,
    ),
    VideoPostEntity(
      creatorName = "स्वाद की गली",
      creatorHandle = "@swad_ki_gali",
      creatorAvatarColorHex = 0xFFFFB800,
      creatorInitials = "स्व",
      isVerified = true,
      isFollowing = false,
      caption = "पुरानी दिल्ली स्टाइल गर्मागर्म मसाला चाट और धुआँधार तंदूरी टिक्का — रात 10 बजे का सबसे बड़ा क्रेव!",
      hashtags = "#फ़ूड #दिल्लीचाट #स्ट्रीटफ़ूड #स्वाद",
      category = "फ़ूड",
      soundTitle = "चटपटी शाम · Acoustic Vibes",
      artworkKey = "food",
      durationSeconds = 19,
      likesCount = 28410,
      commentsCount = 2,
      bookmarksCount = 5820,
      sharesCount = 1490,
      viewsCount = 342000,
      createdAt = now - 60_000L * 70,
    ),
    VideoPostEntity(
      creatorName = "काव्या सफ़र",
      creatorHandle = "@kavya_safar",
      creatorAvatarColorHex = 0xFF00E5FF,
      creatorInitials = "का",
      isVerified = true,
      isFollowing = true,
      caption = "जयपुर का हवा महल जब सुनहरी शाम में नहा उठता है — हर झरोखे में एक कहानी छिपी है।",
      hashtags = "#ट्रैवल #जयपुर #राजस्थान #सूर्यास्त",
      category = "ट्रैवल",
      soundTitle = "केसरिया हवा · Lo-Fi Instrument",
      artworkKey = "travel",
      durationSeconds = 25,
      likesCount = 41250,
      commentsCount = 2,
      bookmarksCount = 9130,
      sharesCount = 2850,
      viewsCount = 510900,
      createdAt = now - 60_000L * 190,
    ),
    VideoPostEntity(
      creatorName = "तारा अनप्लग्ड",
      creatorHandle = "@tara_unplugged",
      creatorAvatarColorHex = 0xFF20E399,
      creatorInitials = "ता",
      isVerified = false,
      isFollowing = false,
      caption = "छत की हल्की रोशनी, गिटार के तार और एक नया ओरिजिनल गाना — पूरा सुनने के लिए रुकें!",
      hashtags = "#म्यूज़िक #अकौस्टिक #इंडीज #शाम",
      category = "म्यूज़िक",
      soundTitle = "मूल ध्वनि · तारों के नीचे",
      artworkKey = "music",
      durationSeconds = 30,
      likesCount = 19640,
      commentsCount = 2,
      bookmarksCount = 3420,
      sharesCount = 920,
      viewsCount = 224500,
      createdAt = now - 60_000L * 310,
    ),
    VideoPostEntity(
      creatorName = "राहुल बीट्स",
      creatorHandle = "@rahul_beats",
      creatorAvatarColorHex = 0xFF8B5CF6,
      creatorInitials = "रा",
      isVerified = true,
      isFollowing = false,
      caption = "देर रात कोडिंग और सिंथवेव लो-फ़ाई ड्राइव — हेडफ़ोन लगाकर महसूस करें!",
      hashtags = "#म्यूज़िक #लोफाई #नाइटवाइब #टेक",
      category = "म्यूज़िक",
      soundTitle = "Midnight Drive · Synth Mix",
      artworkKey = "synth",
      durationSeconds = 20,
      likesCount = 9340,
      commentsCount = 1,
      bookmarksCount = 1890,
      sharesCount = 415,
      viewsCount = 112800,
      createdAt = now - 60_000L * 480,
    ),
    VideoPostEntity(
      creatorName = "पहाड़ी डायरी",
      creatorHandle = "@pahadi_diary",
      creatorAvatarColorHex = 0xFF38BDF8,
      creatorInitials = "प",
      isVerified = false,
      isFollowing = true,
      caption = "हिमालय की शांत रात और हज़ारों चमकते तारे — शहर की भागदौड़ से दूर एक झलक।",
      hashtags = "#ट्रैवल #हिमालय #स्टार्स #शांति",
      category = "ट्रैवल",
      soundTitle = "पहाड़ों की हवा · Ambient Piano",
      artworkKey = "stars",
      durationSeconds = 24,
      likesCount = 23180,
      commentsCount = 1,
      bookmarksCount = 4670,
      sharesCount = 1120,
      viewsCount = 298300,
      createdAt = now - 60_000L * 660,
    ),
  )

  fun createInitialProfile(): UserProfileEntity = UserProfileEntity(
    id = 1,
    displayName = "मेरा स्टूडियो",
    handle = "@mera_jhalak",
    bio = "क्रिएटर • शॉर्ट वीडियो, यात्रा और संगीत के पल ✨",
    followersCount = 1280,
    followingBaseCount = 42,
    baseLikesReceived = 3420,
  )

  fun createInitialComments(postIds: List<Long>, now: Long = System.currentTimeMillis()): List<CommentEntity> {
    val result = mutableListOf<CommentEntity>()
    if (postIds.isNotEmpty()) {
      result += CommentEntity(
        postId = postIds[0],
        authorName = "निधि शर्मा",
        authorHandle = "@nidhi_s",
        avatarColorHex = 0xFF00E5FF,
        avatarInitials = "नि",
        text = "वाह! फ़्रीज़ मूव एकदम लाजवाब था 🔥🔥",
        likesCount = 48,
        createdAt = now - 60_000L * 10,
      )
      result += CommentEntity(
        postId = postIds[0],
        authorName = "कबीर वर्मा",
        authorHandle = "@kabir_v",
        avatarColorHex = 0xFFFFB800,
        avatarInitials = "क",
        text = "मुंबई की बारिश का माहौल ही अलग है भाई!",
        likesCount = 21,
        createdAt = now - 60_000L * 8,
      )
      result += CommentEntity(
        postId = postIds[0],
        authorName = "सिमरन कौर",
        authorHandle = "@simran_k",
        avatarColorHex = 0xFF20E399,
        avatarInitials = "सि",
        text = "इस बीट पर मैं भी रील बनाने वाली हूँ ✨",
        likesCount = 14,
        createdAt = now - 60_000L * 4,
      )
    }
    if (postIds.size > 1) {
      result += CommentEntity(
        postId = postIds[1],
        authorName = "रोहित गुप्ता",
        authorHandle = "@rohit_foodie",
        avatarColorHex = 0xFFFF2D55,
        avatarInitials = "रो",
        text = "रात को ये वीडियो देखकर भूख लग गई 😂",
        likesCount = 67,
        createdAt = now - 60_000L * 42,
      )
      result += CommentEntity(
        postId = postIds[1],
        authorName = "अंजलि जैन",
        authorHandle = "@anjali_j",
        avatarColorHex = 0xFF8B5CF6,
        avatarInitials = "अं",
        text = "दुकान की सही लोकेशन बताइए प्लीज़!",
        likesCount = 19,
        createdAt = now - 60_000L * 25,
      )
    }
    if (postIds.size > 2) {
      result += CommentEntity(
        postId = postIds[2],
        authorName = "विकास जोशी",
        authorHandle = "@vikas_travels",
        avatarColorHex = 0xFF38BDF8,
        avatarInitials = "वि",
        text = "सूर्यास्त के समय जयपुर सच में जन्नत लगता है।",
        likesCount = 54,
        createdAt = now - 60_000L * 95,
      )
      result += CommentEntity(
        postId = postIds[2],
        authorName = "प्रिया पटेल",
        authorHandle = "@priya_p",
        avatarColorHex = 0xFFFFB800,
        avatarInitials = "प्रि",
        text = "कमाल की सिनेमैटिक एडिटिंग!",
        likesCount = 29,
        createdAt = now - 60_000L * 60,
      )
    }
    if (postIds.size > 3) {
      result += CommentEntity(
        postId = postIds[3],
        authorName = "समीर खान",
        authorHandle = "@sameer_music",
        avatarColorHex = 0xFF20E399,
        avatarInitials = "स",
        text = "आपकी आवाज़ में बहुत सुकून है, पूरा गाना कब आएगा?",
        likesCount = 82,
        createdAt = now - 60_000L * 150,
      )
      result += CommentEntity(
        postId = postIds[3],
        authorName = "मेघा राय",
        authorHandle = "@megha_r",
        avatarColorHex = 0xFFFF2D55,
        avatarInitials = "मे",
        text = "फ़ेरी लाइट्स + गिटार = परफेक्ट शाम ❤️",
        likesCount = 31,
        createdAt = now - 60_000L * 120,
      )
    }
    if (postIds.size > 4) {
      result += CommentEntity(
        postId = postIds[4],
        authorName = "देव मलिक",
        authorHandle = "@dev_codes",
        avatarColorHex = 0xFF00E5FF,
        avatarInitials = "दे",
        text = "रात की कोडिंग के लिए परफेक्ट वाइब!",
        likesCount = 16,
        createdAt = now - 60_000L * 200,
      )
    }
    if (postIds.size > 5) {
      result += CommentEntity(
        postId = postIds[5],
        authorName = "ऋतु सिंह",
        authorHandle = "@ritu_s",
        avatarColorHex = 0xFF38BDF8,
        avatarInitials = "ऋ",
        text = "ये नज़ारा देखकर तुरंत पहाड़ों पर जाने का मन कर रहा है।",
        likesCount = 44,
        createdAt = now - 60_000L * 320,
      )
    }
    return result
  }

  fun createInitialNotifications(postIds: List<Long>, now: Long = System.currentTimeMillis()): List<NotificationEntity> = listOf(
    NotificationEntity(
      type = "like",
      actorName = "आरव मेहता",
      actorHandle = "@aarav_moves",
      avatarColorHex = 0xFFFF2D55,
      avatarInitials = "आ",
      message = "ने आपकी प्रोफ़ाइल और पोस्ट को पसंद किया।",
      relatedPostId = postIds.getOrNull(0),
      isRead = false,
      createdAt = now - 60_000L * 5,
    ),
    NotificationEntity(
      type = "comment",
      actorName = "काव्या सफ़र",
      actorHandle = "@kavya_safar",
      avatarColorHex = 0xFF00E5FF,
      avatarInitials = "का",
      message = "ने कमेंट किया: \"अगली ट्रिप में साथ बनाते हैं!\"",
      relatedPostId = postIds.getOrNull(2),
      isRead = false,
      createdAt = now - 60_000L * 28,
    ),
    NotificationEntity(
      type = "follow",
      actorName = "स्वाद की गली",
      actorHandle = "@swad_ki_gali",
      avatarColorHex = 0xFFFFB800,
      avatarInitials = "स्व",
      message = "ने आपको फ़ॉलो करना शुरू किया।",
      relatedPostId = postIds.getOrNull(1),
      isRead = false,
      createdAt = now - 60_000L * 90,
    ),
    NotificationEntity(
      type = "like",
      actorName = "तारा अनप्लग्ड",
      actorHandle = "@tara_unplugged",
      avatarColorHex = 0xFF20E399,
      avatarInitials = "ता",
      message = "और 12 अन्य लोगों ने आपकी झलक को लाइक किया।",
      relatedPostId = postIds.getOrNull(3),
      isRead = true,
      createdAt = now - 60_000L * 240,
    ),
    NotificationEntity(
      type = "follow",
      actorName = "पहाड़ी डायरी",
      actorHandle = "@pahadi_diary",
      avatarColorHex = 0xFF38BDF8,
      avatarInitials = "प",
      message = "ने आपको फ़ॉलो किया।",
      relatedPostId = postIds.getOrNull(5),
      isRead = true,
      createdAt = now - 60_000L * 500,
    ),
  )

  val trendingTags = listOf("#डांस", "#दिल्लीचाट", "#जयपुर", "#अकौस्टिक", "#लोफाई", "#हिमालय")
}
