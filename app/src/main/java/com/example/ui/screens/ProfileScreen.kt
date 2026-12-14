package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RewardUiState
import com.example.i18n.LocalAppStrings
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.components.RoyalGradientCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
  uiState: RewardUiState,
  onUpdateName: (String) -> Unit,
  onOpenWallet: () -> Unit,
  onOpenAdminPanel: () -> Unit,
  onOpenSettings: () -> Unit,
  onSignOut: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val clipboard = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showEditDialog by remember { mutableStateOf(false) }
  var nameDraft by rememberSaveable(uiState.userName) { mutableStateOf(uiState.userName) }

  Scaffold(
    topBar = {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.profileTitle,
          style = MaterialTheme.typography.headlineMedium,
        )
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("profile_settings_icon"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = strings.settingsTitle,
          )
        }
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("profile_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Profile Header Card
        item {
          RoyalGradientCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_avatar_user),
                contentDescription = uiState.userName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(68.dp)
                  .clip(CircleShape),
              )
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = uiState.userName,
                  style = MaterialTheme.typography.titleLarge,
                  color = PureWhite,
                )
                Text(
                  text = uiState.userEmail,
                  style = MaterialTheme.typography.bodyMedium,
                  color = PureWhite.copy(alpha = 0.85f),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  shape = CircleShape,
                  color = PureWhite.copy(alpha = 0.18f),
                ) {
                  Text(
                    text = strings.goldMember,
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                  )
                }
              }
              IconButton(
                onClick = {
                  nameDraft = uiState.userName
                  showEditDialog = true
                },
                modifier = Modifier.testTag("edit_name_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = strings.editName,
                  tint = PureWhite,
                )
              }
            }
          }
        }

        // Stats Row
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatCard(
              value = uiState.totalSpinsCount.toString(),
              label = strings.statsSpins,
              modifier = Modifier.weight(1f),
            )
            StatCard(
              value = uiState.totalTasksCompleted.toString(),
              label = strings.statsTasks,
              modifier = Modifier.weight(1f),
            )
            StatCard(
              value = "${uiState.streakDays}d",
              label = strings.statsStreak,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Referral Code Card
        item {
          PremiumWhiteCard {
            Text(
              text = strings.referralTitle,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = uiState.referralCode,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Button(
                onClick = {
                  clipboard.setText(AnnotatedString(uiState.referralCode))
                  scope.launch { snackbarHostState.showSnackbar(strings.codeCopied) }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("copy_referral_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = strings.copyCode,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.copyCode)
              }
            }
          }
        }

        // Navigation Links
        if (uiState.isAdminUser) {
          item {
            PremiumWhiteCard(
              onClick = onOpenAdminPanel,
              modifier = Modifier.testTag("profile_admin_panel_row"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AdminPanelSettings,
                  contentDescription = null,
                  tint = RoyalBlue,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = strings.openAdminPanel,
                  style = MaterialTheme.typography.titleMedium,
                  color = RoyalBlue,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f),
                )
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = null,
                  tint = RoyalBlue,
                )
              }
            }
          }
        }

        item {
          PremiumWhiteCard(
            onClick = onOpenWallet,
            modifier = Modifier.testTag("profile_wallet_row"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = RoyalBlue,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = strings.openWallet,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
              )
            }
          }
        }

        item {
          PremiumWhiteCard(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("profile_settings_row"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                tint = RoyalBlue,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = strings.openSettings,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
              )
            }
          }
        }

        // Sign Out
        item {
          OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.signOut, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }

  if (showEditDialog) {
    AlertDialog(
      onDismissRequest = { showEditDialog = false },
      title = { Text(strings.editName) },
      text = {
        OutlinedTextField(
          value = nameDraft,
          onValueChange = { nameDraft = it },
          label = { Text(strings.fullNameLabel) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateName(nameDraft)
            showEditDialog = false
          },
        ) {
          Text(strings.save)
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditDialog = false }) {
          Text(strings.cancel)
        }
      },
    )
  }
}

@Composable
private fun StatCard(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  PremiumWhiteCard(modifier = modifier) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
