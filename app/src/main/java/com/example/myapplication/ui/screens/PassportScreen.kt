package com.example.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.viewmodel.PassportViewModel
import com.google.firebase.auth.FirebaseAuth

// All possible badges with their display info
private data class BadgeDef(val id: String, val emoji: String, val label: String)

private val ALL_BADGES = listOf(
    BadgeDef("Taj_Mahal_Explorer", "🕌", "Taj Mahal"),
    BadgeDef("Hampi_Ruins_Explorer", "🏛️", "Hampi"),
    BadgeDef("Ajanta_Caves_Explorer", "⛰️", "Ajanta Caves"),
    BadgeDef("Qutub_Minar_Explorer", "🗼", "Qutub Minar"),
    BadgeDef("Konark_Sun_Temple_Explorer", "☀️", "Konark"),
    BadgeDef("Mahabodhi_Temple_Explorer", "🪷", "Mahabodhi"),
    BadgeDef("Mehrangarh_Fort_Explorer", "🏰", "Mehrangarh"),
    BadgeDef("Ellora_Caves_Explorer", "🗿", "Ellora Caves"),
    BadgeDef("Nalanda_University_Ruins_Explorer", "📚", "Nalanda"),
    BadgeDef("Kanjeevaram_Scan", "🧵", "GI Scan"),
    BadgeDef("First_Itinerary", "✈️", "First Trip"),
    BadgeDef("Super_Traveller", "⭐", "Super Traveller"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassportScreen(
    onSignOut: () -> Unit,
    viewModel: PassportViewModel = hiltViewModel()
) {
    val passport by viewModel.passport.collectAsState()
    val user = FirebaseAuth.getInstance().currentUser
    val displayName = user?.displayName ?: user?.email ?: "Explorer"
    val email = user?.email ?: "guest"

    val points = passport?.accumulatedPoints ?: 0
    val unlockedBadges = passport?.unlockedBadges ?: emptyList()
    val visitedCount = passport?.visitedSitesCount ?: 0
    val scanCount = passport?.scanCount ?: 0

    // Animated point counter
    val animatedPoints by animateIntAsState(
        targetValue = points,
        animationSpec = tween(1000),
        label = "points"
    )

    // Progress to next milestone (every 500 pts)
    val nextMilestone = ((points / 500) + 1) * 500
    val progress = if (nextMilestone > 0) (points % 500) / 500f else 0f
    val animatedProgress by animateFloatAsState(progress, tween(1000), label = "progress")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Heritage Passport", fontWeight = FontWeight.Bold, color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBlue),
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Sign Out", tint = TextSecondary)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyBlue, SurfaceDark)))
                .padding(pad)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // ── Passport Card ──────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A3355), Color(0xFF0D2B1A), Color(0xFF3A1A0D))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    "DIGITAL PASSPORT",
                                    fontSize = 10.sp,
                                    letterSpacing = 2.sp,
                                    color = Gold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    displayName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                Text(email, fontSize = 12.sp, color = TextSecondary)
                            }
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(Saffron, SaffronDark))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🇮🇳", fontSize = 28.sp)
                            }
                        }

                        HorizontalDivider(color = TextMuted.copy(alpha = 0.3f))

                        // Points display
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "$animatedPoints",
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Gold
                                )
                                Text("Heritage Points", fontSize = 12.sp, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${unlockedBadges.size}/${ALL_BADGES.size}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IndiaGreen
                                )
                                Text("Badges Earned", fontSize = 12.sp, color = TextSecondary)
                            }
                        }

                        // Progress bar to next milestone
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Progress to $nextMilestone pts", fontSize = 11.sp, color = TextSecondary)
                                Text("${(animatedProgress * 100).toInt()}%", fontSize = 11.sp, color = Gold)
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Gold,
                                trackColor = SurfaceElevated
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Stats Row ─────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PassportStatCard("Sites\nVisited", "$visitedCount", Saffron, Modifier.weight(1f))
                PassportStatCard("Items\nScanned", "$scanCount", IndiaGreen, Modifier.weight(1f))
                PassportStatCard("Rank", tierLabel(points), Gold, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Badges ────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    "🏅 Badge Collection",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
                Text(
                    "Earn badges by exploring sites and scanning GI tags",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Badge grid (3 columns)
                ALL_BADGES.chunked(3).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    ) {
                        row.forEach { badge ->
                            val unlocked = unlockedBadges.contains(badge.id)
                            BadgeItem(badge = badge, unlocked = unlocked, modifier = Modifier.weight(1f))
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun PassportStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = color)
            Text(label, fontSize = 10.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 13.sp)
        }
    }
}

@Composable
private fun BadgeItem(badge: BadgeDef, unlocked: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .then(
                if (unlocked) Modifier.border(1.5.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) SurfaceCard else SurfaceDark
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                if (unlocked) badge.emoji else "🔒",
                fontSize = 24.sp
            )
            Text(
                badge.label,
                fontSize = 10.sp,
                color = if (unlocked) TextPrimary else TextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
                fontWeight = if (unlocked) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

private fun tierLabel(points: Int) = when {
    points >= 2000 -> "Legend"
    points >= 1000 -> "Expert"
    points >= 500  -> "Adventurer"
    points >= 100  -> "Explorer"
    else           -> "Novice"
}
