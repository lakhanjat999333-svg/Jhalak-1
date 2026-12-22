package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.LanguageToggleChip
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VividCyan
import java.util.Calendar

private val MONTHS_EN = listOf(
  "Jan", "Feb", "Mar", "Apr", "May", "Jun",
  "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private val MONTHS_HI = listOf(
  "जन॰", "फ़र॰", "मार्च", "अप्रै॰", "मई", "जून",
  "जुला॰", "अग॰", "सित॰", "अक्टू॰", "नव॰", "दिस॰",
)

@Composable
fun AgeVerificationScreen(
  language: AppLanguage,
  isVerifying: Boolean,
  errorMessage: String?,
  onToggleLanguage: () -> Unit,
  onClearError: () -> Unit,
  onSubmitDob: (year: Int?, month: Int?, day: Int?) -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // Neutral age gate: all fields start strictly blank/unselected (no pre-filled valid age)
  var selectedDay by rememberSaveable { mutableStateOf<Int?>(null) }
  var selectedMonth by rememberSaveable { mutableStateOf<Int?>(null) }
  var selectedYear by rememberSaveable { mutableStateOf<Int?>(null) }

  val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
  val days = remember { (1..31).toList() }
  val months = remember { (1..12).toList() }
  val years = remember(currentYear) { (currentYear downTo 1900).toList() }
  val monthLabels = if (language == AppLanguage.ENGLISH) MONTHS_EN else MONTHS_HI

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(ObsidianBlack, CharcoalSurface, ObsidianBlack)
        )
      )
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    // Subtle decorative ambient glows matching AuthScreen
    Box(
      modifier = Modifier
        .size(260.dp)
        .align(Alignment.TopEnd)
        .background(
          Brush.radialGradient(
            colors = listOf(VividCyan.copy(alpha = 0.20f), ObsidianBlack.copy(alpha = 0f))
          )
        ),
    )
    Box(
      modifier = Modifier
        .size(260.dp)
        .align(Alignment.BottomStart)
        .background(
          Brush.radialGradient(
            colors = listOf(ElectricCoral.copy(alpha = 0.18f), ObsidianBlack.copy(alpha = 0f))
          )
        ),
    )

    // Top bar with language switcher
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      LanguageToggleChip(
        language = language,
        onToggle = onToggleLanguage,
        modifier = Modifier.align(Alignment.CenterEnd),
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .align(Alignment.Center)
        .verticalScroll(rememberScrollState())
        .widthIn(max = 440.dp)
        .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
      Box(contentAlignment = Alignment.BottomEnd) {
        Image(
          painter = painterResource(R.drawable.jhalak_app_icon),
          contentDescription = stringResource(R.string.app_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(84.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.5.dp, GlassBorder, RoundedCornerShape(24.dp)),
        )
        Surface(
          color = VividCyan,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .size(30.dp)
            .border(2.dp, ObsidianBlack, RoundedCornerShape(10.dp)),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Cake,
              contentDescription = null,
              tint = ObsidianBlack,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = stringResource(R.string.age_verify_title),
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.2.sp,
        ),
        color = PureWhite,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = stringResource(R.string.age_verify_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = CoolSilver,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Neutral Day / Month / Year selectors
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        DateSelectorDropdown(
          label = stringResource(R.string.age_verify_day),
          selectedDisplay = selectedDay?.toString(),
          items = days,
          itemLabel = { it.toString() },
          onSelect = {
            selectedDay = it
            onClearError()
          },
          enabled = !isVerifying,
          testTag = "age_verify_day_picker",
          modifier = Modifier.weight(0.9f),
        )
        DateSelectorDropdown(
          label = stringResource(R.string.age_verify_month),
          selectedDisplay = selectedMonth?.let { monthLabels[it - 1] },
          items = months,
          itemLabel = { monthLabels[it - 1] },
          onSelect = {
            selectedMonth = it
            onClearError()
          },
          enabled = !isVerifying,
          testTag = "age_verify_month_picker",
          modifier = Modifier.weight(1.15f),
        )
        DateSelectorDropdown(
          label = stringResource(R.string.age_verify_year),
          selectedDisplay = selectedYear?.toString(),
          items = years,
          itemLabel = { it.toString() },
          onSelect = {
            selectedYear = it
            onClearError()
          },
          enabled = !isVerifying,
          testTag = "age_verify_year_picker",
          modifier = Modifier.weight(1.15f),
        )
      }

      if (errorMessage != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
          color = ElectricCoral.copy(alpha = 0.14f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ElectricCoral.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .testTag("age_verify_error_banner"),
        ) {
          Text(
            text = errorMessage,
            color = PureWhite,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(26.dp))

      Button(
        onClick = { onSubmitDob(selectedYear, selectedMonth, selectedDay) },
        enabled = !isVerifying,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = ElectricCoral,
          contentColor = PureWhite,
          disabledContainerColor = ElectricCoral.copy(alpha = 0.55f),
          disabledContentColor = PureWhite.copy(alpha = 0.7f),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("age_verify_continue_button"),
      ) {
        if (isVerifying) {
          CircularProgressIndicator(
            color = PureWhite,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(22.dp),
          )
        } else {
          Text(
            text = stringResource(R.string.age_verify_continue),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      TextButton(
        onClick = onSignOut,
        enabled = !isVerifying,
        modifier = Modifier
          .height(48.dp)
          .testTag("age_verify_sign_out_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Logout,
          contentDescription = null,
          tint = CoolSilver,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.age_verify_sign_out),
          color = CoolSilver,
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Security,
          contentDescription = null,
          tint = MutedAsh,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.age_verify_privacy_note),
          style = MaterialTheme.typography.bodySmall,
          color = MutedAsh,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun <T> DateSelectorDropdown(
  label: String,
  selectedDisplay: String?,
  items: List<T>,
  itemLabel: (T) -> String,
  onSelect: (T) -> Unit,
  enabled: Boolean,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Surface(
      color = ElevatedSlate,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .border(
          width = 1.dp,
          color = if (expanded) VividCyan else GlassBorder,
          shape = RoundedCornerShape(14.dp),
        )
        .clip(RoundedCornerShape(14.dp))
        .clickable(enabled = enabled) { expanded = true }
        .testTag(testTag),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (expanded) VividCyan else CoolSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = selectedDisplay ?: "—",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selectedDisplay != null) FontWeight.Bold else FontWeight.Normal,
            color = if (selectedDisplay != null) PureWhite else MutedAsh,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = Icons.Filled.KeyboardArrowDown,
          contentDescription = label,
          tint = CoolSilver,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      containerColor = CharcoalSurface,
      modifier = Modifier
        .heightIn(max = 280.dp)
        .border(0.75.dp, GlassBorder, RoundedCornerShape(12.dp)),
    ) {
      items.forEach { item ->
        DropdownMenuItem(
          text = {
            Text(
              text = itemLabel(item),
              color = PureWhite,
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          onClick = {
            expanded = false
            onSelect(item)
          },
        )
      }
    }
  }
}
