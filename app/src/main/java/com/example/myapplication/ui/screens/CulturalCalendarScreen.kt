package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*

data class FestivalEvent(
    val name: String,
    val emoji: String,
    val month: String,
    val region: String,
    val description: String,
    val aiQuery: String  // pre-filled location for itinerary
)

val INDIA_FESTIVALS = listOf(
    FestivalEvent("Diwali", "🪔", "October/November", "Pan-India",
        "Festival of Lights — celebrated with diyas, sweets, and fireworks across India.",
        "Varanasi"),
    FestivalEvent("Holi", "🎨", "March", "Pan-India",
        "Festival of Colors — spring celebration with coloured powder and water.",
        "Mathura"),
    FestivalEvent("Durga Puja", "🪘", "October", "Kolkata, West Bengal",
        "10-day celebration of Goddess Durga with elaborate pandals and cultural performances.",
        "Kolkata"),
    FestivalEvent("Ganesh Chaturthi", "🐘", "August/September", "Mumbai, Maharashtra",
        "11-day festival honouring Lord Ganesha with grand processions and idol immersion.",
        "Mumbai"),
    FestivalEvent("Onam", "🌸", "August/September", "Kerala",
        "Harvest festival of Kerala with snake boat races, Pookalam, and grand feasts.",
        "Alleppey"),
    FestivalEvent("Pongal", "☀️", "January", "Tamil Nadu",
        "4-day harvest festival of Tamil Nadu celebrated with freshly cooked Pongal.",
        "Madurai"),
    FestivalEvent("Rath Yatra", "🎡", "June/July", "Puri, Odisha",
        "Chariot procession of Lord Jagannath — one of the world's largest religious gatherings.",
        "Puri"),
    FestivalEvent("Pushkar Camel Fair", "🐪", "November", "Pushkar, Rajasthan",
        "World's largest camel fair with trading, folk performances, and competitions.",
        "Pushkar"),
    FestivalEvent("Hornbill Festival", "🦅", "December", "Nagaland",
        "Festival of Festivals in Nagaland — showcasing tribes, food, and indigenous arts.",
        "Kohima"),
    FestivalEvent("Hampi Utsav", "🏛️", "November", "Hampi, Karnataka",
        "3-day cultural festival at the ruins of Vijayanagara Empire with heritage walks.",
        "Hampi"),
    FestivalEvent("Konark Dance Festival", "💃", "December", "Konark, Odisha",
        "Classical dance performances against the backdrop of Konark Sun Temple.",
        "Konark"),
    FestivalEvent("Taj Mahotsav", "🕌", "February", "Agra, UP",
        "10-day crafts, culture, and cuisine festival near the Taj Mahal.",
        "Agra"),
    FestivalEvent("Losar", "🙏", "February/March", "Ladakh, Himachal",
        "Tibetan New Year festival celebrated with masked dances and monastery visits.",
        "Leh"),
    FestivalEvent("Baisakhi", "🌾", "April", "Punjab",
        "Harvest festival of Punjab marking the Sikh New Year with bhangra and processions.",
        "Amritsar"),
    FestivalEvent("Navratri", "🎵", "October", "Gujarat",
        "9-night festival with Garba and Dandiya dances — biggest celebration in Gujarat.",
        "Ahmedabad"),
    FestivalEvent("Thaipusam", "🏺", "January/February", "Tamil Nadu",
        "Hindu festival dedicated to Lord Murugan with kavadi processions.",
        "Palani"),
    FestivalEvent("Rann Utsav", "🏜️", "November–February", "Kutch, Gujarat",
        "Seasonal cultural festival in the White Rann of Kutch with folk performances.",
        "Bhuj"),
    FestivalEvent("Mysore Dasara", "👑", "October", "Mysore, Karnataka",
        "Royal procession and illumination of Mysore Palace — a 10-day celebration.",
        "Mysore"),
    FestivalEvent("Modhera Dance Festival", "⛩️", "January", "Modhera, Gujarat",
        "Classical dance festival at the 11th-century Sun Temple of Modhera.",
        "Mehsana"),
    FestivalEvent("Ziro Music Festival", "🎸", "September", "Ziro, Arunachal Pradesh",
        "Indie music festival set in the beautiful Ziro Valley among the Apatani tribe.",
        "Ziro"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CulturalCalendarScreen(
    onGenerateItinerary: (String) -> Unit
) {
    val months = listOf("All", "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December")
    var selectedMonth by remember { mutableStateOf("All") }

    val filtered = if (selectedMonth == "All") INDIA_FESTIVALS
    else INDIA_FESTIVALS.filter { it.month.contains(selectedMonth, ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cultural Calendar", fontWeight = FontWeight.Bold, color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBlue)
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyBlue, SurfaceDark)))
                .padding(pad)
        ) {
            // Hero banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF5C1A0D), SaffronDark.copy(alpha = 0.8f)))
                    )
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🎉", fontSize = 32.sp)
                    Column {
                        Text(
                            "20 Major Indian Festivals",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                        Text(
                            "Tap any festival to generate an AI travel plan",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Month filter
            ScrollableTabRow(
                selectedTabIndex = months.indexOf(selectedMonth).coerceAtLeast(0),
                edgePadding = 16.dp,
                containerColor = SurfaceDark,
                contentColor = Saffron
            ) {
                months.forEach { month ->
                    Tab(
                        selected = selectedMonth == month,
                        onClick = { selectedMonth = month },
                        text = {
                            Text(
                                month,
                                fontSize = 12.sp,
                                color = if (selectedMonth == month) Saffron else TextSecondary
                            )
                        }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.name }) { festival ->
                    FestivalCard(festival = festival, onGenerateItinerary = { onGenerateItinerary(festival.aiQuery) })
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun FestivalCard(festival: FestivalEvent, onGenerateItinerary: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(festival.emoji, fontSize = 30.sp)
                    Column {
                        Text(festival.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                        Text(festival.month, fontSize = 12.sp, color = Gold, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = IndiaGreen.copy(alpha = 0.2f)
                ) {
                    Text(
                        "📍 ${festival.region.take(14)}",
                        color = IndiaGreenLight,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                festival.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Button(
                onClick = onGenerateItinerary,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Saffron),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Plan Festival Trip", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
