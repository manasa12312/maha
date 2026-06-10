package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MahaBlue
import com.example.ui.theme.MahaOrange
import com.example.ui.theme.MahaSurface
import com.example.ui.viewmodel.MahaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MahaViewModel,
    onNavigateToSearch: () -> Unit,
    onNavigateToQueue: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val fullName by viewModel.fullName.collectAsState()
    val assignedDistricts by viewModel.assignedDistricts.collectAsState()
    val filteredStakeholders by viewModel.filteredStakeholders.collectAsState()
    val completedStakeholders by viewModel.completedStakeholders.collectAsState()
    val syncPending by viewModel.syncPendingCount.collectAsState()

    var isSyncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }

    // Aggregate statistics
    val totalAssigned = filteredStakeholders.size + completedStakeholders.size
    val totalCompleted = completedStakeholders.size
    val totalPending = filteredStakeholders.size

    val initials = remember(fullName) {
        if (fullName.isNotBlank()) {
            fullName.split(" ")
                .filter { it.isNotBlank() }
                .map { it.substring(0, 1).uppercase() }
                .take(2)
                .joinToString("")
        } else {
            "RK"
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Header Custom Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Avatar RK Circle
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MahaBlue, shape = androidx.compose.foundation.shape.CircleShape)
                            .border(2.dp, Color.White, shape = androidx.compose.foundation.shape.CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Column {
                        Text(
                            text = "FIELD ENUMERATOR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = fullName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MahaBlue
                        )
                    }
                }
                
                // Status Box simulation
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White, shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), shape = RoundedCornerShape(12.dp))
                        .testTag("status_indicator"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFF22C55E), shape = androidx.compose.foundation.shape.CircleShape)
                    )
                }
            }

            // District Info - Highly Rounded & Decorative Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MahaBlue),
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(MahaBlue, Color(0xFF1E3A8A))
                            )
                        )
                        .drawBehind {
                            // Absolute high-end decorative transparent white circle in top-right corner
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = 72.dp.toPx(),
                                center = Offset(size.width + 12.dp.toPx(), -12.dp.toPx())
                            )
                        }
                        .padding(20.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Badge
                        Box(
                            modifier = Modifier
                                .background(MahaOrange, shape = RoundedCornerShape(100.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "ASSIGNED",
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        
                        Text(
                            text = if (assignedDistricts.isNotEmpty()) "${assignedDistricts.joinToString(", ")} District" else "General District",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Zone 4: Haveli & Mulshi Taluka",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Sync Status Block
            if (syncPending > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MahaOrange.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MahaOrange,
                                    strokeWidth = 2.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "$syncPending records in offline queue",
                                color = Color(0xFF7C2D12),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            )
                        }
                        
                        Button(
                            onClick = {
                                isSyncing = true
                                syncMessage = "Synchronising records with MT tourism servers..."
                                viewModel.triggerSyncNow { count ->
                                    isSyncing = false
                                    syncMessage = if (count > 0) "Successfully uploaded $count pending records." else "All records are fully up to date."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            enabled = !isSyncing
                        ) {
                            Text(
                                text = "SYNC NOW",
                                fontSize = 11.sp,
                                color = MahaOrange,
                                fontWeight = FontWeight.Bold,
                                style = androidx.compose.ui.text.TextStyle(
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                )
                            )
                        }
                    }
                }
            }

            // Main Stat Cards
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "ASSIGNMENT SUMMARY",
                    fontWeight = FontWeight.Bold,
                    color = MahaBlue,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val statStyle = Modifier.weight(1f)
                    
                    Card(
                        modifier = statStyle,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Assigned", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$totalAssigned", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MahaBlue)
                        }
                    }

                    Card(
                        modifier = statStyle,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Verified", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$totalCompleted", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }
                    }

                    Card(
                        modifier = statStyle,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Pending", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$totalPending", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MahaOrange)
                        }
                    }
                }
            }

            // Sync Notification Feedback
            if (syncMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MahaBlue.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MahaBlue.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp), 
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Wifi, contentDescription = null, tint = MahaBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = syncMessage!!, fontSize = 12.sp, color = MahaBlue, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Action CTAs
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            ) {
                // Search Stakeholders (Vibrant Orange CTA, height 64dp, highly rounded 16dp)
                Button(
                    onClick = { onNavigateToSearch() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("search_stakeholders_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MahaOrange),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("🔍", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Search Stakeholders",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left button: Sync Now (styled with background white, border slate-200, text MahaBlue)
                    Button(
                        onClick = {
                            isSyncing = true
                            syncMessage = "Synchronising records with MT tourism servers..."
                            viewModel.triggerSyncNow { count ->
                                isSyncing = false
                                syncMessage = if (count > 0) "Successfully uploaded $count pending records." else "All records are fully up to date."
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("sync_now_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MahaBlue,
                            disabledContainerColor = Color.White.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        enabled = !isSyncing
                    ) {
                        Text("🔄", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    // Right button: Offline Queue (styled with bg white, border slate-200, text MahaBlue)
                    Button(
                        onClick = { onNavigateToQueue() },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("offline_queue_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MahaBlue
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    ) {
                        Text("📁", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Offline Queue", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // View My Authorisations & ID Full Width Button (MahaBlue)
                Button(
                    onClick = { onNavigateToProfile() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_settings_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MahaBlue),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(imageVector = Icons.Default.AccountBox, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("View My Authorisations & ID", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            // Helpful Tip Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, tint = MahaOrange, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Enumeration Protocol Tip",
                            fontWeight = FontWeight.Bold,
                            color = MahaBlue,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Always verify the stakeholder's primary phone number via the OTP verification service sequence on their devices directly.",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
