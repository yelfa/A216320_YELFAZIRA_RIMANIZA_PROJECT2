package com.example.a216320_yelfazira_rimaniza_project2.data.repository

import com.example.a216320_yelfazira_rimaniza_project2.data.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun uid(): String? = auth.currentUser?.uid
    fun signOut() = auth.signOut()

    suspend fun register(
        name: String, email: String, password: String, role: UserRole,
        businessName: String = "", ssmNumber: String = ""
    ): FoodUser {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: error("Unable to create account.")
        val profile = FoodUser(firebaseUser.uid, name, email, "", role, businessName, ssmNumber)
        db.collection("users").document(firebaseUser.uid).set(profile.toMap()).await()
        return profile
    }

    suspend fun login(email: String, password: String): FoodUser {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val userId = result.user?.uid ?: error("Unable to sign in.")
        return loadUser(userId) ?: error("User profile was not found. Please contact the administrator.")
    }

    suspend fun loadUser(userId: String): FoodUser? {
        val snapshot = db.collection("users").document(userId).get().await()
        return snapshot.toFoodUser()
    }

    fun listenFoods(onUpdate: (List<FoodItem>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        db.collection("foodListings").whereEqualTo("published", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) onError(error)
                else onUpdate(snapshot?.documents.orEmpty().mapNotNull { it.toFoodItem() }.sortedByDescending { it.createdAt })
            }

    fun listenUserBookings(userId: String, onUpdate: (List<FoodBooking>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        db.collection("bookings").whereEqualTo("userId", userId).addSnapshotListener { snapshot, error ->
            if (error != null) onError(error) else onUpdate(snapshot?.documents.orEmpty().mapNotNull { it.toFoodBooking() })
        }

    fun listenOwnerBookings(ownerId: String, onUpdate: (List<FoodBooking>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        db.collection("bookings").whereEqualTo("ownerId", ownerId).addSnapshotListener { snapshot, error ->
            if (error != null) onError(error) else onUpdate(snapshot?.documents.orEmpty().mapNotNull { it.toFoodBooking() })
        }

    suspend fun saveFood(food: FoodItem) {
        db.collection("foodListings").document(food.id).set(food.toMap()).await()
    }


    suspend fun createBooking(food: FoodItem, user: FoodUser, paid: Boolean): FoodBooking {
        require(user.id != food.ownerId) { "You cannot book your own listing." }
        val bookingId = "CFS-${UUID.randomUUID().toString().replace("-", "").take(8).uppercase()}"
        val foodRef = db.collection("foodListings").document(food.id)
        val bookingRef = db.collection("bookings").document(bookingId)
        val lockRef = db.collection("bookingLocks").document("${food.id}_${user.id}")
        val created = FoodBooking(
            id = bookingId, foodId = food.id, userId = user.id, quantity = 1,
            status = BookingStatus.BOOKED, paid = paid, createdAt = System.currentTimeMillis(),
            ownerId = food.ownerId.orEmpty(), customerName = user.name, customerEmail = user.email
        )
        require(
            (paid && food.type == FoodType.REDUCED_PRICE) ||
                (!paid && food.type == FoodType.FREE)
        ) { "Booking type does not match food type." }

        return db.runTransaction { transaction ->
            val foodSnapshot = transaction.get(foodRef)
            val lockSnapshot = transaction.get(lockRef)
            check(foodSnapshot.exists()) { "This food listing is no longer available." }
            check(!lockSnapshot.exists()) { "You have already booked this food." }
            val quantity = (foodSnapshot.getLong("quantity") ?: 0L).toInt()
            val reserved = (foodSnapshot.getLong("reservedCount") ?: 0L).toInt()
            check(reserved < quantity) { "This food is out of stock." }
            transaction.update(foodRef, mapOf("reservedCount" to reserved + 1, "updatedAt" to System.currentTimeMillis(), "lastBookingId" to bookingId))
            transaction.set(bookingRef, created.toMap())
            transaction.set(lockRef, mapOf("userId" to user.id, "foodId" to food.id, "bookingId" to bookingId))
            created
        }.await()
    }

    suspend fun markCollected(foodId: String, bookingId: String, ownerId: String) {
        val bookingRef = db.collection("bookings").document(bookingId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(bookingRef)
            check(snapshot.exists()) { "Booking was not found." }
            check(snapshot.getString("foodId") == foodId) { "Booking does not belong to this listing." }
            check(snapshot.getString("ownerId") == ownerId) { "Only the listing owner can confirm pickup." }
            check(snapshot.getString("status") == BookingStatus.BOOKED.name) { "This booking has already been updated." }
            transaction.update(bookingRef, mapOf("status" to BookingStatus.COLLECTED.name, "collectedAt" to System.currentTimeMillis()))
            null
        }.await()
    }

    suspend fun deleteFood(foodId: String, ownerId: String) {
        val foodRef = db.collection("foodListings").document(foodId)
        val snapshot = foodRef.get().await()
        require(snapshot.getString("ownerId") == ownerId) { "Only the listing owner can delete this food." }
        foodRef.update("published", false).await()
    }

    private fun FoodUser.toMap() = mapOf(
        "id" to id, "name" to name, "email" to email, "role" to role.name,
        "businessName" to businessName, "ssmNumber" to ssmNumber,
        "createdAt" to System.currentTimeMillis()
    )
    private fun FoodItem.toMap() = mapOf(
        "id" to id, "name" to name, "description" to description, "quantity" to quantity,
        "location" to location, "imageUrl" to imageUrl, "pickupLatitude" to pickupLatitude,
        "pickupLongitude" to pickupLongitude, "type" to type.name, "price" to price,
        "originalPrice" to originalPrice, "vendorName" to vendorName, "ownerId" to ownerId,
        "isNew" to isNew, "status" to status.name, "reservedCount" to reservedCount,
        "createdAt" to createdAt, "published" to true, "lastBookingId" to ""
    )
    private fun FoodBooking.toMap() = mapOf(
        "id" to id, "foodId" to foodId, "userId" to userId, "quantity" to quantity,
        "status" to status.name, "paid" to paid, "createdAt" to createdAt, "ownerId" to ownerId,
        "customerName" to customerName, "customerEmail" to customerEmail, "collectedAt" to collectedAt
    )

    private fun DocumentSnapshot.toFoodUser(): FoodUser? {
        val roleValue = getString("role") ?: return null
        val role = runCatching { UserRole.valueOf(roleValue) }.getOrNull() ?: return null
        return FoodUser(
            id, getString("name").orEmpty(), getString("email").orEmpty(), "", role,
            getString("businessName").orEmpty(), getString("ssmNumber").orEmpty()
        )
    }

    private fun DocumentSnapshot.toFoodItem(): FoodItem? {
        val typeValue = getString("type") ?: return null
        val type = runCatching { FoodType.valueOf(typeValue) }.getOrNull() ?: return null
        return FoodItem(
            id = id, name = getString("name").orEmpty(), description = getString("description").orEmpty(),
            quantity = (getLong("quantity") ?: 0L).toInt(), location = getString("location").orEmpty(),
            imageUrl = getString("imageUrl").orEmpty(), pickupLatitude = getDouble("pickupLatitude"),
            pickupLongitude = getDouble("pickupLongitude"), type = type, price = getDouble("price") ?: 0.0,
            originalPrice = getDouble("originalPrice") ?: 0.0, vendorName = getString("vendorName").orEmpty(),
            ownerId = getString("ownerId"), isNew = getBoolean("isNew") ?: false,
            status = runCatching { FoodStatus.valueOf(getString("status") ?: "AVAILABLE") }.getOrDefault(FoodStatus.AVAILABLE),
            reservedCount = (getLong("reservedCount") ?: 0L).toInt(), createdAt = getLong("createdAt") ?: 0L
        )
    }

    private fun DocumentSnapshot.toFoodBooking(): FoodBooking? {
        return FoodBooking(
            id = id, foodId = getString("foodId") ?: return null, userId = getString("userId").orEmpty(),
            quantity = (getLong("quantity") ?: 1L).toInt(),
            status = runCatching { BookingStatus.valueOf(getString("status") ?: "BOOKED") }.getOrDefault(BookingStatus.BOOKED),
            paid = getBoolean("paid") ?: false, createdAt = getLong("createdAt") ?: 0L,
            ownerId = getString("ownerId").orEmpty(), customerName = getString("customerName").orEmpty(),
            customerEmail = getString("customerEmail").orEmpty(), collectedAt = getLong("collectedAt")
        )
    }
}
