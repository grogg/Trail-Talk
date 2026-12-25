package com.joshuaglenlee.trailtalk.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joshuaglenlee.trailtalk.data.AdBlockStats
import com.joshuaglenlee.trailtalk.ui.theme.ShieldEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReplyComposerSheet(
  forumName: String,
  threadTitle: String,
  replyDraft: String,
  isLoggedIn: Boolean,
  canReply: Boolean,
  onDraftChange: (String) -> Unit,
  onAttachPhoto: () -> Unit,
  onSubmitReply: () -> Unit,
  onOpenSignIn: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Reply to Discussion",
        style = MaterialTheme.typography.headlineSmall,
      )
      Text(
        text = threadTitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      if (!isLoggedIn && !canReply) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Sign in required on $forumName",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                text = "Log in with your $forumName account to post replies and upload trail photos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
            Spacer(Modifier.width(12.dp))
            FilledTonalButton(
              onClick = {
                onDismiss()
                onOpenSignIn()
              },
              modifier = Modifier.testTag("sheet_sign_in_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Sign In")
            }
          }
        }
      }

      OutlinedTextField(
        value = replyDraft,
        onValueChange = onDraftChange,
        label = { Text("Your message") },
        placeholder = { Text("Share trail tips, bike setup notes, or reply...") },
        minLines = 4,
        maxLines = 8,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("reply_text_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            onDismiss()
            onAttachPhoto()
          },
          modifier = Modifier
            .weight(1f)
            .testTag("attach_photo_button"),
        ) {
          Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Upload Photo")
        }

        Button(
          onClick = onSubmitReply,
          enabled = replyDraft.isNotBlank(),
          modifier = Modifier
            .weight(1f)
            .testTag("submit_reply_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Post Reply")
        }
      }
      Spacer(Modifier.height(12.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdShieldSheet(
  stats: AdBlockStats,
  onToggleShield: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = if (stats.adShieldEnabled) ShieldEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp),
          )
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              text = "TrailTalk Ad-Shield",
              style = MaterialTheme.typography.headlineSmall,
            )
            Text(
              text = if (stats.adShieldEnabled) "Blocking forum ads & trackers" else "Protection paused",
              style = MaterialTheme.typography.bodySmall,
              color = if (stats.adShieldEnabled) ShieldEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Switch(
          checked = stats.adShieldEnabled,
          onCheckedChange = onToggleShield,
          modifier = Modifier.testTag("ad_shield_switch"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        StatPillCard(
          label = "This Session",
          value = stats.sessionBlockedRequests.toString(),
          modifier = Modifier.weight(1f),
        )
        StatPillCard(
          label = "Total Blocked",
          value = stats.totalBlockedRequests.toString(),
          modifier = Modifier.weight(1f),
        )
      }

      if (!stats.lastBlockedHost.isNullOrBlank()) {
        Text(
          text = "Last blocked: ${stats.lastBlockedHost}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      HorizontalDivider()

      Text(
        text = "Active Filters",
        style = MaterialTheme.typography.titleSmall,
      )
      val rules = listOf(
        "Banner, leaderboard & sticky footer ad slots",
        "Taboola, Outbrain & sponsored feed cards",
        "Google DoubleClick, AdSense & programmatic bidders",
        "Auto-playing video ad widgets & behavioral trackers",
      )
      rules.forEach { rule ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = ShieldEmerald,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = rule,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
fun AddCustomForumDialog(
  onConfirm: (name: String, homeUrl: String, loginUrl: String?) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var homeUrl by remember { mutableStateOf("") }
  var loginUrl by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add MTB Forum") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Connect any online mountain biking forum to browse ad-free and save threads.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Forum name") },
          placeholder = { Text("e.g. Local Trail Crew") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_forum_name_input"),
        )
        OutlinedTextField(
          value = homeUrl,
          onValueChange = { homeUrl = it },
          label = { Text("Forum URL") },
          placeholder = { Text("https://example.com/forums/") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_forum_url_input"),
        )
        OutlinedTextField(
          value = loginUrl,
          onValueChange = { loginUrl = it },
          label = { Text("Login URL (optional)") },
          placeholder = { Text("https://example.com/login/") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_forum_login_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(name, homeUrl, loginUrl.takeIf { it.isNotBlank() }) },
        enabled = name.isNotBlank() && homeUrl.isNotBlank(),
        modifier = Modifier.testTag("confirm_add_forum_button"),
      ) {
        Text("Add Forum")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_add_forum_button"),
      ) {
        Text("Cancel")
      }
    },
  )
}

@Composable
private fun StatPillCard(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
