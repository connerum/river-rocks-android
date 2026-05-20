package com.riverrocks.landingresort.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.data.service.PocketBaseAuthService
import com.riverrocks.landingresort.data.service.WeatherService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ResortViewModel : ViewModel() {

    // Auth state - use MutableStateFlow, expose as StateFlow
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: MutableStateFlow<User?> = _currentUser
    var isAuthenticated = MutableStateFlow(false)
    private val _isRestoringSession = MutableStateFlow(true)
    val isRestoringSession = _isRestoringSession
    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError

    // Navigation
    var selectedTab = MutableStateFlow(0)
    var selectedDiningSection = MutableStateFlow(0)
    var selectedBookingSection = MutableStateFlow(0)

    // App data - MutableStateFlow for each
    var accommodations = MutableStateFlow<List<Accommodation>>(emptyList())
    var rentalVehicles = MutableStateFlow<List<RentalVehicle>>(emptyList())
    var events = MutableStateFlow<List<ResortEvent>>(emptyList())
    var isLoadingEvents = MutableStateFlow(false)
    private val _currentWeather = MutableStateFlow<WeatherSnapshot?>(null)
    val currentWeather = _currentWeather
    var isLoadingWeather = MutableStateFlow(false)
    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError = _weatherError
    var restaurantMenuSections = MutableStateFlow<List<RestaurantMenuSection>>(emptyList())
    var mealPrepItems = MutableStateFlow<List<MealPrepItem>>(emptyList())
    var activeSafetyLinqRental = MutableStateFlow<SafetyLinqRental?>(null)
    var bracelets = MutableStateFlow<List<SafetyLinqBracelet>>(emptyList())
    var safeZones = MutableStateFlow<List<SafeZone>>(emptyList())
    var isLoadingSafetyLinq = MutableStateFlow(false)
    private val _safetyLinqError = MutableStateFlow<String?>(null)
    val safetyLinqError = _safetyLinqError
    var cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    var invoices = MutableStateFlow<List<Invoice>>(emptyList())
    var tickets = MutableStateFlow<List<EventTicket>>(emptyList())
    var isGateOpen = MutableStateFlow(false)

    private val authService = PocketBaseAuthService()
    private val weatherService = WeatherService()

    val isSafetyLinqEnabled: Boolean
        get() = activeSafetyLinqRental.value?.isCurrentlyActive == true

    val safetyLinqAccessMessage: String
        get() = when {
            !_safetyLinqError.value.isNullOrEmpty() -> _safetyLinqError.value!!
            !isAuthenticated.value -> "Sign in to see whether SafetyLinq is active on your account."
            else -> "SafetyLinq is only available when you have an active rental for this system."
        }

    val todaysEvents: List<ResortEvent>
        get() = events.value.take(5)

    val cartTotal: Double
        get() = cartItems.value.sumOf { it.item.price * it.quantity }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            _isRestoringSession.value = true
            authService.login(email.trim(), password).fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    isAuthenticated.value = true
                    _authError.value = null
                },
                onFailure = { e ->
                    _authError.value = e.message ?: "Login failed"
                }
            )
            _isRestoringSession.value = false
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        password: String,
        phoneNumber: String?,
        accessCode: String?,
    ) {
        viewModelScope.launch {
            _authError.value = null
            _isRestoringSession.value = true
            val fullName = "$firstName $lastName"
            authService.register(fullName, email.trim(), password).fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    isAuthenticated.value = true
                    _authError.value = null
                },
                onFailure = { e ->
                    _authError.value = e.message ?: "Registration failed"
                }
            )
            _isRestoringSession.value = false
        }
    }

    fun logout() {
        _currentUser.value = null
        isAuthenticated.value = false
        cartItems.value = emptyList()
        tickets.value = emptyList()
        invoices.value = emptyList()
        activeSafetyLinqRental.value = null
        bracelets.value = emptyList()
        safeZones.value = emptyList()
    }

    fun openGate() {
        isGateOpen.value = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(5000)
            isGateOpen.value = false
        }
    }

    fun addToCart(item: MealPrepItem) {
        val existing = cartItems.value.find { c -> c.item.id == item.id }
        if (existing != null) {
            cartItems.value = cartItems.value.map { c ->
                if (c.item.id == item.id) c.copy(quantity = c.quantity + 1) else c
            }
        } else {
            cartItems.value = cartItems.value + CartItem(id = item.id, item = item, quantity = 1)
        }
    }

    fun removeFromCart(itemId: String) {
        cartItems.value = cartItems.value.filter { c -> c.item.id != itemId }
    }

    fun clearCart() {
        cartItems.value = emptyList()
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun fetchWeather() {
        viewModelScope.launch {
            isLoadingWeather.value = true
            _weatherError.value = null
            try {
                val result = weatherService.getWeather(34.0, -86.0)
                result.onSuccess { _currentWeather.value = it }
                result.onFailure { _weatherError.value = it.message }
            } catch (e: Exception) {
                _weatherError.value = e.message
            }
            isLoadingWeather.value = false
        }
    }

    fun purchaseTicket(event: ResortEvent, quantity: Int) {
        val total = event.price * quantity
        val ticket = EventTicket(
            id = UUID.randomUUID().toString(),
            eventId = event.id,
            eventTitle = event.title,
            purchaseDate = java.util.Date().toString(),
            quantity = quantity,
            totalPrice = total,
            qrCodeData = "RRTICKET-${event.id}-${UUID.randomUUID().toString().take(8)}",
            isUsed = false,
        )
        tickets.value = tickets.value + ticket
        invoices.value = invoices.value + Invoice(
            id = UUID.randomUUID().toString(),
            description = if (quantity > 1) "${event.title} x$quantity" else event.title,
            amount = total,
            isPaid = true,
            date = java.util.Date().toString(),
            category = InvoiceCategory.EVENT,
        )
    }

    init {
        loadSampleData()
    }

    private fun loadSampleData() {
        accommodations.value = listOf(
            Accommodation("1", "River's Edge Cabin", AccommodationType.CABIN,
                "A cozy cabin overlooking the Coosa River with stunning water views, private deck, and modern amenities.",
                4, listOf("WiFi", "AC", "Kitchen", "Deck", "River View"),
                "", "https://riverrockslanding.com/book/cabin", "Book Now", true),
            Accommodation("2", "Family Lodge Suite", AccommodationType.LODGE,
                "Spacious lodge suite with multiple bedrooms, full kitchen, and scenic porch. Accommodates up to 8 guests.",
                8, listOf("WiFi", "AC", "Kitchen", "Porch", "Washer/Dryer"),
                "", "https://riverrockslanding.com/book/lodge", "Book Now", true),
            Accommodation("3", "Treehouse Retreat", AccommodationType.TREEHOUSE,
                "A unique treehouse experience elevated among the pines, with panoramic river views and a private observation deck.",
                2, listOf("WiFi", "AC", "Deck", "River View", "Stargazing"),
                "", "https://riverrockslanding.com/book/treehouse", "Book Now", true),
            Accommodation("4", "Riverside Cottage", AccommodationType.COTTAGE,
                "Charming cottage just steps from the water with wraparound porch, full kitchen, and outdoor fire pit.",
                6, listOf("WiFi", "AC", "Kitchen", "Fire Pit", "Porch"),
                "", "https://riverrockslanding.com/book/cottage", "Book Now", true),
            Accommodation("5", "Premium RV Site", AccommodationType.RV_SITE,
                "Full-hookup RV site with concrete pad, picnic table, and prime riverside positioning.",
                0, listOf("Water", "Electric", "Sewer", "WiFi", "River Access"),
                "", "https://riverrockslanding.com/book/rv", "Reserve Site", true),
        )

        rentalVehicles.value = listOf(
            RentalVehicle("1", "Single Kayak", "Perfect for solo adventurers exploring the Coosa River. Includes life jacket and paddle.",
                VehicleCategory.KAYAK, "Up to 300 lbs", "12+ years", true, true,
                listOf(RentalRateOption("1", "4 Hour", 40.0, "4 hours"), RentalRateOption("2", "Full Day", 65.0, "day")),
                "", "tel:256-543-7111", "Call to Book", true, "Life jacket included"),
            RentalVehicle("2", "Tandem Kayak", "Share the experience with a partner. Includes two life jackets and paddles.",
                VehicleCategory.KAYAK, "Up to 500 lbs", "All ages", true, true,
                listOf(RentalRateOption("4", "4 Hour", 60.0, "4 hours"), RentalRateOption("5", "Full Day", 95.0, "day")),
                "", "tel:256-543-7111", "Call to Book", true, "Two life jackets included"),
            RentalVehicle("3", "Stand-Up Paddleboard", "Balance and fun on the water. Includes life jacket, paddle, and standing handle.",
                VehicleCategory.PADDLEBOARD, "Up to 275 lbs", "16+ years", true, true,
                listOf(RentalRateOption("6", "4 Hour", 45.0, "4 hours"), RentalRateOption("7", "Full Day", 70.0, "day")),
                "", "tel:256-543-7111", "Call to Book", true, "Life jacket and paddle included"),
            RentalVehicle("4", "Pontoon Boat (10 Passenger)", "Luxury pontoon boat for group river excursions. Stereo and bimini top included.",
                VehicleCategory.MOTOR_BOAT, "Up to 10 passengers", "21+ with valid driver's license", true, true,
                listOf(RentalRateOption("8", "4 Hour", 295.0, "4 hours"), RentalRateOption("9", "Full Day", 395.0, "day")),
                "", "https://riverrockslanding.com/book/pontoon", "Book Online", true, "USCG life jackets included"),
            RentalVehicle("5", "Jet Ski", "High-performance personal watercraft. Perfect for thrill-seekers.",
                VehicleCategory.JET_SKI, "Up to 600 lbs (2 riders)", "18+ with valid license", true, true,
                listOf(RentalRateOption("11", "1 Hour", 125.0, "hour"), RentalRateOption("12", "4 Hour", 345.0, "4 hours")),
                "", "https://riverrockslanding.com/book/jetski", "Book Online", true, "Life jacket included"),
        )

        events.value = listOf(
            ResortEvent("1", "Morning Yoga by the River", "Start your day with a rejuvenating yoga session overlooking the Coosa River.",
                "2026-05-20", "08:00", "Riverside Pavilion", EventCategory.RECREATION, true, 0.0),
            ResortEvent("2", "Kayak Safety Workshop", "Learn essential kayaking skills and safety protocols from our certified instructors.",
                "2026-05-20", "10:00", "Boat House", EventCategory.EDUCATION, false, 25.0),
            ResortEvent("3", "Live Music at the Pavilion", "Enjoy local acoustic performances every evening at sunset.",
                "2026-05-20", "18:00", "Main Pavilion", EventCategory.ENTERTAINMENT, true, 0.0),
            ResortEvent("4", "Community Cookout", "Weekly community cookout with live entertainment.",
                "2026-05-21", "17:00", "Community Center", EventCategory.DINING, false, 10.0),
            ResortEvent("5", "Pontoon Sunset Cruise", "2-hour sunset cruise along the Coosa River.",
                "2026-05-21", "19:00", "Boat Dock", EventCategory.ENTERTAINMENT, false, 45.0),
            ResortEvent("6", "Nature Walk & Birding", "Join our naturalist for a guided nature walk.",
                "2026-05-22", "09:00", "Nature Trail Head", EventCategory.NATURE, true, 0.0),
        )

        restaurantMenuSections.value = listOf(
            RestaurantMenuSection("Appetizers", listOf(
                MenuItem("m1", "Loaded River Nachos", "Tortilla chips with house cheese, jalapeños, sour cream, and salsa", 12.99, MenuCategory.APPETIZER, isPopular = true),
                MenuItem("m2", "Crispy Calamari", "Lightly battered calamari with marinara and house aioli", 14.99, MenuCategory.APPETIZER),
                MenuItem("m3", "Buffalo Wings", "Six crispy wings in your choice of sauce, with ranch or blue cheese", 13.99, MenuCategory.APPETIZER),
            )),
            RestaurantMenuSection("Burgers & Sandwiches", listOf(
                MenuItem("m5", "The River Burger", "1/3 lb hand-pressed beef patty with lettuce, tomato, pickles, and special sauce", 16.99, MenuCategory.MAIN, isPopular = true),
                MenuItem("m6", "Grilled Chicken Sandwich", "Marinated grilled chicken with avocado and herb aioli on a brioche bun", 15.99, MenuCategory.MAIN),
                MenuItem("m7", "Fish Tacos", "Three soft-shell tacos with beer-battered cod, cabbage slaw, and chipotle crema", 17.99, MenuCategory.MAIN, isNew = true),
            )),
            RestaurantMenuSection("Entrees", listOf(
                MenuItem("m9", "Grilled River Salmon", "Fresh Atlantic salmon with seasonal vegetables and rice pilaf", 26.99, MenuCategory.MAIN),
                MenuItem("m10", "Ribeye Steak", "12oz Choice ribeye with loaded baked potato and seasonal vegetables", 34.99, MenuCategory.MAIN, isPopular = true),
                MenuItem("m11", "Fish & Chips", "Beer-battered cod with hand-cut fries and tartar sauce", 18.99, MenuCategory.MAIN, isNew = true),
            )),
            RestaurantMenuSection("Salads", listOf(
                MenuItem("m13", "Caesar Salad", "Romaine, shaved parmesan, croutons, and house-made caesar dressing", 12.99, MenuCategory.SALAD),
                MenuItem("m15", "Grilled Salmon Salad", "Fresh salmon over mixed greens with avocado and balsamic vinaigrette", 18.99, MenuCategory.SALAD),
            )),
            RestaurantMenuSection("Desserts", listOf(
                MenuItem("m16", "Chocolate Lava Cake", "Warm chocolate cake with molten center and vanilla ice cream", 9.99, MenuCategory.DESSERT),
                MenuItem("m17", "Apple Crisp", "House-baked apple crisp with oats and cinnamon", 8.99, MenuCategory.DESSERT),
            )),
            RestaurantMenuSection("Beverages", listOf(
                MenuItem("m18", "Fresh Lemonade", "House-made with fresh lemons and a hint of mint", 4.99, MenuCategory.BEVERAGE),
                MenuItem("m19", "Iced Tea", "Freshly brewed, sweetened or unsweetened", 3.99, MenuCategory.BEVERAGE),
                MenuItem("m20", "Craft Beer Selection", "Rotating selection of local and regional craft beers", 6.99, MenuCategory.BEVERAGE),
            )),
        )

        mealPrepItems.value = listOf(
            MealPrepItem("mp1", "Country Breakfast Box", "Scrambled eggs, smoked sausage, seasonal fruit, and whole wheat toast", 12.99, MealPrepCategory.BREAKFAST),
            MealPrepItem("mp2", "Avocado Toast Box", "Smashed avocado on whole grain toast with cherry tomatoes and a hard-boiled egg", 11.99, MealPrepCategory.BREAKFAST),
            MealPrepItem("mp3", "Grilled Chicken Wrap", "Grilled chicken, romaine, tomato, and ranch in a whole wheat wrap", 10.99, MealPrepCategory.LUNCH),
            MealPrepItem("mp4", "Turkey & Cheese Sub", "Sliced turkey, swiss cheese, lettuce, tomato on a hoagie roll", 11.99, MealPrepCategory.LUNCH),
            MealPrepItem("mp5", "Caesar Salad Box", "Romaine, parmesan, croutons, and side of caesar dressing", 9.99, MealPrepCategory.LUNCH),
            MealPrepItem("mp6", "Grilled Salmon Dinner Box", "Grilled salmon with rice pilaf and roasted seasonal vegetables", 18.99, MealPrepCategory.DINNER),
            MealPrepItem("mp7", "Ribeye Dinner Box", "Sliced ribeye with loaded baked potato and seasonal vegetables", 24.99, MealPrepCategory.DINNER),
            MealPrepItem("mp8", "Veggie Stir-Fry Box", "Seasonal vegetables and tofu over brown rice with teriyaki glaze", 13.99, MealPrepCategory.DINNER),
            MealPrepItem("mp9", "Fresh Fruit Cup", "Seasonal fresh fruit medley", 5.99, MealPrepCategory.SNACK),
            MealPrepItem("mp10", "Protein Box", "Hard-boiled eggs, cheese cubes, grapes, and whole grain crackers", 8.99, MealPrepCategory.SNACK),
            MealPrepItem("mp11", "Green Smoothie", "Spinach, banana, mango, and almond milk blend", 7.99, MealPrepCategory.BEVERAGE),
        )

        fetchWeather()
    }
}
