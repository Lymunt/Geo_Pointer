package com.example.custom_gps_pointer.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GeoPointDao {
    @Query("SELECT * FROM geo_points ORDER BY timestamp DESC")
    fun getAllGeoPoints(): Flow<List<GeoPoint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeoPoint(geoPoint: GeoPoint)

    @Delete
    suspend fun deleteGeoPoint(geoPoint: GeoPoint)

    @Query("SELECT * FROM geo_points WHERE id = :id")
    suspend fun getGeoPointById(id: Int): GeoPoint?
}

