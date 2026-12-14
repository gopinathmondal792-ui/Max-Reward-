package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.LocalExtendedColors

@Composable
fun BalancePillsRow(
  coins: Int,
  diamonds: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalExtendedColors.current
  val strings = LocalAppStrings.current
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = CircleShape,
      color = ext.coinContainer,
      border = BorderStroke(1.dp, ext.coinColor.copy(alpha = 0.35f)),
      modifier = Modifier
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag("balance_coins_pill"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.MonetizationOn,
          contentDescription = strings.coins,
          tint = ext.coinColor,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = coins.toString(),
          style = MaterialTheme.typography.labelLarge,
          color = ext.coinOnContainer,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Surface(
      shape = CircleShape,
      color = ext.diamondContainer,
      border = BorderStroke(1.dp, ext.diamondColor.copy(alpha = 0.35f)),
      modifier = Modifier
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag("balance_diamonds_pill"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Diamond,
          contentDescription = strings.diamonds,
          tint = ext.diamondColor,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = diamonds.toString(),
          style = MaterialTheme.typography.labelLarge,
          color = ext.diamondOnContainer,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun RoyalGradientCard(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val ext = LocalExtendedColors.current
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(ext.gradientStart, ext.gradientEnd),
          ),
        )
        .padding(20.dp),
    ) {
      Column(content = content)
    }
  }
}

@Composable
fun PremiumWhiteCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val ext = LocalExtendedColors.current
  val cardModifier = if (onClick != null) {
    modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
  } else {
    modifier.fillMaxWidth()
  }
  Card(
    modifier = cardModifier,
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, ext.cardBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      content = content,
    )
  }
}

@Composable
fun CoinRewardChip(amount: Int, modifier: Modifier = Modifier) {
  val ext = LocalExtendedColors.current
  val strings = LocalAppStrings.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = ext.coinContainer,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.MonetizationOn,
        contentDescription = strings.coins,
        tint = ext.coinColor,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "+$amount",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = ext.coinOnContainer,
      )
    }
  }
}

@Composable
fun DiamondRewardChip(amount: Int, modifier: Modifier = Modifier) {
  val ext = LocalExtendedColors.current
  val strings = LocalAppStrings.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = ext.diamondContainer,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Diamond,
        contentDescription = strings.diamonds,
        tint = ext.diamondColor,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "+$amount",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = ext.diamondOnContainer,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaxRewardSubTopBar(
  title: String,
  coins: Int,
  diamonds: Int,
  onBack: () -> Unit,
  onBalanceClick: () -> Unit,
) {
  val strings = LocalAppStrings.current
  TopAppBar(
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    navigationIcon = {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("top_bar_back"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = strings.back,
        )
      }
    },
    actions = {
      BalancePillsRow(
        coins = coins,
        diamonds = diamonds,
        onClick = onBalanceClick,
        modifier = Modifier.padding(end = 12.dp),
      )
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.background,
      titleContentColor = MaterialTheme.colorScheme.onBackground,
    ),
  )
}

@Composable
fun SectionHeader(
  title: String,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onActionClick != null) {
      Text(
        text = actionLabel,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .clickable(onClick = onActionClick)
          .padding(horizontal = 8.dp, vertical = 6.dp),
      )
    }
  }
}
