package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "stakeholders")
@JsonClass(generateAdapter = true)
data class StakeholderEntity(
    @PrimaryKey val id: String,
    val businessName: String,
    val category: String,
    val district: String,
    val city: String,
    val pinCode: String,
    val status: String,
    val syncStatus: String,
    val address: String,
    val gstNumber: String = "",
    val cinNumber: String = "",
    val isLocked: Boolean = false,
    val lockedBy: String? = null,
    val lastModified: Long = System.currentTimeMillis()
)

@Entity(tableName = "verification_records")
@JsonClass(generateAdapter = true)
data class VerificationRecord(
    @PrimaryKey val stakeholderId: String,
    val contactName: String = "",
    val designation: String = "",
    val contactPhone: String = "",
    val alternatePhone: String = "",
    val email: String = "",
    val gstNumber: String = "",
    val panNumber: String = "",
    val cinNumber: String = "",
    val udyamNumber: String = "",
    val licenseNumber: String = "",
    val licenseExpiry: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val gpsAccuracy: Float = 0f,
    val gpsTimestamp: Long = 0L,
    val phoneVerified: String = "UNVERIFIED",
    val phoneOverrideReason: String = "",
    val photoPathsJson: String = "[]",
    val videoPath: String = "",
    val documentsJson: String = "{}",
    val tourismTagsJson: String = "[]",
    val nearbyPolice: String = "",
    val nearbyHospital: String = "",
    val nearbyHealthCentre: String = "",
    val nearbyFire: String = "",
    val nearbyBank: String = "",
    val nearbyBusStop: String = "",
    val submittedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING",
    val lastModified: Long = System.currentTimeMillis()
)

object TourismCategories {
    val map = mapOf(
        "HT" to "Hotel", "RE" to "Resort", "AH" to "Apartment Hotel",
        "BB" to "Bed and Breakfast", "GH" to "Guest House", "TN" to "Tented Accommodation",
        "FS" to "Farm Stay", "LT" to "Lodge and Tourist Home", "TR" to "Timeshare Resort",
        "HR" to "Heritage", "HS" to "Homestay", "MO" to "Motel",
        "SR" to "Standalone Restaurant", "OT" to "Online Travel Aggregator",
        "TA" to "Travel Agent", "TO" to "Tour Operator", "TT" to "Tourist Transport Operator"
    )
    fun getName(code: String): String = map[code] ?: code
}

object TourismTags {
    val list = listOf(
        "Ecotourism", "Adventure Tourism", "Heritage Tourism", "Religious Tourism",
        "Wellness Tourism", "Wildlife Tourism", "Beach Tourism", "Cultural Tourism",
        "Outbound Tourism", "Inbound Tourism", "MICE Tourism", "Rural Tourism", "Pilgrimage Tourism"
    )
}
