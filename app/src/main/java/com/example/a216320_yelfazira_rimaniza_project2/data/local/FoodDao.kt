package com.example.a216320_yelfazira_rimaniza_project2.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_items ORDER BY createdAt DESC") fun observeFoods(): Flow<List<FoodEntity>>
    @Query("SELECT * FROM food_bookings ORDER BY createdAt DESC") fun observeBookings(): Flow<List<BookingEntity>>
    @Query("SELECT * FROM user_profile LIMIT 1") suspend fun getProfile(): UserProfileEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertFood(food: FoodEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertFoods(foods: List<FoodEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertBooking(booking: BookingEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertBookings(bookings: List<BookingEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertProfile(profile: UserProfileEntity)
    @Query("DELETE FROM food_items") suspend fun clearFoods()
    @Query("DELETE FROM food_bookings") suspend fun clearBookings()
    @Query("DELETE FROM food_items WHERE id = :foodId") suspend fun deleteFood(foodId: String)
    @Query("DELETE FROM food_bookings WHERE foodId = :foodId") suspend fun deleteBookingsForFood(foodId: String)
    @Query("DELETE FROM user_profile") suspend fun clearProfile()
}
