package com.riverrocks.landingresort.data.models

// Weather models
data class WeatherSnapshot(
    val id: String = "",
    val temperatureFahrenheit: Double = 0.0,
    val feelsLikeFahrenheit: Double = 0.0,
    val condition: String = "",
    val symbolName: String = "",
    val windSpeedMPH: Double = 0.0,
    val humidityPercent: Int = 0,
    val precipitationInches: Double = 0.0
)

// Event models
enum class EventCategory {
    RECREATION, ENTERTAINMENT, DINING, NATURE, EDUCATION
}

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val category: EventCategory,
    val isFree: Boolean = false,
    val price: Double = 0.0,
    val imageURL: String = "",
    val isFeatured: Boolean = false,
    val maxCapacity: Int = 0,
    val currentAttendees: Int = 0
)

data class ResortEvent(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val category: EventCategory,
    val isFree: Boolean = false,
    val price: Double = 0.0,
    val imageURL: String = "",
    val isFeatured: Boolean = false,
    val maxCapacity: Int = 0,
    val currentAttendees: Int = 0
)

// Accommodation models
enum class AccommodationType {
    RV_SITE, TINY_HOME, COTTAGE, TREEHOUSE, HOUSE, CABIN, LODGE
}

data class Accommodation(
    val id: String,
    val name: String,
    val type: AccommodationType,
    val description: String,
    val sleeps: Int,
    val amenities: List<String>,
    val imageURL: String = "",
    val bookingURL: String = "",
    val bookingButtonTitle: String = "Book Now",
    val isAvailable: Boolean = true
)

// Rental vehicle models
enum class VehicleCategory {
    JET_SKI, BOAT, KAYAK, PADDLEBOARD, MOTOR_BOAT
}

data class RentalRateOption(
    val id: String,
    val label: String,
    val price: Double,
    val unit: String,
    val isBestValue: Boolean = false
)

data class RentalVehicle(
    val id: String,
    val name: String,
    val description: String,
    val category: VehicleCategory,
    val capacityText: String,
    val ageRequirementText: String,
    val requiresWaiver: Boolean,
    val safetyEquipmentIncluded: Boolean,
    val rateOptions: List<RentalRateOption>,
    val imageURL: String = "",
    val bookingURL: String = "",
    val bookingButtonTitle: String = "Book Now",
    val isAvailable: Boolean = true,
    val bookingNotes: String = ""
)

// Menu models
enum class MenuCategory {
    APPETIZERS, ENTREES, SEAFOOD, BURGERS, SALADS, DESSERTS,
    COCKTAILS, WINE, BEER, NON_ALCOHOLIC, APPETIZER, MAIN,
    SANDWICH, KID, SIDES, BEVERAGE, SALAD, DESSERT
}

data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: MenuCategory,
    val imageURL: String = "",
    val isPopular: Boolean = false,
    val isNew: Boolean = false
)

data class RestaurantMenuSection(
    val name: String,
    val items: List<MenuItem>
)

// Meal prep models
enum class MealPrepCategory {
    BREAKFAST, LUNCH, DINNER, SNACKS, FAMILY_PACK, SNACK, BEVERAGE
}

data class MealPrepItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: MealPrepCategory
)

data class CartItem(
    val id: String,
    val item: MealPrepItem,
    val quantity: Int
)

// Safety Linq models
data class SafetyLinqRental(
    val id: String,
    val name: String,
    val isCurrentlyActive: Boolean,
    val expiresAt: String,
    val braceletLimit: Int,
    val safeZoneLimit: Int
)

data class SafetyLinqBracelet(
    val id: String,
    val name: String,
    val wearerName: String,
    val batteryLevel: Int,
    val isActive: Boolean,
    val isLinked: Boolean
)

data class SafeZone(
    val id: String,
    val name: String,
    val centerLatitude: Double,
    val centerLongitude: Double,
    val radiusMeters: Int,
    val isActive: Boolean,
    val description: String
)

// User models
enum class ResortUserType {
    GUEST, LONG_TERM_GUEST, RESORT_PASS_MEMBER, WORK_CAMPER
}

enum class StayStatus {
    CHECKED_IN, CHECKED_OUT, RESERVED, CANCELLED
}

data class User(
    val id: String,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val accessCode: String,
    val userType: ResortUserType,
    val resortPassActive: Boolean = false,
    val resortPassType: String = "",
    val resortPassExpires: String = "",
    val resortPassGuestPasses: Int = 0,
    val resortPassDiscountPercent: Int = 0,
    val resortPassStatus: String = ""
)

// Invoice models
enum class InvoiceCategory {
    ACCOMMODATION, VEHICLE_RENTAL, DINING, EVENT, ACTIVITY, OTHER
}

data class Invoice(
    val id: String,
    val description: String,
    val amount: Double,
    val isPaid: Boolean,
    val date: String,
    val category: InvoiceCategory
)

// Event Ticket
data class EventTicket(
    val id: String,
    val eventId: String,
    val eventTitle: String,
    val purchaseDate: String,
    val quantity: Int,
    val totalPrice: Double,
    val qrCodeData: String,
    val isUsed: Boolean
)