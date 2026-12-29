package com.example.a216320_yelfazira_rimaniza_project2.data

import androidx.annotation.DrawableRes

enum class FoodType { FREE, REDUCED_PRICE }
enum class FoodStatus { AVAILABLE, CLAIMED, COLLECTED }
enum class BookingStatus { BOOKED, COLLECTED, CANCELLED }

data class FoodItem(
    val id: String,
    val name: String,
    val description: String,
    val quantity: Int,
    val location: String,
    val imageUrl: String = "",
    val imageUri: String = "",
    val pickupLatitude: Double? = null,
    val pickupLongitude: Double? = null,
    val type: FoodType,
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val vendorName: String,
    val ownerId: String? = null,
    val isNew: Boolean = false,
    val status: FoodStatus = FoodStatus.AVAILABLE,
    val claimedBy: String? = null,
    @DrawableRes val imageRes: Int? = null,
    val reservedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class FoodBooking(
    val id: String,
    val foodId: String,
    val userId: String,
    val quantity: Int = 1,
    val status: BookingStatus = BookingStatus.BOOKED,
    val paid: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val ownerId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val collectedAt: Long? = null
)

data class LocationPoint(val latitude: Double, val longitude: Double, val label: String)

