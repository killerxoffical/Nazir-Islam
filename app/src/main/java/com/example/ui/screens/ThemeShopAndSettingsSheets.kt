package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.BoardThemeCatalog
import com.example.data.BoardThemeSpec
import com.example.data.UserProfile
import com.example.game.FruitType
import com.example.game.SpecialType
import com.example.ui.components.CoinStatPill
import com.example.ui.components.FrostedCard3D
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.GoldButtonLip
import com.example.ui.components.GoldButtonMid
import com.example.ui.components.GoldButtonText
import com.example.ui.components.GoldButtonTop
import com.example.ui.components.MiniFruitIcon
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPalm
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.LagoonTurquoise
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SoftMintText
import com.example.ui.theme.TropicalCoral

@Composable
fun ThemeShopScreen(
    profile: UserProfile,
    isMutating: Boolean,
    onSelectOrUnlockTheme: (BoardThemeSpec) -> Unit,
    onButtonSound: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF07364A), Color(0xFF0E495C), DeepOcean))
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = {
                            onButtonSound()
                            onBack()
                        },
                        modifier = Modifier
                            .testTag("themes_back_button")
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FrostedGlassDark)
                            .border(1.2.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White,
                        )
                    }
                    Column {
                        Text("ISLAND BOUTIQUE", style = MaterialTheme.typography.labelMedium, color = MangoGold)
                        Text("Board Themes", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                }
                CoinStatPill(coins = profile.coins)
            }

            Spacer(Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                for (theme in BoardThemeCatalog.themes) {
                    val unlocked = theme.id in profile.unlockedThemes
                    val equipped = profile.selectedThemeId == theme.id
                    ThemeOptionCard(
                        theme = theme,
                        unlocked = unlocked,
                        equipped = equipped,
                        canAfford = profile.coins >= theme.priceCoins,
                        enabled = !isMutating,
                        onAction = {
                            onButtonSound()
                            onSelectOrUnlockTheme(theme)
                        },
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    theme: BoardThemeSpec,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    enabled: Boolean,
    onAction: () -> Unit,
) {
    FrostedCard3D(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (equipped) MangoGold else theme.borderColor.copy(alpha = 0.65f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Live 3D mini-board theme swatch
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(theme.boardFillColor)
                        .border(2.5.dp, theme.borderColor, RoundedCornerShape(18.dp))
                        .padding(6.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MiniFruitIcon(FruitType.MANGO, Modifier.size(26.dp))
                            MiniFruitIcon(FruitType.DRAGONFRUIT, Modifier.size(26.dp), SpecialType.STRIPED_H)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MiniFruitIcon(FruitType.KIWI, Modifier.size(26.dp))
                            MiniFruitIcon(FruitType.PINEAPPLE, Modifier.size(26.dp), SpecialType.COLOR_BOMB)
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(theme.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(2.dp))
                    Text(theme.subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftMintText)
                }
            }

            Spacer(Modifier.height(14.dp))

            when {
                equipped -> {
                    Glossy3DButton(
                        text = "Equipped",
                        leadingIcon = Icons.Rounded.CheckCircle,
                        tag = "theme_btn_${theme.id}",
                        enabled = false,
                        topColor = EmeraldPalm,
                        midColor = EmeraldDeep,
                        lipColor = DeepOcean,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                unlocked -> {
                    Glossy3DButton(
                        text = "Equip Theme",
                        leadingIcon = Icons.Rounded.CheckCircle,
                        tag = "theme_btn_${theme.id}",
                        enabled = enabled,
                        topColor = LagoonTurquoise,
                        midColor = Color(0xFF009AA6),
                        lipColor = Color(0xFF005C66),
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                else -> {
                    Glossy3DButton(
                        text = "Unlock (${theme.priceCoins} Coins)",
                        leadingIcon = if (canAfford) Icons.Rounded.MonetizationOn else Icons.Rounded.Lock,
                        tag = "theme_btn_${theme.id}",
                        enabled = enabled && canAfford,
                        topColor = GoldButtonTop,
                        midColor = GoldButtonMid,
                        lipColor = GoldButtonLip,
                        contentColor = GoldButtonText,
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    profile: UserProfile,
    onSaveSettings: (displayName: String, sfxEnabled: Boolean, hapticsEnabled: Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var sfx by remember(profile.sfxEnabled) { mutableStateOf(profile.sfxEnabled) }
    var haptics by remember(profile.hapticsEnabled) { mutableStateOf(profile.hapticsEnabled) }

    Dialog(onDismissRequest = onDismiss) {
        FrostedCard3D(
            modifier = Modifier.fillMaxWidth(),
            borderColor = LagoonTurquoise.copy(alpha = 0.7f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text("PLAYER & AUDIO", style = MaterialTheme.typography.labelMedium, color = MangoGold)
                        Text("Settings", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = SoftMintText)
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmeraldDeep.copy(alpha = 0.35f))
                        .border(1.dp, EmeraldPalm.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.CloudDone, null, tint = EmeraldPalm, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Synced with Google Cloud Save",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 40) nameInput = it },
                    label = { Text("Island Explorer Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LagoonTurquoise,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = LagoonTurquoise,
                        unfocusedLabelColor = SoftMintText,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_name_input"),
                )

                Spacer(Modifier.height(14.dp))

                SettingToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = "Custom Sound Effects",
                    subtitle = "Marimba combos, laser blasts & wheel ticks",
                    checked = sfx,
                    tag = "settings_sfx_switch",
                    onCheckedChange = { sfx = it },
                )

                Spacer(Modifier.height(10.dp))

                SettingToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Tactile Haptics",
                    subtitle = "Juicy pop feedback & explosion rumble",
                    checked = haptics,
                    tag = "settings_haptics_switch",
                    onCheckedChange = { haptics = it },
                )

                Spacer(Modifier.height(18.dp))

                Glossy3DButton(
                    text = "Save Settings",
                    tag = "save_settings_button",
                    topColor = EmeraldPalm,
                    midColor = Color(0xFF1BB55C),
                    lipColor = EmeraldDeep,
                    onClick = {
                        onSaveSettings(nameInput, sfx, haptics)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(10.dp))

                Glossy3DButton(
                    text = stringResource(R.string.btn_sign_out),
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    tag = "sign_out_button",
                    topColor = Color(0xFFFF7A7A),
                    midColor = TropicalCoral,
                    lipColor = Color(0xFF9E1C28),
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Icon(icon, null, tint = MangoGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SoftMintText)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepOcean,
                checkedTrackColor = LagoonTurquoise,
            ),
            modifier = Modifier.testTag(tag),
        )
    }
}
