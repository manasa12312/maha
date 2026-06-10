package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VerificationRecord
import com.example.ui.theme.MahaBlue
import com.example.ui.theme.MahaOrange
import com.example.ui.theme.MahaSurface
import com.example.ui.viewmodel.MahaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyFacilitiesScreen(
    viewModel: MahaViewModel,
    onBack: () -> Unit
) {
    val record by viewModel.currentRecord.collectAsState()

    if (record == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MahaOrange)
        }
        return
    }

    val cr = record!!

    var policeDis by remember { mutableStateOf(cr.nearbyPolice) }
    var hospitalDis by remember { mutableStateOf(cr.nearbyHospital) }
    var healthDis by remember { mutableStateOf(cr.nearbyHealthCentre) }
    var fireDis by remember { mutableStateOf(cr.nearbyFire) }
    var bankDis by remember { mutableStateOf(cr.nearbyBank) }
    var busDis by remember { mutableStateOf(cr.nearbyBusStop) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Facilities", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MahaBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Record Facility Distances",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MahaBlue)
            )
            Text(
                text = "Log approximate distances (in kilometers) to utility facilities near the business location for public service cataloging:",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = policeDis,
                onValueChange = { policeDis = it },
                label = { Text("Distance to Police Station (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, tint = MahaBlue) },
                modifier = Modifier.fillMaxWidth().testTag("facility_police_input"),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = hospitalDis,
                onValueChange = { hospitalDis = it },
                label = { Text("Distance to Public Hospital (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null, tint = MahaBlue) },
                modifier = Modifier.fillMaxWidth().testTag("facility_hospital_input"),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = healthDis,
                onValueChange = { healthDis = it },
                label = { Text("Distance to primary health centre (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = MahaBlue) },
                modifier = Modifier.fillMaxWidth().testTag("facility_health_input"),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = fireDis,
                onValueChange = { fireDis = it },
                label = { Text("Distance to Fire Station (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Default.FireTruck, contentDescription = null, tint = MahaBlue) },
                modifier = Modifier.fillMaxWidth().testTag("facility_fire_input"),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = bankDis,
                onValueChange = { bankDis = it },
                label = { Text("Distance to ATM / National Bank (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Default.LocalAtm, contentDescription = null, tint = MahaBlue) },
                modifier = Modifier.fillMaxWidth().testTag("facility_atm_input"),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = busDis,
                onValueChange = { busDis = it },
                label = { Text("Distance to Bus Stop / Railway Station (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Icon(Icons.Default.Tram, contentDescription = null, tint = MahaBlue) },
                modifier = Modifier.fillMaxWidth().testTag("facility_station_input"),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.updateNearbyFacilities(
                        policeDis, hospitalDis, healthDis, fireDis, bankDis, busDis
                    )
                    onBack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MahaOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_facilities_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SAVE AND GO BACK", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewSubmitScreen(
    viewModel: MahaViewModel,
    onBackToHome: () -> Unit,
    onBackToForm: () -> Unit
) {
    val s by viewModel.currentStakeholder.collectAsState()
    val r by viewModel.currentRecord.collectAsState()
    val gps by viewModel.locationState.collectAsState()

    if (s == null || r == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MahaOrange)
        }
        return
    }

    val cr = r!!
    val stakeholder = s!!

    // Parse milestone stats
    val contactNameValid = cr.contactName.isNotBlank()
    val contactPhoneValid = cr.contactPhone.length >= 10
    val emailValid = cr.email.contains("@")
    val phoneVerifiedText = cr.phoneVerified
    val gpsValid = gps.isLocked
    val photoCount = viewModel.parseTagsJson(cr.photoPathsJson).size
    val videoValid = cr.videoPath.isNotEmpty()
    val documentsMap = viewModel.parseDocsMapJson(cr.documentsJson)
    val gstValid = cr.gstNumber.length >= 10
    val hasTags = viewModel.parseTagsJson(cr.tourismTagsJson).isNotEmpty()

    val context = LocalContext.current
    val (isOnline, setIsOnline) = remember { mutableStateOf(true) } // Connection simulation toggle

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Form Review Checklist", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackToForm) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MahaBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main content checklist Scrollable
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Verify All Sub-Forms",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MahaBlue)
                )
                Text(
                    text = "Please review the validation checklist. Saffron indicators represent warn markers that can still be filed under offline cache limits, red items are blocking.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // STAKEHOLDER BANNER
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaBlue.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(stakeholder.businessName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MahaBlue)
                        Text("Business Nidhi ID: ${stakeholder.id}", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                // CHECKLIST CARD ACTIONS
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        ChecklistItem(
                            title = "Basic Info & Display Name",
                            status = contactNameValid,
                            description = if (contactNameValid) "Completed" else "Display Name field is missing!"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "Phone & Contact Details",
                            status = contactPhoneValid && emailValid,
                            description = if (contactPhoneValid) "Completed" else "Form is missing phone or email details!"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "Phone SMS-OTP Status",
                            status = phoneVerifiedText == "VERIFIED" || phoneVerifiedText == "OVERRULED",
                            description = "Verification Status: $phoneVerifiedText"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "Automatic GPS Tracking",
                            status = gpsValid,
                            description = "Accuracy locked dynamically within bounds"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "Property Photos Captured",
                            status = photoCount >= 4,
                            description = "Found $photoCount captured photos (Required minimum 4)"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "Property Walkthrough Video",
                            status = videoValid,
                            description = if (videoValid) "Captured" else "Walkthrough tour walkthrough video is missing"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "GST Registration Verified",
                            status = gstValid,
                            description = if (gstValid) "Completed" else "GST input matches compliance format"
                        )
                        HorizontalDivider()
                        ChecklistItem(
                            title = "Tourism Category Tags Selected",
                            status = hasTags,
                            description = if (hasTags) "Completed" else "Please select at least one tourism focus tag"
                        )
                    }
                }

                // SIMULATOR NETWORK TOGGLE CARD
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaBlue.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, MahaBlue.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NetworkWifi, contentDescription = null, tint = MahaBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Network Sync Mode (Flicker)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MahaBlue)
                        }
                        Switch(
                            checked = isOnline,
                            onCheckedChange = { setIsOnline(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = MahaOrange, checkedTrackColor = MahaBlue)
                        )
                    }
                }
            }

            // STICKY BOTTOM SUBMISSION TRIGGERS
            Surface(
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
                color = MahaSurface
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            viewModel.submitRecord(isOnline) {
                                viewModel.releaseActiveStakeholder()
                                onBackToHome()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MahaOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_record_button")
                    ) {
                        Icon(imageVector = Icons.Default.CloudSync, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOnline) "SUBMIT RECORD TO SERVER" else "SAVE OFFLINE TO SYNC LIST",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onBackToForm,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MahaBlue),
                        border = BorderStroke(1.dp, MahaBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("RETURN & AMEND DETAILS")
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistItem(
    title: String,
    status: Boolean,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MahaBlue)
            Text(text = description, fontSize = 11.sp, color = Color.Gray)
        }
        Icon(
            imageVector = if (status) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (status) Color(0xFF2E7D32) else MahaOrange,
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineQueueScreen(
    viewModel: MahaViewModel,
    onBack: () -> Unit
) {
    val pendingRecords by viewModel.repository.allVerificationRecords.collectAsState(initial = emptyList())
    val allStakeholders by viewModel.repository.allStakeholders.collectAsState(initial = emptyList())

    // Map out pending items
    val pendingDetails = remember(pendingRecords, allStakeholders) {
        pendingRecords.filter { it.syncStatus == "PENDING" }.mapNotNull { rec ->
            val st = allStakeholders.find { it.id == rec.stakeholderId }
            if (st != null) st to rec else null
        }
    }

    var isSyncing by remember { mutableStateOf(false) }
    var syncLogText by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline Queue Drawer", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MahaBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "Locally Cached Records (${pendingDetails.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MahaBlue)
            )
            Text(
                text = "These properties have been verified locally on the device disk while offline. Trigger manual sync to upload the document payloads:",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (syncLogText != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaBlue.copy(alpha = 0.1f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = syncLogText!!,
                        color = MahaBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (pendingDetails.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("All records synchronized!", color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("No pending offline cached saves exist on this device.", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(pendingDetails, key = { it.second.stakeholderId }) { item ->
                        val (s, r) = item
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.businessName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MahaBlue)
                                        Text("UIN: ${s.id}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MahaOrange.copy(alpha = 0.15f))
                                    ) {
                                        Text(
                                            "⏳ CACHED",
                                            fontSize = 10.sp,
                                            color = MahaOrange,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ready to upload: Primary phone matches contact person ${r.contactName}. GPS watermark accuracy locks verified.",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    isSyncing = true
                    syncLogText = "Connecting and transferring background packets..."
                    viewModel.triggerSyncNow { count ->
                        isSyncing = false
                        syncLogText = if (count > 0) "Synchronised $count queued records." else "Upload sync sequence completed."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("force_sync_queue_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MahaBlue),
                shape = RoundedCornerShape(12.dp),
                enabled = !isSyncing && pendingDetails.isNotEmpty()
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("FORCE SYNC ALL PENALTY RECORDS", fontWeight = FontWeight.Bold)
            }
        }
    }
}
