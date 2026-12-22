package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VideoPostEntity
import com.example.model.JhalakCatalog
import com.example.ui.components.JhalakVideoWatermark
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.ReelMediaBackground
import com.example.ui.util.LocalAppLanguage
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VividCyan

@Composable
fun CreatePostScreen(
  onPublish: (
    caption: String,
    hashtags: String,
    category: String,
    soundTitle: String,
    artworkKey: String,
    mediaUri: String?,
    isVideoUri: Boolean,
  ) -> Unit,
  onShowError: (String) -> Unit,
  onToggleLanguage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val language = LocalAppLanguage.current
  val scrollState = rememberScrollState()

  var caption by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(JhalakCatalog.createCategories.first()) }
  var selectedSound by remember { mutableStateOf(JhalakCatalog.sounds.first()) }
  var selectedBackdropKey by remember { mutableStateOf(JhalakCatalog.backdrops.first().key) }
  val quickTags = remember(language) { JhalakCatalog.quickHashtags(language) }
  var selectedTags by remember(language) { mutableStateOf(setOf(quickTags.first())) }
  var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
  var selectedIsVideo by remember { mutableStateOf(false) }

  val emptyCaptionError = stringResource(R.string.create_error_empty_caption)
  val previewName = stringResource(R.string.create_preview_name)
  val previewCaptionPlaceholder = stringResource(R.string.create_preview_caption)

  // Zero-permission Android Photo Picker (Google Play compliant)
  val mediaPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri ->
      if (uri != null) {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        selectedMediaUri = uri
        selectedIsVideo = mime.startsWith("video/")
      }
    },
  )

  val previewPost = remember(
    selectedBackdropKey,
    selectedMediaUri,
    selectedIsVideo,
    caption,
    selectedSound,
    language,
    previewName,
    previewCaptionPlaceholder,
  ) {
    VideoPostEntity(
      id = -1L,
      creatorName = previewName,
      creatorHandle = "@mera_jhalak",
      creatorAvatarColorHex = 0xFFFF2D55,
      creatorInitials = if (language.code == "en") "M" else "मैं",
      caption = caption.ifBlank { previewCaptionPlaceholder },
      hashtags = selectedTags.joinToString(" "),
      category = selectedCategory,
      soundTitle = selectedSound.label(language),
      artworkKey = selectedBackdropKey,
      mediaUri = selectedMediaUri?.toString(),
      isVideoUri = selectedIsVideo,
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBlack)
      .windowInsetsPadding(WindowInsets.statusBars)
      .imePadding(),
  ) {
    // Header
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
    ) {
      Text(
        text = stringResource(R.string.create_title),
        style = MaterialTheme.typography.headlineMedium,
        color = PureWhite,
        modifier = Modifier.weight(1f),
      )
      LanguageToggleChip(
        language = language,
        onToggle = onToggleLanguage,
      )
      Spacer(modifier = Modifier.width(4.dp))
      TextButton(
        onClick = {
          caption = ""
          selectedCategory = JhalakCatalog.createCategories.first()
          selectedSound = JhalakCatalog.sounds.first()
          selectedBackdropKey = JhalakCatalog.backdrops.first().key
          selectedTags = setOf(quickTags.first())
          selectedMediaUri = null
          selectedIsVideo = false
        },
        modifier = Modifier.testTag("create_reset_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = null,
          tint = CoolSilver,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.create_reset),
          color = CoolSilver,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Live Preview + Media Picker row
      Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .width(124.dp)
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, VividCyan.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
        ) {
          ReelMediaBackground(
            post = previewPost,
            isActive = false,
            isPaused = true,
            isMuted = true,
            animateMotion = !selectedIsVideo,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                )
              ),
          )
          JhalakVideoWatermark(
            creatorHandle = previewPost.creatorHandle,
            compact = true,
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(6.dp),
          )
          Text(
            text = previewPost.caption,
            color = PureWhite,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(8.dp),
          )
        }

        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = CharcoalSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = if (selectedMediaUri != null) MintEmerald else GlassBorder,
                shape = RoundedCornerShape(18.dp),
              )
              .clip(RoundedCornerShape(18.dp))
              .clickable {
                mediaPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
              }
              .testTag("create_pick_media_button"),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(16.dp),
            ) {
              Icon(
                imageVector = if (selectedMediaUri != null) Icons.Filled.CheckCircle else Icons.Filled.AddPhotoAlternate,
                contentDescription = null,
                tint = if (selectedMediaUri != null) MintEmerald else VividCyan,
                modifier = Modifier.size(32.dp),
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = stringResource(
                  if (selectedMediaUri != null) R.string.create_media_selected else R.string.create_pick_media
                ),
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.create_pick_media_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = CoolSilver,
              )
            }
          }
        }
      }

      // Studio backdrop picker (when creating without gallery media)
      if (selectedMediaUri == null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.create_studio_backdrop),
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
          )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
          ) {
            items(JhalakCatalog.backdrops, key = { it.key }) { backdrop ->
              val isSelected = selectedBackdropKey == backdrop.key
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .width(80.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { selectedBackdropKey = backdrop.key },
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                      width = if (isSelected) 2.5.dp else 1.dp,
                      color = if (isSelected) ElectricCoral else GlassBorder,
                      shape = RoundedCornerShape(14.dp),
                    ),
                ) {
                  ReelMediaBackground(
                    post = previewPost.copy(artworkKey = backdrop.key, mediaUri = null, isVideoUri = false),
                    isActive = false,
                    isPaused = true,
                    isMuted = true,
                    animateMotion = false,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = backdrop.label(language),
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isSelected) PureWhite else CoolSilver,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Caption field
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.create_caption_label),
          style = MaterialTheme.typography.titleMedium,
          color = PureWhite,
        )
        OutlinedTextField(
          value = caption,
          onValueChange = { if (it.length <= 180) caption = it },
          placeholder = {
            Text(
              text = stringResource(R.string.create_caption_hint),
              color = MutedAsh,
            )
          },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCoral,
            unfocusedBorderColor = GlassBorder,
            focusedContainerColor = CharcoalSurface,
            unfocusedContainerColor = CharcoalSurface,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            cursorColor = ElectricCoral,
          ),
          modifier = Modifier.fillMaxWidth().testTag("create_caption_field"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(quickTags) { tag ->
            val active = selectedTags.contains(tag)
            FilterChip(
              selected = active,
              onClick = {
                selectedTags = if (active) selectedTags - tag else selectedTags + tag
              },
              label = { Text(text = tag, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = VividCyan.copy(alpha = 0.22f),
                selectedLabelColor = VividCyan,
                containerColor = ElevatedSlate,
                labelColor = CoolSilver,
              ),
              border = null,
              shape = RoundedCornerShape(16.dp),
            )
          }
        }
      }

      // Category selection
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.create_category_label),
          style = MaterialTheme.typography.titleMedium,
          color = PureWhite,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(JhalakCatalog.createCategories) { cat ->
            val active = selectedCategory == cat
            FilterChip(
              selected = active,
              onClick = { selectedCategory = cat },
              label = {
                Text(
                  text = JhalakCatalog.categoryLabel(cat, language),
                  style = MaterialTheme.typography.labelLarge,
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ElectricCoral,
                selectedLabelColor = PureWhite,
                containerColor = ElevatedSlate,
                labelColor = CoolSilver,
              ),
              border = null,
              shape = RoundedCornerShape(18.dp),
            )
          }
        }
      }

      // Sound selection
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.create_sound_label),
          style = MaterialTheme.typography.titleMedium,
          color = PureWhite,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(JhalakCatalog.sounds, key = { it.id }) { sound ->
            val active = selectedSound.id == sound.id
            Surface(
              color = if (active) ElectricCoral.copy(alpha = 0.18f) else CharcoalSurface,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .border(
                  width = if (active) 1.5.dp else 1.dp,
                  color = if (active) ElectricCoral else GlassBorder,
                  shape = RoundedCornerShape(16.dp),
                )
                .clip(RoundedCornerShape(16.dp))
                .clickable { selectedSound = sound },
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.MusicNote,
                  contentDescription = null,
                  tint = if (active) ElectricCoral else VividCyan,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = sound.label(language),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = sound.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSilver,
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }

    // Sticky Publish CTA
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(ObsidianBlack)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Button(
        onClick = {
          if (caption.isBlank()) {
            onShowError(emptyCaptionError)
          } else {
            onPublish(
              caption.trim(),
              selectedTags.joinToString(" "),
              selectedCategory,
              selectedSound.label(language),
              selectedBackdropKey,
              selectedMediaUri?.toString(),
              selectedIsVideo,
            )
            caption = ""
            selectedMediaUri = null
            selectedIsVideo = false
          }
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = ElectricCoral,
          contentColor = PureWhite,
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("create_publish_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Publish,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.create_publish),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
