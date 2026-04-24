package com.example.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.HeritageSite
import com.example.myapplication.ui.theme.*
import com.google.firebase.auth.FirebaseAuth

data class FeatureCard(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val gradientColors: List<Color>,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    onNavigateToMap: () -> Unit,
    onNavigateToItinerary: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToExplore: () -> Unit,
    gemOfTheDay: HeritageSite? = null
) {
    val user = FirebaseAuth.getInstance().currentUser
    val firstName = user?.displayName?.split(" ")?.firstOrNull() ?: "Explorer"

    val features = listOf(
        FeatureCard("Hidden Gems", "Discover India's secrets", "🗺️",
            listOf(Color(0xFF1A3A5C), Color(0xFF0D5C8A)), onNavigateToMap),
        FeatureCard("AI Planner", "Your personal travel guide", "✨",
            listOf(Color(0xFF5C1A3A), Color(0xFF8A0D5C)), onNavigateToItinerary),
        FeatureCard("GI Scanner", "Scan handicraft tags", "📷",
            listOf(Color(0xFF1A5C2A), IndiaGreenDark), onNavigateToScanner),
        FeatureCard("Festival Calendar", "Plan around India's culture", "🎉",
            listOf(Color(0xFF5C3A1A), GoldDark), onNavigateToCalendar),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyBlue, SurfaceDark)))
            .verticalScroll(rememberScrollState())
    ) {
        // ── Hero Header ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A2E44), NavyBlue)
                    )
                )
                .padding(horizontal = 24.dp)
                .padding(top = 56.dp, bottom = 28.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            "Namaste, $firstName 🙏",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            "Discover Incredible India",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Saffron, SaffronDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🇮🇳", fontSize = 22.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Explore Gems banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToExplore),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(Saffron.copy(alpha = 0.85f), Color(0xFFD94F1E).copy(alpha = 0.85f))),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Explore Heritage Sites",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Browse all hidden gems across India",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            Icon(Icons.Default.ArrowForward, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Gem of the Day ──────────────────────────────────────────────────
        if (gemOfTheDay != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader("🌟 Gem of the Day")
                Spacer(modifier = Modifier.height(10.dp))
                GemOfTheDayCard(site = gemOfTheDay, onPlanVisit = {})
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // ── Features Grid ───────────────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionHeader("✦ Quick Access")
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                features.chunked(2).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { feature ->
                            FeatureCardItem(
                                feature = feature,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Stats Ribbon ────────────────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionHeader("📊 BharatSync Mission")
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatChip("15+", "Heritage\nSites", Saffron, Modifier.weight(1f))
                StatChip("100+", "GI\nProducts", IndiaGreen, Modifier.weight(1f))
                StatChip("AI", "Powered\nItinerary", Gold, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── Mission card ────────────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard)
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("🏛️", fontSize = 32.sp)
                Column {
                    Text(
                        "Vocal for Local",
                        fontWeight = FontWeight.Bold,
                        color = Saffron,
                        fontSize = 15.sp
                    )
                    Text(
                        "Supporting Atmanirbhar Bharat by connecting travellers with India's unsung heritage and artisans.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp)) // space for bottom nav
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = TextSecondary,
        letterSpacing = 0.5.sp
    )
}

@Composable
private fun FeatureCardItem(feature: FeatureCard, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    Card(
        modifier = modifier
            .height(130.dp)
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = feature.onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(feature.gradientColors),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(16.dp)
        ) {
            Column {
                Text(feature.emoji, fontSize = 28.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    feature.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 18.sp
                )
                Text(
                    feature.subtitle,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun GemOfTheDayCard(site: HeritageSite, onPlanVisit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF0D3B5C), Color(0xFF1A3A2E))),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            site.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        site.relatedFestival?.let {
                            Text("🎉 $it", fontSize = 12.sp, color = Gold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Saffron.copy(alpha = 0.2f)
                    ) {
                        Text(
                            "📍 Heritage",
                            color = Saffron,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    site.historicalSignificance.take(120) + if (site.historicalSignificance.length > 120) "…" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
                OutlinedButton(
                    onClick = onPlanVisit,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Saffron),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Plan a Visit ✈️", color = Saffron, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = color)
            Text(label, fontSize = 11.sp, color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 14.sp)
        }
    }
}
