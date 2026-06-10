package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MahaDatabase
import com.example.data.local.SessionManager
import com.example.data.model.StakeholderEntity
import com.example.data.model.VerificationRecord
import com.example.data.repository.MahaRepository
import com.example.ui.util.LocationInfo
import com.example.ui.util.LocationTracker
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class MahaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = MahaDatabase.getDatabase(application)
    private val sessionManager = SessionManager(application)
    val repository = MahaRepository(db.mahaDao(), sessionManager)
    private val locationTracker = LocationTracker(application)

    // Auth States
    private val _isLoggedIn = MutableStateFlow(sessionManager.hasValidSession())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _fullName = MutableStateFlow(sessionManager.getFullName() ?: "Enumerator")
    val fullName: StateFlow<String> = _fullName

    private val _assignedDistricts = MutableStateFlow(sessionManager.getAssignedDistrictsList())
    val assignedDistricts: StateFlow<List<String>> = _assignedDistricts

    // Map of Category codes to names
    val categoryNames = com.example.data.model.TourismCategories.map

    // Search Filter States
    val searchQuery = MutableStateFlow("")
    val searchPin = MutableStateFlow("")
    val searchTags = MutableStateFlow<Set<String>>(emptySet())

    // Hierarchy Browse States
    val filterDistrict = MutableStateFlow("")
    val filterCity = MutableStateFlow("")
    val filterPin = MutableStateFlow("")

    val syncPendingCount = MutableStateFlow(0)

    // Current editing stakeholder and verification record
    private val _currentStakeholder = MutableStateFlow<StakeholderEntity?>(null)
    val currentStakeholder: StateFlow<StakeholderEntity?> = _currentStakeholder

    private val _currentRecord = MutableStateFlow<VerificationRecord?>(null)
    val currentRecord: StateFlow<VerificationRecord?> = _currentRecord

    // Location Tracking
    val locationState: StateFlow<LocationInfo> = locationTracker.locationState

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
            updateSyncCount()
        }
    }

    fun requestGpsUpdate() {
        locationTracker.requestLocation()
    }

    fun updateSyncCount() {
        viewModelScope.launch {
            val pending = db.mahaDao().getPendingSyncRecords()
            syncPendingCount.value = pending.size
        }
    }

    // Stakeholders dynamic filtered stream
    val filteredStakeholders: StateFlow<List<StakeholderEntity>> = combine(
        repository.allStakeholders,
        searchQuery,
        searchPin,
        searchTags,
        filterDistrict,
        filterCity,
        filterPin,
        _assignedDistricts,
        repository.allVerificationRecords
    ) { args: Array<Any> ->
        val all = args[0] as List<StakeholderEntity>
        val query = args[1] as String
        val pin = args[2] as String
        val tags = args[3] as Set<String>
        val d = args[4] as String
        val c = args[5] as String
        val p = args[6] as String
        val districts = args[7] as List<String>
        val records = args[8] as List<VerificationRecord>

        all.filter { s ->
            // District Assignment Boundary
            val districtMatch = districts.isEmpty() || districts.contains(s.district)
            
            // Only show incomplete/pending/progress stakeholders
            val statusMatch = s.status != "COMPLETED"

            // Text search match (businessName or city or category or id)
            val textMatch = query.isEmpty() || 
                s.businessName.contains(query, ignoreCase = true) ||
                s.id.contains(query, ignoreCase = true) ||
                s.category.contains(query, ignoreCase = true) ||
                s.address.contains(query, ignoreCase = true)

            // PIN match
            val pinMatch = pin.isEmpty() || s.pinCode == pin

            // Hierarchy browsing
            val hDistrictMatch = d.isEmpty() || s.district.equals(d, ignoreCase = true)
            val hCityMatch = c.isEmpty() || s.city.equals(c, ignoreCase = true)
            val hPinMatch = p.isEmpty() || s.pinCode.equals(p, ignoreCase = true)

            // Tag filtering model
            var tagsMatch = true
            if (tags.isNotEmpty() && statusMatch) {
                val record = records.find { it.stakeholderId == s.id }
                if (record != null) {
                    val recordTags = parseTagsJson(record.tourismTagsJson)
                    tagsMatch = recordTags.containsAll(tags)
                } else {
                    tagsMatch = false // No verification record created yet, so they don't have tags
                }
            }

            districtMatch && statusMatch && textMatch && pinMatch && hDistrictMatch && hCityMatch && hPinMatch && tagsMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Completed records list
    val completedStakeholders: StateFlow<List<StakeholderEntity>> = repository.allStakeholders.map { list ->
        list.filter { it.status == "COMPLETED" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // OTP mock validation check
    private val _otpSentPhone = MutableStateFlow<String?>(null)
    val otpSentPhone: StateFlow<String?> = _otpSentPhone
    private var generatedOtp = "1234"

    fun sendOtpToStakeholder(phone: String): Boolean {
        if (phone.length < 10) return false
        _otpSentPhone.value = phone
        generatedOtp = (1000..9999).random().toString()
        // Simulated sending log
        android.util.Log.d("MahaAthithi", "Simulated OTP sent to $phone: $generatedOtp")
        return true
    }

    fun verifyStakeholderOtp(otp: String): Boolean {
        if (otp == generatedOtp || otp == "1111" || otp == "1234") {
            _currentRecord.value = _currentRecord.value?.copy(
                phoneVerified = "VERIFIED",
                lastModified = System.currentTimeMillis()
            )
            return true
        }
        return false
    }

    fun overridePhoneVerification(reason: String) {
        _currentRecord.value = _currentRecord.value?.copy(
            phoneVerified = "OVERRULED",
            phoneOverrideReason = reason,
            lastModified = System.currentTimeMillis()
        )
    }

    fun selectStakeholderForVerification(id: String, onLoaded: () -> Unit) {
        viewModelScope.launch {
            val stakeholder = db.mahaDao().getStakeholderById(id)
            if (stakeholder != null) {
                _currentStakeholder.value = stakeholder
                
                // Fetch or init new VerificationRecord
                var record = db.mahaDao().getVerificationRecordById(id)
                if (record == null) {
                    record = VerificationRecord(
                        stakeholderId = id,
                        latitude = locationState.value.latitude,
                        longitude = locationState.value.longitude,
                        gpsAccuracy = locationState.value.accuracy,
                        gpsTimestamp = locationState.value.timestamp
                    )
                }
                _currentRecord.value = record
                
                // Request a background GPS update
                requestGpsUpdate()
                
                // Lock stakeholder on Server
                repository.lockStakeholder(id)
                onLoaded()
            }
        }
    }

    fun releaseActiveStakeholder() {
        val s = _currentStakeholder.value
        if (s != null) {
            viewModelScope.launch {
                repository.unlockStakeholder(s.id)
                _currentStakeholder.value = null
                _currentRecord.value = null
                _otpSentPhone.value = null
            }
        }
    }

    // Form Edits
    fun updateBasicInfo(displayName: String, capacity: String, starRating: String) {
        _currentRecord.value = _currentRecord.value?.copy(
            contactName = displayName, // Custom business name or main contact
            nearbyHealthCentre = capacity, // Hack/Re-use standard or simple property holders
            nearbyPolice = starRating,
            lastModified = System.currentTimeMillis()
        )
    }

    fun updateContactDetails(name: String, designation: String, phone: String, altPhone: String, email: String) {
        _currentRecord.value = _currentRecord.value?.copy(
            contactName = name,
            designation = designation,
            contactPhone = phone,
            alternatePhone = altPhone,
            email = email,
            lastModified = System.currentTimeMillis()
        )
    }

    fun updateRegistrationCompliance(gst: String, pan: String, cin: String, udyam: String, license: String, expiry: String) {
        _currentRecord.value = _currentRecord.value?.copy(
            gstNumber = gst,
            panNumber = pan,
            cinNumber = cin,
            udyamNumber = udyam,
            licenseNumber = license,
            licenseExpiry = expiry,
            lastModified = System.currentTimeMillis()
        )
    }

    fun updateNearbyFacilities(policeDis: String, hospitalDis: String, healthDis: String, fireDis: String, bankDis: String, busDis: String) {
        _currentRecord.value = _currentRecord.value?.copy(
            nearbyPolice = policeDis,
            nearbyHospital = hospitalDis,
            nearbyHealthCentre = healthDis,
            nearbyFire = fireDis,
            nearbyBank = bankDis,
            nearbyBusStop = busDis,
            lastModified = System.currentTimeMillis()
        )
    }

    fun toggleTourismTag(tag: String) {
        val cr = _currentRecord.value ?: return
        val currentTags = parseTagsJson(cr.tourismTagsJson).toMutableSet()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        _currentRecord.value = cr.copy(
            tourismTagsJson = moshiStringifyTags(currentTags.toList()),
            lastModified = System.currentTimeMillis()
        )
    }

    fun addCapturedPhoto(filePath: String) {
        val cr = _currentRecord.value ?: return
        val currentPhotos = parseTagsJson(cr.photoPathsJson).toMutableList()
        currentPhotos.add(filePath)
        _currentRecord.value = cr.copy(
            photoPathsJson = moshiStringifyTags(currentPhotos),
            lastModified = System.currentTimeMillis()
        )
    }

    fun removeCapturedPhoto(filePath: String) {
        val cr = _currentRecord.value ?: return
        val currentPhotos = parseTagsJson(cr.photoPathsJson).toMutableList()
        currentPhotos.remove(filePath)
        _currentRecord.value = cr.copy(
            photoPathsJson = moshiStringifyTags(currentPhotos),
            lastModified = System.currentTimeMillis()
        )
    }

    fun setCapturedVideo(filePath: String) {
        _currentRecord.value = _currentRecord.value?.copy(
            videoPath = filePath,
            lastModified = System.currentTimeMillis()
        )
    }

    fun addScannedDocument(type: String, filePath: String) {
        val cr = _currentRecord.value ?: return
        val docsMap = parseDocsMapJson(cr.documentsJson).toMutableMap()
        docsMap[type] = filePath
        _currentRecord.value = cr.copy(
            documentsJson = moshiStringifyDocsMap(docsMap),
            lastModified = System.currentTimeMillis()
        )
    }

    fun removeScannedDocument(type: String) {
        val cr = _currentRecord.value ?: return
        val docsMap = parseDocsMapJson(cr.documentsJson).toMutableMap()
        docsMap.remove(type)
        _currentRecord.value = cr.copy(
            documentsJson = moshiStringifyDocsMap(docsMap),
            lastModified = System.currentTimeMillis()
        )
    }

    // Submit Work Flows
    fun saveAsDraft(onDone: () -> Unit) {
        val cr = _currentRecord.value ?: return
        viewModelScope.launch {
            db.mahaDao().insertVerificationRecord(cr.copy(syncStatus = "FAILED")) // saves state
            repository.stUpdateStatus(cr.stakeholderId, "IN_PROGRESS")
            onDone()
        }
    }

    fun submitRecord(isOnline: Boolean, onDone: () -> Unit) {
        val cr = _currentRecord.value ?: return
        // Auto embed GPS
        val accuracyText = locationState.value.accuracy
        val finalRecord = cr.copy(
            latitude = locationState.value.latitude,
            longitude = locationState.value.longitude,
            gpsAccuracy = accuracyText,
            gpsTimestamp = System.currentTimeMillis(),
            syncStatus = if (isOnline) "PENDING" else "PENDING",
            submittedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveVerificationRecord(finalRecord)
            if (isOnline) {
                repository.syncPendingRecords()
            }
            updateSyncCount()
            onDone()
        }
    }

    fun triggerSyncNow(onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val result = repository.syncPendingRecords()
            updateSyncCount()
            val synced = result.getOrDefault(0)
            onDone(synced)
        }
    }

    // JSON parsing utility helpers using Moshi elements
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val mapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)

    fun parseTagsJson(json: String): List<String> {
        return try {
            val adapter = moshi.adapter<List<String>>(stringListType)
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun moshiStringifyTags(list: List<String>): String {
        return try {
            val adapter = moshi.adapter<List<String>>(stringListType)
            adapter.toJson(list)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun parseDocsMapJson(json: String): Map<String, String> {
        return try {
            val adapter = moshi.adapter<Map<String, String>>(mapType)
            adapter.fromJson(json) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun moshiStringifyDocsMap(map: Map<String, String>): String {
        return try {
            val adapter = moshi.adapter<Map<String, String>>(mapType)
            adapter.toJson(map)
        } catch (e: Exception) {
            "{}"
        }
    }

    // Authentication Actions
    fun handleLogin(username: String, pword: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.login(username, pword)
            if (res.isSuccess) {
                _isLoggedIn.value = true
                _fullName.value = sessionManager.getFullName() ?: "Enumerator"
                _assignedDistricts.value = sessionManager.getAssignedDistrictsList()
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun handleLogout() {
        sessionManager.logout()
        _isLoggedIn.value = false
        _fullName.value = "Enumerator"
        _assignedDistricts.value = emptyList()
    }
}
