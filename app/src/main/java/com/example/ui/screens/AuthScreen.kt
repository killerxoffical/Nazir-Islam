package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.game.FruitType
import com.example.game.SpecialType
import com.example.ui.components.FrostedCard3D
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.drawTropicalFruit3D
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.LagoonTurquoise
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SoftMintText

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var isCheckingAutoSignIn by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingAutoSignIn = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAutoSignIn = false
            },
            scope = scope,
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "fruit_bob",
    )
    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "starfruit_spin",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_tropical_splash_1797345450549),
            contentDescription = "Tropical Fruit Paradise island lagoon backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Atmospheric readability gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to DeepOcean.copy(alpha = 0.60f),
                        0.38f to DeepOcean.copy(alpha = 0.18f),
                        0.68f to DeepOcean.copy(alpha = 0.65f),
                        1.0f to DeepOcean.copy(alpha = 0.92f),
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
        ) {
            // Top Hero Title & 3D Floating Fruit Emblem
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .offset(y = floatY.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        drawTropicalFruit3D(
                            center = Offset(cx - size.width * 0.24f, cy + size.height * 0.14f),
                            radius = size.minDimension * 0.25f,
                            fruit = FruitType.MANGO,
                            special = SpecialType.NONE,
                            pulse = 0.5f,
                            rotationDeg = 0f,
                        )
                        drawTropicalFruit3D(
                            center = Offset(cx + size.width * 0.24f, cy + size.height * 0.14f),
                            radius = size.minDimension * 0.24f,
                            fruit = FruitType.DRAGONFRUIT,
                            special = SpecialType.NONE,
                            pulse = 0.5f,
                            rotationDeg = 0f,
                        )
                        drawTropicalFruit3D(
                            center = Offset(cx, cy - size.height * 0.14f),
                            radius = size.minDimension * 0.27f,
                            fruit = FruitType.PINEAPPLE,
                            special = SpecialType.COLOR_BOMB,
                            pulse = (floatY + 7f) / 14f,
                            rotationDeg = starRotation,
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "TROPIC CRUSH",
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = DeepOcean.copy(alpha = 0.85f),
                            offset = Offset(0f, 6f),
                            blurRadius = 14f,
                        )
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(R.string.tagline_tropical_paradise),
                    style = MaterialTheme.typography.titleMedium,
                    color = MangoGold,
                    textAlign = TextAlign.Center,
                )
            }

            // Bottom Glossy Sign-In Card
            FrostedCard3D(
                modifier = Modifier.fillMaxWidth(),
                borderColor = LagoonTurquoise.copy(alpha = 0.55f),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FeatureChip(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "3D Combos",
                            modifier = Modifier.weight(1f),
                        )
                        FeatureChip(
                            icon = Icons.Rounded.Casino,
                            label = "Daily Wheel",
                            modifier = Modifier.weight(1f),
                        )
                        FeatureChip(
                            icon = Icons.Rounded.CloudDone,
                            label = "Cloud Sync",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Sign in to sync your island levels, stars, coins, and 7-day rewards across all your devices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftMintText,
                        textAlign = TextAlign.Center,
                    )

                    if (errorMessage != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    if (isCheckingAutoSignIn) {
                        CircularProgressIndicator(
                            color = MangoGold,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp),
                        )
                    } else {
                        Glossy3DButton(
                            text = if (isSigningIn) {
                                stringResource(R.string.signing_in)
                            } else {
                                stringResource(R.string.sign_in_with_google)
                            },
                            leadingIcon = Icons.Rounded.Login,
                            tag = "google_sign_in_button",
                            enabled = !isSigningIn,
                            onClick = {
                                errorMessage = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    },
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MangoGold,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
        )
    }
}
