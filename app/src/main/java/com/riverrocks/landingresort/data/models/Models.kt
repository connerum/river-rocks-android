package com.riverrocks.landingresort.data.models

data class WeatherSnapshot(
    val temperatureFahrenheit: Int = 0,
    val feelsLikeFahrenheit: Int = 0,
    val condition: String = "",
    val symbolName: String = "cloud.fill",
    val windSpeedMPH: Int = 0,
    val humidityPercent: Int = 0,
    val precipitationInches: Double = 0.0,
    val isDaylight: Boolean = true,
    val fetchedAt: Long = System.currentTimeMillis(),
)

enum class DiningSection(val title: String) {
    RESTAURANT("Restaurant"),
    MEAL_PREP("Meal Prep To-Go"),
}

enum class BookingSection(val title: String) {
    STAYS("Stays"),
    VEHICLES("Vehicles"),
    EVENTS("Events"),
}

enum class EventCategory(val title: String) {
    LIVE_MUSIC("Live Music"),
    WATER_SPORTS("Water Sports"),
    DINING("Dining"),
    FAMILY("Family"),
    WELLNESS("Wellness"),
    SEASONAL("Seasonal"),
}

data class ResortEvent(
    val id: String,
    val title: String,
    val description: String,
    val category: EventCategory,
    val date: Long,
    val endDate: Long,
    val location: String,
    val imageURL: String? = null,
    val ticketPrice: Double? = null,
    val isFree: Boolean = false,
    val maxCapacity: Int = 0,
    val currentAttendees: Int = 0,
    val isFeatured: Boolean = false,
) {
    val isUpcoming: Boolean get() = date > System.currentTimeMillis()
    val isSoldOut: Boolean get() = maxCapacity > 0 && currentAttendees >= maxCapacity
    val price: Double get() = ticketPrice ?: 0.0
}

enum class AccommodationType(val title: String) {
    RV_SITE("RV Site"),
    TINY_HOME("Tiny Home"),
    COTTAGE("Cottage"),
    TREE_HOUSE("Tree House"),
    HOUSE("House"),
}

data class Accommodation(
    val id: String,
    val name: String,
    val type: AccommodationType,
    val description: String,
    val sleeps: String? = null,
    val amenities: List<String>,
    val imageURL: String? = null,
    val bookingURL: String,
    val bookingButtonTitle: String,
    val isAvailable: Boolean = true,
)

enum class VehicleCategory(val title: String) {
    JET_SKI("Jet Ski"),
    BOAT("Boat"),
    KAYAK("Kayak"),
    MOKE("Moke"),
}

data class RentalRateOption(
    val id: String,
    val label: String,
    val priceText: String,
    val isBestValue: Boolean = false,
)

data class RentalVehicle(
    val id: String,
    val name: String,
    val category: VehicleCategory,
    val description: String,
    val rateOptions: List<RentalRateOption>,
    val imageURL: String? = null,
    val bookingURL: String,
    val bookingButtonTitle: String,
    val isAvailable: Boolean = true,
    val capacityText: String? = null,
    val requiresWaiver: Boolean = false,
    val minimumDriverAge: Int? = null,
    val safetyEquipmentIncluded: Boolean = false,
    val bookingNotes: List<String> = emptyList(),
) {
    val ageRequirementText: String?
        get() = minimumDriverAge?.let { "Driver must be $it+" }
}

enum class MenuCategory(val title: String, val isFood: Boolean = true) {
    APPETIZERS("Appetizers"),
    ENTREES("Entrees"),
    SEAFOOD("Seafood"),
    BURGERS("Burgers & Sandwiches"),
    SALADS("Salads"),
    DESSERTS("Desserts"),
    COCKTAILS("Cocktails", false),
    WINE("Wine", false),
    BEER("Beer", false),
    NON_ALCOHOLIC("Non-Alcoholic", false),
}

data class DiningMenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: MenuCategory,
    val imageURL: String? = null,
    val isAvailable: Boolean = true,
    val isPopular: Boolean = false,
    val dietaryTags: List<String> = emptyList(),
    val calories: Int? = null,
)

data class RestaurantInfo(
    val name: String,
    val tagline: String,
    val addressLine: String,
    val cityStateZip: String,
    val phone: String,
    val pickupNote: String,
    val menuURL: String,
    val orderURL: String,
    val logoURL: String? = null,
)

data class RestaurantMenuSection(
    val title: String,
    val icon: String,
    val subtitle: String? = null,
    val items: List<RestaurantMenuEntry> = emptyList(),
    val subsections: List<RestaurantMenuSubsection> = emptyList(),
    val footerNote: String? = null,
) {
    val id: String get() = title
}

data class RestaurantMenuSubsection(
    val title: String,
    val subtitle: String? = null,
    val items: List<RestaurantMenuEntry> = emptyList(),
) {
    val id: String get() = title
}

data class RestaurantMenuEntry(
    val name: String,
    val priceText: String? = null,
    val description: String? = null,
) {
    val id: String get() = listOf(name, priceText.orEmpty(), description.orEmpty()).joinToString("|")
}

enum class MealPrepCategory(val title: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACKS("Snacks & Sides"),
    FAMILY_PACK("Family Packs"),
}

data class MealPrepItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: MealPrepCategory,
    val imageURL: String? = null,
    val servings: Int = 1,
    val prepTime: String = "",
    val dietaryTags: List<String> = emptyList(),
    val isAvailable: Boolean = true,
)

data class CartItem(
    val id: String,
    val mealPrepItem: MealPrepItem,
    val quantity: Int,
) {
    val subtotal: Double get() = mealPrepItem.price * quantity
}

enum class OrderStatus(val title: String) {
    PLACED("Placed"),
    PREPARING("Preparing"),
    READY("Ready for Pickup"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
}

data class MealPrepOrder(
    val id: String,
    val userId: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val pickupDate: Long,
    val pickupTime: String,
    val status: OrderStatus,
    val orderDate: Long,
)

enum class SafetyLinqRentalStatus(val title: String) {
    PENDING("pending"),
    ACTIVE("active"),
    SUSPENDED("suspended"),
    EXPIRED("expired"),
    CANCELLED("cancelled"),
}

data class SafetyLinqRental(
    val id: String,
    val userId: String,
    val status: SafetyLinqRentalStatus,
    val startsAt: Long,
    val endsAt: Long,
    val braceletLimit: Int,
    val safeZoneLimit: Int,
    val notes: String? = null,
    val activatedAt: Long? = null,
    val deactivatedAt: Long? = null,
) {
    val isCurrentlyActive: Boolean
        get() {
            val now = System.currentTimeMillis()
            return status == SafetyLinqRentalStatus.ACTIVE && startsAt <= now && endsAt >= now
        }
}

data class SafetyLinqBracelet(
    val id: String,
    val name: String,
    val wearerName: String,
    val batteryLevel: Int,
    val isActive: Boolean,
    val latitude: Double,
    val longitude: Double,
    val lastUpdated: Long,
    val imageURL: String? = null,
) {
    val batteryIconName: String
        get() = when (batteryLevel) {
            in 76..100 -> "battery.100"
            in 51..75 -> "battery.75"
            in 26..50 -> "battery.50"
            in 11..25 -> "battery.25"
            else -> "battery.0"
        }
}

data class SafeZone(
    val id: String,
    val name: String,
    val centerLatitude: Double,
    val centerLongitude: Double,
    val radiusMeters: Double,
    val isActive: Boolean,
)

enum class MembershipTier(val title: String, val benefits: List<String>) {
    EXPLORER("Explorer", listOf("Basic amenities", "Resort WiFi", "Pool access")),
    ADVENTURER("Adventurer", listOf("All Explorer perks", "10% dining discount", "Priority bookings")),
    VOYAGER("Voyager", listOf("All Adventurer perks", "20% dining discount", "Free kayak rental", "Late checkout")),
    ELITE("Elite", listOf("All Voyager perks", "Complimentary spa", "VIP events", "Personal concierge", "Free vehicle rentals")),
}

enum class StayStatus(val title: String) {
    CHECKED_IN("Checked In"),
    UPCOMING("Upcoming"),
    CHECKED_OUT("Checked Out"),
    MEMBER("Member"),
}

data class ResortUser(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String = "",
    val membershipTier: MembershipTier = MembershipTier.EXPLORER,
    val stayStatus: StayStatus = StayStatus.UPCOMING,
    val checkInDate: Long? = null,
    val checkOutDate: Long? = null,
    val accommodationId: String? = null,
    val profileImageURL: String? = null,
    val linkedBraceletIds: List<String> = emptyList(),
    val familyMembers: List<FamilyMember> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
    val gateAccessCode: String? = null,
    val resortPassExpires: Long? = null,
    val resortPassDiscountPercent: Int? = null,
    val resortPassGuestPasses: Int? = null,
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

data class FamilyMember(
    val id: String,
    val name: String,
    val relationship: String,
    val braceletId: String? = null,
)

data class PaymentMethod(
    val id: String,
    val type: String,
    val lastFour: String,
    val expiryDate: String,
    val isDefault: Boolean,
)

enum class InvoiceCategory(val title: String) {
    MEAL_TO_GO("Meal-to-Go"),
    EVENT_TICKET("Event Ticket"),
    VEHICLE_RENTAL("Vehicle Rental"),
}

data class Invoice(
    val id: String,
    val date: Long,
    val description: String,
    val amount: Double,
    val isPaid: Boolean,
    val category: InvoiceCategory,
)

data class EventTicket(
    val id: String,
    val eventId: String,
    val eventTitle: String,
    val userId: String,
    val purchaseDate: Long,
    val quantity: Int,
    val totalPrice: Double,
    val qrCodeData: String,
    val isUsed: Boolean,
)

data class VehicleBooking(
    val id: String,
    val vehicleId: String,
    val vehicleName: String,
    val userId: String,
    val date: Long,
    val startTime: Long,
    val endTime: Long,
    val totalPrice: Double,
    val waiverSigned: Boolean,
    val status: BookingStatus,
)

enum class BookingStatus(val title: String) {
    CONFIRMED("Confirmed"),
    PENDING("Pending"),
    CANCELLED("Cancelled"),
    COMPLETED("Completed"),
}
