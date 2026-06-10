package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.data.model.StakeholderEntity
import com.example.data.model.TourismCategories
import com.example.data.model.TourismTags
import com.example.ui.theme.MahaBlue
import com.example.ui.theme.MahaOrange
import com.example.ui.viewmodel.MahaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchStakeholderScreen(
    viewModel: MahaViewModel,
    onNavigateToDetails: (String) -> Unit,
    onBack: () -> Unit
) {
    val filteredStakeholders by viewModel.filteredStakeholders.collectAsState()
    val allStakeholders by viewModel.repository.allStakeholders.collectAsState(initial = emptyList())
    
    val query by viewModel.searchQuery.collectAsState()
    val pin by viewModel.searchPin.collectAsState()
    val tags by viewModel.searchTags.collectAsState()

    val dFilter by viewModel.filterDistrict.collectAsState()
    val cFilter by viewModel.filterCity.collectAsState()
    val pFilter by viewModel.filterPin.collectAsState()

    var (activeTab, setActiveTab) = remember { mutableStateOf(0) } // 0 = Filters, 1 = Hierarchy

    // Hierarchy dynamic values
    val districts = remember(allStakeholders) {
        allStakeholders.map { it.district }.distinct()
    }
    val cities = remember(allStakeholders, dFilter) {
        if (dFilter.isEmpty()) emptyList() else allStakeholders.filter { it.district == dFilter }.map { it.city }.distinct()
    }
    val pins = remember(allStakeholders, cFilter) {
        if (cFilter.isEmpty()) emptyList() else allStakeholders.filter { it.city == cFilter }.map { it.pinCode }.distinct()
    }

    var showDistrictMenu by remember { mutableStateOf(false) }
    var showCityMenu by remember { mutableStateOf(false) }
    var showPinMenu by remember { mutableStateOf(false) }
    var showTagFilterDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Stakeholder", fontWeight = FontWeight.Bold, color = Color.White) },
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
                .padding(12.dp)
        ) {
            // TAB SELECTOR
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MahaBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = MahaOrange
                    )
                }
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = {
                        setActiveTab(0)
                        // Reset hierarchy browse
                        viewModel.filterDistrict.value = ""
                        viewModel.filterCity.value = ""
                        viewModel.filterPin.value = ""
                    },
                    text = { Text("Direct Search", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = {
                        setActiveTab(1)
                        // Reset direct search filters
                        viewModel.searchQuery.value = ""
                        viewModel.searchPin.value = ""
                        viewModel.searchTags.value = emptySet()
                    },
                    text = { Text("Hierarchy Browse", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // TAB 1 content: DIRECT FILTER CONTROLS
            if (activeTab == 0) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.searchQuery.value = it },
                    label = { Text("Search by name or category") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MahaBlue) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_text_input")
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6) viewModel.searchPin.value = it },
                        label = { Text("PIN Code (6-digit)") },
                        leadingIcon = { Icon(Icons.Default.Map, contentDescription = null, tint = MahaBlue) },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("search_pin_input"),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )

                    Button(
                        onClick = { showTagFilterDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("filter_tags_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = if (tags.isNotEmpty()) MahaOrange else MahaBlue),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (tags.isNotEmpty()) "Tags (${tags.size})" else "Tags",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // TAB 2 content: HIERARCHICAL CASCADES
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Browse District → City → PIN",
                        style = MaterialTheme.typography.labelSmall.copy(color = MahaOrange, fontWeight = FontWeight.Bold)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // District Selection
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { showDistrictMenu = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = dFilter.ifEmpty { "District" },
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        fontWeight = FontWeight.Bold,
                                        color = MahaBlue
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            DropdownMenu(expanded = showDistrictMenu, onDismissRequest = { showDistrictMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("None") },
                                    onClick = {
                                        viewModel.filterDistrict.value = ""
                                        viewModel.filterCity.value = ""
                                        viewModel.filterPin.value = ""
                                        showDistrictMenu = false
                                    }
                                )
                                districts.forEach { d ->
                                    DropdownMenuItem(
                                        text = { Text(d) },
                                        onClick = {
                                            viewModel.filterDistrict.value = d
                                            viewModel.filterCity.value = ""
                                            viewModel.filterPin.value = ""
                                            showDistrictMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // City Selection
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { if (dFilter.isNotEmpty()) showCityMenu = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                enabled = dFilter.isNotEmpty()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = cFilter.ifEmpty { "City" },
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        color = MahaBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            DropdownMenu(expanded = showCityMenu, onDismissRequest = { showCityMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("None") },
                                    onClick = {
                                        viewModel.filterCity.value = ""
                                        viewModel.filterPin.value = ""
                                        showCityMenu = false
                                    }
                                )
                                cities.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c) },
                                        onClick = {
                                            viewModel.filterCity.value = c
                                            viewModel.filterPin.value = ""
                                            showCityMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // PIN code selection
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { if (cFilter.isNotEmpty()) showPinMenu = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                enabled = cFilter.isNotEmpty()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = pFilter.ifEmpty { "PIN" },
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        color = MahaBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            DropdownMenu(expanded = showPinMenu, onDismissRequest = { showPinMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("None") },
                                    onClick = {
                                        viewModel.filterPin.value = ""
                                        showPinMenu = false
                                    }
                                )
                                pins.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text(p) },
                                        onClick = {
                                            viewModel.filterPin.value = p
                                            showPinMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // RESULTS HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STAKEHOLDERS LISTING",
                    fontWeight = FontWeight.Bold,
                    color = MahaBlue,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = "${filteredStakeholders.size} Records Found",
                    fontSize = 12.sp,
                    color = MahaOrange,
                    fontWeight = FontWeight.Bold
                )
            }

            // LIST OF STAKEHOLDERS
            if (filteredStakeholders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No matching stakeholders found.", color = Color.Gray, fontWeight = FontWeight.Medium)
                        Text(
                            text = "Check assigned districts or adjust your search parameters.",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredStakeholders, key = { it.id }) { s ->
                        StakeholderCard(s) {
                            viewModel.selectStakeholderForVerification(s.id) {
                                onNavigateToDetails(s.id)
                            }
                        }
                    }
                }
            }
        }
    }

    // TAG FILTER DIALOG
    if (showTagFilterDialog) {
        AlertDialog(
            onDismissRequest = { showTagFilterDialog = false },
            title = { Text("Select Tourism Tags", fontWeight = FontWeight.Bold, color = MahaBlue) },
            text = {
                val tagsList = TourismTags.list
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(tagsList) { tag ->
                        val isSelected = tags.contains(tag)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val current = tags.toMutableSet()
                                    if (isSelected) current.remove(tag) else current.add(tag)
                                    viewModel.searchTags.value = current
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = {
                                    val current = tags.toMutableSet()
                                    if (isSelected) current.remove(tag) else current.add(tag)
                                    viewModel.searchTags.value = current
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = tag, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTagFilterDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MahaOrange)
                ) {
                    Text("APPLY FILTERS")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.searchTags.value = emptySet() }) {
                    Text("CLEAR ALL", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun StakeholderCard(s: StakeholderEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stakeholder_item_${s.id}")
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.businessName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MahaBlue
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Nidhi ID/UIN: ${s.id}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Category Code block
                Card(
                    colors = CardDefaults.cardColors(containerColor = MahaOrange.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = s.category,
                        color = MahaOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MahaOrange, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${s.city}, ${s.district} · PIN ${s.pinCode}",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge
                val (color, text) = when (s.status) {
                    "PENDING" -> Color(0xFF748496) to "PENDING"
                    "IN_PROGRESS" -> Color(0xFF1E88E5) to "IN PROGRESS"
                    "LOCKED" -> Color(0xFFD32F2F) to "LOCKED"
                    else -> Color(0xFF388E3C) to "COMPLETED"
                }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(6.dp),
                            shape = RoundedCornerShape(3.dp),
                            color = color
                        ) {}
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = text,
                            fontSize = 10.sp,
                            color = color,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Call for Verification CTA text
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ENRICH RECORD",
                        color = MahaBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MahaBlue, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
