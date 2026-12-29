package com.example.a216320_yelfazira_rimaniza_project2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.a216320_yelfazira_rimaniza_project2.data.*

@Entity(tableName = "food_items")
data class FoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val quantity: Int,
    val location: String,
    val imageUrl: String,
    val imageUri: String,
    val pickupLatitude: Double?,
    val pickupLongitude: Double?,
    val type: String,
    val price: Double,
    val originalPrice: Double,
    val vendorName: String,
    val ownerId: String?,
    val isNew: Boolean,
    val status: String,
    val reservedCount: Int,
    val createdAt: Long
)

@Entity(tableName = "food_bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val foodId: String,
    val userId: String,
    val quantity: Int,
    val status: String,
    val paid: Boolean,
    val createdAt: Long,
    val ownerId: String,
    val customerName: String,
    val customerEmail: String,
    val collectedAt: Long?
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val email: String,
    val role: String,
    val lastUpdated: Long = System.currentTimeMillis()
)

fun FoodItem.toEntity() = FoodEntity(
    id, name, description, quantity, location, imageUrl, imageUri, pickupLatitude, pickupLongitude,
    type.name, price, originalPrice, vendorName, ownerId, isNew, status.name, reservedCount, createdAt
)

fun FoodEntity.toModel() = FoodItem(
    id = id, name = name, description = description, quantity = quantity, location = location,
    imageUrl = imageUrl, imageUri = imageUri, pickupLatitude = pickupLatitude, pickupLongitude = pickupLongitude,
    type = runCatching { FoodType.valueOf(type) }.getOrDefault(FoodType.FREE),
    price = price, originalPrice = originalPrice, vendorName = vendorName, ownerId = ownerId,
    isNew = isNew, status = runCatching { FoodStatus.valueOf(status) }.getOrDefault(FoodStatus.AVAILABLE),
    reservedCount = reservedCount, createdAt = createdAt
)

fun FoodBooking.toEntity() = BookingEntity(
    id, foodId, userId, quantity, status.name, paid, createdAt, ownerId, customerName, customerEmail, collectedAt
)

fun BookingEntity.toModel() = FoodBooking(
    id, foodId, userId, quantity,
    runCatching { BookingStatus.valueOf(status) }.getOrDefault(BookingStatus.BOOKED),
    paid, createdAt, ownerId, customerName, customerEmail, collectedAt
)
