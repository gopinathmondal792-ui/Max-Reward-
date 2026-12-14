package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.DeepNavyBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue

@Composable
fun AuthScreen(
  currentLanguage: AppLanguage,
  isSigningIn: Boolean,
  authError: String?,
  onSelectLanguage: (AppLanguage) -> Unit,
  onClearError: () -> Unit,
  onUserLogin: () -> Unit,
  onUserSignUp: (displayName: String, referralCode: String) -> Unit,
  onAdminGoogleSignIn: () -> Unit,
) {
  val strings = LocalAppStrings.current
  var isAdminPortal by rememberSaveable { mutableStateOf(false) }
  var isSignUpMode by rememberSaveable { mutableStateOf(false) }
  var displayName by rememberSaveable { mutableStateOf("") }
  var referralCode by rememberSaveable { mutableStateOf("") }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .safeDrawingPadding()
      .testTag("auth_screen"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Royal Blue Header Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.linearGradient(listOf(DeepNavyBlue, RoyalBlue)),
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
          )
          .padding(horizontal = 20.dp, vertical = 22.dp),
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = 600.dp)
            .align(Alignment.Center),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Image(
                painter = painterResource(id = R.drawable.img_app_icon_fg),
                contentDescription = strings.brandTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(12.dp)),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = strings.brandTitle,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
              )
            }

            // Compact Language Selector Pills
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              AppLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                Surface(
                  shape = CircleShape,
                  color = if (selected) PureWhite else PureWhite.copy(alpha = 0.16f),
                  modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelectLanguage(lang) }
                    .testTag("auth_lang_${lang.code}"),
                ) {
                  Text(
                    text = when (lang) {
                      AppLanguage.ENGLISH -> "EN"
                      AppLanguage.BENGALI -> "বাং"
                      AppLanguage.HINDI -> "हि"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) RoyalBlue else PureWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Text(
            text = when {
              isAdminPortal -> strings.adminPortalTitle
              isSignUpMode -> strings.createAccountTitle
              else -> strings.welcomeBack
            },
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = when {
              isAdminPortal -> strings.authSubtitleAdmin
              isSignUpMode -> strings.authSubtitleSignup
              else -> strings.authSubtitleUser
            },
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite.copy(alpha = 0.85f),
          )
        }
      }

      // Main Auth Card
      Column(
        modifier = Modifier
          .widthIn(max = 600.dp)
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (!isAdminPortal) {
          // User Portal Card (Login vs Sign Up)
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          ) {
            Column(modifier = Modifier.padding(20.dp)) {
              // Segmented Login / Sign Up Toggle
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                ) {
                  listOf(false to strings.loginTab, true to strings.signupTab).forEach { (signUpOption, label) ->
                    val active = isSignUpMode == signUpOption
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isSigningIn) {
                          isSignUpMode = signUpOption
                          onClearError()
                        }
                        .testTag(if (signUpOption) "tab_user_signup" else "tab_user_login"),
                    ) {
                      Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                      ) {
                        Text(
                          text = label,
                          style = MaterialTheme.typography.labelLarge,
                          color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(18.dp))

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = strings.cloudStatusDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }

              if (isSignUpMode) {
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                  value = displayName,
                  onValueChange = {
                    displayName = it
                    onClearError()
                  },
                  label = { Text(strings.fullNameLabel) },
                  leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                  singleLine = true,
                  enabled = !isSigningIn,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_signup_name"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                  value = referralCode,
                  onValueChange = {
                    referralCode = it
                    onClearError()
                  },
                  label = { Text(strings.referralCodeOptional) },
                  leadingIcon = { Icon(Icons.Outlined.CardGiftcard, contentDescription = null) },
                  singleLine = true,
                  enabled = !isSigningIn,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_referral"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = strings.signupBonusNote,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }

              if (!authError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.errorContainer,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = authError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              Button(
                onClick = {
                  if (isSignUpMode) {
                    onUserSignUp(displayName, referralCode)
                  } else {
                    onUserLogin()
                  }
                },
                enabled = !isSigningIn,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("google_sign_in_button"),
              ) {
                if (isSigningIn) {
                  CircularProgressIndicator(
                    color = PureWhite,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                } else {
                  Icon(
                    imageVector = if (isSignUpMode) Icons.Rounded.PersonAdd else Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                  text = if (isSignUpMode) strings.createAccountGoogle else strings.signInWithGoogle,
                  style = MaterialTheme.typography.titleMedium,
                )
              }
            }
          }

          // Separate Admin Login Entry Card
          OutlinedButton(
            onClick = {
              isAdminPortal = true
              onClearError()
            },
            enabled = !isSigningIn,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("open_admin_portal_btn"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AdminPanelSettings,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.adminPortalTab,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        } else {
          // Dedicated Admin Login Card (Separated from User Login & Sign Up)
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          ) {
            Column(modifier = Modifier.padding(20.dp)) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = strings.adminPortalTitle,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = strings.authSubtitleAdmin,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
              }

              if (!authError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.errorContainer,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = authError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              Button(
                onClick = onAdminGoogleSignIn,
                enabled = !isSigningIn,
                colors = ButtonDefaults.buttonColors(
                  containerColor = DeepNavyBlue,
                  contentColor = PureWhite,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("admin_google_sign_in_button"),
              ) {
                if (isSigningIn) {
                  CircularProgressIndicator(
                    color = PureWhite,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                } else {
                  Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                  text = strings.signInAsAdmin,
                  style = MaterialTheme.typography.titleMedium,
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              TextButton(
                onClick = {
                  isAdminPortal = false
                  onClearError()
                },
                enabled = !isSigningIn,
                modifier = Modifier
                  .align(Alignment.CenterHorizontally)
                  .testTag("back_to_user_portal_btn"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.backToUserPortal)
              }
            }
          }
        }
      }
    }
  }
}
