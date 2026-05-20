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
import com.riverrocks.landingresort.data.models.SafetyLinqBracelet
import com.riverrocks.landingresort.data.models.SafeZone
import com.riverrocks.landingresort.viewmodel.ResortViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyLinqScreen(viewModel: ResortViewModel) {
    val isSafetyLinqEnabled = viewModel.isSafetyLinqEnabled
    val safetyLinqAccessMessage = viewModel.safetyLinqAccessMessage
    val bracelets by viewModel.bracelets.collectAsState()
    val safeZones by viewModel.safeZones.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Safety Linq", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSafetyLinqEnabled) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSafetyLinqEnabled) Icons.Default.Shield else Icons.Default.ShieldMoon,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = if (isSafetyLinqEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSafetyLinqEnabled) "Safety Linq Active" else "Safety Linq Inactive",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = safetyLinqAccessMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSafetyLinqEnabled) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (isSafetyLinqEnabled) {
                item { Text("My Bracelets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

                if (bracelets.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No bracelets linked", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(bracelets) { bracelet: SafetyLinqBracelet ->
                        BraceletCard(bracelet = bracelet)
                    }
                }

                item { Text("Safe Zones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

                if (safeZones.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No safe zones configured", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(safeZones) { zone: SafeZone ->
                        SafeZoneCard(zone = zone)
                    }
                }
            }

            item { Text("Emergency Contacts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            item { EmergencyContactCard("Emergency Services", "911", Icons.Default.Warning) }
            item { EmergencyContactCard("Ranger Station", "(256) 543-7111", Icons.Default.LocalFireDepartment) }
            item { EmergencyContactCard("Medical Clinic", "(256) 543-7100", Icons.Default.LocalHospital) }
            item { EmergencyContactCard("Resort Main", "(256) 543-7111", Icons.Default.Phone) }

            item { Text("Safety Guidelines", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Water Safety", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Always wear a life jacket when kayaking or rafting\n• Check weather conditions before water activities\n• Never swim alone or in unmarked areas\n• Stay within designated zones", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Trail Safety", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Stay on marked trails\n• Carry water and a first aid kit\n• Tell someone your plans before hiking\n• Be aware of wildlife", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun BraceletCard(bracelet: SafetyLinqBracelet) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Watch,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = if (bracelet.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(bracelet.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (bracelet.wearerName.isNotEmpty()) {
                    Text("Wearer: ${bracelet.wearerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Battery: ${bracelet.batteryLevel}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (bracelet.isLinked) {
                SuggestionChip(onClick = {}, label = { Text("Linked") })
            }
        }
    }
}

@Composable
private fun SafeZoneCard(zone: SafeZone) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = if (zone.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(zone.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (zone.description.isNotEmpty()) {
                    Text(zone.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Radius: ${zone.radiusMeters}m", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (zone.isActive) {
                SuggestionChip(
                    onClick = {},
                    label = { Text("Active") },
                    colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                )
            }
        }
    }
}

@Composable
private fun EmergencyContactCard(title: String, phone: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { }) {
                Icon(imageVector = Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}