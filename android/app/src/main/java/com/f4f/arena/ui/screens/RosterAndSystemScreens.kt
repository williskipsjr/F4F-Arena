package com.f4f.arena.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f4f.arena.data.model.PendingJoinRequestItem
import com.f4f.arena.ui.components.PrimaryLimePillButton
import com.f4f.arena.ui.state.*
import com.f4f.arena.ui.theme.F4FColors

@Composable
fun RosterScreen(
    players: List<PlayerUi>,
    isAdmin: Boolean,
    pendingJoinRequests: List<PendingJoinRequestItem> = emptyList(),
    onDecideJoinRequest: (playerId: String, approve: Boolean) -> Unit = { _, _ -> },
    onEditPlayer: (PlayerUi) -> Unit,
    onToggleActive: (playerId: String, active: Boolean) -> Unit,
    onAddPlayer: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedPos by remember { mutableStateOf<PlayerPosition?>(null) }

    val filtered = players.filter { p ->
        (selectedPos == null || p.position == selectedPos) &&
            p.name.contains(search, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(F4FColors.CanvasOffWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text("COMMUNITY ROSTER", style = MaterialTheme.typography.displaySmall)
            Text(
                "${players.count { it.isActive }} active · ${players.size} total members",
                style = MaterialTheme.typography.labelMedium,
                color = F4FColors.TextSecondary
            )

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search roster...") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs: List<PlayerPosition?> = listOf(null) + PlayerPosition.entries
                tabs.forEach { pos ->
                    val count = if (pos == null) players.size else players.count { it.position == pos }
                    FilterChip(
                        selected = selectedPos == pos,
                        onClick = { selectedPos = pos },
                        label = { Text("${pos?.shortCode ?: "All"} ($count)") }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            if (isAdmin && pendingJoinRequests.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFEF3C7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Join Requests (${pendingJoinRequests.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF92400E),
                            fontWeight = FontWeight.Bold
                        )
                        pendingJoinRequests.forEach { req ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        val agePart = req.age?.let { " · $it yrs" } ?: ""
                                        Text(
                                            text = "${req.phone}$agePart",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = F4FColors.TextSecondary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(onClick = { onDecideJoinRequest(req.playerId, false) }) {
                                            Text("Decline", color = F4FColors.DangerRed, fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = { onDecideJoinRequest(req.playerId, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = F4FColors.ForestDeep),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Accept", color = F4FColors.PitchLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 112.dp)
            ) {
                items(filtered, key = { it.id }) { player ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isAdmin) { onEditPlayer(player) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(F4FColors.SurfaceMuted),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(player.avatarEmoji, fontSize = 18.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(player.name, style = MaterialTheme.typography.titleMedium)
                                val ageSuffix = player.age?.let { " · $it yrs" } ?: ""
                                Text(
                                    "${player.position.displayName}$ageSuffix · ${if (player.isActive) "Active" else "Inactive"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = F4FColors.TextSecondary
                                )
                            }
                            if (isAdmin) {
                                Switch(
                                    checked = player.isActive,
                                    onCheckedChange = { onToggleActive(player.id, it) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            FloatingActionButton(
                onClick = onAddPlayer,
                containerColor = F4FColors.ForestDeep,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 96.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add Player")
            }
        }
    }

}

@Composable
fun UpdatesAndFeedbackScreen(
    health: SystemHealthUi,
    session: UserSessionUi?,
    feedbackItems: List<FeedbackItemUi> = emptyList(),
    isSubmittingFeedback: Boolean = false,
    onSubmitFeedback: (category: String, message: String) -> Unit,
    onRecheck: () -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onChangePassword: (currentPassword: String, newPassword: String, onResult: (Result<String>) -> Unit) -> Unit = { _, _, _ -> },
    onUpdateProfile: (newName: String?, newAvatarUrl: String?, onResult: (Result<Unit>) -> Unit) -> Unit = { _, _, _ -> }
) {
    val isAdmin = session?.role == UserRole.ADMIN
    var selectedCategory by remember { mutableStateOf("FEATURE") }
    var feedbackText by remember { mutableStateOf("") }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(F4FColors.CanvasOffWhite)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("UPDATES & FEEDBACK", style = MaterialTheme.typography.displaySmall)

        // Upcoming Roadmap Card (Everyone)
        Surface(shape = RoundedCornerShape(22.dp), color = F4FColors.ForestDeep, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = F4FColors.PitchLime)
                    Spacer(Modifier.width(8.dp))
                    Text("Upcoming Updates", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                RoadmapItem(
                    badge = "NEXT UPDATE",
                    title = "Post-Match: UPI Payment Router",
                    subtitle = "Automatic turf fee split & 1-tap UPI payment links after each match."
                )
                RoadmapItem(
                    badge = "COMING SOON",
                    title = "Player Attendance & Reliability Stats",
                    subtitle = "Track matches played, streaks, and positional history."
                )
                RoadmapItem(
                    badge = "PLANNED",
                    title = "Match Scoreboard & MVP Voting",
                    subtitle = "Log final scores and vote Man of the Match."
                )
            }
        }

        // Feedback Submission Card (Everyone)
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Help Improve F4F Arena", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Share feature ideas, bugs, or match-day suggestions directly with the organiser.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = F4FColors.TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("FEATURE" to "Feature Idea", "BUG" to "Bug Report", "UI" to "UI / UX").forEach { (cat, label) ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Write your feedback or suggestion...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                PrimaryLimePillButton(
                    text = if (isSubmittingFeedback) "Sending..." else if (session == null) "Sign In to Send Feedback" else "Submit Feedback",
                    icon = Icons.Outlined.Send,
                    enabled = !isSubmittingFeedback && (session == null || feedbackText.isNotBlank()),
                    onClick = {
                        if (session == null) {
                            onOpenAuth()
                        } else {
                            onSubmitFeedback(selectedCategory, feedbackText.trim())
                            feedbackText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Current Session & My Profile Card (Everyone)
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (session != null) "My Profile & Session" else "Current Session", style = MaterialTheme.typography.titleMedium)
                if (session != null) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    var editName by remember(session.name) { mutableStateOf(session.name) }
                    var selectedAvatarUrl by remember { mutableStateOf<String?>(null) }
                    var savingProfile by remember { mutableStateOf(false) }

                    val pfpLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                        androidx.activity.result.contract.ActivityResultContracts.GetContent()
                    ) { uri ->
                        if (uri != null) {
                            runCatching {
                                context.contentResolver.openInputStream(uri)?.use { stream ->
                                    val bmp = android.graphics.BitmapFactory.decodeStream(stream)
                                    if (bmp != null) {
                                        val ratio = 256f / maxOf(bmp.width, bmp.height).coerceAtLeast(1)
                                        val w = (bmp.width * ratio).toInt().coerceAtLeast(1)
                                        val h = (bmp.height * ratio).toInt().coerceAtLeast(1)
                                        val scaled = android.graphics.Bitmap.createScaledBitmap(bmp, w, h, true)
                                        val out = java.io.ByteArrayOutputStream()
                                        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, out)
                                        val b64 = android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP)
                                        selectedAvatarUrl = "data:image/jpeg;base64,$b64"
                                    }
                                }
                            }
                        }
                    }

                    val previewBmp = remember(selectedAvatarUrl) { decodeDataUrlToBitmap(selectedAvatarUrl) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (previewBmp != null) {
                            androidx.compose.foundation.Image(
                                bitmap = previewBmp.asImageBitmap(),
                                contentDescription = "Profile photo",
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(F4FColors.ForestDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    session.name.take(2).uppercase(),
                                    color = F4FColors.PitchLime,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { pfpLauncher.launch("image/*") },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Choose Photo (PFP)", fontSize = 12.sp)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = F4FColors.SurfaceMuted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Username",
                                style = MaterialTheme.typography.labelMedium,
                                color = F4FColors.TextSecondary
                            )
                            Text(
                                text = "@${session.username}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = F4FColors.ForestDeep
                            )
                        }
                    }

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    PrimaryLimePillButton(
                        text = if (savingProfile) "Saving..." else "Save Profile",
                        enabled = !savingProfile && (editName.isNotBlank() || selectedAvatarUrl != null),
                        onClick = {
                            savingProfile = true
                            onUpdateProfile(editName.trim(), selectedAvatarUrl) {
                                savingProfile = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("@${session.username} · ${session.role.name}", style = MaterialTheme.typography.labelMedium, color = F4FColors.TextSecondary)
                    OutlinedButton(
                        onClick = { showChangePasswordDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAdmin) "Change Admin Password" else "Change PIN")
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign Out")
                    }
                } else {
                    Text("Not signed in", color = F4FColors.TextSecondary)
                    PrimaryLimePillButton(text = "Sign In / Sign Up", onClick = onOpenAuth, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Admin-Only System Diagnostics & Feedback Inbox
        if (isAdmin) {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Admin · System Diagnostics", style = MaterialTheme.typography.titleMedium)
                    Text(health.baseUrl, style = MaterialTheme.typography.bodyMedium, color = F4FColors.TextSecondary)
                    HorizontalDivider(color = F4FColors.HairlineBorder)
                    Text("API Gateway: ${if (health.apiConnected) "Connected (${health.latencyMs} ms)" else "Disconnected"}")
                    Text("PostgreSQL: ${if (health.postgresConnected) "Connected" else "Disconnected"}")
                    Text("Last checked: ${health.lastChecked}", style = MaterialTheme.typography.labelMedium, color = F4FColors.TextMuted)
                    Spacer(Modifier.height(6.dp))
                    PrimaryLimePillButton(
                        text = "Recheck Status",
                        icon = Icons.Outlined.Refresh,
                        onClick = onRecheck,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (feedbackItems.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Community Feedback (${feedbackItems.size})", style = MaterialTheme.typography.titleMedium)
                        feedbackItems.forEach { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(F4FColors.SurfaceMuted)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    "${item.authorName} · ${item.category} · ${item.createdAtLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = F4FColors.ForestMid
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(item.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChangePasswordDialog && session != null) {
        var currentPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var confirmPwd by remember { mutableStateOf("") }
        var pwdError by remember { mutableStateOf<String?>(null) }
        var pwdSaving by remember { mutableStateOf(false) }
        val minLen = if (isAdmin) 6 else 4

        AlertDialog(
            onDismissRequest = { if (!pwdSaving) showChangePasswordDialog = false },
            title = { Text(if (isAdmin) "Change Admin Password" else "Change PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentPwd,
                        onValueChange = { currentPwd = it; pwdError = null },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it; pwdError = null },
                        label = { Text("New Password (min $minLen chars)") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPwd,
                        onValueChange = { confirmPwd = it; pwdError = null },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pwdError != null) {
                        Text(pwdError!!, color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !pwdSaving,
                    onClick = {
                        when {
                            currentPwd.isBlank() -> pwdError = "Enter current password"
                            newPwd.length < minLen -> pwdError = "New password must be at least $minLen characters"
                            newPwd != confirmPwd -> pwdError = "New passwords do not match"
                            else -> {
                                pwdSaving = true
                                onChangePassword(currentPwd, newPwd) { res ->
                                    pwdSaving = false
                                    res.onSuccess {
                                        showChangePasswordDialog = false
                                    }.onFailure { err ->
                                        pwdError = err.localizedMessage ?: "Failed to update password"
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(if (pwdSaving) "Saving..." else "Update", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(enabled = !pwdSaving, onClick = { showChangePasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RoadmapItem(badge: String, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(12.dp)
    ) {
        Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = F4FColors.PitchLime)
        Spacer(Modifier.height(2.dp))
        Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
        Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}
