package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.data.models.BookingSection
import com.riverrocks.landingresort.data.models.DiningSection
import com.riverrocks.landingresort.data.models.ResortEvent
import com.riverrocks.landingresort.data.models.WeatherSnapshot
import com.riverrocks.landingresort.ui.theme.*
import com.riverrocks.landingresort.viewmodel.ResortViewModel
import kotlin.math.roundToInt

@Composable
fun HomeScreen(viewModel: ResortViewModel, modifier: Modifier = Modifier) {
    val user by viewModel.currentUser.collectAsState()
    val weather by viewModel.currentWeather.collectAsState()
    val isGateOpen by viewModel.isGateOpen.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        HeaderSection(firstName = user?.firstName ?: "Guest", stayStatus = user?.stayStatus?.title.orEmpty(), membership = user?.membershipTier?.title ?: "Explorer")
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            GateAccessWidget(isGateOpen = isGateOpen, onOpen = viewModel::openGate)
            QuickLinksSection(viewModel)
            TodaysEventsSection(events = viewModel.todaysEvents, onSeeAll = { viewModel.navigateToBookings(BookingSection.EVENTS) })
            WeatherWidget(weather = weather, isLoading = viewModel.isLoadingWeather.collectAsState().value, error = viewModel.weatherError.collectAsState().value)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeaderSection(firstName: String, stayStatus: String, membership: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(Brush.linearGradient(listOf(DeepBlue, RiverBlue, Color(0xFF3973A6)))),
        contentAlignment = Alignment.BottomStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Welcome back,", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.82f))
                Text(firstName, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stayStatus, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.9f))
                    Text("  •  ", color = Color.White.copy(alpha = 0.55f))
                    Text("$membership Member", style = MaterialTheme.typography.bodyMedium, color = GoldAccent)
                }
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
            ) {
                Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
            }
        }
    }
}

@Composable
private fun GateAccessWidget(isGateOpen: Boolean, onOpen: () -> Unit) {
    var offset by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val maxOffset = with(density) { (280.dp - 64.dp).toPx() }

    IosCard {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.GppGood, contentDescription = null, tint = DeepBlue)
                Spacer(Modifier.width(8.dp))
                Text("Resort Gate Access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.weight(1f))
                if (isGateOpen) {
                    AssistChip(onClick = {}, label = { Text("Open") }, leadingIcon = { Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp)) })
                }
            }

            if (isGateOpen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreen.copy(alpha = 0.10f))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = SuccessGreen)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Gate is Open", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        Text("Auto-closes in 5 seconds", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(DeepBlue.copy(alpha = 0.08f))
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .width(with(density) { (offset + 60f).toDp() })
                            .background(DeepBlue.copy(alpha = 0.05f)),
                    )
                    Text("Slide to Open Gate", modifier = Modifier.align(Alignment.Center), color = DeepBlue.copy(alpha = 0.78f), fontWeight = FontWeight.SemiBold)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(offset.roundToInt() + 4, 0) }
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DeepBlue)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = {
                                        if (offset > maxOffset * 0.85f) {
                                            onOpen()
                                        }
                                        offset = 0f
                                    },
                                ) { _, dragAmount ->
                                    offset = (offset + dragAmount.x).coerceIn(0f, maxOffset)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.KeyboardDoubleArrowRight, contentDescription = "Open gate", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLinksSection(viewModel: ResortViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Quick Actions", modifier = Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickLinkCard(Icons.Default.Restaurant, "Restaurant", "View Menu", RiverBlue, Modifier.weight(1f)) { viewModel.navigateToDining(DiningSection.RESTAURANT) }
            QuickLinkCard(Icons.Default.ShoppingBag, "Meal Prep", "Order To-Go", ForestGreen, Modifier.weight(1f)) { viewModel.navigateToDining(DiningSection.MEAL_PREP) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickLinkCard(Icons.Default.Sailing, "Rentals", "Book Now", GoldAccent, Modifier.weight(1f)) { viewModel.navigateToBookings(BookingSection.VEHICLES) }
            QuickLinkCard(Icons.Default.ConfirmationNumber, "Events", "Today's Schedule", WarningOrange, Modifier.weight(1f)) { viewModel.navigateToBookings(BookingSection.EVENTS) }
        }
    }
}

@Composable
private fun QuickLinkCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    IosCard(
        modifier = modifier
            .height(128.dp)
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .padding(0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(CardBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.72f)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary.copy(alpha = 0.95f), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TodaysEventsSection(events: List<ResortEvent>, onSeeAll: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Upcoming Events", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onSeeAll) { Text("See All") }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            events.forEach { event -> EventMiniCard(event) }
        }
    }
}

@Composable
private fun EventMiniCard(event: ResortEvent) {
    IosCard(modifier = Modifier.width(170.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradientIcon(eventIcon(event.category), null, riverGradient, Modifier.size(28.dp))
                Spacer(Modifier.weight(1f))
                if (event.isFree) {
                    Text("FREE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SuccessGreen)
                }
            }
            Text(event.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            InfoLine(Icons.Default.Schedule, timeText(event.date))
            Text(event.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary.copy(alpha = 0.95f), fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WeatherWidget(weather: WeatherSnapshot?, isLoading: Boolean, error: String?) {
    IosCard {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resort Weather", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = TextSecondary)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(weather?.let { "${it.temperatureFahrenheit}°" } ?: "--°", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("F", modifier = Modifier.padding(bottom = 5.dp), color = TextSecondary)
                }
                Text(weather?.condition ?: if (isLoading) "Loading live conditions" else "Weather unavailable", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (weather != null) {
                    Text("Feels like ${weather.feelsLikeFahrenheit}°", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                } else if (!error.isNullOrEmpty()) {
                    Text(error, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(weatherIcon(weather?.symbolName.orEmpty()), contentDescription = null, tint = RiverBlue, modifier = Modifier.size(42.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoLine(Icons.Default.Air, weather?.let { "${it.windSpeedMPH} mph" } ?: "-- mph")
                    InfoLine(Icons.Default.WaterDrop, weather?.let { "${it.humidityPercent}%" } ?: "--%")
                }
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            }
        }
    }
}
