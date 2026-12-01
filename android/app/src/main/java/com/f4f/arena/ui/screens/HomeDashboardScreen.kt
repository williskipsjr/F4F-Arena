package com.f4f.arena.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f4f.arena.ui.components.GlassSearchBar
import com.f4f.arena.ui.components.PollAdminOverflowMenu
import com.f4f.arena.ui.components.PrimaryLimePillButton
import com.f4f.arena.ui.components.VoterAvatarStack
import com.f4f.arena.ui.state.*
import com.f4f.arena.ui.theme.F4FColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    session: UserSessionUi?,
    searchQuery: String,
    featuredPoll: MatchCardUi?,
    recentEndedMatch: MatchCardUi?,
    markedPlayDates: Set<String> = emptySet(),
    onConfirmPlayDates: (Set<String>) -> Unit = {},
    onSearchChange: (String) -> Unit,
    onAvatarClick: () -> Unit,
    onVote: (matchId: String, voteIn: Boolean) -> Unit,
    onOpenVoters: (matchId: String) -> Unit,
    onSwitchFormat: (matchId: String, format: MatchFormat) -> Unit,
    onOpenTeams: (matchId: String) -> Unit,
    onOpenCheckIn: (matchId: String) -> Unit,
    onEndMatch: (matchId: String) -> Unit = {},
    onDeleteMatch: (matchId: String) -> Unit = {},
    onSeeAllMatches: () -> Unit,
    onCreateNewPoll: () -> Unit
) {
    val isAdmin = session?.role == UserRole.ADMIN

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(F4FColors.CanvasOffWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .background(F4FColors.HeroVerticalBrush)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "Hello! ",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = session?.name ?: "Guest",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "F4F Community · ${if (isAdmin) "Admin" else if (session != null) "Player" else "Tap avatar to Sign In"}",
                                    color = Color.White.copy(alpha = 0.84f),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                .clickable(onClick = onAvatarClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (session?.name?.take(2) ?: "IN").uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    MiniPlayCalendarCard(
                        markedDates = markedPlayDates,
                        isAdmin = isAdmin,
                        onConfirmDates = onConfirmPlayDates
                    )

                    Spacer(Modifier.height(14.dp))

                    GlassSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = "Search matches or venues..."
                    )
                }
            }

            if (featuredPoll != null) {
                item {
                    FeaturedPollCard(
                        poll = featuredPoll,
                        isAdmin = isAdmin,
                        onVote = { voteIn -> onVote(featuredPoll.id, voteIn) },
                        onOpenVoters = { onOpenVoters(featuredPoll.id) },
                        onSwitchFormat = { fmt -> onSwitchFormat(featuredPoll.id, fmt) },
                        onOpenTeams = { onOpenTeams(featuredPoll.id) },
                        onEndMatch = { onEndMatch(featuredPoll.id) },
                        onDeleteMatch = { onDeleteMatch(featuredPoll.id) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                if (!featuredPoll.isEnded) {
                    item {
                        MatchdayQuickStatusRow(
                            poll = featuredPoll,
                            onOpenTeams = { onOpenTeams(featuredPoll.id) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            if (recentEndedMatch != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Last Match Recap",
                            style = MaterialTheme.typography.titleLarge,
                            color = F4FColors.TextPrimary
                        )
                        Text(
                            text = "Past Matches →",
                            style = MaterialTheme.typography.labelMedium,
                            color = F4FColors.ForestMid,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(onClick = onSeeAllMatches)
                        )
                    }
                }

                item {
                    ExploreMatchCard(
                        match = recentEndedMatch,
                        isAdmin = isAdmin,
                        onViewTeams = { onOpenTeams(recentEndedMatch.id) },
                        onCheckIn = { onOpenCheckIn(recentEndedMatch.id) },
                        onEndMatch = { onEndMatch(recentEndedMatch.id) },
                        onDeleteMatch = { onDeleteMatch(recentEndedMatch.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = F4FColors.CardWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .clickable(onClick = onSeeAllMatches)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Past Matches & Squad Photos",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = F4FColors.TextPrimary
                                )
                                Text(
                                    text = "View completed matches, lineups & turf fees",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = F4FColors.TextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.ArrowForward,
                                contentDescription = "Open Matches",
                                tint = F4FColors.ForestDeep
                            )
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            ExtendedFloatingActionButton(
                onClick = onCreateNewPoll,
                containerColor = F4FColors.ForestDeep,
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 108.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("New Poll", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FeaturedPollCard(
    poll: MatchCardUi,
    isAdmin: Boolean,
    onVote: (Boolean) -> Unit,
    onOpenVoters: () -> Unit,
    onSwitchFormat: (MatchFormat) -> Unit,
    onOpenTeams: () -> Unit,
    onEndMatch: () -> Unit,
    onDeleteMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = F4FColors.ForestDeep.copy(alpha = 0.14f))
            .then(
                if (poll.isEnded) Modifier.border(1.5.dp, Color(0xFFFCA5A5), RoundedCornerShape(24.dp))
                else Modifier
            )
            .clickable(onClick = onOpenVoters),
        shape = RoundedCornerShape(24.dp),
        color = if (poll.isEnded) Color(0xFFFEF2F2) else F4FColors.CardWhite
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (poll.isEnded) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFDC2626))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("MATCH ENDED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        Text(
                            text = if (poll.pollOpen) "Poll open · ${poll.dateLabel}" else "Poll closed · ${poll.dateLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = F4FColors.ForestMid
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Votes & Comments",
                        style = MaterialTheme.typography.labelMedium,
                        color = F4FColors.ForestMid,
                        modifier = Modifier.clickable(onClick = onOpenVoters)
                    )
                    if (isAdmin) {
                        PollAdminOverflowMenu(
                            matchTitle = poll.title,
                            isEnded = poll.isEnded,
                            onEndMatch = onEndMatch,
                            onDeleteMatch = onDeleteMatch
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = poll.title,
                style = MaterialTheme.typography.headlineMedium,
                color = F4FColors.TextPrimary
            )

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable(onClick = onOpenVoters)
            ) {
                VoterAvatarStack(initials = poll.voterInitials)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${poll.inCount} IN",
                        color = Color(0xFF166534),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFEE2E2))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${poll.outCount} OUT",
                        color = Color(0xFF991B1B),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "${poll.timelineLabel} · ${poll.venue} · ${poll.format.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (poll.isEnded) Color(0xFFB91C1C) else if (poll.isOngoing) F4FColors.PitchGreen else F4FColors.TextSecondary,
                fontWeight = if (poll.isOngoing || poll.isEnded) FontWeight.SemiBold else FontWeight.Normal
            )

            if (poll.isEnded && !poll.postMatchPhotoUrl.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                MatchPostPhoto(photoUrl = poll.postMatchPhotoUrl)
            }

            if (poll.isEnded && poll.feePerPlayer != null && poll.turfFee != null) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEE2E2))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Payment Due: ₹${poll.feePerPlayer} / player (Total Turf Fee ₹${poll.turfFee})",
                        color = Color(0xFF991B1B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val votedIn = poll.currentUserVoteIn == true
                val votedOut = poll.currentUserVoteIn == false

                PrimaryLimePillButton(
                    text = if (votedIn) "Voted IN" else "Vote IN",
                    icon = Icons.Outlined.ThumbUp,
                    onClick = { onVote(true) },
                    modifier = Modifier.weight(1f)
                )

                OutlinedButton(
                    onClick = { onVote(false) },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (votedOut) F4FColors.NavCharcoal else F4FColors.SurfaceMuted,
                        contentColor = if (votedOut) Color.White else F4FColors.TextPrimary
                    ),
                    border = null
                ) {
                    Text(
                        text = if (votedOut) "Voted OUT" else "Vote OUT",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = F4FColors.HairlineBorder)
            Spacer(Modifier.height(12.dp))

            if (isAdmin) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MatchFormat.entries.forEach { fmt ->
                        val active = poll.format == fmt
                        Box(
                            modifier = Modifier
                                .widthIn(min = 84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) F4FColors.ForestDeep else F4FColors.SurfaceMuted)
                                .clickable { onSwitchFormat(fmt) }
                                .padding(vertical = 8.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${fmt.size}v${fmt.size}",
                                    color = if (active) F4FColors.PitchLime else F4FColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = fmt.mathSummary(poll.inCount),
                                    color = if (active) Color.White.copy(alpha = 0.85f) else F4FColors.TextSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (poll.inCount >= poll.format.size) {
                    Spacer(Modifier.height(10.dp))
                    PrimaryLimePillButton(
                        text = if (poll.teamsReady) "Open Team Board" else "Generate Teams (${poll.format.label})",
                        icon = Icons.Outlined.SportsSoccer,
                        onClick = onOpenTeams,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${poll.format.label} · ${poll.format.mathSummary(poll.inCount)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = F4FColors.TextSecondary
                    )
                    Text(
                        text = "View Teams",
                        style = MaterialTheme.typography.labelMedium,
                        color = F4FColors.ForestMid,
                        modifier = Modifier.clickable(onClick = onOpenTeams)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreMatchCard(
    match: MatchCardUi,
    isAdmin: Boolean,
    onViewTeams: () -> Unit,
    onCheckIn: () -> Unit,
    onEndMatch: () -> Unit,
    onDeleteMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = F4FColors.ForestDeep.copy(alpha = 0.08f))
            .then(
                if (match.isEnded) Modifier.border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(22.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(22.dp),
        color = if (match.isEnded) Color(0xFFFEF2F2) else F4FColors.CardWhite
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = F4FColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (match.isOngoing) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("ONGOING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = F4FColors.ForestDeep)
                        }
                    } else if (match.isEnded) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(F4FColors.SurfaceMuted)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("ENDED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = F4FColors.TextMuted)
                        }
                    }
                    Text(
                        text = match.format.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = F4FColors.ForestMid
                    )
                    if (isAdmin) {
                        PollAdminOverflowMenu(
                            matchTitle = match.title,
                            isEnded = match.isEnded,
                            onEndMatch = onEndMatch,
                            onDeleteMatch = onDeleteMatch
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${match.timelineLabel} · ${match.inCount} IN · ${if (match.isEnded) "Completed" else if (match.finalised) "Finalised" else if (match.teamsReady) "Teams Ready" else "Draft"}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (match.isEnded) Color(0xFFB91C1C) else if (match.isOngoing) F4FColors.ForestMid else F4FColors.TextSecondary
            )
            if (match.isEnded && !match.postMatchPhotoUrl.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                MatchPostPhoto(photoUrl = match.postMatchPhotoUrl)
            }
            if (match.isEnded && match.feePerPlayer != null && match.turfFee != null) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEE2E2))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Payment Due: ₹${match.feePerPlayer} / player (Total ₹${match.turfFee})",
                        color = Color(0xFF991B1B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewTeams,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("View Teams", fontWeight = FontWeight.SemiBold, color = F4FColors.TextPrimary)
                }
                if (isAdmin && !match.isEnded) {
                    Button(
                        onClick = onCheckIn,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = F4FColors.ForestDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Check In", fontWeight = FontWeight.SemiBold)
                    }
                    if (match.teamsReady || match.isOngoing) {
                        OutlinedButton(
                            onClick = onEndMatch,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("End", fontWeight = FontWeight.SemiBold, color = F4FColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchdayQuickStatusRow(
    poll: MatchCardUi,
    onOpenTeams: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = F4FColors.CardWhite,
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(
                    text = "YOUR RSVP",
                    style = MaterialTheme.typography.labelSmall,
                    color = F4FColors.TextMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when (poll.currentUserVoteIn) {
                        true -> "You're IN"
                        false -> "Voted OUT"
                        null -> "Not voted yet"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = when (poll.currentUserVoteIn) {
                        true -> F4FColors.ForestDeep
                        false -> Color(0xFFB91C1C)
                        null -> F4FColors.TextSecondary
                    }
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (poll.finalised || poll.teamsReady) Color(0xFFDCFCE7) else F4FColors.CardWhite,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpenTeams)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(
                    text = "SQUAD STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = F4FColors.TextMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when {
                        poll.finalised -> "Lineups Ready →"
                        poll.teamsReady -> "Draft Teams →"
                        else -> "${poll.inCount} IN · Open"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = F4FColors.ForestDeep
                )
            }
        }
    }
}

@Composable
private fun MiniPlayCalendarCard(
    markedDates: Set<String>,
    isAdmin: Boolean,
    onConfirmDates: (Set<String>) -> Unit
) {
    var monthOffset by remember { mutableStateOf(0) }
    var selectedHint by remember { mutableStateOf<String?>(null) }
    var showPickerDialog by remember { mutableStateOf(false) }

    val todayKey = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val year = cal.get(Calendar.YEAR)
    val monthOneBased = cal.get(Calendar.MONTH) + 1

    val totalCells = firstDayOffset + daysInMonth
    val rowsCount = (totalCells + 6) / 7

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF123520).copy(alpha = 0.92f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIKELY PLAY DATES",
                        color = F4FColors.PitchLime,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = monthTitle,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { monthOffset-- },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { monthOffset++ },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ChevronRight,
                            contentDescription = "Next month",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (isAdmin) {
                        IconButton(
                            onClick = { showPickerDialog = true },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Set play dates",
                                tint = F4FColors.PitchLime,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLabel ->
                    Text(
                        text = dayLabel,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            for (rowIdx in 0 until rowsCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (colIdx in 0 until 7) {
                        val cellIndex = rowIdx * 7 + colIdx
                        val dayNum = cellIndex - firstDayOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, monthOneBased, dayNum)
                            val isMarked = dateKey in markedDates
                            val isToday = dateKey == todayKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (isMarked) F4FColors.PitchLime else Color.Transparent)
                                        .then(
                                            if (isToday && !isMarked) {
                                                Modifier.border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable(enabled = isMarked) {
                                            selectedHint = "Match likely on $dateKey"
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = if (isMarked) F4FColors.ForestDeep else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = if (isMarked || isToday) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(28.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(F4FColors.PitchLime)
                )
                Text(
                    text = selectedHint
                        ?: if (isAdmin) "Tap ▾ above to set & confirm likely play dates"
                        else "Highlighted = Likely match day",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    if (showPickerDialog && isAdmin) {
        PlayDatesPickerDialog(
            initialDates = markedDates,
            initialMonthOffset = monthOffset,
            onDismiss = { showPickerDialog = false },
            onConfirm = { updated ->
                showPickerDialog = false
                onConfirmDates(updated)
            }
        )
    }
}

@Composable
private fun PlayDatesPickerDialog(
    initialDates: Set<String>,
    initialMonthOffset: Int,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit
) {
    var draftDates by remember { mutableStateOf(initialDates) }
    var monthOffset by remember { mutableStateOf(initialMonthOffset) }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val year = cal.get(Calendar.YEAR)
    val monthOneBased = cal.get(Calendar.MONTH) + 1
    val rowsCount = (firstDayOffset + daysInMonth + 6) / 7

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Likely Play Dates", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { monthOffset-- }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous")
                    }
                    Text(monthTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { monthOffset++ }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = "Next")
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                        Text(
                            text = d,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = F4FColors.TextSecondary,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                for (rowIdx in 0 until rowsCount) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (colIdx in 0 until 7) {
                            val dayNum = rowIdx * 7 + colIdx - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, monthOneBased, dayNum)
                                val selected = dateKey in draftDates
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) F4FColors.ForestDeep else Color.Transparent)
                                            .clickable {
                                                draftDates = if (selected) draftDates - dateKey else draftDates + dateKey
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            color = if (selected) F4FColors.PitchLime else F4FColors.TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(34.dp))
                            }
                        }
                    }
                }

                Text(
                    text = "${draftDates.size} date(s) selected",
                    style = MaterialTheme.typography.labelMedium,
                    color = F4FColors.ForestMid
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftDates) },
                colors = ButtonDefaults.buttonColors(containerColor = F4FColors.ForestDeep)
            ) {
                Text("Confirm", color = F4FColors.PitchLime, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
