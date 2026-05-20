package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.data.models.SafeZone
import com.riverrocks.landingresort.data.models.SafetyLinqBracelet
import com.riverrocks.landingresort.ui.theme.*
import com.riverrocks.landingresort.viewmodel.ResortViewModel
import kotlin.math.roundToInt

private enum class SafetyLinqSection(val title: String) {
    MAP("Map"),
    BRACELETS("Bracelets"),
    SAFE_ZONES("Safe Zones"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyLinqTab(viewModel: ResortViewModel, modifier: Modifier = Modifier) {
    val isLoading by viewModel.isLoadingSafetyLinq.collectAsState()
    if (isLoading) {
        Scaffold(
            modifier = modifier,
            topBar = { TopAppBar(title = { Text("SafetyLinq") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground)) },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).background(PageBackground), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    } else if (viewModel.isSafetyLinqEnabled) {
        SafetyLinqScreen(viewModel, modifier)
    } else {
        Scaffold(
            modifier = modifier,
            topBar = { TopAppBar(title = { Text("SafetyLinq") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground)) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(PageBackground)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("SafetyLinq Unavailable", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(viewModel.safetyLinqAccessMessage, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SafetyLinqScreen(viewModel: ResortViewModel, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf(SafetyLinqSection.MAP) }
    val bracelets by viewModel.bracelets.collectAsState()
    val zones by viewModel.safeZones.collectAsState()
    var showAddSafeZone by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("SafetyLinq") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlue, titleContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(PageBackground),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SafetyLinqSection.entries.forEach { section ->
                    Button(
                        onClick = { selected = section },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected == section) DeepBlue else TertiaryBackground,
                            contentColor = if (selected == section) Color.White else TextPrimary,
                        ),
                        elevation = null,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) { Text(section.title, style = MaterialTheme.typography.labelMedium) }
                }
            }
            when (selected) {
                SafetyLinqSection.MAP -> SafetyMapView(bracelets, zones)
                SafetyLinqSection.BRACELETS -> BraceletListView(bracelets)
                SafetyLinqSection.SAFE_ZONES -> SafeZoneListView(zones, onAdd = { showAddSafeZone = true })
            }
        }
    }

    if (showAddSafeZone) {
        AddSafeZoneSheet(
            viewModel = viewModel,
            onDismiss = { showAddSafeZone = false },
        )
    }
}

@Composable
private fun SafetyMapView(bracelets: List<SafetyLinqBracelet>, zones: List<SafeZone>) {
    Box(Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8EFEA)),
        ) {
            val w = size.width
            val h = size.height
            drawRect(Color(0xFFDDE9E2))
            for (i in 0..8) {
                drawLine(Color.White.copy(alpha = 0.65f), Offset(i * w / 8f, 0f), Offset(i * w / 8f, h), 1.5f)
                drawLine(Color.White.copy(alpha = 0.65f), Offset(0f, i * h / 8f), Offset(w, i * h / 8f), 1.5f)
            }
            zones.forEachIndexed { index, zone ->
                val x = w * (0.34f + index * 0.17f)
                val y = h * (0.34f + index * 0.12f)
                val restricted = zone.name.contains("Restricted")
                drawCircle(if (restricted) Color.Red.copy(alpha = 0.12f) else Color.Green.copy(alpha = 0.12f), radius = zone.radiusMeters.toFloat() * 1.4f, center = Offset(x, y))
                drawCircle(if (restricted) Color.Red.copy(alpha = 0.5f) else Color.Green.copy(alpha = 0.5f), radius = zone.radiusMeters.toFloat() * 1.4f, center = Offset(x, y), style = Stroke(width = 3f))
            }
            bracelets.forEachIndexed { index, bracelet ->
                val x = w * (0.42f + index * 0.12f)
                val y = h * (0.45f - index * 0.10f)
                drawCircle(if (bracelet.isActive) RiverBlue else SlateGray, radius = 22f, center = Offset(x, y))
                drawCircle(Color.White, radius = 25f, center = Offset(x, y), style = Stroke(width = 4f))
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .horizontalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            bracelets.forEach { bracelet -> BraceletStatusPill(bracelet) }
        }
    }
}

@Composable
private fun BraceletStatusPill(bracelet: SafetyLinqBracelet) {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(28.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(if (bracelet.isActive) SuccessGreen else SlateGray))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(bracelet.wearerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            InfoLine(Icons.Default.Battery5Bar, "${bracelet.batteryLevel}%", color = if (bracelet.batteryLevel < 20) ErrorRed else SuccessGreen)
        }
    }
}

@Composable
private fun BraceletListView(bracelets: List<SafetyLinqBracelet>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(bracelets, key = { it.id }) { bracelet -> BraceletRow(bracelet) }
    }
}

@Composable
private fun SafeZoneListView(zones: List<SafeZone>, onAdd: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(zones, key = { it.id }) { zone -> SafeZoneRow(zone) }
        item {
            IosCard {
                TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    Icon(Icons.Default.AddCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Safe Zone", modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BraceletRow(bracelet: SafetyLinqBracelet) {
    IosCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(Icons.Default.ChildCare, null, if (bracelet.isActive) RiverBlue else SlateGray)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(bracelet.wearerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(bracelet.name, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoLine(Icons.Default.Battery5Bar, "${bracelet.batteryLevel}%", color = if (bracelet.batteryLevel < 20) ErrorRed else SuccessGreen)
                    InfoLine(Icons.Default.Circle, if (bracelet.isActive) "Active" else "Inactive", color = if (bracelet.isActive) SuccessGreen else SlateGray)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Updated", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("${((System.currentTimeMillis() - bracelet.lastUpdated) / 60_000).coerceAtLeast(1)}m ago", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun SafeZoneRow(zone: SafeZone) {
    val restricted = zone.name.contains("Restricted")
    IosCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (restricted) ErrorRed.copy(alpha = 0.10f) else SuccessGreen.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (restricted) Icons.Default.Warning else Icons.Default.GppGood, contentDescription = null, tint = if (restricted) ErrorRed else SuccessGreen)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(zone.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Radius: ${zone.radiusMeters.roundToInt()}m", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Switch(checked = zone.isActive, onCheckedChange = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSafeZoneSheet(viewModel: ResortViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var radius by remember { mutableFloatStateOf(100f) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("New Safe Zone", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Zone Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("Radius: ${radius.roundToInt()}m", style = MaterialTheme.typography.bodyMedium)
            Slider(value = radius, onValueChange = { radius = it }, valueRange = 25f..500f, steps = 18)
            Text("This safe zone will use the current map center as its location.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            error?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(
                    onClick = {
                        viewModel.createSafeZone(name, radius.toDouble(), 33.9922, -86.0014).fold(
                            onSuccess = { onDismiss() },
                            onFailure = { error = it.message },
                        )
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                ) { Text("Save") }
            }
        }
    }
}
