package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.*
import com.riverrocks.landingresort.viewmodel.ResortViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(viewModel: ResortViewModel, modifier: Modifier = Modifier) {
    val selectedSection by viewModel.selectedBookingSection.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Bookings") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PageBackground),
        ) {
            UnderlineSegmentPicker(
                items = BookingSection.entries,
                selected = selectedSection,
                title = { it.title },
                icon = { bookingIcon(it) },
                onSelected = { viewModel.selectedBookingSection.value = it },
            )
            when (selectedSection) {
                BookingSection.STAYS -> StaysSection(viewModel)
                BookingSection.VEHICLES -> VehiclesSection(viewModel)
                BookingSection.EVENTS -> EventsSection(viewModel)
            }
        }
    }
}

@Composable
private fun StaysSection(viewModel: ResortViewModel) {
    val accommodations by viewModel.accommodations.collectAsState()
    var selected by remember { mutableStateOf<Accommodation?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(accommodations, key = { it.id }) { accommodation ->
            AccommodationCard(accommodation) { selected = accommodation }
        }
    }
    selected?.let { AccommodationDetailSheet(it) { selected = null } }
}

@Composable
private fun VehiclesSection(viewModel: ResortViewModel) {
    val vehicles by viewModel.rentalVehicles.collectAsState()
    var selected by remember { mutableStateOf<RentalVehicle?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepBlue.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InfoLine(Icons.Default.ArrowOutward, "Rental buttons open the live River Rocks booking flow.", color = RiverBlue)
                InfoLine(Icons.Default.Phone, "Kayak rentals are currently booked by phone at 256-543-7111.", color = WarningOrange)
            }
        }
        VehicleCategory.entries.forEach { category ->
            val categoryVehicles = vehicles.filter { it.category == category }
            if (categoryVehicles.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(vehicleIcon(category), contentDescription = null, tint = RiverBlue)
                        Spacer(Modifier.width(8.dp))
                        Text(category.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(categoryVehicles, key = { it.id }) { vehicle ->
                    VehicleCard(vehicle) { selected = vehicle }
                }
            }
        }
    }
    selected?.let { VehicleDetailSheet(it) { selected = null } }
}

@Composable
private fun EventsSection(viewModel: ResortViewModel) {
    val tickets by viewModel.tickets.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(viewModel.filteredEvents.sortedBy { it.date }, key = { it.id }) { event ->
            EventCard(event = event, hasTicket = tickets.any { it.eventId == event.id }, ticket = tickets.firstOrNull { it.eventId == event.id }, viewModel = viewModel)
        }
    }
}

@Composable
private fun AccommodationCard(accommodation: Accommodation, onClick: () -> Unit) {
    IosCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradientIcon(accommodationIcon(accommodation.type), null, riverGradient)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(accommodation.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(accommodation.type.title, style = MaterialTheme.typography.bodySmall, color = TextSecondary.copy(alpha = 0.95f), fontWeight = FontWeight.Medium)
                }
                accommodation.sleeps?.let {
                    AssistChip(onClick = {}, label = { Text(if (it == "Varies") "Sleeps Varies" else "Sleeps $it") }, leadingIcon = { Icon(Icons.Default.Groups, null, Modifier.size(14.dp)) })
                }
            }
            Text(accommodation.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary.copy(alpha = 0.98f), maxLines = 3, overflow = TextOverflow.Ellipsis)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                accommodation.amenities.forEach { ChipText(it) }
            }
            TextButton(onClick = onClick, modifier = Modifier.align(Alignment.End)) {
                Text("View Details", fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun VehicleCard(vehicle: RentalVehicle, onClick: () -> Unit) {
    IosCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                GradientIcon(vehicleIcon(vehicle.category), null, goldGradient, Modifier.size(56.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(vehicle.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        if (vehicle.requiresWaiver) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.GppMaybe, contentDescription = "Waiver required", tint = WarningOrange, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(vehicle.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary.copy(alpha = 0.98f), maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
            vehicle.capacityText?.let { Text(it, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = DeepBlue) }
            vehicle.ageRequirementText?.let { InfoLine(Icons.Default.Person, it, color = WarningOrange) }
            if (vehicle.rateOptions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vehicle.rateOptions.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { RateTag(it, Modifier.weight(1f)) }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            TextButton(onClick = onClick, modifier = Modifier.align(Alignment.End)) {
                Text("View Details", fontWeight = FontWeight.SemiBold)
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun RateTag(option: RentalRateOption, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(DeepBlue.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(option.priceText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(option.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            if (option.isBestValue) {
                Spacer(Modifier.width(4.dp))
                Text("Best", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = DeepBlue)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccommodationDetailSheet(accommodation: Accommodation, onDismiss: () -> Unit) {
    val openUrl = rememberUrlOpener()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        BookingDetailScaffold(
            title = accommodation.name,
            kicker = accommodation.type.title,
            subtitle = accommodation.sleeps?.let { if (it == "Varies") "Sleeps Varies" else "Sleeps $it" },
            icon = accommodationIcon(accommodation.type),
            gradient = deepToRiver,
            imageURL = accommodation.imageURL,
            description = accommodation.description,
            onDismiss = onDismiss,
        ) {
            Text("Highlights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                accommodation.amenities.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { ChipText(it, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Button(
                onClick = { openUrl(accommodation.bookingURL) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                enabled = accommodation.isAvailable,
            ) {
                Text(accommodation.bookingButtonTitle, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleDetailSheet(vehicle: RentalVehicle, onDismiss: () -> Unit) {
    val openUrl = rememberUrlOpener()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        BookingDetailScaffold(
            title = vehicle.name,
            kicker = vehicle.category.title,
            subtitle = vehicle.capacityText,
            icon = vehicleIcon(vehicle.category),
            gradient = goldGradient,
            imageURL = vehicle.imageURL,
            description = vehicle.description,
            onDismiss = onDismiss,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                vehicle.ageRequirementText?.let { AssistChip(onClick = {}, label = { Text(it) }, leadingIcon = { Icon(Icons.Default.Person, null, Modifier.size(14.dp)) }) }
                if (vehicle.requiresWaiver) AssistChip(onClick = {}, label = { Text("Waiver Required") }, leadingIcon = { Icon(Icons.Default.GppMaybe, null, Modifier.size(14.dp)) })
            }
            if (vehicle.rateOptions.isNotEmpty()) {
                Text("Rates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                vehicle.rateOptions.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { RateTag(it, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (vehicle.bookingNotes.isNotEmpty()) {
                Text("Rental Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                vehicle.bookingNotes.forEach { InfoLine(Icons.Default.CheckCircle, it, color = TextSecondary) }
            }
            Button(
                onClick = { openUrl(vehicle.bookingURL) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                enabled = vehicle.isAvailable,
            ) {
                Text(vehicle.bookingButtonTitle, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun BookingDetailScaffold(
    title: String,
    kicker: String,
    subtitle: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: List<Color>,
    imageURL: String?,
    description: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.BottomStart,
        ) {
            if (!imageURL.isNullOrBlank()) {
                AsyncImage(
                    model = imageURL,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.04f), Color.Black.copy(alpha = 0.72f))
                            )
                        )
                )
            } else {
                Icon(icon, contentDescription = null, modifier = Modifier.align(Alignment.Center).size(72.dp), tint = Color.White.copy(alpha = 0.9f))
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(kicker, color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp)).padding(horizontal = 10.dp, vertical = 6.dp))
                Text(title, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                subtitle?.let { Text(it, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary.copy(alpha = 0.98f))
            content()
        }
    }
}

@Composable
private fun ChipText(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier
            .background(DeepBlue.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = DeepBlue,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun EventCard(event: ResortEvent, hasTicket: Boolean, ticket: EventTicket?, viewModel: ResortViewModel) {
    var showPurchase by remember { mutableStateOf(false) }
    var showTicket by remember { mutableStateOf(false) }

    IosCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier
                        .size(52.dp)
                        .background(RiverBlue.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(shortMonth(event.date), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = RiverBlue)
                    Text(dayOfMonth(event.date), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                        if (event.isFeatured) Icon(Icons.Default.Star, contentDescription = "Featured", tint = WarningOrange, modifier = Modifier.size(16.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoLine(Icons.Default.Schedule, timeText(event.date), modifier = Modifier.weight(1f))
                        InfoLine(Icons.Default.LocationOn, event.location, modifier = Modifier.weight(1f))
                    }
                }
            }
            Text(event.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary.copy(alpha = 0.98f), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (event.isFree) {
                    Text("Free Event", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = SuccessGreen)
                } else {
                    Text(currency(event.ticketPrice ?: 0.0), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue)
                    Text(" per ticket", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.weight(1f))
                when {
                    event.isSoldOut -> Text("Sold Out", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ErrorRed, modifier = Modifier.background(ErrorRed.copy(alpha = 0.10f), RoundedCornerShape(18.dp)).padding(horizontal = 10.dp, vertical = 5.dp))
                    hasTicket && ticket != null -> OutlinedButton(onClick = { showTicket = true }) { Icon(Icons.Default.ConfirmationNumber, null); Spacer(Modifier.width(6.dp)); Text("View Ticket") }
                    !event.isFree -> Button(onClick = { showPurchase = true }, colors = ButtonDefaults.buttonColors(containerColor = DeepBlue)) { Text("Buy Tickets") }
                }
            }
        }
    }

    if (showPurchase) {
        TicketPurchaseSheet(event = event, viewModel = viewModel, onDismiss = { showPurchase = false })
    }
    if (showTicket && ticket != null) {
        DigitalTicketSheet(ticket = ticket, event = event, onDismiss = { showTicket = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TicketPurchaseSheet(event: ResortEvent, viewModel: ResortViewModel, onDismiss: () -> Unit) {
    var quantity by remember { mutableIntStateOf(1) }
    var showConfirmation by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradientIcon(eventIcon(event.category), null, riverGradient, Modifier.size(48.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(dateTimeText(event.date), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quantity: $quantity", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { if (quantity > 1) quantity-- }) { Icon(Icons.Default.RemoveCircleOutline, null, tint = DeepBlue) }
                IconButton(onClick = { if (quantity < 10) quantity++ }) { Icon(Icons.Default.AddCircle, null, tint = DeepBlue) }
            }
            TotalRow("Price per ticket", currency(event.ticketPrice ?: 0.0), TextSecondary)
            TotalRow("Total", currency((event.ticketPrice ?: 0.0) * quantity), DeepBlue, true)
            Button(
                onClick = {
                    viewModel.purchaseTicket(event, quantity)
                    showConfirmation = true
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
            ) { Text("Purchase", fontWeight = FontWeight.SemiBold) }
        }
    }
    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
                onDismiss()
            },
            title = { Text("Tickets Purchased!") },
            text = { Text("$quantity ticket${if (quantity > 1) "s" else ""} for ${event.title}. Your digital ticket with QR code is now available.") },
            confirmButton = { TextButton(onClick = { showConfirmation = false; onDismiss() }) { Text("Done") } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DigitalTicketSheet(ticket: EventTicket, event: ResortEvent, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            GradientIcon(eventIcon(event.category), null, riverGradient, Modifier.size(72.dp))
            Text(event.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            InfoLine(Icons.Default.CalendarMonth, dateTimeText(event.date))
            InfoLine(Icons.Default.LocationOn, event.location)
            InfoLine(Icons.Default.ConfirmationNumber, "${ticket.quantity} ticket${if (ticket.quantity > 1) "s" else ""}")
            ThinDivider()
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .background(Color.White, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = "QR code", tint = Color.Black, modifier = Modifier.size(156.dp))
            }
            Text(ticket.qrCodeData, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(currency(ticket.totalPrice), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue)
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    }
}

@Composable
private fun TotalRow(label: String, value: String, color: Color = TextPrimary, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Spacer(Modifier.weight(1f))
        Text(value, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = color)
    }
}
