package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CommentEntity
import com.example.model.formatRelativeTime
import com.example.model.localizeComment
import com.example.ui.util.LocalAppLanguage
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
  commentsCount: Int,
  comments: List<CommentEntity>,
  onDismiss: () -> Unit,
  onSubmitComment: (String) -> Unit,
  onToggleCommentLike: (CommentEntity) -> Unit,
  onDeleteComment: (CommentEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var draft by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CharcoalSurface,
    contentColor = PureWhite,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .height(480.dp)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .imePadding(),
    ) {
      // Sheet header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 20.dp, end = 8.dp, bottom = 8.dp),
      ) {
        Text(
          text = stringResource(R.string.comments_title, commentsCount),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("comments_close_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(R.string.back),
            tint = CoolSilver,
          )
        }
      }

      HorizontalDivider(color = GlassBorder)

      // Comments list
      if (comments.isEmpty()) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.ChatBubbleOutline,
            contentDescription = null,
            tint = MutedAsh,
            modifier = Modifier.size(44.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = stringResource(R.string.comments_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = CoolSilver,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          items(comments, key = { it.id }) { comment ->
            CommentRow(
              comment = comment,
              onToggleLike = { onToggleCommentLike(comment) },
              onDelete = { onDeleteComment(comment) },
            )
          }
        }
      }

      HorizontalDivider(color = GlassBorder)

      // Input bar
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .background(CharcoalSurface)
          .padding(horizontal = 14.dp, vertical = 10.dp),
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = {
            Text(
              text = stringResource(R.string.comment_hint),
              color = MutedAsh,
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCoral,
            unfocusedBorderColor = GlassBorder,
            focusedContainerColor = ElevatedSlate,
            unfocusedContainerColor = ElevatedSlate,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            cursorColor = ElectricCoral,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("comment_input_field"),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          color = if (draft.isNotBlank()) ElectricCoral else ElevatedSlate,
          shape = CircleShape,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = draft.isNotBlank()) {
              onSubmitComment(draft)
              draft = ""
            }
            .testTag("comment_send_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = stringResource(R.string.comment_send),
              tint = if (draft.isNotBlank()) PureWhite else MutedAsh,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CommentRow(
  comment: CommentEntity,
  onToggleLike: () -> Unit,
  onDelete: () -> Unit,
) {
  val language = LocalAppLanguage.current
  val displayComment = localizeComment(comment, language)
  Row(
    verticalAlignment = Alignment.Top,
    modifier = Modifier.fillMaxWidth(),
  ) {
    CreatorAvatarCircle(
      initials = displayComment.avatarInitials,
      colorHex = displayComment.avatarColorHex,
      size = 36.dp,
      showBorder = false,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = displayComment.authorName,
          style = MaterialTheme.typography.labelLarge,
          color = CoolSilver,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = formatRelativeTime(displayComment.createdAt, language),
          style = MaterialTheme.typography.bodySmall,
          color = MutedAsh,
        )
      }
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = displayComment.text,
        style = MaterialTheme.typography.bodyLarge,
        color = PureWhite,
      )
      if (comment.isOwnComment) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onDelete)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = stringResource(R.string.comment_delete),
            tint = MutedAsh,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.comment_delete),
            style = MaterialTheme.typography.bodySmall,
            color = MutedAsh,
          )
        }
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconButton(
        onClick = onToggleLike,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = stringResource(R.string.action_like),
          tint = if (comment.isLiked) ElectricCoral else CoolSilver,
          modifier = Modifier.size(18.dp),
        )
      }
      if (comment.likesCount > 0) {
        Text(
          text = comment.likesCount.toString(),
          style = MaterialTheme.typography.bodySmall,
          color = CoolSilver,
        )
      }
    }
  }
}
