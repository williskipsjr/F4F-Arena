package com.f4f.arena.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f4f.arena.ui.theme.F4FColors

enum class F4FBottomTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Outlined.Home),
    MATCHES("Matches", Icons.Outlined.SportsSoccer),
    ROSTER("Roster", Icons.Outlined.Groups),
    SYSTEM("Updates", Icons.Outlined.AutoAwesome)
}

@Composable
fun FloatingDarkBottomBar(
    selectedTab: F4FBottomTab,
    isAdmin: Boolean = false,
    onSelectTab: (F4FBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleTabs = if (isAdmin) {
        F4FBottomTab.entries
    } else {
        F4FBottomTab.entries.filter { it != F4FBottomTab.ROSTER }
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = F4FColors.NavCharcoal),
        shape = RoundedCornerShape(32.dp),
        color = F4FColors.NavCharcoal
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            visibleTabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val containerBg by animateColorAsState(
                    if (isSelected) Color.White else Color.Transparent,
                    label = "tabBg"
                )
                val contentTint by animateColorAsState(
                    if (isSelected) F4FColors.ForestDeep else Color.White.copy(alpha = 0.65f),
                    label = "tabTint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(containerBg)
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = contentTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentTint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onFilterClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(Color(0xFF123520).copy(alpha = 0.88f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(25.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                cursorBrush = SolidColor(F4FColors.PitchLime),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (onFilterClick != null) {
            IconButton(
                onClick = onFilterClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Filter",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PrimaryLimePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (enabled) F4FColors.LimeCtaBrush
                else Brush.horizontalGradient(listOf(Color(0xFFD6DDD7), Color(0xFFD6DDD7)))
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = F4FColors.PitchLimeDarkText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                color = F4FColors.PitchLimeDarkText,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun VoterAvatarStack(initials: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-8).dp)
    ) {
        initials.take(4).forEachIndexed { idx, label ->
            val bg = when (idx % 4) {
                0 -> Color(0xFF1B4332)
                1 -> Color(0xFF2D6A4F)
                2 -> Color(0xFF1D3557)
                else -> Color(0xFF582F0E)
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FootballLoadingAnimation(
    message: String = "Loading...",
    modifier: Modifier = Modifier,
    tint: Color = F4FColors.PitchGreen,
    textColor: Color = F4FColors.ForestDeep
) {
    val transition = rememberInfiniteTransition(label = "footballLoader")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "footballBounce"
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "footballSpin"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Ground pitch shadow that shrinks as the football bounces up
            Canvas(
                modifier = Modifier
                    .width(34.dp)
                    .height(8.dp)
                    .graphicsLayer {
                        val s = 0.55f + (bounce * 0.45f)
                        scaleX = s
                        scaleY = s
                        alpha = 0.14f + (bounce * 0.18f)
                    }
            ) {
                drawOval(color = F4FColors.ForestDeep)
            }

            Icon(
                imageVector = Icons.Outlined.SportsSoccer,
                contentDescription = "Loading",
                tint = tint,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(42.dp)
                    .graphicsLayer {
                        translationY = (-14f) * (1f - bounce)
                        rotationZ = rotation
                    }
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PollAdminOverflowMenu(
    matchTitle: String,
    isEnded: Boolean,
    onEndMatch: (() -> Unit)? = null,
    onDeleteMatch: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "Poll options",
                tint = F4FColors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (!isEnded && onEndMatch != null) {
                DropdownMenuItem(
                    text = { Text("Mark Match Ended") },
                    leadingIcon = { Icon(Icons.Outlined.Flag, contentDescription = null) },
                    onClick = {
                        expanded = false
                        onEndMatch()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("Delete Poll", color = Color(0xFFDC2626)) },
                leadingIcon = {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = Color(0xFFDC2626))
                },
                onClick = {
                    expanded = false
                    confirmDelete = true
                }
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete Poll?") },
            text = { Text("Remove \"$matchTitle\" and all its votes? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteMatch()
                    }
                ) {
                    Text("Delete", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
