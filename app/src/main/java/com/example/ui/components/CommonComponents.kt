package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.JhalakTab
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VividCyan

@Composable
fun CreatorAvatarCircle(
  initials: String,
  colorHex: Long,
  size: Dp = 44.dp,
  showBorder: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val baseColor = Color(colorHex)
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(
        Brush.linearGradient(
          colors = listOf(baseColor, baseColor.copy(alpha = 0.65f))
        )
      )
      .then(
        if (showBorder) Modifier.border(1.5.dp, PureWhite, CircleShape) else Modifier
      ),
  ) {
    Text(
      text = initials,
      color = PureWhite,
      fontWeight = FontWeight.Bold,
      fontSize = (size.value * 0.42f).sp,
      maxLines = 1,
    )
  }
}

@Composable
fun SpinningVinylDisc(
  isSpinning: Boolean,
  accentColorHex: Long,
  modifier: Modifier = Modifier,
) {
  val rotation =
    if (isSpinning) {
      val infinite = rememberInfiniteTransition(label = "vinyl")
      val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 4800, easing = LinearEasing)
        ),
        label = "vinyl_angle",
      )
      angle
    } else {
      0f
    }

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(44.dp)
      .rotate(rotation)
      .clip(CircleShape)
      .background(
        Brush.sweepGradient(
          colors = listOf(
            Color(0xFF141418),
            Color(0xFF33333D),
            Color(0xFF141418),
            Color(0xFF33333D),
            Color(0xFF141418),
          )
        )
      )
      .border(1.dp, Color(0xFF454552), CircleShape),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(20.dp)
        .clip(CircleShape)
        .background(Color(accentColorHex)),
    ) {
      Icon(
        imageVector = Icons.Filled.MusicNote,
        contentDescription = null,
        tint = PureWhite,
        modifier = Modifier.size(12.dp),
      )
    }
  }
}

@Composable
fun NeonCreateButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .height(48.dp)
      .width(60.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag("nav_create_button"),
  ) {
    Box(
      modifier = Modifier
        .height(30.dp)
        .width(46.dp)
        .offset(x = (-3.5).dp)
        .clip(RoundedCornerShape(9.dp))
        .background(VividCyan),
    )
    Box(
      modifier = Modifier
        .height(30.dp)
        .width(46.dp)
        .offset(x = 3.5.dp)
        .clip(RoundedCornerShape(9.dp))
        .background(ElectricCoral),
    )
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .height(30.dp)
        .width(44.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(PureWhite),
    ) {
      Icon(
        imageVector = Icons.Filled.Add,
        contentDescription = stringResource(R.string.nav_create),
        tint = ObsidianBlack,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
fun JhalakBottomNavBar(
  currentTab: JhalakTab,
  unreadCount: Int,
  isTransparent: Boolean,
  onSelectTab: (JhalakTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg = if (isTransparent) ObsidianBlack.copy(alpha = 0.88f) else CharcoalSurface
  Surface(
    color = bg,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)) {
      Box(modifier = Modifier.fillMaxWidth().height(0.75.dp).background(GlassBorder.copy(alpha = 0.55f)))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(60.dp)
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NavBarItem(
          label = stringResource(R.string.nav_home),
          selected = currentTab == JhalakTab.HOME,
          selectedIcon = Icons.Filled.Home,
          unselectedIcon = Icons.Outlined.Home,
          badgeCount = 0,
          testTag = "nav_home_tab",
          onClick = { onSelectTab(JhalakTab.HOME) },
          modifier = Modifier.weight(1f),
        )
        NavBarItem(
          label = stringResource(R.string.nav_discover),
          selected = currentTab == JhalakTab.DISCOVER,
          selectedIcon = Icons.Filled.Explore,
          unselectedIcon = Icons.Outlined.Explore,
          badgeCount = 0,
          testTag = "nav_discover_tab",
          onClick = { onSelectTab(JhalakTab.DISCOVER) },
          modifier = Modifier.weight(1f),
        )
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.weight(1f),
        ) {
          NeonCreateButton(onClick = { onSelectTab(JhalakTab.CREATE) })
        }
        NavBarItem(
          label = stringResource(R.string.nav_inbox),
          selected = currentTab == JhalakTab.INBOX,
          selectedIcon = Icons.Filled.Notifications,
          unselectedIcon = Icons.Outlined.Notifications,
          badgeCount = unreadCount,
          testTag = "nav_inbox_tab",
          onClick = { onSelectTab(JhalakTab.INBOX) },
          modifier = Modifier.weight(1f),
        )
        NavBarItem(
          label = stringResource(R.string.nav_profile),
          selected = currentTab == JhalakTab.PROFILE,
          selectedIcon = Icons.Filled.Person,
          unselectedIcon = Icons.Outlined.Person,
          badgeCount = 0,
          testTag = "nav_profile_tab",
          onClick = { onSelectTab(JhalakTab.PROFILE) },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun NavBarItem(
  label: String,
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  badgeCount: Int,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tint = if (selected) PureWhite else CoolSilver
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier
      .height(52.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.TopEnd) {
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(24.dp),
      )
      if (badgeCount > 0) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .offset(x = 6.dp, y = (-3).dp)
            .size(16.dp)
            .clip(CircleShape)
            .background(ElectricCoral),
        ) {
          Text(
            text = if (badgeCount > 9) "9+" else badgeCount.toString(),
            color = PureWhite,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      color = tint,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun JhalakSideNavRail(
  currentTab: JhalakTab,
  unreadCount: Int,
  onSelectTab: (JhalakTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = CharcoalSurface,
    modifier = modifier.fillMaxHeight().width(86.dp),
  ) {
    Row(modifier = Modifier.fillMaxHeight()) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .padding(vertical = 16.dp),
      ) {
        Text(
          text = stringResource(R.string.app_name),
          color = ElectricCoral,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(24.dp))
        NavBarItem(
          label = stringResource(R.string.nav_home),
          selected = currentTab == JhalakTab.HOME,
          selectedIcon = Icons.Filled.Home,
          unselectedIcon = Icons.Outlined.Home,
          badgeCount = 0,
          testTag = "rail_home_tab",
          onClick = { onSelectTab(JhalakTab.HOME) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        NavBarItem(
          label = stringResource(R.string.nav_discover),
          selected = currentTab == JhalakTab.DISCOVER,
          selectedIcon = Icons.Filled.Explore,
          unselectedIcon = Icons.Outlined.Explore,
          badgeCount = 0,
          testTag = "rail_discover_tab",
          onClick = { onSelectTab(JhalakTab.DISCOVER) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        NeonCreateButton(onClick = { onSelectTab(JhalakTab.CREATE) })
        Spacer(modifier = Modifier.height(14.dp))
        NavBarItem(
          label = stringResource(R.string.nav_inbox),
          selected = currentTab == JhalakTab.INBOX,
          selectedIcon = Icons.Filled.Notifications,
          unselectedIcon = Icons.Outlined.Notifications,
          badgeCount = unreadCount,
          testTag = "rail_inbox_tab",
          onClick = { onSelectTab(JhalakTab.INBOX) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        NavBarItem(
          label = stringResource(R.string.nav_profile),
          selected = currentTab == JhalakTab.PROFILE,
          selectedIcon = Icons.Filled.Person,
          unselectedIcon = Icons.Outlined.Person,
          badgeCount = 0,
          testTag = "rail_profile_tab",
          onClick = { onSelectTab(JhalakTab.PROFILE) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        )
      }
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(ElevatedSlate))
    }
  }
}

@Composable
fun LanguageToggleChip(
  language: AppLanguage,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = CharcoalSurface,
    shape = RoundedCornerShape(20.dp),
    modifier = modifier
      .height(48.dp)
      .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onToggle)
      .testTag("language_toggle_chip"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
      val hiSelected = language == AppLanguage.HINDI
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .height(34.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(if (hiSelected) ElectricCoral else Color.Transparent)
          .padding(horizontal = 10.dp),
      ) {
        Text(
          text = stringResource(R.string.lang_hindi),
          color = if (hiSelected) PureWhite else CoolSilver,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .height(34.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(if (!hiSelected) VividCyan else Color.Transparent)
          .padding(horizontal = 10.dp),
      ) {
        Text(
          text = stringResource(R.string.lang_english),
          color = if (!hiSelected) ObsidianBlack else CoolSilver,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun JhalakVideoWatermark(
  creatorHandle: String,
  compact: Boolean = false,
  isPulsing: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val alphaValue =
    if (isPulsing) {
      val infinite = rememberInfiniteTransition(label = "watermark_pulse")
      val anim by infinite.animateFloat(
        initialValue = 0.78f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 2800, easing = LinearEasing),
          repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "wm_alpha",
      )
      anim
    } else {
      0.88f
    }

  val iconSize = if (compact) 15.dp else 22.dp
  val horizontalPad = if (compact) 6.dp else 9.dp
  val verticalPad = if (compact) 4.dp else 6.dp
  val wordmarkShadow = Shadow(
    color = Color.Black.copy(alpha = 0.75f),
    offset = Offset(0f, 1.5f),
    blurRadius = 6f,
  )

  Column(
    horizontalAlignment = Alignment.Start,
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(Color.Black.copy(alpha = 0.28f * alphaValue))
      .border(0.75.dp, PureWhite.copy(alpha = 0.16f * alphaValue), RoundedCornerShape(12.dp))
      .padding(horizontal = horizontalPad, vertical = verticalPad)
      .testTag("jhalak_video_watermark"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.jhalak_app_icon),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(iconSize)
          .clip(RoundedCornerShape(if (compact) 4.dp else 6.dp))
          .border(0.6.dp, VividCyan.copy(alpha = 0.55f), RoundedCornerShape(if (compact) 4.dp else 6.dp)),
      )
      Box {
        Text(
          text = stringResource(R.string.app_name),
          color = ElectricCoral.copy(alpha = 0.75f * alphaValue),
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (compact) 10.sp else 14.sp,
          maxLines = 1,
          modifier = Modifier.offset(x = 1.dp, y = 0.5.dp),
        )
        Text(
          text = stringResource(R.string.app_name),
          color = VividCyan.copy(alpha = 0.75f * alphaValue),
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (compact) 10.sp else 14.sp,
          maxLines = 1,
          modifier = Modifier.offset(x = (-1).dp, y = (-0.5).dp),
        )
        Text(
          text = stringResource(R.string.app_name),
          color = PureWhite.copy(alpha = alphaValue),
          style = MaterialTheme.typography.labelLarge.copy(shadow = wordmarkShadow),
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (compact) 10.sp else 14.sp,
          maxLines = 1,
        )
      }
    }
    if (!compact && creatorHandle.isNotBlank()) {
      Text(
        text = creatorHandle,
        color = PureWhite.copy(alpha = 0.86f * alphaValue),
        style = MaterialTheme.typography.labelSmall.copy(shadow = wordmarkShadow),
        fontSize = 10.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 1.dp, start = 1.dp),
      )
    }
  }
}
