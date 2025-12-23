package com.example.custom_gps_pointer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "geo_points")
data class GeoPoint(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
)

