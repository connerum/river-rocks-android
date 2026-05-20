package com.riverrocks.landingresort.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.CardBackground
import com.riverrocks.landingresort.ui.theme.DeepBlue
import com.riverrocks.landingresort.ui.theme.ForestGreen
import com.riverrocks.landingresort.ui.theme.GoldAccent
import com.riverrocks.landingresort.ui.theme.RiverBlue
import com.riverrocks.landingresort.ui.theme.TextPrimary
import com.riverrocks.landingresort.ui.theme.TextSecondary
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)
private val monthFormatter = SimpleDateFormat("MMM", Locale.US)
private val dayFormatter = SimpleDateFormat("d", Locale.US)
private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.US)
private val timeFormatter = SimpleDateFormat("h:mm a", Locale.US)
private val dateTimeFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.US)

fun currency(value: Double): String = currencyFormatter.format(value)
fun shortMonth(timestamp: Long): String = monthFormatter.format(Date(timestamp))
fun dayOfMonth(timestamp: Long): String = dayFormatter.format(Date(timestamp))
fun dateText(timestamp: Long): String = dateFormatter.format(Date(timestamp))
fun timeText(timestamp: Long): String = timeFormatter.format(Date(timestamp))
fun dateTimeText(timestamp: Long): String = dateTimeFormatter.format(Date(timestamp))

@Composable
fun IosCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground, contentColor = TextPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        content()
    }
}

@Composable
fun <T> UnderlineSegmentPicker(
    items: List<T>,
    selected: T,
    title: (T) -> String,
    modifier: Modifier = Modifier,
    icon: ((T) -> ImageVector)? = null,
    onSelected: (T) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CardBackground)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        items.forEach { item ->
            val active = item == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelected(item) }
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    icon?.let {
                        Icon(it(item), contentDescription = null, modifier = Modifier.size(14.dp), tint = if (active) DeepBlue else TextSecondary)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = title(item),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (active) DeepBlue else TextPrimary.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(if (active) DeepBlue else Color.Transparent),
                )
            }
        }
    }
}

@Composable
fun GradientIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    colors: List<Color> = listOf(RiverBlue, DeepBlue),
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
fun CircleIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    color: Color = RiverBlue,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(23.dp))
    }
}

@Composable
fun InfoLine(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextSecondary,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = color)
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ThinDivider() {
    Divider(color = Color(0xFFE5E7EB), thickness = 0.75.dp)
}

@Composable
fun rememberUrlOpener(): (String) -> Unit {
    val context = LocalContext.current
    return { url ->
        val intent = if (url.startsWith("tel:", ignoreCase = true)) {
            Intent(Intent.ACTION_DIAL, Uri.parse(url))
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
        }
        runCatching { context.startActivity(intent) }
    }
}

fun eventIcon(category: EventCategory): ImageVector = when (category) {
    EventCategory.LIVE_MUSIC -> Icons.Default.Mic
    EventCategory.WATER_SPORTS -> Icons.Default.Pool
    EventCategory.DINING -> Icons.Default.Restaurant
    EventCategory.FAMILY -> Icons.Default.Groups
    EventCategory.WELLNESS -> Icons.Default.Spa
    EventCategory.SEASONAL -> Icons.Default.AutoAwesome
}

fun accommodationIcon(type: AccommodationType): ImageVector = when (type) {
    AccommodationType.RV_SITE -> Icons.Default.DirectionsCar
    AccommodationType.TINY_HOME -> Icons.Default.House
    AccommodationType.COTTAGE -> Icons.Default.Cottage
    AccommodationType.TREE_HOUSE -> Icons.Default.Forest
    AccommodationType.HOUSE -> Icons.Default.Apartment
}

fun vehicleIcon(category: VehicleCategory): ImageVector = when (category) {
    VehicleCategory.JET_SKI -> Icons.Default.Waves
    VehicleCategory.BOAT -> Icons.Default.Sailing
    VehicleCategory.KAYAK -> Icons.Default.Water
    VehicleCategory.MOKE -> Icons.Default.DirectionsCar
}

fun mealPrepIcon(category: MealPrepCategory): ImageVector = when (category) {
    MealPrepCategory.BREAKFAST -> Icons.Default.WbTwilight
    MealPrepCategory.LUNCH -> Icons.Default.WbSunny
    MealPrepCategory.DINNER -> Icons.Default.NightsStay
    MealPrepCategory.SNACKS -> Icons.Default.LocalDining
    MealPrepCategory.FAMILY_PACK -> Icons.Default.ShoppingBag
}

fun invoiceIcon(category: InvoiceCategory): ImageVector = when (category) {
    InvoiceCategory.MEAL_TO_GO -> Icons.Default.ShoppingBag
    InvoiceCategory.EVENT_TICKET -> Icons.Default.ConfirmationNumber
    InvoiceCategory.VEHICLE_RENTAL -> Icons.Default.DirectionsBoat
}

fun bookingIcon(section: BookingSection): ImageVector = when (section) {
    BookingSection.STAYS -> Icons.Default.Bed
    BookingSection.VEHICLES -> Icons.Default.Sailing
    BookingSection.EVENTS -> Icons.Default.ConfirmationNumber
}

fun weatherIcon(symbolName: String): ImageVector = when {
    symbolName.contains("sun", ignoreCase = true) -> Icons.Default.WbSunny
    symbolName.contains("moon", ignoreCase = true) -> Icons.Default.NightsStay
    symbolName.contains("rain", ignoreCase = true) -> Icons.Default.WaterDrop
    symbolName.contains("bolt", ignoreCase = true) -> Icons.Default.Thunderstorm
    symbolName.contains("fog", ignoreCase = true) -> Icons.Default.Cloud
    else -> Icons.Default.Cloud
}

val deepToRiver = listOf(DeepBlue, RiverBlue)
val riverGradient = listOf(RiverBlue, DeepBlue)
val goldGradient = listOf(GoldAccent, DeepBlue)
val forestGradient = listOf(ForestGreen, Color(0xFF2F7A55))
