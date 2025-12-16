package com.recycling.helper.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import java.util.Locale

/**
 * GPS 기반 지역 자동 감지
 */
class LocationHelper(private val context: Context) {
    
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    
    /**
     * 현재 위치 기반 지역 코드 가져오기
     */
    suspend fun getCurrentRegionCode(): String? {
        if (!hasLocationPermission()) {
            return null
        }
        
        try {
            val location = getCurrentLocation() ?: return null
            return getRegionCodeFromLocation(location)
        } catch (e: Exception) {
            android.util.Log.e("LocationHelper", "위치 가져오기 실패: ${e.message}")
            return null
        }
    }
    
    /**
     * 권한 확인
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * 현재 위치 가져오기
     */
    @Suppress("MissingPermission")
    private suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermission()) return null
        
        return try {
            val cancellationToken = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).await()
        } catch (e: Exception) {
            android.util.Log.e("LocationHelper", "getCurrentLocation 실패: ${e.message}")
            null
        }
    }
    
    /**
     * 위치 → 지역 코드 변환
     */
    private fun getRegionCodeFromLocation(location: Location): String? {
        val geocoder = Geocoder(context, Locale.KOREA)
        
        return try {
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            
            if (addresses.isNullOrEmpty()) {
                return null
            }
            
            val address = addresses[0]
            val locality = address.locality ?: address.subAdminArea
            
            // 시/도 이름 → 지역 코드 매핑
            when {
                locality?.contains("서울") == true -> "seoul"
                locality?.contains("부산") == true -> "busan"
                locality?.contains("대구") == true -> "daegu"
                locality?.contains("인천") == true -> "incheon"
                locality?.contains("광주") == true -> "gwangju"
                locality?.contains("대전") == true -> "daejeon"
                locality?.contains("울산") == true -> "ulsan"
                locality?.contains("세종") == true -> "sejong"
                locality?.contains("경기") == true -> "gyeonggi"
                locality?.contains("강원") == true -> "gangwon"
                else -> null
            }
        } catch (e: Exception) {
            android.util.Log.e("LocationHelper", "Geocoding 실패: ${e.message}")
            null
        }
    }
    
    /**
     * 위치 → 표시용 지역명
     */
    suspend fun getCurrentLocationName(): String? {
        if (!hasLocationPermission()) return null
        
        val location = getCurrentLocation() ?: return null
        val geocoder = Geocoder(context, Locale.KOREA)
        
        return try {
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (addresses.isNullOrEmpty()) {
                null
            } else {
                addresses[0].locality ?: addresses[0].subAdminArea
            }
        } catch (e: Exception) {
            null
        }
    }
}
