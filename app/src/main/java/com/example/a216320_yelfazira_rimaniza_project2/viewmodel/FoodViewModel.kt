package com.example.a216320_yelfazira_rimaniza_project2.viewmodel

import android.app.Application
import android.content.Context
import android.location.Location
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216320_yelfazira_rimaniza_project2.data.*
import com.example.a216320_yelfazira_rimaniza_project2.data.local.CampusDatabase
import com.example.a216320_yelfazira_rimaniza_project2.data.local.UserProfileEntity
import com.example.a216320_yelfazira_rimaniza_project2.data.local.toEntity
import com.example.a216320_yelfazira_rimaniza_project2.data.local.toModel
import com.example.a216320_yelfazira_rimaniza_project2.data.repository.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class FoodViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = CampusDatabase.get(application).foodDao()
    private val repository = FirebaseRepository()
    private var foodListener: ListenerRegistration? = null
    private var userBookingListener: ListenerRegistration? = null
    private var ownerBookingListener: ListenerRegistration? = null
    private var userBookingsCache: List<FoodBooking> = emptyList()
    private var ownerBookingsCache: List<FoodBooking> = emptyList()

    private val _foodList = mutableStateListOf<FoodItem>()
    private val _bookings = mutableStateListOf<FoodBooking>()
    val foodList: List<FoodItem> get() = _foodList
    val bookings: List<FoodBooking> get() = _bookings

    var currentUser by mutableStateOf<FoodUser?>(null)
        private set
    var latestAddedFood by mutableStateOf<FoodItem?>(null)
        private set
    var latestBookingId by mutableStateOf<String?>(null)
        private set
    var selectedFood by mutableStateOf<FoodItem?>(null)
        private set
    var currentLocation by mutableStateOf<LocationPoint?>(null)
        private set
    var isBusy by mutableStateOf(false)
        private set
    var lastError by mutableStateOf<String?>(null)
        private set

    private val prefs = application.getSharedPreferences("campus_foodshare_preferences", Context.MODE_PRIVATE)

    init {
        val savedLat = prefs.getString("current_lat", null)?.toDoubleOrNull()
        val savedLon = prefs.getString("current_lon", null)?.toDoubleOrNull()
        val savedLabel = prefs.getString("current_label", null)
        if (savedLat != null && savedLon != null && savedLabel != null) {
            currentLocation = LocationPoint(savedLat, savedLon, savedLabel)
        }

        viewModelScope.launch {
            dao.observeFoods().collect { cached ->
                val models = cached.map { it.toModel() }
                _foodList.clear()
                _foodList.addAll(models)
                selectedFood = selectedFood?.let { selected -> models.firstOrNull { it.id == selected.id } }
            }
        }
        viewModelScope.launch {
            dao.observeBookings().collect { cached ->
                _bookings.clear()
                _bookings.addAll(cached.map { it.toModel() })
            }
        }
        FirebaseAuth.getInstance().currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                val remoteProfile = runCatching { repository.loadUser(uid) }.getOrNull()
                val cachedProfile = if (remoteProfile == null) dao.getProfile()?.takeIf { it.userId == uid }?.let {
                    FoodUser(it.userId, it.name, it.email, "", runCatching { UserRole.valueOf(it.role) }.getOrDefault(UserRole.USER))
                } else null
                (remoteProfile ?: cachedProfile)?.let(::setSignedInUser)
            }
        }
    }

    fun updateCurrentLocation(point: LocationPoint) {
        currentLocation = point
        prefs.edit()
            .putString("current_lat", point.latitude.toString())
            .putString("current_lon", point.longitude.toString())
            .putString("current_label", point.label)
            .apply()
    }

    fun registerUser(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        role: UserRole,
        businessName: String = "",
        ssmNumber: String = "",
        onResult: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanBusinessName = businessName.trim()
        val cleanSsmNumber = ssmNumber.trim()
        when {
            cleanName.isBlank() || cleanEmail.isBlank() || password.isBlank() || confirmPassword.isBlank() -> onResult("Please fill in all fields.")
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> onResult("Please enter a valid email.")
            password.length < 8 -> onResult("Password must contain at least 8 characters.")
            role == UserRole.VENDOR && cleanBusinessName.isBlank() -> onResult("Please enter your business or outlet name.")
            password != confirmPassword -> onResult("Passwords do not match.")
            else -> viewModelScope.launch {
                isBusy = true
                lastError = null
                try {
                    val user = repository.register(cleanName, cleanEmail, password, role, cleanBusinessName, cleanSsmNumber)
                    setSignedInUser(user)
                    onResult(null)
                } catch (exception: Exception) {
                    val message = exception.localizedMessage ?: "Unable to create your account. Please try again."
                    lastError = message
                    onResult(message)
                } finally {
                    isBusy = false
                }
            }
        }
    }

    fun login(email: String, password: String, onResult: (String?) -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            onResult("Please enter your email and password.")
            return
        }
        viewModelScope.launch {
            isBusy = true
            lastError = null
            try {
                val user = repository.login(cleanEmail, password)
                setSignedInUser(user)
                onResult(null)
            } catch (exception: Exception) {
                val message = exception.localizedMessage ?: "Unable to log in. Check your details and internet connection."
                lastError = message
                onResult(message)
            } finally {
                isBusy = false
            }
        }
    }

    private fun setSignedInUser(user: FoodUser) {
        val previousUserId = prefs.getString("active_user_id", null)
        currentUser = user
        prefs.edit().putString("active_user_id", user.id).apply()
        viewModelScope.launch {
            // Booking records are private. Do not show a previous account's cached bookings after account switching.
            if (previousUserId != null && previousUserId != user.id) {
                dao.clearBookings()
                _bookings.clear()
            }
            if (currentUser?.id != user.id || FirebaseAuth.getInstance().currentUser?.uid != user.id) return@launch
            dao.upsertProfile(UserProfileEntity(user.id, user.name, user.email, user.role.name))
            attachCommunityListeners(user.id)
        }
    }

    private fun attachCommunityListeners(userId: String) {
        foodListener?.remove()
        userBookingListener?.remove()
        ownerBookingListener?.remove()
        userBookingsCache = emptyList()
        ownerBookingsCache = emptyList()

        foodListener = repository.listenFoods(onUpdate = { remoteFoods ->
            viewModelScope.launch {
                val localImages = _foodList.associate { it.id to it.imageUri }
                val merged = remoteFoods.map { food ->
                    if (food.imageUrl.isBlank()) food.copy(imageUri = localImages[food.id].orEmpty()) else food
                }
                dao.clearFoods()
                dao.upsertFoods(merged.map { it.toEntity() })
            }
        }, onError = { lastError = it.localizedMessage })

        userBookingListener = repository.listenUserBookings(userId, onUpdate = { items ->
            userBookingsCache = items
            mergeBookings()
        }, onError = { lastError = it.localizedMessage })

        ownerBookingListener = repository.listenOwnerBookings(userId, onUpdate = { items ->
            ownerBookingsCache = items
            mergeBookings()
        }, onError = { lastError = it.localizedMessage })
    }

    private fun mergeBookings() {
        val merged = (userBookingsCache + ownerBookingsCache).distinctBy { it.id }.sortedByDescending { it.createdAt }
        viewModelScope.launch {
            dao.clearBookings()
            dao.upsertBookings(merged.map { it.toEntity() })
            _bookings.clear()
            _bookings.addAll(merged)
        }
    }

    fun logout() {
        foodListener?.remove(); userBookingListener?.remove(); ownerBookingListener?.remove()
        foodListener = null; userBookingListener = null; ownerBookingListener = null
        repository.signOut()
        currentUser = null
        userBookingsCache = emptyList(); ownerBookingsCache = emptyList()
        viewModelScope.launch { dao.clearProfile() }
        selectedFood = null
        latestAddedFood = null
        latestBookingId = null
    }

    fun addFood(food: FoodItem, onResult: (String?) -> Unit) {
        val user = currentUser
        if (user == null) { onResult("Please log in before adding food."); return }
        if (user.role == UserRole.USER && food.type != FoodType.FREE) { onResult("Students can only share free food."); return }
        if (food.name.isBlank() || food.quantity < 1 || food.pickupLatitude == null || food.pickupLongitude == null) {
            onResult("Enter the food details and choose a pickup location on the map."); return
        }
        if (food.type == FoodType.REDUCED_PRICE && (user.role != UserRole.VENDOR || food.price <= 0.0 || food.originalPrice <= food.price)) {
            onResult("Please check the reduced price and original price."); return
        }
        val id = UUID.randomUUID().toString()
        var newFood = food.copy(
            id = id, ownerId = user.id, vendorName = food.vendorName.ifBlank { user.businessName.ifBlank { user.name } },
            isNew = true, status = FoodStatus.AVAILABLE, claimedBy = null, reservedCount = 0,
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            isBusy = true
            try {
                // Photos selected with Camera/Gallery remain in app-private storage and Room.
                // Firestore stores the listing metadata without a device-specific file path.
                repository.saveFood(newFood)
                dao.upsertFood(newFood.toEntity())
                latestAddedFood = newFood
                onResult(null)
            } catch (exception: Exception) {
                lastError = exception.localizedMessage
                onResult(exception.localizedMessage ?: "Unable to publish the food listing. Check your internet connection.")
            } finally { isBusy = false }
        }
    }

    fun selectFood(food: FoodItem) { selectedFood = getFoodById(food.id) ?: food }
    fun getFoodById(foodId: String): FoodItem? = _foodList.firstOrNull { it.id == foodId }

    fun getAvailablePortions(foodId: String): Int {
        val food = getFoodById(foodId) ?: return 0
        val locallyReserved = _bookings.filter { it.foodId == foodId && it.status != BookingStatus.CANCELLED }.sumOf { it.quantity }
        return (food.quantity - maxOf(food.reservedCount, locallyReserved)).coerceAtLeast(0)
    }

    fun isOutOfStock(foodId: String): Boolean = getAvailablePortions(foodId) <= 0
    fun hasUserBookedFood(foodId: String): Boolean {
        val userId = currentUser?.id ?: return false
        return _bookings.any { it.foodId == foodId && it.userId == userId && it.status != BookingStatus.CANCELLED }
    }
    fun getBookingsForFood(foodId: String): List<FoodBooking> = _bookings.filter { it.foodId == foodId }.sortedByDescending { it.createdAt }

    fun claimFood(foodId: String, onResult: (String?, String?) -> Unit) = createBooking(foodId, false, onResult)
    fun completeBooking(foodId: String, onResult: (String?, String?) -> Unit) = createBooking(foodId, true, onResult)

    private fun createBooking(foodId: String, paid: Boolean, onResult: (String?, String?) -> Unit) {
        val user = currentUser
        val food = getFoodById(foodId)
        if (user == null || food == null) { onResult(null, "Please sign in again."); return }
        if (user.role != UserRole.USER) { onResult(null, "Only students can book food."); return }
        if (food.ownerId == user.id || isOutOfStock(foodId) || hasUserBookedFood(foodId)) {
            onResult(null, "This food is unavailable or you have already booked it."); return
        }
        if (paid != (food.type == FoodType.REDUCED_PRICE)) { onResult(null, "The selected booking type is not valid."); return }
        viewModelScope.launch {
            isBusy = true
            try {
                val booking = repository.createBooking(food, user, paid)
                dao.upsertBooking(booking.toEntity())
                latestBookingId = booking.id
                onResult(booking.id, null)
            } catch (exception: Exception) {
                onResult(null, exception.localizedMessage ?: "Unable to complete the booking.")
            } finally { isBusy = false }
        }
    }

    fun markBookingAsCollected(foodId: String, bookingId: String, onResult: (String?) -> Unit) {
        val user = currentUser ?: run { onResult("Please sign in again."); return }
        val booking = _bookings.firstOrNull { it.id.equals(bookingId.trim(), true) && it.foodId == foodId }
            ?: run { onResult("Booking ID not found for this food listing."); return }
        if (booking.ownerId != user.id) { onResult("Only the listing owner can confirm pickup."); return }
        if (booking.status == BookingStatus.COLLECTED) { onResult("This booking has already been collected."); return }
        viewModelScope.launch {
            isBusy = true
            try {
                repository.markCollected(foodId, booking.id, user.id)
                val updated = booking.copy(status = BookingStatus.COLLECTED, collectedAt = System.currentTimeMillis())
                dao.upsertBooking(updated.toEntity())
                onResult(null)
            } catch (exception: Exception) { onResult(exception.localizedMessage ?: "Unable to confirm collection.") }
            finally { isBusy = false }
        }
    }

    fun deleteFood(foodId: String, onResult: (String?) -> Unit = {}) {
        val user = currentUser ?: run { onResult("Please sign in again."); return }
        viewModelScope.launch {
            try {
                repository.deleteFood(foodId, user.id)
                dao.deleteFood(foodId)
                dao.deleteBookingsForFood(foodId)
                if (selectedFood?.id == foodId) selectedFood = null
                if (latestAddedFood?.id == foodId) latestAddedFood = null
                onResult(null)
            } catch (exception: Exception) { onResult(exception.localizedMessage ?: "Unable to delete this listing.") }
        }
    }

    fun getMyListings(): List<FoodItem> {
        val id = currentUser?.id ?: return emptyList()
        return _foodList.filter { it.ownerId == id }
    }
    fun getMyClaimEntries(): List<Pair<FoodItem, FoodBooking>> {
        val id = currentUser?.id ?: return emptyList()
        return _bookings.filter { it.userId == id }.sortedByDescending { it.createdAt }
            .mapNotNull { booking -> getFoodById(booking.foodId)?.let { it to booking } }
    }
    fun getMyClaims(): List<FoodItem> = getMyClaimEntries().map { it.first }
    fun getMyBookings(): List<FoodItem> = getMyClaims().filter { it.type == FoodType.REDUCED_PRICE }
    fun getMyFreeFoodClaims(): List<FoodItem> = getMyClaims().filter { it.type == FoodType.FREE }
    fun getUserNameById(userId: String?): String = _bookings.firstOrNull { it.userId == userId }?.customerName ?: "Student"

    fun getVendorTotalSales(): Double {
        val id = currentUser?.id ?: return 0.0
        return _bookings.filter { it.ownerId == id && it.paid }.sumOf { booking ->
            val food = getFoodById(booking.foodId)
            (food?.price ?: 0.0) * booking.quantity
        }
    }
    fun getVendorTotalBookings(): Int = currentUser?.id?.let { id -> _bookings.count { it.ownerId == id } } ?: 0
    fun getVendorTotalListings(): Int = getMyListings().size
    fun getVendorAwaitingCollection(): Int = currentUser?.id?.let { id -> _bookings.count { it.ownerId == id && it.status == BookingStatus.BOOKED } } ?: 0
    fun getVendorFreeFoodShared(): Int = getMyListings().count { it.type == FoodType.FREE }
    fun getUserFreeFoodShared(): Int = if (currentUser?.role == UserRole.USER) getMyListings().count { it.type == FoodType.FREE } else 0
    fun getUserTotalClaims(): Int = getMyClaimEntries().size
    private fun seenBookingIds(): MutableSet<String> {
        val userId = currentUser?.id ?: return mutableSetOf()
        return (prefs.getStringSet("seen_booking_ids_$userId", emptySet()) ?: emptySet()).toMutableSet()
    }

    fun getUnreadBookingCount(): Int {
        val userId = currentUser?.id ?: return 0
        val seen = seenBookingIds()
        return _bookings.count { booking ->
            booking.ownerId == userId && booking.status == BookingStatus.BOOKED && booking.id !in seen
        }
    }

    fun markMyListingBookingsAsSeen() {
        val userId = currentUser?.id ?: return
        val seen = seenBookingIds()
        _bookings.filter { it.ownerId == userId }.forEach { seen.add(it.id) }
        prefs.edit().putStringSet("seen_booking_ids_$userId", seen).apply()
    }

    fun distanceLabel(food: FoodItem): String? {
        val userPoint = currentLocation ?: return null
        val lat = food.pickupLatitude ?: return null
        val lon = food.pickupLongitude ?: return null
        val results = FloatArray(1)
        Location.distanceBetween(userPoint.latitude, userPoint.longitude, lat, lon, results)
        val distanceKm = results[0] / 1000.0
        return if (distanceKm < 1.0) "${results[0].toInt()} m away" else "%.1f km away".format(distanceKm)
    }


    override fun onCleared() {
        foodListener?.remove(); userBookingListener?.remove(); ownerBookingListener?.remove()
        super.onCleared()
    }
}
