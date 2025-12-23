package com.example.custom_gps_pointer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.custom_gps_pointer.data.AppDatabase
import com.example.custom_gps_pointer.data.GeoPoint
import com.example.custom_gps_pointer.data.GeoPointDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class GeoPointViewModel(application: Application) : AndroidViewModel(application) {
    private val geoPointDao: GeoPointDao = AppDatabase.getDatabase(application).geoPointDao()
    val allGeoPoints: Flow<List<GeoPoint>> = geoPointDao.getAllGeoPoints()

    fun addGeoPoint(name: String, address: String?, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val geoPoint = GeoPoint(
                name = name,
                address = address,
                latitude = latitude,
                longitude = longitude
            )
            geoPointDao.insertGeoPoint(geoPoint)
        }
    }

    fun deleteGeoPoint(geoPoint: GeoPoint) {
        viewModelScope.launch {
            geoPointDao.deleteGeoPoint(geoPoint)
        }
    }

    suspend fun getGeoPointById(id: Int): GeoPoint? {
        return geoPointDao.getGeoPointById(id)
    }
}

