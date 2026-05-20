package com.riverrocks.landingresort.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riverrocks.landingresort.data.models.*
import com.riverrocks.landingresort.data.service.PocketBaseAuthService
import com.riverrocks.landingresort.data.service.RegistrationInput
import com.riverrocks.landingresort.data.service.WeatherService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max

class ResortViewModel : ViewModel() {
    private val authService = PocketBaseAuthService()
    private val weatherService = WeatherService()

    val currentUser = MutableStateFlow<ResortUser?>(null)
    val isAuthenticated = MutableStateFlow(false)
    val isRestoringSession = MutableStateFlow(false)
    val authError = MutableStateFlow<String?>(null)

    val selectedTab = MutableStateFlow(0)
    val selectedDiningSection = MutableStateFlow(DiningSection.RESTAURANT)
    val selectedBookingSection = MutableStateFlow(BookingSection.STAYS)
    val selectedEventCategory = MutableStateFlow<EventCategory?>(null)
    val selectedMenuCategory = MutableStateFlow<MenuCategory?>(null)
    val selectedMealPrepCategory = MutableStateFlow<MealPrepCategory?>(null)

    val accommodations = MutableStateFlow(sampleAccommodations)
    val rentalVehicles = MutableStateFlow(sampleVehicles)
    val events = MutableStateFlow(sampleEvents)
    val isLoadingEvents = MutableStateFlow(false)
    val currentWeather = MutableStateFlow<WeatherSnapshot?>(null)
    val isLoadingWeather = MutableStateFlow(false)
    val weatherError = MutableStateFlow<String?>(null)
    val restaurantInfo = MutableStateFlow(sampleRestaurantInfo)
    val restaurantMenuSections = MutableStateFlow(sampleRestaurantMenuSections)
    val menuItems = MutableStateFlow(sampleMenuItems)
    val mealPrepItems = MutableStateFlow(sampleMealPrepItems)
    val activeSafetyLinqRental = MutableStateFlow<SafetyLinqRental?>(null)
    val bracelets = MutableStateFlow<List<SafetyLinqBracelet>>(emptyList())
    val safeZones = MutableStateFlow<List<SafeZone>>(emptyList())
    val isLoadingSafetyLinq = MutableStateFlow(false)
    val safetyLinqError = MutableStateFlow<String?>(null)
    val tickets = MutableStateFlow<List<EventTicket>>(emptyList())
    val cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val invoices = MutableStateFlow<List<Invoice>>(sampleInvoices)
    val vehicleBookings = MutableStateFlow<List<VehicleBooking>>(emptyList())
    val mealPrepOrders = MutableStateFlow<List<MealPrepOrder>>(emptyList())
    val isGateOpen = MutableStateFlow(false)

    val isSafetyLinqEnabled: Boolean
        get() = activeSafetyLinqRental.value?.isCurrentlyActive == true

    val safetyLinqAccessMessage: String
        get() = when {
            !safetyLinqError.value.isNullOrEmpty() -> safetyLinqError.value.orEmpty()
            !isAuthenticated.value -> "Sign in to see whether SafetyLinq is active on your account."
            else -> "SafetyLinq is only available when you have an active rental for this system."
        }

    val cartTotal: Double
        get() = cartItems.value.sumOf { it.subtotal }

    val todaysEvents: List<ResortEvent>
        get() = events.value
            .filter { it.date >= startOfToday() || it.isUpcoming }
            .sortedBy { it.date }
            .take(5)

    val filteredEvents: List<ResortEvent>
        get() = selectedEventCategory.value?.let { category -> events.value.filter { it.category == category } } ?: events.value

    val filteredMenuItems: List<DiningMenuItem>
        get() = selectedMenuCategory.value?.let { category -> menuItems.value.filter { it.category == category } } ?: menuItems.value

    val filteredMealPrepItems: List<MealPrepItem>
        get() = selectedMealPrepCategory.value?.let { category -> mealPrepItems.value.filter { it.category == category } } ?: mealPrepItems.value

    init {
        fetchWeather()
    }

    fun navigateTo(tab: Int) {
        if (tab == 3 && !isSafetyLinqEnabled) {
            selectedTab.value = 4
            return
        }
        selectedTab.value = tab
    }

    fun navigateToDining(section: DiningSection) {
        selectedDiningSection.value = section
        selectedTab.value = 1
    }

    fun navigateToBookings(section: BookingSection) {
        selectedBookingSection.value = section
        selectedTab.value = 2
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authError.value = null
            isRestoringSession.value = true
            authService.login(email, password).fold(
                onSuccess = { user ->
                    currentUser.value = user
                    isAuthenticated.value = true
                    activateSampleSafetyLinq(user)
                },
                onFailure = { authError.value = it.message ?: "Login failed" },
            )
            isRestoringSession.value = false
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        password: String,
        passwordConfirm: String,
        phoneNumber: String?,
        accessCode: String?,
    ) {
        viewModelScope.launch {
            authError.value = null
            isRestoringSession.value = true
            authService.register(
                RegistrationInput(firstName, lastName, username, email, password, passwordConfirm, phoneNumber, accessCode)
            ).fold(
                onSuccess = { user ->
                    currentUser.value = user
                    isAuthenticated.value = true
                    activateSampleSafetyLinq(user)
                },
                onFailure = { authError.value = it.message ?: "Registration failed" },
            )
            isRestoringSession.value = false
        }
    }

    fun logout() {
        authService.logout()
        currentUser.value = null
        isAuthenticated.value = false
        selectedTab.value = 0
        clearSafetyLinqData()
        cartItems.value = emptyList()
        tickets.value = emptyList()
        invoices.value = emptyList()
        mealPrepOrders.value = emptyList()
        vehicleBookings.value = emptyList()
    }

    fun deleteAccount() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            authService.deleteAccount(user.id).fold(
                onSuccess = { logout() },
                onFailure = { authError.value = it.message ?: "Unable to delete account" },
            )
        }
    }

    fun updateProfile(firstName: String, lastName: String, email: String, phone: String) {
        currentUser.value = currentUser.value?.copy(
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            email = email.trim(),
            phone = phone.trim(),
        )
    }

    fun openGate() {
        if (isGateOpen.value) return
        isGateOpen.value = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(5_000)
            isGateOpen.value = false
        }
    }

    fun fetchWeather() {
        viewModelScope.launch {
            isLoadingWeather.value = true
            weatherError.value = null
            weatherService.fetchCurrentWeather().fold(
                onSuccess = { currentWeather.value = it },
                onFailure = {
                    weatherError.value = it.message ?: "Unable to load resort weather right now."
                    currentWeather.value = sampleWeather
                },
            )
            isLoadingWeather.value = false
        }
    }

    fun addToCart(item: MealPrepItem) {
        val existing = cartItems.value.firstOrNull { it.mealPrepItem.id == item.id }
        cartItems.value = if (existing == null) {
            cartItems.value + CartItem(UUID.randomUUID().toString(), item, 1)
        } else {
            cartItems.value.map { if (it.id == existing.id) it.copy(quantity = it.quantity + 1) else it }
        }
    }

    fun removeFromCart(item: CartItem) {
        cartItems.value = cartItems.value.filterNot { it.id == item.id }
    }

    fun updateCartQuantity(item: CartItem, quantity: Int) {
        cartItems.value = if (quantity <= 0) {
            cartItems.value.filterNot { it.id == item.id }
        } else {
            cartItems.value.map { if (it.id == item.id) it.copy(quantity = quantity) else it }
        }
    }

    fun clearCart() {
        cartItems.value = emptyList()
    }

    fun placeMealPrepOrder(pickupDate: Long, pickupTime: String) {
        val user = currentUser.value ?: sampleUser
        val items = cartItems.value
        if (items.isEmpty()) return
        val total = cartTotal
        val itemCount = items.sumOf { it.quantity }
        mealPrepOrders.value = mealPrepOrders.value + MealPrepOrder(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            items = items,
            totalAmount = total,
            pickupDate = pickupDate,
            pickupTime = pickupTime,
            status = OrderStatus.PLACED,
            orderDate = System.currentTimeMillis(),
        )
        cartItems.value = emptyList()
        invoices.value = invoices.value + Invoice(
            id = UUID.randomUUID().toString(),
            date = System.currentTimeMillis(),
            description = "Meal-to-Go ($itemCount item${if (itemCount == 1) "" else "s"})",
            amount = total,
            isPaid = true,
            category = InvoiceCategory.MEAL_TO_GO,
        )
    }

    fun purchaseTicket(event: ResortEvent, quantity: Int) {
        val user = currentUser.value ?: sampleUser
        val safeQuantity = max(1, quantity)
        val total = (event.ticketPrice ?: 0.0) * safeQuantity
        val ticket = EventTicket(
            id = UUID.randomUUID().toString(),
            eventId = event.id,
            eventTitle = event.title,
            userId = user.id,
            purchaseDate = System.currentTimeMillis(),
            quantity = safeQuantity,
            totalPrice = total,
            qrCodeData = "RRTICKET-${event.id}-${UUID.randomUUID().toString().take(8)}",
            isUsed = false,
        )
        tickets.value = tickets.value + ticket
        invoices.value = invoices.value + Invoice(
            id = UUID.randomUUID().toString(),
            date = System.currentTimeMillis(),
            description = if (safeQuantity > 1) "${event.title} x$safeQuantity" else event.title,
            amount = total,
            isPaid = true,
            category = InvoiceCategory.EVENT_TICKET,
        )
    }

    fun createSafeZone(name: String, radiusMeters: Double, centerLatitude: Double, centerLongitude: Double): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Please enter a safe zone name."))
        val rental = activeSafetyLinqRental.value
            ?: return Result.failure(IllegalStateException("SafetyLinq is not active on your account."))
        if (safeZones.value.size >= rental.safeZoneLimit) {
            return Result.failure(IllegalStateException("You have reached your safe zone limit for this rental."))
        }
        safeZones.value = (safeZones.value + SafeZone(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            centerLatitude = centerLatitude,
            centerLongitude = centerLongitude,
            radiusMeters = radiusMeters,
            isActive = true,
        )).sortedBy { it.name.lowercase() }
        return Result.success(Unit)
    }

    private fun activateSampleSafetyLinq(user: ResortUser) {
        activeSafetyLinqRental.value = SafetyLinqRental(
            id = "rental-001",
            userId = user.id,
            status = SafetyLinqRentalStatus.ACTIVE,
            startsAt = System.currentTimeMillis() - days(1),
            endsAt = System.currentTimeMillis() + days(6),
            braceletLimit = 4,
            safeZoneLimit = 6,
            activatedAt = System.currentTimeMillis() - days(1),
        )
        bracelets.value = sampleBracelets
        safeZones.value = sampleSafeZones
    }

    private fun clearSafetyLinqData() {
        activeSafetyLinqRental.value = null
        bracelets.value = emptyList()
        safeZones.value = emptyList()
        isLoadingSafetyLinq.value = false
        safetyLinqError.value = null
    }

    companion object {
        private fun hours(value: Int): Long = value * 60L * 60L * 1000L
        private fun days(value: Int): Long = value * 24L * 60L * 60L * 1000L
        private fun startOfToday(): Long {
            val now = java.util.Calendar.getInstance()
            now.set(java.util.Calendar.HOUR_OF_DAY, 0)
            now.set(java.util.Calendar.MINUTE, 0)
            now.set(java.util.Calendar.SECOND, 0)
            now.set(java.util.Calendar.MILLISECOND, 0)
            return now.timeInMillis
        }

        val sampleWeather = WeatherSnapshot(77, 79, "Partly Cloudy", "cloud.sun.fill", 6, 64, 0.0, true)

        val sampleUser = ResortUser(
            id = "user-001",
            firstName = "Alexandra",
            lastName = "Mitchell",
            email = "alex.mitchell@email.com",
            phone = "(555) 234-5678",
            membershipTier = MembershipTier.VOYAGER,
            stayStatus = StayStatus.CHECKED_IN,
            checkInDate = System.currentTimeMillis() - days(2),
            checkOutDate = System.currentTimeMillis() + days(5),
            accommodationId = "acc-002",
            linkedBraceletIds = listOf("bracelet-001", "bracelet-002"),
            familyMembers = listOf(
                FamilyMember("fm-001", "James Mitchell", "Spouse"),
                FamilyMember("fm-002", "Lily Mitchell", "Daughter", "bracelet-001"),
                FamilyMember("fm-003", "Noah Mitchell", "Son", "bracelet-002"),
            ),
            paymentMethods = listOf(
                PaymentMethod("pm-001", "Visa", "4242", "12/27", true),
                PaymentMethod("pm-002", "Mastercard", "8888", "03/28", false),
            ),
        )

        val sampleAccommodations = listOf(
            Accommodation("acc-001", "RV Spots", AccommodationType.RV_SITE, "We have over 155 RV spots. Booking has never been easier. Pick your spot and stay with us.", "Varies", listOf("155+ Spots", "Waterfront Resort", "RMS Booking"), "https://www.riverrockslanding.com/booking-imgs/rv.png", "https://bookings10.rmscloud.com/Search/Index/48F526FFDEDD3DE2/90/", "Book An RV Spot", true),
            Accommodation("acc-002", "Tree House & Stump", AccommodationType.TREE_HOUSE, "Once in a lifetime adventure. Stay up in the trees while experiencing the best views and relax your time away.", "6", listOf("Tree House", "Best Views", "Unique Stay"), "https://www.riverrockslanding.com/booking-imgs/tree-house-stump.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=183937", "Book The Tree House", true),
            Accommodation("acc-003", "Container Home", AccommodationType.TINY_HOME, "Steps away from the Coosa River. Relax on the front porch and even the rooftop. A fisherman's dream.", "2", listOf("Coosa River", "Front Porch", "Rooftop"), "https://www.riverrockslanding.com/booking-imgs/container-home.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=186375", "Book The Container Home", true),
            Accommodation("acc-004", "Coosa Cottage", AccommodationType.COTTAGE, "Stay in our unique cabin offering exquisite sunset views.", "4", listOf("Cabin", "Sunset Views", "Rohogo Booking"), "https://www.riverrockslanding.com/booking-imgs/coosa-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=177325", "Book Coosa Cottage", true),
            Accommodation("acc-005", "Creekside Cottage", AccommodationType.COTTAGE, "Brand new tiny home located at River Rocks Landing right on the Coosa River. Relax by the fire at this cottage.", "4", listOf("Brand New", "Coosa River", "Fire Pit"), "https://www.riverrockslanding.com/booking-imgs/creekside-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=177328", "Book Creekside", true),
            Accommodation("acc-006", "Dock Side Cottage", AccommodationType.COTTAGE, "Cozy home with queen size bed and two bunk beds.", "4", listOf("Queen Bed", "Bunk Beds", "Dockside"), "https://www.riverrockslanding.com/booking-imgs/dockside-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=177327", "Book Dock Side Cottage", true),
            Accommodation("acc-007", "Morning View Cottage", AccommodationType.COTTAGE, "Perfect spot for a couple who wants to sit on the front porch and watch the sunrise.", "2", listOf("Front Porch", "Sunrise Views", "Couples Stay"), "https://www.riverrockslanding.com/booking-imgs/morning-view-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=183798", "Book Morning View Cottage", true),
            Accommodation("acc-008", "Pinewood Cottage", AccommodationType.COTTAGE, "Enjoy your morning on the porch at this perfect getaway vacation spot.", "4", listOf("Morning Porch", "Getaway", "Rohogo Booking"), "https://www.riverrockslanding.com/booking-imgs/pinewood-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=183725", "Book Pinewood Cottage", true),
            Accommodation("acc-009", "Portofino", AccommodationType.HOUSE, "Our charming 2 loft house is the perfect destination for those seeking a peaceful retreat.", "2", listOf("2 Loft House", "Peaceful Retreat", "Rohogo Booking"), "https://www.riverrockslanding.com/booking-imgs/portofino.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=191354", "Book The Portofino", true),
            Accommodation("acc-010", "Sunset Cottage", AccommodationType.COTTAGE, "Steps away from the water. Perfect for a relaxing getaway and sunset views.", null, listOf("Water Access", "Relaxing Getaway", "Sunset Views"), "https://www.riverrockslanding.com/booking-imgs/sunset-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=177322", "Book Sunset Cottage", true),
            Accommodation("acc-011", "Sunrise Cottage", AccommodationType.COTTAGE, "Spectacular sunrise views in our brand new cottage. Includes a full size bath and kitchen.", "5", listOf("Sunrise Views", "Full Bath", "Kitchen"), "https://www.riverrockslanding.com/booking-imgs/sunrise-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=177323", "Book Sunrise Cottage", true),
            Accommodation("acc-012", "Windsor Cottage", AccommodationType.COTTAGE, "The Windsor cottage is a bungalow style cabin that you'll love to stay in.", "3", listOf("Bungalow Style", "Cabin Stay", "Rohogo Booking"), "https://www.riverrockslanding.com/booking-imgs/windsor-cottage.png", "https://www.rohogo.com/vacation-rental-home.asp?PageDataID=177324", "Book The Windsor", true),
        )

        val sampleVehicles = listOf(
            RentalVehicle("veh-001", "Pontoon Boat Rentals", VehicleCategory.BOAT, "22-ft pontoon boat rentals with live River Rocks pricing and optional add-ons for a longer day on the water.", listOf(RentalRateOption("boat-half-day", "Half Day (4 hrs)", "$349 weekday / $399 weekend"), RentalRateOption("boat-full-day", "Full Day (8 hrs)", "$499 weekday / $549 weekend", true), RentalRateOption("boat-week", "Week (7 days)", "$2,500 flat")), "https://www.riverrockslanding.com/rental/boat.jpeg", "https://www.riverrockslanding.com/boat-rentals", "View Rental Options", true, "22-ft Pontoon Boat (90 HP)", true, 25, false, listOf("$50 damage waiver available", "$750-$1,000 security deposit hold", "Fuel charged on return", "Towable tube + rope available")),
            RentalVehicle("veh-002", "Jet Ski Rentals", VehicleCategory.JET_SKI, "Yamaha 3-seater jet ski rentals with weekday and weekend pricing on hourly, half-day, and full-day options.", listOf(RentalRateOption("jetski-1hr", "1 Hour", "$100 weekday / $105 weekend"), RentalRateOption("jetski-2hr", "2 Hours", "$169 weekday / $199 weekend"), RentalRateOption("jetski-half-day", "Half Day (4 hrs)", "$299 weekday / $349 weekend"), RentalRateOption("jetski-full-day", "Full Day (8 hrs)", "$399 weekday / $449 weekend", true)), "https://www.riverrockslanding.com/rental/jet-ski.jpg", "https://www.riverrockslanding.com/jetski-rentals", "View Rental Options", true, "Yamaha 3-seater jet skis", true, 25, false, listOf("$35 damage waiver available", "$500 security deposit hold", "Fuel charged on return")),
            RentalVehicle("veh-003", "Moke Rentals", VehicleCategory.MOKE, "Experience River Rocks Landing in style with our fun Moke rentals, perfect for exploring the property and scenic views.", listOf(RentalRateOption("moke-4hour", "4-Hour Rental", "$50"), RentalRateOption("moke-24hour", "24-Hour Rental", "$75", true)), "https://www.riverrockslanding.com/booking-imgs/moke.jpeg", "https://www.riverrockslanding.com/moke-rentals", "View Rental Options", true, null, true, 25, false, listOf("Driver must stay inside the park", "Available for 4-hour or 24-hour rentals")),
            RentalVehicle("veh-004", "Kayak Rentals", VehicleCategory.KAYAK, "Explore the beautiful Coosa River with River Rocks kayak rentals, perfect for a peaceful paddle or adventurous day on the water.", emptyList(), "https://www.riverrockslanding.com/booking-imgs/kayak.png", "tel:2565437111", "Call To Book", true, null, false, null, false, listOf("Call 256-543-7111 to book your kayak rental")),
        )

        val sampleEvents = listOf(
            ResortEvent("evt-001", "Sunset Live: River Road Band", "Enjoy live country and folk music as the sun sets over the river. Food trucks and craft cocktails available.", EventCategory.LIVE_MUSIC, System.currentTimeMillis() + hours(4), System.currentTimeMillis() + hours(7), "Amphitheater", ticketPrice = 25.0, isFree = false, maxCapacity = 200, currentAttendees = 156, isFeatured = true),
            ResortEvent("evt-002", "Morning Yoga by the Lake", "Start your day with a rejuvenating lakeside yoga session led by certified instructor Maya Chen.", EventCategory.WELLNESS, System.currentTimeMillis() + hours(14), System.currentTimeMillis() + hours(15), "Lakeside Pavilion", ticketPrice = null, isFree = true, maxCapacity = 30, currentAttendees = 18),
            ResortEvent("evt-003", "Kids Kayak Adventure", "A guided kayak tour for kids ages 8-14. Life jackets and equipment provided. Parents welcome to join!", EventCategory.WATER_SPORTS, System.currentTimeMillis() + hours(28), System.currentTimeMillis() + hours(30), "Boat Launch", ticketPrice = 15.0, isFree = false, maxCapacity = 20, currentAttendees = 12),
            ResortEvent("evt-004", "Chef's Table: Farm to Fork", "An exclusive 5-course dining experience featuring locally sourced ingredients prepared by our executive chef.", EventCategory.DINING, System.currentTimeMillis() + hours(52), System.currentTimeMillis() + hours(55), "The River House Restaurant", ticketPrice = 85.0, isFree = false, maxCapacity = 24, currentAttendees = 24, isFeatured = true),
            ResortEvent("evt-005", "Family Movie Night", "Outdoor movie screening under the stars. Popcorn, blankets, and s'mores provided!", EventCategory.FAMILY, System.currentTimeMillis() + hours(30), System.currentTimeMillis() + hours(33), "Great Lawn", ticketPrice = null, isFree = true, maxCapacity = 150, currentAttendees = 67),
            ResortEvent("evt-006", "Fourth of July Fireworks Spectacular", "The biggest event of the summer! Live music, BBQ, games, and a stunning fireworks show over the lake.", EventCategory.SEASONAL, System.currentTimeMillis() + hours(72), System.currentTimeMillis() + hours(78), "Main Beach", ticketPrice = 40.0, isFree = false, maxCapacity = 500, currentAttendees = 342, isFeatured = true),
        )

        val sampleRestaurantInfo = RestaurantInfo("Pique Nique", "Southern Comfort & Hospitality", "1 River Road", "Gadsden, Alabama 35901", "(256) 477-2492", "Pickup Available", "https://menu.riverrockslanding.com/", "https://order.toasttab.com/online/pique-nique-1-river-road", "https://menu.riverrockslanding.com/pique-nique-logo.png")

        val sampleRestaurantMenuSections = listOf(
            RestaurantMenuSection("Starters & Shareables", "sparkles", items = listOf(
                RestaurantMenuEntry("Chips and Salsa", "$6"),
                RestaurantMenuEntry("Chips and Queso", "$8"),
                RestaurantMenuEntry("Chips and Guacamole", "$9"),
                RestaurantMenuEntry("Loaded Nachos", "$14"),
                RestaurantMenuEntry("Smoked Wings", "$10"),
                RestaurantMenuEntry("River Rocks Sampler", "$18", "Fried cheese sticks, fried mushrooms & loaded cheese fries with ranch and marinara"),
            )),
            RestaurantMenuSection("Breakfast", "sunrise.fill", "Start your morning right", listOf(
                RestaurantMenuEntry("Breakfast Special", "$14"),
                RestaurantMenuEntry("Breakfast Burrito", "$10"),
                RestaurantMenuEntry("Biscuits and Gravy", "$6.50"),
                RestaurantMenuEntry("Avocado Toast", "$9"),
            ), listOf(RestaurantMenuSubsection("Breakfast Sides", items = listOf(
                RestaurantMenuEntry("Sausage", "$3"),
                RestaurantMenuEntry("Bacon", "$3"),
                RestaurantMenuEntry("Crispy Potatoes", "$3"),
                RestaurantMenuEntry("Grits", "$2.50"),
            )))),
            RestaurantMenuSection("Burgers & Sandwiches", "takeoutbag.and.cup.and.straw.fill", "Handcrafted favorites served with your choice of side", listOf(
                RestaurantMenuEntry("Big Burger", "$13.50", "Local beef sourced from D&S Farms (Geraldine, AL)"),
                RestaurantMenuEntry("Chicken Sandwich", "$13.50"),
                RestaurantMenuEntry("Coosa River Cuban", "$14"),
                RestaurantMenuEntry("Catfish Po Boy", "$15"),
                RestaurantMenuEntry("Philly Ribeye Sandwich", "$16"),
            ), listOf(RestaurantMenuSubsection("Quesadillas", "Add toppings for $3 each", listOf(
                RestaurantMenuEntry("Buffalo Chicken", "$11"),
                RestaurantMenuEntry("Chicken Bacon Ranch", "$11"),
                RestaurantMenuEntry("Build Your Own", "$9"),
            )))),
            RestaurantMenuSection("Handmade Pizza", "fork.knife.circle.fill", items = listOf(
                RestaurantMenuEntry("Pepperoni", "$20"),
                RestaurantMenuEntry("Build Your Own", "$22"),
                RestaurantMenuEntry("Meat Lovers", "$25"),
                RestaurantMenuEntry("The Deluxe", "$26"),
            ), subsections = listOf(RestaurantMenuSubsection("By The Slice", items = listOf(
                RestaurantMenuEntry("Cheese", "$4.50"),
                RestaurantMenuEntry("Pepperoni", "$4.50"),
            )))),
            RestaurantMenuSection("Entrees", "flame.fill", "Hearty plates crafted with care", listOf(
                RestaurantMenuEntry("Filet Mignon", "$37", "Prime cut, cooked to perfection"),
                RestaurantMenuEntry("Top Sirloin", "$29"),
                RestaurantMenuEntry("Catfish Plate", "$17"),
                RestaurantMenuEntry("Shrimp Alfredo", "$17"),
                RestaurantMenuEntry("Chicken Fingers", "$14"),
            )),
            RestaurantMenuSection("Desserts", "birthday.cake.fill", "Sweet endings to your meal", subsections = listOf(
                RestaurantMenuSubsection("Homemade Pies", items = listOf(RestaurantMenuEntry("Apple Pie", "$6.50"), RestaurantMenuEntry("Key Lime Pie", "$6.50"))),
                RestaurantMenuSubsection("Sweet Treats", items = listOf(RestaurantMenuEntry("Funnel Cake Fries w/ Ice Cream", "$8.50"), RestaurantMenuEntry("Fresh Baked Cookie", "$2.50"))),
            )),
            RestaurantMenuSection("Liquor & Cocktails", "wineglass.fill", items = listOf(
                RestaurantMenuEntry("Liquor / Spirits", "Ask Server"),
                RestaurantMenuEntry("Specialty Cocktails", "$14.50"),
                RestaurantMenuEntry("Bottomless Mimosa", "$20"),
                RestaurantMenuEntry("Frozen Alcoholic Drinks", "$14.50", "Topper +$3"),
            ), footerNote = "Full bar available. Ask your server for current offerings and daily specials."),
        )

        val sampleMenuItems = listOf(
            DiningMenuItem("menu-001", "Crispy Calamari", "Lightly fried calamari with house-made marinara and lemon aioli", 14.95, MenuCategory.APPETIZERS, isPopular = true, calories = 420),
            DiningMenuItem("menu-003", "Pan-Seared Salmon", "Wild-caught Atlantic salmon with dill cream sauce, roasted fingerling potatoes, and seasonal vegetables", 32.95, MenuCategory.SEAFOOD, isPopular = true, dietaryTags = listOf("Gluten-Free"), calories = 580),
            DiningMenuItem("menu-005", "The Landing Burger", "Double smash burger with aged cheddar, caramelized onions, special sauce, and brioche bun", 18.95, MenuCategory.BURGERS, isPopular = true, calories = 740),
            DiningMenuItem("menu-008", "Smoky Old Fashioned", "Bourbon, smoked maple syrup, Angostura bitters, garnished with a flamed orange peel", 15.0, MenuCategory.COCKTAILS, isPopular = true, calories = 180),
        )

        val sampleMealPrepItems = listOf(
            MealPrepItem("mp-001", "Sunrise Breakfast Box", "Scrambled eggs, applewood bacon, roasted potatoes, fruit, and a fresh croissant", 16.95, MealPrepCategory.BREAKFAST, servings = 1, prepTime = "Ready in 30 min"),
            MealPrepItem("mp-002", "Acai Power Bowl", "Organic acai, granola, fresh berries, banana, coconut flakes, and honey drizzle", 13.95, MealPrepCategory.BREAKFAST, servings = 1, prepTime = "Ready in 15 min", dietaryTags = listOf("Vegan")),
            MealPrepItem("mp-003", "Grilled Chicken Caesar Wrap", "Grilled chicken, romaine, parmesan, caesar dressing in a spinach tortilla", 14.50, MealPrepCategory.LUNCH, servings = 1, prepTime = "Ready in 20 min"),
            MealPrepItem("mp-004", "BBQ Pulled Pork Platter", "Slow-smoked pulled pork, coleslaw, cornbread, baked beans, and pickles", 22.95, MealPrepCategory.DINNER, servings = 2, prepTime = "Ready in 45 min", dietaryTags = listOf("Gluten-Free")),
            MealPrepItem("mp-005", "Family Taco Night Kit", "Seasoned ground beef, chicken, shells, cheese, salsa, guac, and all the fixings for 4-6 people", 38.95, MealPrepCategory.FAMILY_PACK, servings = 5, prepTime = "Ready in 40 min"),
            MealPrepItem("mp-006", "Trail Mix & Fruit Box", "House-made trail mix, sliced seasonal fruit, cheese cubes, and crackers", 9.95, MealPrepCategory.SNACKS, servings = 2, prepTime = "Ready in 10 min", dietaryTags = listOf("Vegetarian")),
        )

        val sampleBracelets = listOf(
            SafetyLinqBracelet("bracelet-001", "Lily's Band", "Lily Mitchell", 82, true, 33.9928, -86.0010, System.currentTimeMillis() - 120_000),
            SafetyLinqBracelet("bracelet-002", "Noah's Band", "Noah Mitchell", 45, true, 33.9918, -86.0018, System.currentTimeMillis() - 60_000),
        )

        val sampleSafeZones = listOf(
            SafeZone("sz-001", "Main Beach Area", 33.9922, -86.0014, 150.0, true),
            SafeZone("sz-002", "Playground Zone", 33.9930, -86.0008, 75.0, true),
            SafeZone("sz-003", "Boat Launch (Restricted)", 33.9912, -86.0022, 50.0, true),
        )

        val sampleInvoices = emptyList<Invoice>()
    }
}
