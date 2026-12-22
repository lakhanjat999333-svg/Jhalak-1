package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.NotificationEntity
import com.example.model.InboxFilter
import com.example.model.formatRelativeTime
import com.example.model.localizeNotification
import com.example.ui.components.CreatorAvatarCircle
import com.example.ui.components.LanguageToggleChip
import com.example.ui.util.LocalAppLanguage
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
fun InboxScreen(
  notifications: List<NotificationEntity>,
  filter: InboxFilter,
  onSelectFilter: (InboxFilter) -> Unit,
  onMarkAllRead: () -> Unit,
  onNotificationClick: (NotificationEntity) -> Unit,
  onToggleLanguage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val language = LocalAppLanguage.current
  val filtered = remember(notifications, filter, language) {
    when (filter) {
      InboxFilter.ALL -> notifications
      InboxFilter.LIKE -> notifications.filter { it.type == "like" }
      InboxFilter.COMMENT -> notifications.filter { it.type == "comment" }
      InboxFilter.FOLLOW -> notifications.filter { it.type == "follow" }
    }.map { localizeNotification(it, language) }
  }
  val hasUnread = notifications.any { !it.isRead }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBlack)
      .windowInsetsPadding(WindowInsets.statusBars),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
    ) {
      Text(
        text = stringResource(R.string.inbox_title),
        style = MaterialTheme.typography.headlineMedium,
        color = PureWhite,
        modifier = Modifier.weight(1f),
      )
      LanguageToggleChip(
        language = language,
        onToggle = onToggleLanguage,
      )
    }
    if (hasUnread) {
      Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      ) {
        TextButton(
          onClick = onMarkAllRead,
          modifier = Modifier.testTag("inbox_mark_all_read"),
        ) {
          Icon(
            imageVector = Icons.Filled.DoneAll,
            contentDescription = null,
            tint = VividCyan,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.inbox_mark_all_read),
            color = VividCyan,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val itemsList = listOf(
        InboxFilter.ALL to R.string.inbox_filter_all,
        InboxFilter.LIKE to R.string.inbox_filter_likes,
        InboxFilter.COMMENT to R.string.inbox_filter_comments,
        InboxFilter.FOLLOW to R.string.inbox_filter_follows,
      )
      items(itemsList) { (type, labelRes) ->
        val selected = filter == type
        FilterChip(
          selected = selected,
          onClick = { onSelectFilter(type) },
          label = { Text(text = stringResource(labelRes), style = MaterialTheme.typography.labelLarge) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ElectricCoral,
            selectedLabelColor = PureWhite,
            containerColor = ElevatedSlate,
            labelColor = CoolSilver,
          ),
          border = null,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.height(40.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(4.dp))
    HorizontalDivider(color = GlassBorder)

    if (filtered.isEmpty()) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.NotificationsNone,
          contentDescription = null,
          tint = MutedAsh,
          modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = stringResource(R.string.inbox_empty),
          style = MaterialTheme.typography.titleLarge,
          color = PureWhite,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.inbox_empty_hint),
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSilver,
          textAlign = TextAlign.Center,
        )
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        items(filtered, key = { it.id }) { notification ->
          NotificationRow(
            notification = notification,
            onClick = { onNotificationClick(notification) },
          )
        }
      }
    }
  }
}

@Composable
private fun NotificationRow(
  notification: NotificationEntity,
  onClick: () -> Unit,
) {
  val (badgeIcon, badgeColor) = when (notification.type) {
    "like" -> Icons.Filled.Favorite to ElectricCoral
    "comment" -> Icons.Filled.ChatBubble to VividCyan
    else -> Icons.Filled.PersonAdd to MintEmerald
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .background(if (!notification.isRead) ElevatedSlate.copy(alpha = 0.55f) else ObsidianBlack)
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag("notification_row_${notification.id}"),
  ) {
    Box(modifier = Modifier.size(50.dp)) {
      CreatorAvatarCircle(
        initials = notification.avatarInitials,
        colorHex = notification.avatarColorHex,
        size = 46.dp,
        showBorder = false,
        modifier = Modifier.align(Alignment.CenterStart),
      )
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(20.dp)
          .align(Alignment.BottomEnd)
          .clip(CircleShape)
          .background(badgeColor),
      ) {
        Icon(
          imageVector = badgeIcon,
          contentDescription = null,
          tint = PureWhite,
          modifier = Modifier.size(11.dp),
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = buildAnnotatedString {
          withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = PureWhite)) {
            append(notification.actorName)
          }
          append(" ")
          withStyle(SpanStyle(color = CoolSilver)) {
            append(notification.message)
          }
        },
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = formatRelativeTime(notification.createdAt, LocalAppLanguage.current),
        style = MaterialTheme.typography.bodySmall,
        color = MutedAsh,
      )
    }

    if (!notification.isRead) {
      Spacer(modifier = Modifier.width(8.dp))
      Box(
        modifier = Modifier
          .size(9.dp)
          .clip(CircleShape)
          .background(ElectricCoral),
      )
    }
  }
}
