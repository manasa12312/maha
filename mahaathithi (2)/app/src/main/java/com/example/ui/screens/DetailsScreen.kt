package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TourismCategories
import com.example.data.model.TourismTags
import com.example.ui.theme.MahaBlue
import com.example.ui.theme.MahaOrange
import com.example.ui.theme.MahaSurface
import com.example.ui.viewmodel.MahaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StakeholderDetailsScreen(
    viewModel: MahaViewModel,
    onNavigateToOtp: () -> Unit,
    onNavigateToPhoto: () -> Unit,
    onNavigateToVideo: () -> Unit,
    onNavigateToDocs: () -> Unit,
    onNavigateToFacilities: () -> Unit,
    onNavigateToReview: () -> Unit,
    onBack: () -> Unit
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

    val record = r!!
    val stakeholder = s!!

    // Accordion Expansion states
    var expandedSection by remember { mutableStateOf(0) } // 0 = Reference, 1 = Basic, 2 = Contact, 3 = Address, 4 = Compliance

    // Edit states (Basic Info)
    var displayName by remember { mutableStateOf(record.contactName.ifEmpty { stakeholder.businessName }) }
    var capacityRooms by remember { mutableStateOf(record.nearbyHealthCentre) } // hack property re-use
    var starRating by remember { mutableStateOf(record.nearbyPolice) }

    // Contact states
    var contactName by remember { mutableStateOf(record.contactName) }
    var designation by remember { mutableStateOf(record.designation) }
    var contactPhone by remember { mutableStateOf(record.contactPhone) }
    var altPhone by remember { mutableStateOf(record.alternatePhone) }
    var emailAddress by remember { mutableStateOf(record.email) }

    // Address states
    var pLine1 by remember { mutableStateOf(stakeholder.address) }
    var pLine2 by remember { mutableStateOf("") }
    var pVillage by remember { mutableStateOf(stakeholder.city) }
    var pTaluk by remember { mutableStateOf("") }
    var pPIN by remember { mutableStateOf(stakeholder.pinCode) }

    // Compliance states
    var gstNumber by remember { mutableStateOf(record.gstNumber) }
    var panNumber by remember { mutableStateOf(record.panNumber) }
    var cinNumber by remember { mutableStateOf(record.cinNumber) }
    var udyamNumber by remember { mutableStateOf(record.udyamNumber) }
    var licenseNumber by remember { mutableStateOf(record.licenseNumber) }
    var licenseExpiry by remember { mutableStateOf(record.licenseExpiry) }

    // Sync edited form values to ViewModel whenever they change
    LaunchedEffect(displayName, capacityRooms, starRating) {
        viewModel.updateBasicInfo(displayName, capacityRooms, starRating)
    }
    LaunchedEffect(contactName, designation, contactPhone, altPhone, emailAddress) {
        viewModel.updateContactDetails(contactName, designation, contactPhone, altPhone, emailAddress)
    }
    LaunchedEffect(gstNumber, panNumber, cinNumber, udyamNumber, licenseNumber, licenseExpiry) {
        viewModel.updateRegistrationCompliance(gstNumber, panNumber, cinNumber, udyamNumber, licenseNumber, licenseExpiry)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verify Business", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.releaseActiveStakeholder()
                        onBack()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // LIVE GPS LOCK STATUS INDICATOR
                    val gpsLocked = gps.isLocked
                    IconButton(onClick = { viewModel.requestGpsUpdate() }) {
                        Icon(
                            imageVector = if (gpsLocked) Icons.Default.GpsFixed else Icons.Default.GpsNotFixed,
                            contentDescription = "GPS Status",
                            tint = if (gpsLocked) Color(0xFF4CAF50) else Color(0xFFFFEB3B)
                        )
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
            // MAIN SCROLLABLE FORM
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Section 0: Pre-filled Reference Code Header (READ-ONLY)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaBlue.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MahaBlue.copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("PRE-POPULATED DATABASE RECORD", fontSize = 11.sp, color = MahaBlue, fontWeight = FontWeight.Bold)
                            Text(stakeholder.id, fontSize = 11.sp, color = MahaOrange, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stakeholder.businessName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MahaBlue)
                        Text(
                            text = TourismCategories.getName(stakeholder.category) + " · Assigned Area: " + stakeholder.district,
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                // GPS Information Block (AUTO CAPTURED, READ-ONLY DETAILS DISPLAY)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = if (gps.isLocked) Color(0xFF4CAF50) else MahaOrange,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Automatic GPS Coordinates", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MahaBlue)
                            Text(
                                text = "Lat: ${String.format("%.6f", gps.latitude)}  Long: ${String.format("%.6f", gps.longitude)}  (Accuracy: ${gps.accuracy}m)",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Section 1: Basic Information Accordion Form
                AccordionPanel(
                    title = "Basic Information",
                    icon = Icons.Default.Business,
                    expanded = expandedSection == 1,
                    onToggle = { expandedSection = if (expandedSection == 1) 0 else 1 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Display / Commercial Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = capacityRooms,
                            onValueChange = { capacityRooms = it },
                            label = { Text("Capacity / Number of Rooms (Accommodation)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = starRating,
                            onValueChange = { starRating = it },
                            label = { Text("Star Rating / Grade (if applicable)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Section 2: Contact Details Accordion Form
                AccordionPanel(
                    title = "Contact Details",
                    icon = Icons.Default.ContactPhone,
                    expanded = expandedSection == 2,
                    onToggle = { expandedSection = if (expandedSection == 2) 0 else 2 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it },
                            label = { Text("Contact Person Name *") },
                            isError = contactName.isBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = designation,
                            onValueChange = { designation = it },
                            label = { Text("Designation") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it },
                            label = { Text("Primary Phone Number *") },
                            isError = contactPhone.length < 10,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = altPhone,
                            onValueChange = { altPhone = it },
                            label = { Text("Alternate Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = emailAddress,
                            onValueChange = { emailAddress = it },
                            label = { Text("Email Address *") },
                            isError = emailAddress.isBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Section 3: Address Details Accordion Form
                AccordionPanel(
                    title = "Physical Address Verification",
                    icon = Icons.Default.Place,
                    expanded = expandedSection == 3,
                    onToggle = { expandedSection = if (expandedSection == 3) 0 else 3 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pLine1,
                            onValueChange = { pLine1 = it },
                            label = { Text("Address Line 1") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = pLine2,
                            onValueChange = { pLine2 = it },
                            label = { Text("Address Line 2") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pVillage,
                                onValueChange = { pVillage = it },
                                label = { Text("Village / City") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = pTaluk,
                                onValueChange = { pTaluk = it },
                                label = { Text("Taluk") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = stakeholder.district,
                                onValueChange = {},
                                enabled = false,
                                label = { Text("District") },
                                modifier = Modifier.weight(1.2f).testTag("dist_view"),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = pPIN,
                                onValueChange = { pPIN = it },
                                label = { Text("PIN Code") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }

                // Section 4: Tourism Category Tags Selector (MANDATORY - CEO)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Sell, contentDescription = null, tint = MahaBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tourism Category Tags *", fontWeight = FontWeight.Bold, color = MahaBlue, fontSize = 14.sp)
                        }
                        Text(
                            text = "Select all applicable categories for the business (Mandatory):",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                        )
                        
                        val tagsList = TourismTags.list
                        val selectedTags = viewModel.parseTagsJson(record.tourismTagsJson)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                tagsList.take(6).forEach { tag ->
                                    TagChip(tag = tag, isSelected = selectedTags.contains(tag)) {
                                        viewModel.toggleTourismTag(tag)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                tagsList.drop(6).forEach { tag ->
                                    TagChip(tag = tag, isSelected = selectedTags.contains(tag)) {
                                        viewModel.toggleTourismTag(tag)
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 5: Registration & Compliance Accordion Form
                AccordionPanel(
                    title = "Registration & Compliance (GST/PAN)",
                    icon = Icons.Default.Security,
                    expanded = expandedSection == 5,
                    onToggle = { expandedSection = if (expandedSection == 5) 0 else 5 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = gstNumber,
                            onValueChange = { gstNumber = it },
                            label = { Text("GST Number *") },
                            modifier = Modifier.fillMaxWidth(),
                            isError = gstNumber.isBlank(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = panNumber,
                            onValueChange = { panNumber = it },
                            label = { Text("PAN Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = udyamNumber,
                            onValueChange = { udyamNumber = it },
                            label = { Text("MSME / Udyam Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = licenseNumber,
                            onValueChange = { licenseNumber = it },
                            label = { Text("Tourism Permit / License ID") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Section 6: Media and Action Checkpoints Grid
                Text(
                    text = "MANDATORY ACTION SEQUENCE",
                    fontWeight = FontWeight.Bold,
                    color = MahaBlue,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        // Action: Verify Stakeholder Phone Number
                        CheckpointItem(
                            title = "1. Stakeholder Phone Validation",
                            statusText = when (record.phoneVerified) {
                                "VERIFIED" -> "VERIFIED"
                                "OVERRULED" -> "OVERRULED"
                                else -> "REQUIRED"
                            },
                            statusColor = when (record.phoneVerified) {
                                "VERIFIED" -> Color(0xFF2E7D32)
                                "OVERRULED" -> MahaOrange
                                else -> Color.Gray
                            },
                            icon = Icons.Default.PhoneAndroid
                        ) {
                            onNavigateToOtp()
                        }
                        
                        HorizontalDivider()

                        // Action: Take Exterior and Interior Property Photos
                        val capturedCount = viewModel.parseTagsJson(record.photoPathsJson).size
                        CheckpointItem(
                            title = "2. Property Photos Capture",
                            statusText = if (capturedCount >= 4) "$capturedCount / 5 Captured" else "$capturedCount / 5 Captured (Min 4)",
                            statusColor = if (capturedCount >= 4) Color(0xFF2E7D32) else MahaOrange,
                            icon = Icons.Default.PhotoCamera
                        ) {
                            onNavigateToPhoto()
                        }

                        HorizontalDivider()

                        // Action: Walkthrough walkthrough video
                        val hasVideo = record.videoPath.isNotEmpty()
                        CheckpointItem(
                            title = "3. Short Video Walkthrough",
                            statusText = if (hasVideo) "RECORDED ✓" else "REQUIRED *",
                            statusColor = if (hasVideo) Color(0xFF2E7D32) else MahaOrange,
                            icon = Icons.Default.Videocam
                        ) {
                            onNavigateToVideo()
                        }

                        HorizontalDivider()

                        // Action: Business Certificates Upload
                        val scannedCount = viewModel.parseDocsMapJson(record.documentsJson).size
                        CheckpointItem(
                            title = "4. Scan Business Documents",
                            statusText = if (scannedCount >= 1) "$scannedCount Scan Uploaded ✓" else "PENDING *",
                            statusColor = if (scannedCount >= 1) Color(0xFF2E7D32) else MahaOrange,
                            icon = Icons.Default.DocumentScanner
                        ) {
                            onNavigateToDocs()
                        }

                        HorizontalDivider()

                        // Action: Nearby Facilities distance
                        CheckpointItem(
                            title = "5. Nearby Facilities Distance",
                            statusText = "RECORD DETAILS",
                            statusColor = MahaBlue,
                            icon = Icons.Default.LocalHospital
                        ) {
                            onNavigateToFacilities()
                        }
                    }
                }
            }

            // BOTTOM SAVE/PROCEED BAR (Sticky)
            Surface(
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
                color = MahaSurface
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.saveAsDraft {
                                viewModel.releaseActiveStakeholder()
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MahaBlue),
                        border = BorderStroke(1.dp, MahaBlue),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("save_draft_button")
                    ) {
                        Text("SAVE DRAFT")
                    }

                    Button(
                        onClick = onNavigateToReview,
                        colors = ButtonDefaults.buttonColors(containerColor = MahaOrange),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("proceed_review_button")
                    ) {
                        Text("PROCEED TO REVIEW")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// Custom reusable accordion block
@Composable
fun AccordionPanel(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = null, tint = MahaBlue, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = title, fontWeight = FontWeight.Bold, color = MahaBlue, fontSize = 14.sp)
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MahaBlue
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(14.dp))
                content()
            }
        }
    }
}

@Composable
fun TagChip(tag: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        color = if (isSelected) MahaOrange.copy(alpha = 0.15f) else Color(0xFFF1F5F9),
        shape = RoundedCornerShape(8.dp),
        border = if (isSelected) BorderStroke(1.dp, MahaOrange) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Add,
                contentDescription = null,
                tint = if (isSelected) MahaOrange else Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tag,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MahaOrange else Color.DarkGray
            )
        }
    }
}

@Composable
fun CheckpointItem(
    title: String,
    statusText: String,
    statusColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
        supportingContent = {
            Text(
                statusText,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        },
        leadingContent = { Icon(icon, contentDescription = null, tint = MahaBlue, modifier = Modifier.size(24.dp)) },
        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray) },
        modifier = Modifier.clickable { onClick() }
    )
}
