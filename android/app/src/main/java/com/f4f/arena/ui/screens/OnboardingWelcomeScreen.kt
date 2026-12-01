package com.f4f.arena.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f4f.arena.R
import com.f4f.arena.ui.components.PrimaryLimePillButton
import com.f4f.arena.ui.theme.F4FColors

@Composable
fun OnboardingWelcomeScreen(
    onContinueClick: () -> Unit,
    onBrowseAsGuest: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(F4FColors.HeroVerticalBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.f4f_app_logo),
                    contentDescription = "F4F Arena Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                Text(
                    text = "F4F ARENA",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )

                Text(
                    text = "One Community. One Passion.\nFootball4Fitness.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Get Ready for Match Day",
                        style = MaterialTheme.typography.titleLarge,
                        color = F4FColors.TextPrimary
                    )
                    Text(
                        text = "Claim your player profile with a quick 4-digit PIN to vote IN/OUT on match polls and view live squads.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = F4FColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    PrimaryLimePillButton(
                        text = "Get Started / Sign In",
                        icon = Icons.Outlined.Login,
                        onClick = onContinueClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(onClick = onBrowseAsGuest) {
                        Text(
                            "Browse as Guest",
                            color = F4FColors.TextMuted,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PendingApprovalScreen(
    isChecking: Boolean = false,
    onCheckStatus: () -> Unit,
    onBrowseAsGuest: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(F4FColors.HeroVerticalBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.f4f_app_logo),
                    contentDescription = "F4F Arena Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Text(
                    text = "Approval Requested",
                    style = MaterialTheme.typography.titleLarge,
                    color = F4FColors.ForestDeep
                )
                Text(
                    text = "Requesting admin to accept your new profile into the community. You'll be notified once approved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = F4FColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                PrimaryLimePillButton(
                    text = if (isChecking) "Checking..." else "Check Approval Status",
                    enabled = !isChecking,
                    onClick = onCheckStatus,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onBrowseAsGuest,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        "Browse as a guest",
                        fontWeight = FontWeight.SemiBold,
                        color = F4FColors.ForestDeep
                    )
                }
            }
        }
    }
}
