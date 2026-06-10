package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MahaBlue
import com.example.ui.theme.MahaOrange
import com.example.ui.theme.MahaSurface
import com.example.ui.viewmodel.MahaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoCaptureScreen(
    viewModel: MahaViewModel,
    onBack: () -> Unit
) {
    val record by viewModel.currentRecord.collectAsState()
    val gps by viewModel.locationState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    if (record == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MahaOrange)
        }
        return
    }

    val cr = record!!
    val capturedPhotos = viewModel.parseTagsJson(cr.photoPathsJson)

    val photoTypes = listOf(
        "Building Exterior",
        "Reception Lobby",
        "Room Area",
        "Facility Amenity",
        "Signboard Board",
        "Additional"
    )
    var selectedPhotoType by remember { mutableStateOf(photoTypes[0]) }
    var notificationMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Camera Capture (${capturedPhotos.size}/5)", color = Color.White) },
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
                .background(Color(0xFF121212)) // Dark Camera Viewfinder Theme
        ) {
            // VIEWFINDER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                // Simulated Camera preview grid overlay
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                        Box(modifier = Modifier.weight(11f), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                        Box(modifier = Modifier.weight(1f).border(0.5.dp, Color.White.copy(alpha = 0.15f)))
                    }
                }

                // GPS watermark overlay description
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "LAT: ${String.format("%.6f", gps.latitude)}  LONG: ${String.format("%.6f", gps.longitude)}  ACC: ${gps.accuracy}m",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TIMESTAMP: ${System.currentTimeMillis()} · ACTIVE TYPE: $selectedPhotoType",
                        color = MahaOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (notificationMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MahaOrange),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = notificationMessage!!,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // CONTROLS DRAWER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // PHOTO TYPE SELECTOR
                Text(
                    text = "SELECT PHOTO CATEGORY",
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(photoTypes) { type ->
                        val isSelected = selectedPhotoType == type
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MahaOrange else Color(0xFF2D2D2D)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.clickable { selectedPhotoType = type }
                        ) {
                            Text(
                                text = type,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // CAMERA TRIGGER ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(Color(0xFF2D2D2D), RoundedCornerShape(24.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }

                    // Main photo capture button trigger
                    Button(
                        onClick = {
                            // Write dummy compressed JPEG image to app files directory
                            val directory = context.getExternalFilesDir(null) ?: context.filesDir
                            val file = File(directory, "maha_photo_${System.currentTimeMillis()}_${selectedPhotoType.replace(" ", "_")}.jpg")
                            try {
                                file.writeText("Simulated camera pixel array data compressed to max 800KB size limit with GPS metadata tags.")
                                viewModel.addCapturedPhoto(file.absolutePath)
                                notificationMessage = "Saved $selectedPhotoType Photo!"
                            } catch (e: Exception) {
                                notificationMessage = "Error writing file."
                            }
                            
                            // Clear banner after delay
                            coroutineScope.launch {
                                delay(1200)
                                notificationMessage = null
                            }
                        },
                        modifier = Modifier
                            .size(76.dp)
                            .testTag("snap_camera_trigger"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(38.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .border(3.dp, Color(0xFF1E1E1E), RoundedCornerShape(25.dp))
                                .background(MahaOrange, RoundedCornerShape(25.dp))
                        )
                    }

                    // Flush Trigger/Sync Option
                    IconButton(
                        onClick = {
                            if (capturedPhotos.isNotEmpty()) {
                                val dummyFile = File(capturedPhotos.last())
                                if (dummyFile.exists()) {
                                    dummyFile.delete()
                                }
                                viewModel.removeCapturedPhoto(capturedPhotos.last())
                                notificationMessage = "Removed last photo."
                            }
                        },
                        modifier = Modifier.background(Color(0xFF2D2D2D), RoundedCornerShape(24.dp)),
                        enabled = capturedPhotos.isNotEmpty()
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                    }
                }

                // CAPTURED THUMBNAILS CAROUSEL
                if (capturedPhotos.isNotEmpty()) {
                    Text(
                        text = "CAPTURED PROPERTY PORTFOLIO (" + capturedPhotos.size + ")",
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(capturedPhotos) { path ->
                            val label = path.substringAfterLast("maha_photo_").substringAfter("_").substringBefore(".jpg").replace("_", " ")
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D)),
                                modifier = Modifier
                                    .width(90.dp)
                                    .clickable {
                                        viewModel.removeCapturedPhoto(path)
                                        notificationMessage = "Removed $label"
                                        coroutineScope.launch {
                                            delay(1000)
                                            notificationMessage = null
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        fontSize = 8.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "TAP TO DEL",
                                        fontSize = 7.sp,
                                        color = Color.LightGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "No photos captured yet. Capture minimum 4-5 photos (exterior, lobby, signboard, amenities).",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoCaptureScreen(
    viewModel: MahaViewModel,
    onBack: () -> Unit
) {
    val record by viewModel.currentRecord.collectAsState()
    val gps by viewModel.locationState.collectAsState()
    val context = LocalContext.current

    if (record == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MahaOrange)
        }
        return
    }

    val cr = record!!
    var isRecording by remember { mutableStateOf(false) }
    var recordingDurationSeconds by remember { mutableStateOf(0) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    // Pulse effects
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val recordingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recording_pulse"
    )

    // Duration timer loop
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDurationSeconds = 0
            while (isRecording && recordingDurationSeconds < 120) {
                kotlinx.coroutines.delay(1000)
                recordingDurationSeconds++
            }
            if (recordingDurationSeconds >= 120) {
                isRecording = false
                feedbackMessage = "Reached maximum 2-minute record threshold."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Walkthrough Capture", color = Color.White) },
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
                .background(Color(0xFF121212))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Information details
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Mandatory property tour video (max 2 minutes / 50MB limits). Rotate your camera to capture interior spaces and corridors slowly.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // VIEWFINDER BOX WITH RUNNING TIMER OVERLAYS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black)
                    .border(1.dp, Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isRecording) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.CenterVertically),
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Red.copy(alpha = recordingAlpha)
                            ) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "RECORDING walk ...",
                                color = Color.Red,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${recordingDurationSeconds / 60}:${String.format("%02d", recordingDurationSeconds % 60)} / 2:00",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (cr.videoPath.isNotEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.MovieFilter, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Walkthrough Video Captured ✓", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        Text(
                            cr.videoPath.substringAfterLast("/"),
                            color = Color.Gray,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Viewfinder Ready", color = Color.Gray, fontWeight = FontWeight.Medium)
                    }
                }

                // GPS Coordinate locks
                Text(
                    text = "GPS LOCK: LAT: ${String.format("%.6f", gps.latitude)} LONG: ${String.format("%.6f", gps.longitude)}",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 9.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
            }

            if (feedbackMessage != null) {
                Text(text = feedbackMessage!!, color = MahaOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // TRIGGER CONTROLS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isRecording) {
                    Button(
                        onClick = {
                            isRecording = true
                            feedbackMessage = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MahaOrange),
                        modifier = Modifier
                            .width(180.dp)
                            .height(50.dp)
                            .testTag("start_record_video_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("START RECORDING", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            isRecording = false
                            val dir = context.getExternalFilesDir(null) ?: context.filesDir
                            val file = File(dir, "maha_walkthrough_${System.currentTimeMillis()}.mp4")
                            try {
                                file.writeText("Simulated tour video compression record bytes containing auto attached latitude ${gps.latitude} GPS trackers.")
                                viewModel.setCapturedVideo(file.absolutePath)
                                feedbackMessage = "Video recorded successfully!"
                            } catch (e: Exception) {
                                feedbackMessage = "Error writing video file."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier
                            .width(180.dp)
                            .height(50.dp)
                            .testTag("stop_record_video_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("STOP & SAVE", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBack,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("BACK TO PROFILE FORM")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentUploadScreen(
    viewModel: MahaViewModel,
    onBack: () -> Unit
) {
    val record by viewModel.currentRecord.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    if (record == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MahaOrange)
        }
        return
    }

    val cr = record!!
    val scannedDocs = viewModel.parseDocsMapJson(cr.documentsJson)

    val docsOptions = listOf(
        "GST Certificate",
        "PAN Card of Business",
        "Shop Act / Business License",
        "Tourism Permit Approval",
        "MSME / Udyam Certificate",
        "Identity Proof of Owner"
    )

    var notificationText by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Certificates Scan", color = Color.White) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Compliance Verification Folder",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MahaBlue)
            )
            Text(
                text = "Provide document scans or photocopies of registration forms (Mandatory GST certificate recommended files):",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (notificationText != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = notificationText!!,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                docsOptions.forEach { docType ->
                    val isUploaded = scannedDocs.containsKey(docType)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUploaded) Color(0xFFE8F5E9) else Color.White
                        ),
                        border = BorderStroke(1.dp, if (isUploaded) Color(0xFF81C784) else Color.LightGray.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = docType,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUploaded) Color(0xFF2E7D32) else MahaBlue,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = if (isUploaded) "Uploaded ✓: ${scannedDocs[docType]!!.substringAfterLast("/")}" else "Scan Pending *",
                                    fontSize = 10.sp,
                                    color = if (isUploaded) Color(0xFF2E7D32) else Color.Gray
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isUploaded) {
                                    IconButton(
                                        onClick = {
                                            viewModel.removeScannedDocument(docType)
                                            notificationText = "Removed $docType scan."
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                    }
                                }

                                Button(
                                    onClick = {
                                        val dir = context.getExternalFilesDir(null) ?: context.filesDir
                                        val file = File(dir, "maha_doc_${docType.replace(" ", "_")}.pdf")
                                        try {
                                            file.writeText("Simulated digital document scanned array representation formatted as PDF.")
                                            viewModel.addScannedDocument(docType, file.absolutePath)
                                            notificationText = "Scanned and saved $docType!"
                                        } catch (e: Exception) {
                                            notificationText = "Scan failed."
                                        }
                                        coroutineScope.launch {
                                            delay(1200)
                                            notificationText = null
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isUploaded) Color(0xFF2E7D32) else MahaBlue
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Camera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isUploaded) "RE-SCAN" else "SCAN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = MahaOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("back_docs_button")
            ) {
                Text("DONE & BACK TO MAIN FORM", fontWeight = FontWeight.Bold)
            }
        }
    }
}
