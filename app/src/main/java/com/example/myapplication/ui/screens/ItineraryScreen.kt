package com.example.myapplication.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.viewmodel.ItineraryUiState
import com.example.myapplication.ui.viewmodel.TravelViewModel

private val ALL_INTERESTS = listOf("History", "Culture", "Food", "Art", "Architecture", "Nature", "Handicraft", "Temples", "Wildlife")
private val BUDGET_OPTIONS = listOf("Budget 💰", "Mid-range 💳", "Luxury ✨")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ItineraryScreen(
    onNavigateBack: () -> Unit,
    prefillLocation: String = "",
    viewModel: TravelViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var location by remember { mutableStateOf(prefillLocation) }
    var selectedInterests by remember { mutableStateOf(setOf("History", "Culture")) }
    var days by remember { mutableStateOf("3") }
    var selectedBudget by remember { mutableStateOf(BUDGET_OPTIONS[1]) }

    val state by viewModel.itineraryState.collectAsState()

    LaunchedEffect(prefillLocation) {
        if (prefillLocation.isNotBlank()) {
            viewModel.generateItinerary(prefillLocation, selectedInterests.toList(), 3)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI Itinerary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                        if (prefillLocation.isNotBlank()) {
                            Text(
                                "✨ Planning trip to $prefillLocation",
                                style = MaterialTheme.typography.labelSmall,
                                color = Saffron
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                    }
                },
                actions = {
                    if (state is ItineraryUiState.Success) {
                        IconButton(onClick = {
                            val itinerary = (state as ItineraryUiState.Success).itinerary
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "🗺️ My BharatSync Itinerary for $location:\n\n$itinerary")
                                putExtra(Intent.EXTRA_SUBJECT, "BharatSync Travel Plan — $location")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Itinerary"))
                        }) {
                            Icon(Icons.Default.Share, "Share", tint = Saffron)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBlue)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyBlue, SurfaceDark)))
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Location input
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location (e.g., Jaipur, Hampi, Agra)") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = Saffron) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Saffron,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = Saffron,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = Saffron,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            // Days input
            OutlinedTextField(
                value = days,
                onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 2) days = it },
                label = { Text("Number of Days (1–30)") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, null, tint = Saffron) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Saffron,
                    unfocusedBorderColor = TextMuted,
                    focusedLabelColor = Saffron,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = Saffron,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            // Budget selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Budget:", style = MaterialTheme.typography.labelMedium, color = TextSecondary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BUDGET_OPTIONS.forEach { budget ->
                        val selected = selectedBudget == budget
                        FilterChip(
                            selected = selected,
                            onClick = { selectedBudget = budget },
                            label = { Text(budget, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                selectedLabelColor = NavyBlue,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = TextMuted,
                                selectedBorderColor = Gold,
                                enabled = true,
                                selected = selected
                            )
                        )
                    }
                }
            }

            // Selectable interest chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Interests:", style = MaterialTheme.typography.labelMedium, color = TextSecondary, fontSize = 13.sp)
                    Text("${selectedInterests.size} selected", fontSize = 11.sp, color = TextMuted)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ALL_INTERESTS.forEach { interest ->
                        val selected = selectedInterests.contains(interest)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedInterests = if (selected)
                                    selectedInterests - interest
                                else
                                    selectedInterests + interest
                            },
                            label = { Text(interest, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Saffron,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = TextMuted,
                                selectedBorderColor = Saffron,
                                enabled = true,
                                selected = selected
                            )
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val budgetNote = when (selectedBudget) {
                        BUDGET_OPTIONS[0] -> "budget traveller (prefer free/cheap options, local transport, dhabbas)"
                        BUDGET_OPTIONS[2] -> "luxury traveller (5-star hotels, private tours, fine dining)"
                        else -> "mid-range traveller"
                    }
                    val interestsWithBudget = selectedInterests.toList() + listOf("I am a $budgetNote")
                    viewModel.generateItinerary(location, interestsWithBudget, days.toIntOrNull() ?: 3)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = state !is ItineraryUiState.Loading && location.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Saffron)
            ) {
                if (state is ItineraryUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Consulting local guides…", fontWeight = FontWeight.SemiBold)
                } else {
                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("✨ Generate Travel Plan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            // State display
            when (val currentState = state) {
                is ItineraryUiState.Idle -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🗺️", fontSize = 24.sp)
                            Text(
                                "Enter a location and tap Generate to create your personalised India travel plan powered by AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                is ItineraryUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = Saffron)
                        Text("Consulting local guides…", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }

                is ItineraryUiState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Your Itinerary",
                                    fontWeight = FontWeight.Bold,
                                    color = Saffron,
                                    fontSize = 14.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = IndiaGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        "AI Generated",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IndiaGreenLight,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = TextMuted.copy(alpha = 0.2f))
                            Text(
                                text = currentState.itinerary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                is ItineraryUiState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = ErrorRed)
                            Text(
                                text = currentState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
