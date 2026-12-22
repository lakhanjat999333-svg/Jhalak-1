package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VideoPostEntity
import com.example.data.remote.CloudBlockedUser
import com.example.data.remote.ReportReason
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VividCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModerationBottomSheet(
  post: VideoPostEntity,
  onDismiss: () -> Unit,
  onReportSubmit: (ReportReason, String, Boolean) -> Unit,
  onBlockCreator: () -> Unit,
  onDeleteOwnPost: (() -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showReportForm by remember(post.id) { mutableStateOf(false) }
  var selectedReason by remember(post.id) { mutableStateOf(ReportReason.SPAM) }
  var details by remember(post.id) { mutableStateOf("") }
  var alsoBlock by remember(post.id) { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CharcoalSurface,
    contentColor = PureWhite,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      if (!showReportForm) {
        Text(
          text = stringResource(R.string.mod_sheet_title),
          style = MaterialTheme.typography.titleLarge,
          color = PureWhite,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (post.isOwnPost && onDeleteOwnPost != null) {
          ModerationActionRow(
            icon = {
              Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = ElectricCoral)
            },
            title = stringResource(R.string.delete_confirm_title),
            subtitle = post.caption,
            testTag = "mod_delete_own_post",
            onClick = {
              onDismiss()
              onDeleteOwnPost()
            },
          )
        } else {
          ModerationActionRow(
            icon = {
              Icon(Icons.Filled.Flag, contentDescription = null, tint = ElectricCoral)
            },
            title = stringResource(R.string.mod_report_video),
            subtitle = post.creatorHandle,
            testTag = "mod_report_action",
            onClick = { showReportForm = true },
          )
          Spacer(modifier = Modifier.height(10.dp))
          ModerationActionRow(
            icon = {
              Icon(Icons.Filled.Block, contentDescription = null, tint = VividCyan)
            },
            title = stringResource(R.string.mod_block_creator, post.creatorHandle),
            subtitle = stringResource(R.string.mod_block_subtitle),
            testTag = "mod_block_action",
            onClick = {
              onBlockCreator()
              onDismiss()
            },
          )
        }
      } else {
        Text(
          text = stringResource(R.string.mod_report_title),
          style = MaterialTheme.typography.titleLarge,
          color = PureWhite,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(10.dp))

        val reasons = listOf(
          ReportReason.SPAM to stringResource(R.string.mod_reason_spam),
          ReportReason.HARASSMENT to stringResource(R.string.mod_reason_harassment),
          ReportReason.INAPPROPRIATE to stringResource(R.string.mod_reason_inappropriate),
          ReportReason.COPYRIGHT to stringResource(R.string.mod_reason_copyright),
          ReportReason.OTHER to stringResource(R.string.mod_reason_other),
        )
        reasons.forEach { (reason, label) ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { selectedReason = reason }
              .padding(vertical = 4.dp),
          ) {
            RadioButton(
              selected = selectedReason == reason,
              onClick = { selectedReason = reason },
              colors = RadioButtonDefaults.colors(
                selectedColor = ElectricCoral,
                unselectedColor = CoolSilver,
              ),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = label,
              style = MaterialTheme.typography.bodyLarge,
              color = PureWhite,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = details,
          onValueChange = { if (it.length <= 500) details = it },
          placeholder = { Text(stringResource(R.string.mod_report_details_hint), color = MutedAsh) },
          minLines = 2,
          maxLines = 3,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VividCyan,
            unfocusedBorderColor = GlassBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
          ),
          modifier = Modifier.fillMaxWidth().testTag("mod_report_details"),
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { alsoBlock = !alsoBlock }
            .padding(vertical = 2.dp)
            .testTag("mod_report_also_block_row"),
        ) {
          Checkbox(
            checked = alsoBlock,
            onCheckedChange = { alsoBlock = it },
            colors = CheckboxDefaults.colors(
              checkedColor = VividCyan,
              uncheckedColor = CoolSilver,
              checkmarkColor = CharcoalSurface,
            ),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.mod_report_also_block, post.creatorHandle),
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          TextButton(
            onClick = { showReportForm = false },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(text = stringResource(R.string.profile_cancel), color = CoolSilver)
          }
          Button(
            onClick = {
              onReportSubmit(selectedReason, details, alsoBlock)
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral, contentColor = PureWhite),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1.4f).height(48.dp).testTag("mod_report_submit_button"),
          ) {
            Text(text = stringResource(R.string.mod_report_submit))
          }
        }
      }
    }
  }
}

@Composable
private fun ModerationActionRow(
  icon: @Composable () -> Unit,
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    color = ElevatedSlate,
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(0.75.dp, GlassBorder, RoundedCornerShape(16.dp))
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
        icon()
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, color = PureWhite, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = subtitle, color = CoolSilver, style = MaterialTheme.typography.bodySmall, maxLines = 1)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSafetySheet(
  userEmail: String?,
  isAgeVerified: Boolean = false,
  blockedUsers: List<CloudBlockedUser>,
  isDeletingAccount: Boolean,
  onDismiss: () -> Unit,
  onUnblockCreator: (CloudBlockedUser) -> Unit,
  onSignOut: () -> Unit,
  onDeleteAccountConfirmed: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showBlockedDialog by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CharcoalSurface,
    contentColor = PureWhite,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Shield, contentDescription = null, tint = VividCyan, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.account_settings_title),
          style = MaterialTheme.typography.titleLarge,
          color = PureWhite,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      if (!userEmail.isNullOrBlank()) {
        Text(
          text = "${stringResource(R.string.account_signed_in_as)} • $userEmail",
          style = MaterialTheme.typography.bodySmall,
          color = CoolSilver,
        )
        Spacer(modifier = Modifier.height(8.dp))
      }
      if (isAgeVerified) {
        Surface(
          color = VividCyan.copy(alpha = 0.14f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .border(0.75.dp, VividCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .testTag("account_age_verified_badge"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = VividCyan,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.account_age_verified),
              style = MaterialTheme.typography.labelMedium,
              color = VividCyan,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      } else if (!userEmail.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
      }

      ModerationActionRow(
        icon = { Icon(Icons.Filled.PersonOff, contentDescription = null, tint = VividCyan) },
        title = stringResource(R.string.account_blocked_creators, blockedUsers.size),
        subtitle = if (blockedUsers.isEmpty()) stringResource(R.string.account_blocked_empty) else blockedUsers.joinToString(", ") { it.creatorHandle },
        testTag = "account_blocked_creators_button",
        onClick = { showBlockedDialog = true },
      )

      Spacer(modifier = Modifier.height(10.dp))

      ModerationActionRow(
        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = PureWhite) },
        title = stringResource(R.string.account_sign_out),
        subtitle = userEmail ?: stringResource(R.string.account_signed_in_as),
        testTag = "account_sign_out_button",
        onClick = {
          onDismiss()
          onSignOut()
        },
      )

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = GlassBorder)
      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        color = ElectricCoral.copy(alpha = 0.14f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, ElectricCoral.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
          .clip(RoundedCornerShape(16.dp))
          .clickable(enabled = !isDeletingAccount) { showDeleteConfirm = true }
          .testTag("account_delete_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          if (isDeletingAccount) {
            CircularProgressIndicator(color = ElectricCoral, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
          } else {
            Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = ElectricCoral)
          }
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = stringResource(R.string.account_delete),
            color = ElectricCoral,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }

  if (showBlockedDialog) {
    AlertDialog(
      onDismissRequest = { showBlockedDialog = false },
      containerColor = CharcoalSurface,
      titleContentColor = PureWhite,
      title = { Text(stringResource(R.string.account_blocked_creators, blockedUsers.size)) },
      text = {
        if (blockedUsers.isEmpty()) {
          Text(stringResource(R.string.account_blocked_empty), color = CoolSilver)
        } else {
          LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(blockedUsers, key = { it.id }) { blocked ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(ElevatedSlate)
                  .padding(horizontal = 12.dp, vertical = 8.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(blocked.creatorName, color = PureWhite, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                  Text(blocked.creatorHandle, color = CoolSilver, style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = { onUnblockCreator(blocked) }) {
                  Text(stringResource(R.string.account_unblock), color = VividCyan)
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showBlockedDialog = false }) {
          Text(stringResource(R.string.back), color = PureWhite)
        }
      },
    )
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      containerColor = CharcoalSurface,
      titleContentColor = PureWhite,
      textContentColor = CoolSilver,
      title = { Text(stringResource(R.string.account_delete_title)) },
      text = { Text(stringResource(R.string.account_delete_body)) },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDismiss()
            onDeleteAccountConfirmed()
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral, contentColor = PureWhite),
          modifier = Modifier.testTag("confirm_delete_account_button"),
        ) {
          Text(stringResource(R.string.account_delete_confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text(stringResource(R.string.profile_cancel), color = CoolSilver)
        }
      },
    )
  }
}
