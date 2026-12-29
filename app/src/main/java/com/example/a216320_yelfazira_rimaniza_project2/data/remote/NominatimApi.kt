package com.example.a216320_yelfazira_rimaniza_project2.data.remote

import com.example.a216320_yelfazira_rimaniza_project2.data.LocationPoint
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query
import java.util.Locale

data class NominatimReverseResponse(
    @SerializedName("display_name") val displayName: String?
)

interface NominatimService {
    @Headers(
        "User-Agent: CampusFoodShare/1.0 (Android student project)",
        "Accept-Language: en"
    )
    @GET("reverse")
    suspend fun reverse(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "jsonv2",
        @Query("zoom") zoom: Int = 18,
        @Query("addressdetails") addressDetails: Int = 1
    ): NominatimReverseResponse
}

object NominatimApi {
    private val service: NominatimService by lazy {
        Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NominatimService::class.java)
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): LocationPoint {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0) {
            "Invalid map coordinates."
        }
        val response = service.reverse(latitude, longitude)
        val label = response.displayName?.takeIf { it.isNotBlank() }
            ?: "Pickup point (%.5f, %.5f)".format(Locale.US, latitude, longitude)
        return LocationPoint(latitude, longitude, label)
    }
}
