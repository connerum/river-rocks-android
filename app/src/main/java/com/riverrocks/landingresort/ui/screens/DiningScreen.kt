package com.riverrocks.landingresort.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.ui.theme.*
import com.riverrocks.landingresort.viewmodel.ResortViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiningScreen(viewModel: ResortViewModel, modifier: Modifier = Modifier) {
    val selectedSection by viewModel.selectedDiningSection.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    var showCart by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Dining") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground),
                actions = {
                    if (selectedSection == DiningSection.MEAL_PREP && cartItems.isNotEmpty()) {
                        IconButton(onClick = { showCart = true }) {
                            BadgedBox(badge = { Badge { Text(cartItems.size.toString()) } }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = DeepBlue)
                            }
                        }
                    }
                },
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
                items = DiningSection.entries,
                selected = selectedSection,
                title = { it.title },
                onSelected = { viewModel.selectedDiningSection.value = it },
            )
            when (selectedSection) {
                DiningSection.RESTAURANT -> RestaurantMenuView(viewModel)
                DiningSection.MEAL_PREP -> MealPrepView(viewModel)
            }
        }
    }

    if (showCart) {
        CartSheet(viewModel = viewModel, onDismiss = { showCart = false })
    }
}

@Composable
private fun RestaurantMenuView(viewModel: ResortViewModel) {
    val info by viewModel.restaurantInfo.collectAsState()
    val sections by viewModel.restaurantMenuSections.collectAsState()
    val openUrl = rememberUrlOpener()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            RestaurantHeaderCard(
                info = info,
                openMenu = { openUrl(info.menuURL) },
                openOrdering = { openUrl(info.orderURL) },
            )
        }
        items(sections, key = { it.id }) { section ->
            RestaurantMenuSectionCard(section)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun RestaurantHeaderCard(info: RestaurantInfo, openMenu: () -> Unit, openOrdering: () -> Unit) {
    val brandBrown = Color(0xFF5C3821)
    val brandCopper = Color(0xFFA15A21)
    val brandCream = Color(0xFFFAF2E8)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(brandCream, Color.White)))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradientIcon(Icons.Default.Restaurant, null, listOf(brandBrown, brandCopper), Modifier.size(84.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(info.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = brandBrown, fontFamily = FontFamily.Serif)
                    Text(info.tagline, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = brandBrown.copy(alpha = 0.72f))
                    Text(
                        info.pickupNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = brandBrown,
                        modifier = Modifier
                            .background(brandCopper.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoLine(Icons.Default.LocationOn, info.addressLine, color = brandBrown)
                Text(info.cityStateZip, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(start = 20.dp))
                InfoLine(Icons.Default.Phone, info.phone, color = brandBrown)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RestaurantActionButton("Order Online", Icons.Default.ShoppingBag, listOf(brandBrown, brandCopper), Modifier.weight(1f), openOrdering)
                RestaurantActionButton("Open Full Menu", Icons.Default.MenuBook, listOf(DeepBlue, RiverBlue), Modifier.weight(1f), openMenu)
            }
        }
    }
}

@Composable
private fun RestaurantActionButton(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, colors: List<Color>, modifier: Modifier, action: () -> Unit) {
    Button(
        onClick = action,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors), RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ArrowOutward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun RestaurantMenuSectionCard(section: RestaurantMenuSection) {
    IosCard {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                GradientIcon(menuSectionIcon(section.icon), null, listOf(DeepBlue.copy(alpha = 0.92f), RiverBlue), Modifier.size(44.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    section.subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
                }
            }
            if (section.items.isNotEmpty()) {
                Column {
                    section.items.forEachIndexed { index, item ->
                        RestaurantMenuEntryRow(item)
                        if (index < section.items.lastIndex) ThinDivider()
                    }
                }
            }
            section.subsections.forEach { subsection -> RestaurantMenuSubsectionCard(subsection) }
            section.footerNote?.let {
                InfoLine(Icons.Default.Info, it, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun RestaurantMenuSubsectionCard(subsection: RestaurantMenuSubsection) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepBlue.copy(alpha = 0.04f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(subsection.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue)
        subsection.subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
        subsection.items.forEachIndexed { index, item ->
            RestaurantMenuEntryRow(item)
            if (index < subsection.items.lastIndex) ThinDivider()
        }
    }
}

@Composable
private fun RestaurantMenuEntryRow(item: RestaurantMenuEntry) {
    Column(Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            item.priceText?.let { Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue) }
        }
        item.description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
    }
}

@Composable
private fun MealPrepView(viewModel: ResortViewModel) {
    val selectedCategory by viewModel.selectedMealPrepCategory.collectAsState()
    val items = viewModel.filteredMealPrepItems

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .background(RiverBlue.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = RiverBlue)
                Spacer(Modifier.width(12.dp))
                Text("Pre-order meals for pickup at the resort kitchen. Perfect for long-term guests!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        item {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CategoryChip("All", selectedCategory == null) { viewModel.selectedMealPrepCategory.value = null }
                MealPrepCategory.entries.forEach { category ->
                    CategoryChip(category.title, selectedCategory == category) { viewModel.selectedMealPrepCategory.value = category }
                }
            }
        }
        items(items, key = { it.id }) { item ->
            MealPrepItemRow(item = item, onAdd = { viewModel.addToCart(item) }, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
private fun MealPrepItemRow(item: MealPrepItem, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    IosCard(modifier = modifier) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            GradientIcon(mealPrepIcon(item.category), null, forestGradient)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(currency(item.price), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DeepBlue)
                    Text("  • ${item.servings} serving${if (item.servings > 1) "s" else ""}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("  • ${item.prepTime}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            IconButton(onClick = onAdd) {
                Icon(Icons.Default.AddCircle, contentDescription = "Add to cart", tint = DeepBlue)
            }
        }
    }
}

@Composable
private fun CategoryChip(title: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) DeepBlue else TertiaryBackground,
            contentColor = if (selected) Color.White else TextPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        elevation = null,
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartSheet(viewModel: ResortViewModel, onDismiss: () -> Unit) {
    val cartItems by viewModel.cartItems.collectAsState()
    var pickupDate by remember { mutableStateOf(dateText(System.currentTimeMillis())) }
    var pickupTime by remember { mutableStateOf("12:00 PM") }
    var showConfirmation by remember { mutableStateOf(false) }
    val pickupTimes = listOf("8:00 AM", "9:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", "1:00 PM", "2:00 PM", "3:00 PM", "4:00 PM", "5:00 PM", "6:00 PM", "7:00 PM")

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Your Cart", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Close") }
            }
            if (cartItems.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Cart is Empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Add meals from the Meal Prep menu", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 560.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item { Text("Items", style = MaterialTheme.typography.labelLarge, color = TextSecondary) }
                    items(cartItems, key = { it.id }) { item -> CartItemRow(item, viewModel) }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Pickup Details", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            OutlinedTextField(value = pickupDate, onValueChange = { pickupDate = it }, label = { Text("Pickup Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Text("Pickup Time", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pickupTimes.forEach { time -> CategoryChip(time, pickupTime == time) { pickupTime = time } }
                            }
                        }
                    }
                    item {
                        val subtotal = viewModel.cartTotal
                        val tax = subtotal * 0.08
                        val total = subtotal + tax
                        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TotalRow("Subtotal", currency(subtotal))
                            TotalRow("Tax", currency(tax), TextSecondary)
                            TotalRow("Total", currency(total), DeepBlue, true)
                            Button(
                                onClick = {
                                    viewModel.placeMealPrepOrder(System.currentTimeMillis(), pickupTime)
                                    showConfirmation = true
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            ) {
                                Text("Place Order", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
                onDismiss()
            },
            title = { Text("Order Placed!") },
            text = { Text("Your meal prep order has been placed. Pick up at the resort kitchen at $pickupTime.") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmation = false
                    onDismiss()
                }) { Text("Done") }
            },
        )
    }
}

@Composable
private fun CartItemRow(item: CartItem, viewModel: ResortViewModel) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.mealPrepItem.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(currency(item.mealPrepItem.price), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        IconButton(onClick = { viewModel.updateCartQuantity(item, item.quantity - 1) }) {
            Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease", tint = DeepBlue)
        }
        Text(item.quantity.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(22.dp))
        IconButton(onClick = { viewModel.updateCartQuantity(item, item.quantity + 1) }) {
            Icon(Icons.Default.AddCircle, contentDescription = "Increase", tint = DeepBlue)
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

private fun menuSectionIcon(name: String) = when {
    name.contains("breakfast", true) || name.contains("sunrise", true) -> Icons.Default.WbTwilight
    name.contains("leaf", true) -> Icons.Default.Eco
    name.contains("cake", true) -> Icons.Default.Cake
    name.contains("wine", true) -> Icons.Default.WineBar
    name.contains("flame", true) -> Icons.Default.LocalFireDepartment
    name.contains("pizza", true) || name.contains("fork", true) -> Icons.Default.LocalPizza
    else -> Icons.Default.AutoAwesome
}
