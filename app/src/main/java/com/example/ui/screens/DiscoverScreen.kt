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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.VideoPostEntity
import com.example.model.JhalakCatalog
import com.example.model.formatCompactCount
import com.example.model.localizePost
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
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VividCyan

@Composable
fun DiscoverScreen(
  posts: List<VideoPostEntity>,
  searchQuery: String,
  selectedCategory: String,
  searchHistory: List<SearchHistoryEntity>,
  onSearchQueryChange: (String) -> Unit,
  onCommitSearch: (String) -> Unit,
  onRemoveSearchHistory: (String) -> Unit,
  onClearSearchHistory: () -> Unit,
  onSelectCategory: (String) -> Unit,
  onOpenPost: (Long) -> Unit,
  onToggleLanguage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val language = LocalAppLanguage.current
  val trendingTags = remember(language) { JhalakCatalog.trendingTags(language) }

  val filteredPosts = remember(posts, searchQuery, selectedCategory, language) {
    val q = searchQuery.trim().lowercase()
    posts.map { it to localizePost(it, language) }.filter { (raw, disp) ->
      val catMatch = selectedCategory == "सभी" || raw.category == selectedCategory
      val queryMatch =
        q.isEmpty() ||
          raw.caption.lowercase().contains(q) ||
          disp.caption.lowercase().contains(q) ||
          raw.hashtags.lowercase().contains(q) ||
          disp.hashtags.lowercase().contains(q) ||
          raw.creatorName.lowercase().contains(q) ||
          disp.creatorName.lowercase().contains(q) ||
          raw.creatorHandle.lowercase().contains(q) ||
          raw.soundTitle.lowercase().contains(q) ||
          disp.soundTitle.lowercase().contains(q) ||
          raw.category.lowercase().contains(q) ||
          JhalakCatalog.categoryLabel(raw.category, language).lowercase().contains(q)
      catMatch && queryMatch
    }.map { it.second }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBlack)
      .windowInsetsPadding(WindowInsets.statusBars),
  ) {
    // Search Bar Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = stringResource(R.string.nav_discover),
          style = MaterialTheme.typography.headlineMedium,
          color = PureWhite,
          modifier = Modifier.weight(1f),
        )
        LanguageToggleChip(
          language = language,
          onToggle = onToggleLanguage,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
          Text(
            text = stringResource(R.string.discover_search_hint),
            color = MutedAsh,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = CoolSilver,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier = Modifier.testTag("discover_clear_search"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.discover_clear_all),
                tint = CoolSilver,
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
          onSearch = {
            onCommitSearch(searchQuery)
            focusManager.clearFocus()
          }
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = VividCyan,
          unfocusedBorderColor = GlassBorder,
          focusedContainerColor = CharcoalSurface,
          unfocusedContainerColor = CharcoalSurface,
          focusedTextColor = PureWhite,
          unfocusedTextColor = PureWhite,
          cursorColor = VividCyan,
        ),
        modifier = Modifier.fillMaxWidth().testTag("discover_search_field"),
      )
    }

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 158.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f).fillMaxWidth(),
    ) {
      // Category filter row
      item(span = { GridItemSpan(maxLineSpan) }) {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(JhalakCatalog.categories) { category ->
            val isSelected = selectedCategory == category
            FilterChip(
              selected = isSelected,
              onClick = { onSelectCategory(category) },
              label = {
                Text(
                  text = JhalakCatalog.categoryLabel(category, language),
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
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.height(40.dp),
            )
          }
        }
      }

      // Recent search history
      if (searchHistory.isNotEmpty() && searchQuery.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = stringResource(R.string.discover_recent_searches),
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                modifier = Modifier.weight(1f),
              )
              TextButton(onClick = onClearSearchHistory) {
                Text(
                  text = stringResource(R.string.discover_clear_all),
                  color = CoolSilver,
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(searchHistory, key = { it.query }) { entry ->
                Surface(
                  color = CharcoalSurface,
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier
                    .height(40.dp)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onCommitSearch(entry.query) },
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp),
                  ) {
                    Text(
                      text = entry.query,
                      color = PureWhite,
                      style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                      contentAlignment = Alignment.Center,
                      modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onRemoveSearchHistory(entry.query) },
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.comment_delete),
                        tint = MutedAsh,
                        modifier = Modifier.size(14.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Trending Hashtags Strip
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocalFireDepartment,
              contentDescription = null,
              tint = SaffronGold,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = stringResource(R.string.discover_trending_now),
              style = MaterialTheme.typography.titleMedium,
              color = PureWhite,
            )
          }
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(trendingTags) { tag ->
              Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .height(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onCommitSearch(tag) }
                  .testTag("trending_tag_$tag"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 14.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Tag,
                    contentDescription = null,
                    tint = VividCyan,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = tag.removePrefix("#"),
                    color = PureWhite,
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
              }
            }
          }
        }
      }

      // Grid results or empty state
      if (filteredPosts.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp, horizontal = 24.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.SearchOff,
              contentDescription = null,
              tint = MutedAsh,
              modifier = Modifier.size(52.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = stringResource(R.string.discover_no_results),
              style = MaterialTheme.typography.titleLarge,
              color = PureWhite,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.discover_no_results_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = CoolSilver,
            )
          }
        }
      } else {
        items(filteredPosts, key = { it.id }) { post ->
          DiscoverReelCard(
            post = post,
            onClick = { onOpenPost(post.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun DiscoverReelCard(
  post: VideoPostEntity,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(0.72f)
      .clip(RoundedCornerShape(18.dp))
      .border(0.75.dp, GlassBorder, RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("discover_card_${post.id}"),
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
            colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.85f))
          )
        ),
    )

    // Top-left category pill
    Surface(
      color = Color.Black.copy(alpha = 0.56f),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(8.dp),
    ) {
      Text(
        text = JhalakCatalog.categoryLabel(post.category, LocalAppLanguage.current),
        color = PureWhite,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }

    // Bottom info
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(10.dp),
    ) {
      Text(
        text = post.caption,
        color = PureWhite,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = post.creatorHandle,
          color = VividCyan,
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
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
