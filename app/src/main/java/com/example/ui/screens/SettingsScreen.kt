package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RewardUiState
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MaxRewardSubTopBar
import com.example.ui.components.PremiumWhiteCard
import com.example.ui.theme.LocalExtendedColors

@Composable
fun SettingsScreen(
  uiState: RewardUiState,
  onSelectLanguage: (AppLanguage) -> Unit,
  onToggleDarkTheme: (Boolean) -> Unit,
  onToggleSoundHaptics: (Boolean) -> Unit,
  onToggleNotifications: (Boolean) -> Unit,
  onBack: () -> Unit,
  onOpenWallet: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalExtendedColors.current

  Scaffold(
    topBar = {
      MaxRewardSubTopBar(
        title = strings.settingsTitle,
        coins = uiState.coins,
        diamonds = uiState.diamonds,
        onBack = onBack,
        onBalanceClick = onOpenWallet,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("settings_screen"),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Multilingual Language Switcher
        item {
          PremiumWhiteCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = strings.languageTitle,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = strings.languageSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              AppLanguage.entries.forEach { lang ->
                val selected = lang == uiState.language
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                  border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else ext.cardBorder,
                  ),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectLanguage(lang) }
                    .testTag("settings_lang_${lang.code}"),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = lang.nativeName,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                    if (selected) {
                      Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Preferences Toggles
        item {
          PremiumWhiteCard {
            Text(
              text = strings.appearanceTitle,
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(10.dp))

            SettingsSwitchRow(
              icon = Icons.Rounded.DarkMode,
              label = strings.darkModeLabel,
              checked = uiState.darkTheme,
              onCheckedChange = onToggleDarkTheme,
              testTag = "switch_dark_mode",
            )
            SettingsSwitchRow(
              icon = Icons.Rounded.TouchApp,
              label = strings.soundHapticsLabel,
              checked = uiState.soundHapticsEnabled,
              onCheckedChange = onToggleSoundHaptics,
              testTag = "switch_sound_haptics",
            )
            SettingsSwitchRow(
              icon = Icons.Rounded.Notifications,
              label = strings.notificationsLabel,
              checked = uiState.notificationsEnabled,
              onCheckedChange = onToggleNotifications,
              testTag = "switch_notifications",
            )
          }
        }

        // Firebase Sync Status Card
        item {
          PremiumWhiteCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = null,
                tint = ext.successColor,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.cloudStatusTitle,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = strings.cloudStatusDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // About Card
        item {
          PremiumWhiteCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = strings.aboutTitle,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = strings.aboutDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
