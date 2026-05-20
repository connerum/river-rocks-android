package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.data.models.Accommodation
import com.riverrocks.landingresort.data.models.AccommodationType
import com.riverrocks.landingresort.data.models.RentalVehicle
import com.riverrocks.landingresort.data.models.VehicleCategory
import com.riverrocks.landingresort.data.models.RentalRateOption
import com.riverrocks.landingresort.data.models.ResortEvent
import com.riverrocks.landingresort.viewmodel.ResortViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(viewModel: ResortViewModel) {
    var selectedSection by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bookings", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    label = { Text("Stay") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    label = { Text("Rentals") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedSection == 2,
                    onClick = { selectedSection = 2 },
                    label = { Text("Events") },
                    modifier = Modifier.weight(1f)
                )
            }

            when (selectedSection) {
                0 -> AccommodationsContent(viewModel)
                1 -> RentalsContent(viewModel)
                2 -> EventsContent(viewModel)
            }
        }
    }
}

@Composable
fun AccommodationsContent(viewModel: ResortViewModel) {
    val accommodations by viewModel.accommodations.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Stay at River Rocks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Book your perfect riverside retreat", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(accommodations) { acc ->
            AccommodationCard(acc)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun AccommodationCard(acc: Accommodation) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(acc.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = when (acc.type) {
                            AccommodationType.CABIN -> "Cabin"
                            AccommodationType.LODGE -> "Lodge Suite"
                            AccommodationType.TREEHOUSE -> "Treehouse"
                            AccommodationType.COTTAGE -> "Cottage"
                            AccommodationType.RV_SITE -> "RV Site"
                            else -> "Other"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (acc.isAvailable) {
                    SuggestionChip(onClick = {}, label = { Text("Book") })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = acc.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
            if (acc.sleeps > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Up to ${acc.sleeps} guests", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                acc.amenities.take(4).forEach { amenity ->
                    AssistChip(
                        onClick = {},
                        label = { Text(amenity, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(24.dp)
                    )
                }
            }

            if (acc.bookingButtonTitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { /* book */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(acc.bookingButtonTitle)
                }
            }
        }
    }
}

@Composable
fun RentalsContent(viewModel: ResortViewModel) {
    val vehicles by viewModel.rentalVehicles.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Watercraft Rentals", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Explore the Coosa River with our rental fleet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(vehicles) { vehicle ->
            RentalVehicleCard(vehicle)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun RentalVehicleCard(vehicle: RentalVehicle) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(vehicle.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = when (vehicle.category) {
                            VehicleCategory.KAYAK -> "Kayak"
                            VehicleCategory.PADDLEBOARD -> "Paddleboard"
                            VehicleCategory.MOTOR_BOAT -> "Motor Boat"
                            VehicleCategory.JET_SKI -> "Jet Ski"
                            VehicleCategory.BOAT -> "Boat"
                            else -> "Other"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                val firstRate = vehicle.rateOptions.firstOrNull()
                if (firstRate != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$${firstRate.price.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "/ ${firstRate.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = vehicle.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(vehicle.capacityText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Approval, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(vehicle.ageRequirementText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (vehicle.bookingNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "✓ ${vehicle.bookingNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (vehicle.rateOptions.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    vehicle.rateOptions.forEach { rate ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text("${rate.label}: $${rate.price.toInt()}", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            if (vehicle.bookingButtonTitle.contains("Call", ignoreCase = true)) {
                OutlinedButton(
                    onClick = { /* call */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(vehicle.bookingButtonTitle)
                }
            } else {
                Button(
                    onClick = { /* book */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(vehicle.bookingButtonTitle)
                }
            }
        }
    }
}

@Composable
fun EventsContent(viewModel: ResortViewModel) {
    val events by viewModel.events.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Events & Activities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Join our daily activities and special events", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(events) { event ->
            EventCard(event = event, onPurchaseTicket = { viewModel.purchaseTicket(event, 1) })
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
