package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KingsmenApp(viewModel: KingsmenViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Observe DB States
    val leadsList by viewModel.leads.collectAsStateWithLifecycle()
    val propertiesList by viewModel.properties.collectAsStateWithLifecycle()
    val employeesList by viewModel.employees.collectAsStateWithLifecycle()
    val appointmentsList by viewModel.appointments.collectAsStateWithLifecycle()
    val tasksList by viewModel.tasks.collectAsStateWithLifecycle()
    val referralsList by viewModel.referrals.collectAsStateWithLifecycle()
    val suggestionsList by viewModel.suggestions.collectAsStateWithLifecycle()

    var activeClientTab by remember { mutableStateOf("Portfolio") } // Portfolio, Valuer, Schedule, News
    var activeEmployeeTab by remember { mutableStateOf("CRM") } // CRM, Leaderboard, SpecialDays, Resources

    if (!viewModel.isLoggedIn) {
        LoginSignupScreen(viewModel)
    } else {
        Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF121212),
                    titleContentColor = Color.White
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kingsmen_realty_logo_1781061443717),
                            contentDescription = "Kingsmen Realty Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0F172A))
                                .border(BorderStroke(1.5.dp, MetallicGold), RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text(
                                "KINGSMEN REALTY",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Color.White,
                                letterSpacing = 1.sp,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                "INVESTOR PORTAL",
                                fontSize = 9.sp,
                                color = MetallicGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }
                },
                actions = {
                    // Quick Role Switcher
                    var showRoleMenu by remember { mutableStateOf(false) }
                    Box {
                        Button(
                            onClick = { showRoleMenu = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1E293B),
                                contentColor = MetallicGold
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("role_selector_button")
                        ) {
                            Icon(Icons.Default.AccountCircle, "Roles", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = viewModel.currentRole,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(Icons.Default.ArrowDropDown, null)
                        }

                        DropdownMenu(
                            expanded = showRoleMenu,
                            onDismissRequest = { showRoleMenu = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Star, null, tint = RoyalBluePrimary) },
                                text = { Text("Client Portal (VIP)", fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    viewModel.switchRole("Client")
                                    showRoleMenu = false
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = RoyalBluePrimary) },
                                text = { Text("Employee Portal", fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    viewModel.switchRole("Employee")
                                    showRoleMenu = false
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Settings, null, tint = RoyalBluePrimary) },
                                text = { Text("Admin Master Key", fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    viewModel.switchRole("Admin")
                                    showRoleMenu = false
                                }
                            )
                        }
                    }
                }
            )
        },
        containerColor = Color(0xFF121212)
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Role Ticker Title Block
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalBlueDark)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusDotColor = when (viewModel.currentRole) {
                        "Client" -> MetallicGold
                        "Employee" -> Color.Green
                        else -> Color.Red
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(statusDotColor, CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Portal active: ${viewModel.currentRole.uppercase()}",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                // Urgent Flashing Message for Admins
                if (viewModel.currentRole == "Admin") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = MetallicGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "2 PENDING PAYMENTS",
                            fontSize = 10.sp,
                            color = MetallicGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.clickable {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/919999999999?text=Hello%20Kingsmen%20Realty%20Sales%20Team"))
                            context.startActivity(intent)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Phone, "WhatsApp 24/7", tint = Color.Green, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Sales Support 24/7",
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = viewModel.currentRole,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                modifier = Modifier.weight(1f)
            ) { role ->
                when (role) {
                    "Client" -> ClientPortalView(
                        viewModel = viewModel,
                        activeTab = activeClientTab,
                        onTabChange = { activeClientTab = it },
                        properties = propertiesList,
                        appointments = appointmentsList,
                        referrals = referralsList
                    )
                    "Employee" -> EmployeePortalView(
                        viewModel = viewModel,
                        activeTab = activeEmployeeTab,
                        onTabChange = { activeEmployeeTab = it },
                        leads = leadsList,
                        employees = employeesList,
                        tasks = tasksList,
                        suggestions = suggestionsList
                    )
                    "Admin" -> AdminMasterKeyView(
                        viewModel = viewModel,
                        leads = leadsList,
                        properties = propertiesList,
                        employees = employeesList,
                        appointments = appointmentsList,
                        tasks = tasksList,
                        referrals = referralsList
                    )
                }
            }
        }
    }
  }
}

// ==========================================
// CLIENT PORTAL (The 'Investor Experience')
// ==========================================
@Composable
fun ClientPortalView(
    viewModel: KingsmenViewModel,
    activeTab: String,
    onTabChange: (String) -> Unit,
    properties: List<PropertyItem>,
    appointments: List<Appointment>,
    referrals: List<ReferralReward>
) {
    val tabs = listOf("Portfolio", "AI Valuer", "Schedule & Feedback", "Market Intelligence")
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Tabs
        ScrollableTabRow(
            selectedTabIndex = tabs.indexOf(activeTab),
            containerColor = Color(0xFF0F172A),
            contentColor = MetallicGold,
            edgePadding = 16.dp
        ) {
            tabs.forEach { tab ->
                val selected = activeTab == tab
                Tab(
                    selected = selected,
                    onClick = { onTabChange(tab) },
                    selectedContentColor = MetallicGold,
                    unselectedContentColor = SoftGrey,
                    text = {
                        Text(
                            text = tab,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTab) {
                "Portfolio" -> {
                    // VIP Referral Reward Tracker Banner
                    item {
                        ClientReferralRewardTracker(viewModel, referrals)
                    }

                    // VIP Personal Asset and Commission Portfolio Dashboard
                    item {
                        ClientPortfolioStats()
                    }

                    item {
                        Text(
                            "Featured Elite Properties",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Curated, super-prime development inventories across Delhi NCR and upcoming PAN India destinations.",
                            fontSize = 12.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Properties Scroll Row or Catalog list
                    if (properties.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No properties seeded yet. Go to Admin to add.", color = SoftGrey)
                            }
                        }
                    } else {
                        items(properties) { prop ->
                            PropertyCard(prop)
                        }
                    }
                }

                "AI Valuer" -> {
                    item {
                        Text(
                            "Kingsmen AI Property Appraisal Bot",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Enter location parameters below. Our machine-learning engine will compute instant appraisals based on genuine transactions, capital indices, and location quotients in Delhi NCR.",
                            fontSize = 12.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    item {
                        val textFieldColors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = MetallicGold,
                            unfocusedLabelColor = SoftGrey,
                            cursorColor = MetallicGold
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = viewModel.aiLocation,
                                    onValueChange = { viewModel.aiLocation = it },
                                    label = { Text("Delhi NCR Location / Landmark") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = MetallicGold) },
                                    colors = textFieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("ai_location_input"),
                                    singleLine = true
                                )

                                Spacer(Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = viewModel.aiSizeSqFt,
                                        onValueChange = { viewModel.aiSizeSqFt = it },
                                        label = { Text("Size (Sq. Ft.)") },
                                        colors = textFieldColors,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("ai_size_input"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = viewModel.aiBhkType,
                                        onValueChange = { viewModel.aiBhkType = it },
                                        label = { Text("Unit BHK Configuration") },
                                        colors = textFieldColors,
                                        modifier = Modifier.weight(1f).testTag("ai_bhk_input"),
                                        singleLine = true
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = viewModel.aiAmenities,
                                    onValueChange = { viewModel.aiAmenities = it },
                                    label = { Text("Key Amenities (Pool, Club, High Security)") },
                                    colors = textFieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("ai_amenities_input")
                                )

                                Spacer(Modifier.height(16.dp))

                                Button(
                                    onClick = { viewModel.runAiValuation() },
                                    enabled = !viewModel.aiIsLoading,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MetallicGold,
                                        contentColor = Color(0xFF121212)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("run_valuation_button")
                                ) {
                                    if (viewModel.aiIsLoading) {
                                        CircularProgressIndicator(color = Color(0xFF121212), modifier = Modifier.size(24.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("AI Appraisal is calculating...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Default.Search, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Generate Data-Driven AI Valuation", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (viewModel.aiValuationResult.isNotEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A8A)),
                                border = BorderStroke(1.5.dp, MetallicGold),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "PROVISION ESTIMATED SUMMARY",
                                            color = MetallicGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            letterSpacing = 1.5.sp
                                        )
                                        Icon(Icons.Default.Info, "AI Auth", tint = MetallicGold, modifier = Modifier.size(16.dp))
                                    }

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = viewModel.aiValuationResult,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        fontFamily = FontFamily.Monospace
                                    )

                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        "*Disclaimer: Estimates generated by Kingsmen AI models are for advisory references and do not hold regulatory appraisal weight.",
                                        color = SoftGrey,
                                        fontSize = 9.sp,
                                        style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                    )
                                }
                            }
                        }
                    }
                }

                "Schedule & Feedback" -> {
                    // Appointment Schedule Section
                    item {
                        Text(
                            "VIP Architectural & Site Meetings",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Request private chauffeured site visits directly with senior developer architects.",
                            fontSize = 12.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    item {
                        AppointmentScherCard(viewModel)
                    }

                    // Preexisting appointments list
                    item {
                        Text(
                            "Current Active Appointments",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Color.White,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }

                    if (appointments.isEmpty()) {
                        item {
                            Text("No pending walkthrough appointments.", color = SoftGrey, fontSize = 12.sp)
                        }
                    } else {
                        items(appointments) { appt ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(appt.projectOfInterest, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                        Text("Developer: ${appt.builderName}", fontSize = 11.sp, color = SoftGrey)
                                        Text("Schedule: ${appt.dateTimeStr}", fontSize = 11.sp, color = MetallicGold)
                                    }
                                    val badgeBg = when (appt.status) {
                                        "Confirmed" -> Color(0xFF137333).copy(alpha = 0.2f)
                                        "Pending" -> Color(0xFFB06000).copy(alpha = 0.2f)
                                        else -> Color.DarkGray
                                    }
                                    val badgeTxt = when (appt.status) {
                                        "Confirmed" -> Color(0xFF81C784)
                                        "Pending" -> Color(0xFFFFB74D)
                                        else -> Color.LightGray
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(badgeBg)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(appt.status.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Black, color = badgeTxt)
                                    }
                                }
                            }
                        }
                    }

                    // Meeting Feedback
                    item {
                        val feedbackColors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = MetallicGold,
                            unfocusedLabelColor = SoftGrey,
                            cursorColor = MetallicGold
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Meeting Feedback Form",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Provide instant feedback on Kingsmen Broker conduct.",
                                    fontSize = 11.sp,
                                    color = SoftGrey
                                )

                                Spacer(Modifier.height(10.dp))

                                var selectedBroker by remember { mutableStateOf("Vikas Sharma") }
                                var ratingValue by remember { mutableStateOf(5.0f) }
                                var feedbackDesc by remember { mutableStateOf("") }

                                Text("Select Representative", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Vikas Sharma", "Riya Mehra", "Sanjay Singh").forEach { broker ->
                                        val mSel = selectedBroker == broker
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (mSel) MetallicGold else Color(0xFF1E293B))
                                                .clickable { selectedBroker = broker }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                broker,
                                                color = if (mSel) Color(0xFF121212) else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Broker Rating: ${ratingValue.toInt()}★", fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
                                    Slider(
                                        value = ratingValue,
                                        onValueChange = { ratingValue = it },
                                        valueRange = 1f..5f,
                                        steps = 3,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MetallicGold,
                                            activeTrackColor = MetallicGold,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                        ),
                                        modifier = Modifier.weight(2f)
                                    )
                                }

                                OutlinedTextField(
                                    value = feedbackDesc,
                                    onValueChange = { feedbackDesc = it },
                                    colors = feedbackColors,
                                    placeholder = { Text("What can we improve? E.g. pricing transparency, shuttle comfort", fontSize = 12.sp, color = SoftGrey) },
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 2
                                )

                                Spacer(Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        viewModel.submitMeetingFeedback(selectedBroker, ratingValue, feedbackDesc)
                                        feedbackDesc = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Submit Appraisal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                if (viewModel.ratingSubmittedFeedback.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        viewModel.ratingSubmittedFeedback,
                                        color = Color(0xFF81C784),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                "Market Intelligence" -> {
                    item {
                        Text(
                            "Live Delhi NCR Infrastructure Updates",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Keep track of key structural shifts, Metro connectivity alignments, and land acquisition index values.",
                            fontSize = 12.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Hand-crafted properties news update
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "NH-148A Extension Approved near Golf Course road",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Haryana government announces ₹480 Cr expansion connecting Sector 54 to Gurugram-Faridabad bypass road. Expected toll appreciation will enhance commercial property capitalization rates nearby by +4.8% by Q4 2026.",
                                    fontSize = 11.sp,
                                    color = SoftGrey,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MetallicGold.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Gurugram Index", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MetallicGold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF1E3A8A).copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("High Growth", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Dwarka Expressway Signature High-Yield Corridor",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Delhi-Haryana border registry reports transaction counts are up +24% YoY. Premium builders now bidding for luxury parcels near Sector 109 with floor-area ratios showing rapid development values.",
                                    fontSize = 11.sp,
                                    color = SoftGrey,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MetallicGold.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Dwarka Expressway", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MetallicGold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF1E3A8A).copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Infrastructure", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                                    }
                                }
                            }
                        }
                    }

                    // Social Media Channels Integration
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Kingsmen Premium Social Channels",
                                    color = MetallicGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "Watch walkthrough cinematic videos, premium Instagram stories, and real estate insights.",
                                    color = SoftGrey,
                                    fontSize = 11.sp
                                )

                                Spacer(Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Button(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/kingsmenrealty"))
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.weight(1f).padding(end = 4.dp)
                                    ) {
                                        Text("YouTube", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/kingsmenrealty"))
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                                    ) {
                                        Text("Instagram", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://facebook.com/kingsmenrealty"))
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                                    ) {
                                        Text("Facebook", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Client Portal Sub-Components
@Composable
fun ClientReferralRewardTracker(viewModel: KingsmenViewModel, referrals: List<ReferralReward>) {
    var refereeName by remember { mutableStateOf("") }
    var refereePhone by remember { mutableStateOf("") }
    var refereeMail by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, MetallicGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "KINGSMEN ARCH REWARD TRACKER",
                    color = MetallicGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "VIP STATUS",
                    color = Color.Green,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Invite VIP Referrals",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                "Earn a 1.0% to 1.5% referral cash dividend payout of the closed booking transaction value. Track live validation below.",
                color = SoftGrey,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )

            Spacer(Modifier.height(14.dp))

            // Progress bar toward next bonus milestone
            val closedReferrals = referrals.filter { it.status == "Booking Confirmed" }
            val rewardProgress = when (closedReferrals.size) {
                0 -> 0.35f
                1 -> 0.7f
                else -> 1.0f
            }
            val milestoneText = when (closedReferrals.size) {
                0 -> "0/1 Closed Referrals"
                1 -> "1/2 Closed Referrals"
                else -> "VIP Elite Active!"
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Milestone Index Progress", color = Color.White, fontSize = 10.sp)
                Text(milestoneText, color = MetallicGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(rewardProgress)
                        .clip(CircleShape)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(Color(0xFF1E3A8A), MetallicGold)
                            )
                        )
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { showForm = !showForm },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(if (showForm) Icons.Default.Close else Icons.Default.Add, null)
                Spacer(Modifier.width(4.dp))
                Text(if (showForm) "Cancel Referral" else "Refer New Partner", fontWeight = FontWeight.Bold)
            }

            if (showForm) {
                Spacer(Modifier.height(12.dp))
                val trackerFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedLabelColor = MetallicGold,
                    unfocusedLabelColor = SoftGrey,
                    cursorColor = MetallicGold
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text("New Referral Profile", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    OutlinedTextField(
                        value = refereeName,
                        onValueChange = { refereeName = it },
                        label = { Text("Client Full Name") },
                        colors = trackerFieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("refer_name_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = refereePhone,
                        onValueChange = { refereePhone = it },
                        label = { Text("Contact Number (WhatsApp enabled)") },
                        colors = trackerFieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("refer_phone_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = refereeMail,
                        onValueChange = { refereeMail = it },
                        label = { Text("Email (Client ID reference)") },
                        colors = trackerFieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("refer_email_input"),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (refereeName.isNotBlank() && refereePhone.isNotBlank()) {
                                viewModel.enrollReferral(refereeName, refereePhone, refereeMail)
                                refereeName = ""
                                refereePhone = ""
                                refereeMail = ""
                                showForm = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("refer_submit_button")
                    ) {
                        Text("Add Referral to Queue", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tracker list
            if (referrals.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Your Referral Pipeline status:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    referrals.take(3).forEach { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WarmSlate, RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(r.refereeName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Dividend Rate: ${r.expectedRewardRatePercent}%", color = SoftGrey, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (r.status.contains("Confirm")) Color(0xFF1B5E20) else Color(0xFFE65100))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(r.status.uppercase(), fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Text("Payout: ${r.rewardPayoutStatus}", color = SoftGrey, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PropertyCard(prop: PropertyItem) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1E3A8A), Color(0xFF020617))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        prop.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Text("Location Premium: ${prop.location}", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }

                if (prop.isFeatured) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MetallicGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("FEATURED INTEL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF121212))
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("DEVELOPER", fontSize = 9.sp, color = SoftGrey, fontWeight = FontWeight.Bold)
                        Text(prop.developer, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("ESTIMATED PRICE", fontSize = 9.sp, color = SoftGrey, fontWeight = FontWeight.Bold)
                        Text(prop.price, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MetallicGold)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Configuration: ${prop.bhk}", fontSize = 12.sp, color = SoftGrey)
                    Text("Size: ${prop.sizeSqFt} Sq.Ft.", fontSize = 12.sp, color = SoftGrey)
                    Text(prop.trendChange, fontSize = 12.sp, color = Color(0xFF81C784), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AppointmentScherCard(viewModel: KingsmenViewModel) {
    var specBuilder by remember { mutableStateOf("DLF Developers Ltd.") }
    var specProj by remember { mutableStateOf("") }
    var dateSelect by remember { mutableStateOf("June 18, 2026 - 3:00 PM") }
    var successNotif by remember { mutableStateOf("") }

    val appointmentFormColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = MetallicGold,
        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
        focusedLabelColor = MetallicGold,
        unfocusedLabelColor = SoftGrey,
        cursorColor = MetallicGold
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Request Site Inspection Walkthrough", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))

            Text("Select Target Builder Partnership", fontSize = 11.sp, color = SoftGrey)
            Row(modifier = Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DLF Ltd.", "Godrej Group", "Sobha Ltd.").forEach { b ->
                    val isSel = specBuilder.contains(b.take(5))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) MetallicGold else Color(0xFF1E293B))
                            .clickable { specBuilder = b }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(b, color = if (isSel) Color(0xFF121212) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            OutlinedTextField(
                value = specProj,
                onValueChange = { specProj = it },
                placeholder = { Text("E.g. Sector-42 Show flat Towers", fontSize = 12.sp, color = SoftGrey) },
                label = { Text("Project of Interest") },
                colors = appointmentFormColors,
                modifier = Modifier.fillMaxWidth().testTag("appt_project_input"),
                singleLine = true
            )

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = dateSelect,
                onValueChange = { dateSelect = it },
                label = { Text("Requested Inspection Date & Time") },
                colors = appointmentFormColors,
                modifier = Modifier.fillMaxWidth().testTag("appt_date_input"),
                singleLine = true
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (specProj.isNotBlank()) {
                        viewModel.addAppointment("Active VIP Client", specBuilder, specProj, dateSelect)
                        successNotif = "walkthrough successfully submitted with $specBuilder!"
                        specProj = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("appt_submit_button")
            ) {
                Text("Schedule With Builder", fontWeight = FontWeight.Bold)
            }

            if (successNotif.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(successNotif, color = Color(0xFF81C784), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}


// ==========================================
// EMPLOYEE PORTAL (The Productivity Suite)
// ==========================================
@Composable
fun EmployeePortalView(
    viewModel: KingsmenViewModel,
    activeTab: String,
    onTabChange: (String) -> Unit,
    leads: List<Lead>,
    employees: List<Employee>,
    tasks: List<TaskItem>,
    suggestions: List<Suggestion>
) {
    val tabs = listOf("CRM", "Leaderboard", "Special Days & Promos", "Resources")
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        ScrollableTabRow(
            selectedTabIndex = tabs.indexOf(activeTab),
            containerColor = Color(0xFF0F172A),
            contentColor = MetallicGold,
            edgePadding = 16.dp
        ) {
            tabs.forEach { tab ->
                val selected = activeTab == tab
                Tab(
                    selected = selected,
                    onClick = { onTabChange(tab) },
                    selectedContentColor = MetallicGold,
                    unselectedContentColor = SoftGrey,
                    text = {
                        Text(
                            text = tab,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        // Quick Roster Status header
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TEAM BROKER WORKSTATION", color = MetallicGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text("Vikas Sharma (Senior Sales Partner)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                // Attendance Switch in App
                var attState by remember { mutableStateOf("Present") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Duty: ", color = SoftGrey, fontSize = 11.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (attState == "Present") Color(0xFF137333).copy(alpha = 0.2f) else Color(0xFFC5221F).copy(alpha = 0.2f))
                            .clickable {
                                attState = if (attState == "Present") "On Leave" else "Present"
                                viewModel.updateEmployeeAttendance(1, attState)
                                Toast.makeText(context, "Attendance set: $attState", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = attState.uppercase(),
                            color = if (attState == "Present") Color(0xFF81C784) else Color(0xFFE57373),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTab) {
                "CRM" -> {
                    // Employee Target and Active Interactive Tasks checklist
                    item {
                        EmployeeTargetAndTasksCard(viewModel, tasks)
                    }

                    item {
                        Text(
                            "CRM Lead Pipeline",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Relocate leads, advance transaction logs, and view budget bounds directly.",
                            fontSize = 11.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    if (leads.isEmpty()) {
                        item {
                            Text("No leads currently registered.", color = SoftGrey)
                        }
                    } else {
                        items(leads) { lead ->
                            CRMLeadCard(lead, employees, viewModel)
                        }
                    }
                }

                "Leaderboard" -> {
                    item {
                        Text(
                            "Delhi NCR Core Performance Leaderboard",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Weekly / Monthly broker closures showing transparent commission allocation metrics.",
                            fontSize = 11.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Leaderboard Listing
                    items(employees) { emp ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1E293B)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            emp.name.take(1),
                                            color = MetallicGold,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }

                                    Spacer(Modifier.width(10.dp))

                                    Column {
                                        Text(emp.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                        Text("Department: ${emp.department} · Duty: ${emp.attendanceStatus}", fontSize = 11.sp, color = SoftGrey)
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("₹${emp.commissionsEarned / 100_000} Lakhs Earned", fontWeight = FontWeight.Bold, color = Color(0xFF81C784), fontSize = 13.sp)
                                    Text("${emp.closedDealsCount} Closed sales", fontSize = 11.sp, color = SoftGrey)
                                }
                            }
                        }
                    }

                    // In-app commission estimator
                    item {
                        CommissionEstimatorCard()
                    }
                }

                "Special Days & Promos" -> {
                    item {
                        Text(
                            "CRM 'Special Days' Automated Notifications",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Prebuilt WhatsApp alerts. Generate highly tailored messaging block copies with one click to nurture high-intent investors.",
                            fontSize = 11.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    item {
                        SpecialDaysPanel(viewModel)
                    }
                }

                "Resources" -> {
                    item {
                        Text(
                            "Kingsmen Internal Training Library",
                            fontWeight = FontWeight.Bold,
                            color = RoyalBluePrimary,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Internal videos to master pitch deck structures, regional land maps, and buyer tax rules.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // 3 video cards
                    item {
                        TrainingVideoCard("Pitching The Camellias Luxury Tower Concept", "Duration: 12 mins · Vikas Sharma", "https://youtube.com/kingsmenrealty")
                    }
                    item {
                        TrainingVideoCard("Understanding Sector 150 Capitalization Indexes", "Duration: 18 mins · Riya Mehra", "https://youtube.com/kingsmenrealty")
                    }
                    item {
                        TrainingVideoCard("Lutyens Delhi Heritage Heritage Pitch Decks", "Duration: 22 mins · Arjun Kapoor", "https://youtube.com/kingsmenrealty")
                    }

                    // Broker Suggestion Box
                    item {
                        Text(
                            "Broker Suggestion Box (Direct HR)",
                            fontWeight = FontWeight.Bold,
                            color = RoyalBluePrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }

                    item {
                        SuggestionBoxForm(viewModel)
                    }
                }
            }
        }
    }
}

// CRM Lead Card
@Composable
fun CRMLeadCard(lead: Lead, employees: List<Employee>, viewModel: KingsmenViewModel) {
    var showAssignMenu by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(lead.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    Text("Location Preference: ${lead.location}", fontSize = 11.sp, color = SoftGrey)
                }

                val statColor = when (lead.status) {
                    "Booking Closed" -> Color(0xFF81C784)
                    "Site Visit Scheduled" -> Color(0xFF64B5F6)
                    else -> Color(0xFFFFB74D)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(lead.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statColor)
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Budget Bounds: ${lead.budget}", fontSize = 12.sp, color = SoftGrey)
                Text("Phone: ${lead.phone}", fontSize = 12.sp, color = SoftGrey)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.05f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val brokerName = employees.find { it.id == lead.assignedEmployeeId }?.name ?: "Unassigned"
                Text("Assigned Member: $brokerName", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MetallicGold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Fast swap state dropdown
                    var showStateMenu by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { showStateMenu = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color(0xFF1E293B)
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Change Status", fontSize = 10.sp)
                            Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(12.dp))
                        }
                        DropdownMenu(expanded = showStateMenu, onDismissRequest = { showStateMenu = false }) {
                            listOf("New Lead", "In Discussion", "Site Visit Scheduled", "Booking Closed").forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st, fontSize = 11.sp) },
                                    onClick = {
                                        viewModel.changeLeadStatus(lead, st)
                                        showStateMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Relocate to teammate menu
                    Box {
                        Button(
                            onClick = { showAssignMenu = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212))
                        ) {
                            Text("Reassign Partner", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(12.dp))
                        }
                        DropdownMenu(expanded = showAssignMenu, onDismissRequest = { showAssignMenu = false }) {
                            employees.forEach { emp ->
                                DropdownMenuItem(
                                    text = { Text(emp.name, fontSize = 11.sp) },
                                    onClick = {
                                        viewModel.relocateLead(lead, emp.id)
                                        showAssignMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommissionEstimatorCard() {
    var estimateProj by remember { mutableStateOf("DLF Camellias") }
    var sellPriceAmt by remember { mutableStateOf("12.0") } // INR Crore

    val rate = when {
        estimateProj.contains("DLF") -> 0.02 // 2.0%
        estimateProj.contains("Godrej") -> 0.015 // 1.5%
        estimateProj.contains("Waterfall") -> 0.025 // 2.5%
        else -> 0.02
    }

    val priceCr = sellPriceAmt.toDoubleOrNull() ?: 0.0
    val totalComm = priceCr * 10_000_000 * rate
    val formattedCommLakh = totalComm / 100_000

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Kingsmen Yield Estimator Engine", color = MetallicGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Simulate payout values on target transactions instantly.", color = Color.White, fontSize = 11.sp)

            Spacer(Modifier.height(10.dp))

            Text("Project Premium Target tier", color = SoftGrey, fontSize = 11.sp)
            Row(modifier = Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DLF Camellias (2.0%)", "Godrej Woods (1.5%)", "Waterfall (2.5%)").forEach { p ->
                    val isSel = estimateProj.contains(p.split(" ")[0])
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) MetallicGold else Color(0xFF1E293B))
                            .clickable { estimateProj = p }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(p, color = if (isSel) Color(0xFF121212) else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = sellPriceAmt,
                onValueChange = { sellPriceAmt = it },
                label = { Text("Deal Value Amount (₹ Crore)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedLabelColor = MetallicGold,
                    unfocusedLabelColor = SoftGrey,
                    cursorColor = MetallicGold
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E3A8A), RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Projected Payout Yield", color = Color.White, fontSize = 11.sp)
                Text(
                    "₹${String.format("%.2f", formattedCommLakh)} Lakhs",
                    color = MetallicGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Special Days panel
@Composable
fun SpecialDaysPanel(viewModel: KingsmenViewModel) {
    val context = LocalContext.current
    val clients = listOf(
        Triple("Rajesh Gupta", "Birthday", "Lutyens Regency Mansion"),
        Triple("Manish Bhatia", "Booking Anniversary", "Godrej Woods Noida"),
        Triple("Anjali Dev", "Booking Anniversary", "Waterfall Suites Sector 36")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        clients.forEach { c ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(c.first, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            Text("Occasion: ${c.second} 📅", fontSize = 11.sp, color = MetallicGold, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                val generatedDraft = viewModel.generateSpecialDayMessage(c.first, c.second, c.third)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Kingsmen Greeting", generatedDraft)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Draft greeting copied to clipboard!", Toast.LENGTH_SHORT).show()

                                // Open Whatsapp Intent
                                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=${Uri.encode(generatedDraft)}"))
                                context.startActivity(waIntent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.Share, "WhatsApp", modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("One-Click Send", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = viewModel.generateSpecialDayMessage(c.first, c.second, c.third),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingVideoCard(title: String, author: String, url: String) {
    val context = LocalContext.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlayArrow, "Video", tint = MetallicGold)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(author, fontSize = 11.sp, color = SoftGrey)
                }
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White,
                    containerColor = Color(0xFF1E293B)
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(32.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("Watch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Suggestion Box form
@Composable
fun SuggestionBoxForm(viewModel: KingsmenViewModel) {
    var suggestionStr by remember { mutableStateOf("") }
    var checkAnonymous by remember { mutableStateOf(true) }
    var sentConfirm by remember { mutableStateOf(false) }

    val suggestionColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = MetallicGold,
        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
        focusedLabelColor = MetallicGold,
        unfocusedLabelColor = SoftGrey,
        cursorColor = MetallicGold
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            OutlinedTextField(
                value = suggestionStr,
                onValueChange = { suggestionStr = it },
                placeholder = { Text("E.g., Require central database for Noida rate fluctuations", fontSize = 11.sp, color = SoftGrey) },
                colors = suggestionColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = checkAnonymous, 
                        onCheckedChange = { checkAnonymous = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MetallicGold,
                            uncheckedColor = SoftGrey,
                            checkmarkColor = Color(0xFF121212)
                        )
                    )
                    Text("Submit Anonymously", fontSize = 11.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        if (suggestionStr.isNotBlank()) {
                            viewModel.submitSuggestion(suggestionStr, checkAnonymous)
                            suggestionStr = ""
                            sentConfirm = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Submit Suggestion", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (sentConfirm) {
                Spacer(Modifier.height(6.dp))
                Text("Suggestion logged into corporate database successfully!", color = Color(0xFF81C784), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}


// ==========================================
// ADMIN 'MASTER KEY' DASHBOARD
// ==========================================
@Composable
fun AdminMasterKeyView(
    viewModel: KingsmenViewModel,
    leads: List<Lead>,
    properties: List<PropertyItem>,
    employees: List<Employee>,
    appointments: List<Appointment>,
    tasks: List<TaskItem>,
    referrals: List<ReferralReward>
) {
    var adminActiveTab by remember { mutableStateOf("Executive Analytics") } // Executive Analytics, CRM Manager, Inventory manager, Partner roster

    val subTabs = listOf("Executive Analytics", "CRM Manager", "Roster & Ranks", "Task Force")

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        ScrollableTabRow(
            selectedTabIndex = subTabs.indexOf(adminActiveTab),
            containerColor = Color(0xFF0F172A),
            contentColor = MetallicGold,
            edgePadding = 16.dp
        ) {
            subTabs.forEach { tab ->
                val selected = adminActiveTab == tab
                Tab(
                    selected = selected,
                    onClick = { adminActiveTab = tab },
                    selectedContentColor = MetallicGold,
                    unselectedContentColor = SoftGrey,
                    text = {
                        Text(
                            text = tab,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (adminActiveTab) {
                "Executive Analytics" -> {
                    item {
                        Text(
                            "Kingsmen Command Executive Dashboard",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            "Secure central financial summaries and transactional pipelines across Indian territory.",
                            fontSize = 11.sp,
                            color = SoftGrey,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    item {
                        AdminAnalyticsGrid(leads, properties, employees, appointments)
                    }

                    // Flashing Urgent Command Alerts
                    item {
                        Text("Active System Alert Warnings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, "Payments Pending", tint = Color(0xFFF59E0B))
                                    Spacer(Modifier.width(8.dp))
                                    Text("PAID ESCROW COMPLIANCE ALERT", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color(0xFFF59E0B))
                                }
                                Text(
                                    "Pending verification of ₹1.5 Cr deposit for Rajesh Gupta (Assigned Vikas Sharma) in DLF Towers. Resolve within 24 hours.",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.5.dp, Color(0xFFEF4444)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, "Leaves Priority", tint = Color(0xFFEF4444))
                                    Spacer(Modifier.width(8.dp))
                                    Text("BROKER ABSENCE EMERGENCY", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color(0xFFEF4444))
                                }
                                Text(
                                    "Senior Member Sneha Iyer set status to 'On Leave' (Emergency Medical Duty). 3 core leads relocated to Vikas Sharma automatically.",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                "CRM Manager" -> {
                    // Admin Lead CRUD and creation form
                    item {
                        CRMManagerForm(employees, viewModel)
                    }

                    item {
                        Text("Existing Database Leads (CRUD Actions)", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    }

                    items(leads) { lead ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(lead.name, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("Phone: ${lead.phone}", fontSize = 11.sp, color = SoftGrey)
                                    Text("Location: ${lead.location} | Budget: ${lead.budget}", fontSize = 11.sp, color = SoftGrey)
                                }

                                IconButton(
                                    onClick = { viewModel.deleteLead(lead) },
                                    modifier = Modifier.testTag("delete_lead_icon")
                                ) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }

                "Roster & Ranks" -> {
                    // Admin Employee CRUD and roster form
                    item {
                        RosterManagerForm(viewModel)
                    }

                    item {
                        Text("Active Employee Roster (CRUD Actions)", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    }

                    items(employees) { emp ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(emp.name, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("Email: ${emp.email} | Dept: ${emp.department}", fontSize = 11.sp, color = SoftGrey)
                                    Text("Duty Status: ${emp.attendanceStatus}", fontSize = 11.sp, color = MetallicGold, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = { viewModel.deleteEmployee(emp) },
                                    modifier = Modifier.testTag("delete_employee_icon")
                                ) {
                                    Icon(Icons.Default.Delete, "Remove", tint = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }

                "Task Force" -> {
                    item {
                        TaskManagerForm(employees, viewModel)
                    }

                    item {
                        Text("Active Corporate Tasks", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    }

                    items(tasks) { task ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                    Text(task.description, fontSize = 11.sp, color = SoftGrey)
                                    Text("Due: ${task.dueDate} · Priority: ${task.priority}", fontSize = 11.sp, color = MetallicGold)
                                }

                                Row {
                                    IconButton(onClick = { viewModel.toggleTaskCompletion(task) }) {
                                        Icon(
                                            if (task.isCompleted) Icons.Default.Check else Icons.Default.Done,
                                            contentDescription = "Complete",
                                            tint = if (task.isCompleted) Color(0xFF81C784) else SoftGrey
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteTask(task) },
                                        modifier = Modifier.testTag("delete_task_icon")
                                    ) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFEF4444))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAnalyticsGrid(
    leads: List<Lead>,
    properties: List<PropertyItem>,
    employees: List<Employee>,
    appointments: List<Appointment>
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KPIPremiumCard("TOTAL PIPELINE", "${leads.size} Active Leads", "Delhi NCR", Modifier.weight(1f))
            KPIPremiumCard("PORTFOLIO VALUE", "₹217.9 Cr", "Avg Yield +9.4%", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            KPIPremiumCard("WALKTHROUGHS", "${appointments.size} Scheduled", "DLF & Godrej", Modifier.weight(1f))
            KPIPremiumCard("COMMISIONS", "₹25.5 Lakhs", "Payouts Cleared", Modifier.weight(1f))
        }
    }
}

@Composable
fun KPIPremiumCard(title: String, score: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontSize = 9.sp, color = SoftGrey, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text(score, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.sp, color = Color(0xFF81C784), fontWeight = FontWeight.SemiBold)
        }
    }
}

// CRM Admin form
@Composable
fun CRMManagerForm(employees: List<Employee>, viewModel: KingsmenViewModel) {
    var brandName by remember { mutableStateOf("") }
    var brandPhone by remember { mutableStateOf("") }
    var brandEmail by remember { mutableStateOf("") }
    var brandLoc by remember { mutableStateOf("DLF Camellias, Gurgaon") }
    var brandBudget by remember { mutableStateOf("₹5.0 Cr") }
    var selBrokerId by remember { mutableStateOf(1) }
    var successConfirm by remember { mutableStateOf("") }

    val adminFormFieldsColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = MetallicGold,
        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
        focusedLabelColor = MetallicGold,
        unfocusedLabelColor = SoftGrey,
        cursorColor = MetallicGold
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.5.dp, MetallicGold),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Register New Lead (Admin Master Access)", fontWeight = FontWeight.Bold, color = MetallicGold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Lead Contact Name") },
                colors = adminFormFieldsColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("crm_name_input"),
                singleLine = true
            )

            Spacer(Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = brandPhone,
                    onValueChange = { brandPhone = it },
                    label = { Text("Phone Number") },
                    colors = adminFormFieldsColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("crm_phone_input"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = brandEmail,
                    onValueChange = { brandEmail = it },
                    label = { Text("Email Address") },
                    colors = adminFormFieldsColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("crm_email_input"),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = brandLoc,
                onValueChange = { brandLoc = it },
                label = { Text("Location Preference") },
                colors = adminFormFieldsColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = brandBudget,
                    onValueChange = { brandBudget = it },
                    label = { Text("Budget Cap") },
                    colors = adminFormFieldsColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                // Select employee dropdown simple placeholder
                OutlinedTextField(
                    value = if (selBrokerId == 1) "Vikas Sharma" else "Riya Mehra",
                    onValueChange = { },
                    label = { Text("Representative Placement") },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.White,
                        disabledBorderColor = Color.White.copy(alpha = 0.15f),
                        disabledLabelColor = SoftGrey
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).clickable {
                        selBrokerId = if (selBrokerId == 1) 2 else 1
                    }
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = {
                    if (brandName.isNotBlank() && brandPhone.isNotBlank()) {
                        viewModel.addLead(brandName, brandPhone, brandEmail, brandLoc, brandBudget, selBrokerId)
                        successConfirm = "Successfully enrolled Lead $brandName!"
                        brandName = ""
                        brandPhone = ""
                        brandEmail = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("crm_submit_button")
            ) {
                Text("Insert Record Into DBMS", fontWeight = FontWeight.Bold)
            }

            if (successConfirm.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(successConfirm, color = Color(0xFF81C784), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

// Roster Manager form
@Composable
fun RosterManagerForm(viewModel: KingsmenViewModel) {
    var empName by remember { mutableStateOf("") }
    var empEmail by remember { mutableStateOf("") }
    var empDept by remember { mutableStateOf("Sales") }
    var addConfirm by remember { mutableStateOf("") }

    val adminFormFieldsColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = MetallicGold,
        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
        focusedLabelColor = MetallicGold,
        unfocusedLabelColor = SoftGrey,
        cursorColor = MetallicGold
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.5.dp, MetallicGold),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Provision New Employee Account", fontWeight = FontWeight.Bold, color = MetallicGold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = empName,
                onValueChange = { empName = it },
                label = { Text("Employee Full Name") },
                colors = adminFormFieldsColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("emp_name_input"),
                singleLine = true
            )

            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = empEmail,
                onValueChange = { empEmail = it },
                label = { Text("Corporate Email Address") },
                colors = adminFormFieldsColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("emp_email_input"),
                singleLine = true
            )

            Text("Select Department Assignment", fontSize = 11.sp, color = SoftGrey, modifier = Modifier.padding(top = 8.dp))
            Row(modifier = Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Sales", "Finance", "HR", "Media").forEach { dept ->
                    val isSel = empDept == dept
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) MetallicGold else Color(0xFF1E293B))
                            .clickable { empDept = dept }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(dept, color = if (isSel) Color(0xFF121212) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (empName.isNotBlank() && empEmail.isNotBlank()) {
                        viewModel.addEmployee(empName, empEmail, empDept)
                        addConfirm = "Broker Account $empName successfully provisioned!"
                        empName = ""
                        empEmail = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("emp_submit_button")
            ) {
                Text("Generate Corporate Credentials", fontWeight = FontWeight.Bold)
            }

            if (addConfirm.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(addConfirm, color = Color(0xFF81C784), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

// Task Manager form
@Composable
fun TaskManagerForm(employees: List<Employee>, viewModel: KingsmenViewModel) {
    var taskTitle by remember { mutableStateOf("") }
    var taskDesc by remember { mutableStateOf("") }
    var empIdTarget by remember { mutableStateOf(1) }
    var prioritySet by remember { mutableStateOf("High") }
    var dateSet by remember { mutableStateOf("Today, 6:00 PM") }
    var taskSentConfirm by remember { mutableStateOf("") }

    val adminFormFieldsColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = MetallicGold,
        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
        focusedLabelColor = MetallicGold,
        unfocusedLabelColor = SoftGrey,
        cursorColor = MetallicGold
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.5.dp, MetallicGold),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Issue Core Mission Task (Roster Dispatch)", fontWeight = FontWeight.Bold, color = MetallicGold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                label = { Text("Task Core Header") },
                colors = adminFormFieldsColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
                singleLine = true
            )

            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = taskDesc,
                onValueChange = { taskDesc = it },
                label = { Text("Mission Description & Notes") },
                colors = adminFormFieldsColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("task_desc_input")
            )

            Text("Priority Security Level", fontSize = 11.sp, color = SoftGrey, modifier = Modifier.padding(top = 8.dp))
            Row(modifier = Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("High", "Medium", "Low").forEach { p ->
                    val isSel = prioritySet == p
                    val activeColor = when (p) {
                        "High" -> Color(0xFFEF4444)
                        "Medium" -> Color(0xFFF59E0B)
                        else -> Color(0xFF10B981)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) activeColor else Color(0xFF1E293B))
                            .clickable { prioritySet = p }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(p, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = {
                    if (taskTitle.isNotBlank()) {
                        viewModel.addTask(taskTitle, taskDesc, empIdTarget, prioritySet, dateSet)
                        taskSentConfirm = "Core Task successfully dispatched to active employee queue!"
                        taskTitle = ""
                        taskDesc = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("task_submit_button")
            ) {
                Text("Dispatch Command", fontWeight = FontWeight.Bold)
            }

            if (taskSentConfirm.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(taskSentConfirm, color = Color(0xFF81C784), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

// ==========================================
// LUXURY AUTH SYSTEM (SignIn, SignUp & OTP)
// ==========================================
@Composable
fun LoginSignupScreen(viewModel: KingsmenViewModel) {
    var isSignInTab by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var useOtpLogin by remember { mutableStateOf(false) }
    
    // OTP flow state
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpDigit1 by remember { mutableStateOf("") }
    var otpDigit2 by remember { mutableStateOf("") }
    var otpDigit3 by remember { mutableStateOf("") }
    var otpDigit4 by remember { mutableStateOf("") }
    var countdownSeconds by remember { mutableStateOf(59) }
    
    // Forgot Password Flow state
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmailAddress by remember { mutableStateOf("") }
    
    // Notifications & Errors
    var feedBackMessage by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Resend OTP Countdown simulation
    LaunchedEffect(showOtpDialog) {
        if (showOtpDialog) {
            countdownSeconds = 59
            while (countdownSeconds > 0) {
                kotlinx.coroutines.delay(1000)
                countdownSeconds--
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF020617))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative glowing halo in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MetallicGold.copy(alpha = 0.04f),
                radius = 350.dp.toPx(),
                center = Offset(size.width / 2f, size.height / 3f)
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.9f)),
            border = BorderStroke(1.5.dp, MetallicGold.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Luxury Brand Logo Header
                Image(
                    painter = painterResource(id = R.drawable.img_kingsmen_realty_logo_1781061443717),
                    contentDescription = "Kingsmen Brand Logo",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF020617))
                        .border(BorderStroke(1.5.dp, MetallicGold), RoundedCornerShape(18.dp))
                )
                
                Spacer(Modifier.height(14.dp))
                
                Text(
                    "KINGSMEN REALTY",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.White,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    "PREMIUM ELITE INVESTMENT SUITE",
                    fontSize = 9.sp,
                    color = MetallicGold,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.height(24.dp))

                // Custom Segmented Tap Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSignInTab) MetallicGold else Color.Transparent)
                            .clickable { isSignInTab = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "SIGN IN",
                            color = if (isSignInTab) Color(0xFF121212) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isSignInTab) MetallicGold else Color.Transparent)
                            .clickable { isSignInTab = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "JOIN VIP CLUB",
                            color = if (!isSignInTab) Color(0xFF121212) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                val customFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedLabelColor = MetallicGold,
                    unfocusedLabelColor = SoftGrey,
                    cursorColor = MetallicGold
                )

                if (isSignInTab) {
                    // Sign In Form
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address / Broker ID") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = MetallicGold) },
                        colors = customFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    if (!useOtpLogin) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password (Master Key)") },
                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = MetallicGold) },
                            colors = customFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                            singleLine = true
                        )
                    } else {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Registered Mobile Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, null, tint = MetallicGold) },
                            colors = customFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_phone_input"),
                            singleLine = true
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // OTP Mode Switcher
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { useOtpLogin = !useOtpLogin }
                        ) {
                            Checkbox(
                                checked = useOtpLogin,
                                onCheckedChange = { useOtpLogin = it },
                                colors = CheckboxDefaults.colors(checkedColor = MetallicGold, uncheckedColor = SoftGrey)
                            )
                            Text("Use OTP Code", color = SoftGrey, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }

                        if (!useOtpLogin) {
                            Text(
                                "Forgot Password?",
                                color = MetallicGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showForgotDialog = true }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (useOtpLogin) {
                                if (phone.isNotBlank()) {
                                    showOtpDialog = true
                                } else {
                                    feedBackMessage = "Please enter a valid registered phone number."
                                }
                            } else {
                                if (email.isBlank() || password.isBlank()) {
                                    feedBackMessage = "Failed login. Email and password keys are required."
                                } else {
                                    val ok = viewModel.attemptLogin(email, password)
                                    if (!ok) {
                                        feedBackMessage = "Failed login. Check credentials."
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button")
                    ) {
                        Text(if (useOtpLogin) "Request OTP Authorization" else "Access Secure Workspace", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    // Helpful Hint for Demo Roles
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text("Demo Login Hint", color = MetallicGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Admin -> Type 'admin' in email\nBroker -> Type 'employee' or 'broker' in email\nClient/Investor -> Type any other email",
                            color = SoftGrey,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }

                } else {
                    // Sign Up Form (VIP Registration)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name (Crown Registrant)") },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = MetallicGold) },
                        colors = customFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("register_name_input"),
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Personal Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = MetallicGold) },
                        colors = customFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Contact Phone (+91)") },
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = MetallicGold) },
                        colors = customFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("register_phone_input"),
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Secret Password Key") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = MetallicGold) },
                        colors = customFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
                        singleLine = true
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
                                feedBackMessage = "Please complete all fields to submit registration."
                            } else {
                                // For signup, we also trigger OTP for real compliance as "OTP verification features like all big application"
                                showOtpDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("register_submit_button")
                    ) {
                        Text("Initiate Secure Registration", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                if (feedBackMessage.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = feedBackMessage,
                        color = Color(0xFFEF4444),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // OTP Dialog Modal (Authentic, Modern OTP popup)
        if (showOtpDialog) {
            AlertDialog(
                onDismissRequest = { showOtpDialog = false },
                containerColor = Color(0xFF0F172A),
                icon = { Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "OTP Verify", tint = MetallicGold, modifier = Modifier.size(36.dp)) },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("2-Factor OTP Required", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        val safePhone = if (phone.isNotEmpty()) phone else "registered device"
                        Text(
                            text = "A secure authorization token has been dispatched via SMS to $safePhone.",
                            color = SoftGrey,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val codeBoxModifier = Modifier
                                .width(46.dp)
                                .height(56.dp)
                            
                            val textColors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = MetallicGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            )

                            OutlinedTextField(
                                value = otpDigit1,
                                onValueChange = { if (it.length <= 1) otpDigit1 = it },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                colors = textColors,
                                modifier = codeBoxModifier,
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = otpDigit2,
                                onValueChange = { if (it.length <= 1) otpDigit2 = it },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                colors = textColors,
                                modifier = codeBoxModifier,
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = otpDigit3,
                                onValueChange = { if (it.length <= 1) otpDigit3 = it },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                colors = textColors,
                                modifier = codeBoxModifier,
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = otpDigit4,
                                onValueChange = { if (it.length <= 1) otpDigit4 = it },
                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                colors = textColors,
                                modifier = codeBoxModifier,
                                singleLine = true
                            )
                        }

                        // Code Help Hint so they know what code works
                        Spacer(Modifier.height(8.dp))
                        Text("(Enter code 1234 or any 4 digits to bypass)", color = MetallicGold.copy(alpha = 0.7f), fontSize = 10.sp)

                        Spacer(Modifier.height(14.dp))

                        if (countdownSeconds > 0) {
                            Text("Resend code in ${countdownSeconds}s", color = SoftGrey, fontSize = 11.sp)
                        } else {
                            Text(
                                "Resend Security Code",
                                color = MetallicGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { countdownSeconds = 59 }
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val finalCode = "$otpDigit1$otpDigit2$otpDigit3$otpDigit4"
                            if (finalCode.length == 4) {
                                // Otp login verify success!
                                if (isSignInTab) {
                                    viewModel.attemptLogin(email.ifBlank { "guest.gold@kingsmen.com" }, "otp-validated")
                                } else {
                                    viewModel.attemptSignup(name, email, phone, password)
                                }
                                showOtpDialog = false
                            } else {
                                Toast.makeText(context, "Please enter all 4 OTP digits", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Verify & Enter", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showOtpDialog = false }) {
                        Text("Cancel", color = SoftGrey)
                    }
                }
            )
        }

        // Forgot Password Modal Flow
        if (showForgotDialog) {
            AlertDialog(
                onDismissRequest = { showForgotDialog = false },
                containerColor = Color(0xFF0F172A),
                icon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Security Lock", tint = MetallicGold, modifier = Modifier.size(36.dp)) },
                title = { Text("Restore Account Key", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Enter your registered email address and we will dispatch a digital passkey recovery link instantly.",
                            color = SoftGrey,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = forgotEmailAddress,
                            onValueChange = { forgotEmailAddress = it },
                            label = { Text("Registered Email Address") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = MetallicGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedLabelColor = MetallicGold,
                                unfocusedLabelColor = SoftGrey
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("forgot_email_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (forgotEmailAddress.isNotBlank()) {
                                Toast.makeText(context, "Restoration code dispatched to $forgotEmailAddress!", Toast.LENGTH_LONG).show()
                                showForgotDialog = false
                                forgotEmailAddress = ""
                            } else {
                                Toast.makeText(context, "Please enter an email address", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = Color(0xFF121212)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Dispatch Reset Key", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showForgotDialog = false }) {
                        Text("Go Back", color = SoftGrey)
                    }
                }
            )
        }
    }
}

// ==========================================
// CLIENT INVESTMENT PORTFOLIO DASHBOARD
// ==========================================
@Composable
fun ClientPortfolioStats() {
    var expandedMilestone by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "YOUR INVESTMENT PORTFOLIO",
                color = MetallicGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Estate Value & Commission Index",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                "Consolidated overview of closed private assets, developer milestones, and VIP cash yields.",
                color = SoftGrey,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Grid Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Asset value Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text("PORTFOLIO VALUE", color = SoftGrey, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("₹12.5 Cr", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("2 Prime holdings", color = Color.Green, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }

                // Cashback / Commission Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text("COMMISSIONS EARNED", color = SoftGrey, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("₹12.5 Lakhs", color = MetallicGold, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("1% VIP Return", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Milestone header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedMilestone = !expandedMilestone }
                    .background(Color(0xFF1E293B).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.03f)), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, "Milestones", tint = MetallicGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Active Milestones & Closed Deals", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Track live execution indexes", color = SoftGrey, fontSize = 10.sp)
                    }
                }
                Icon(
                    imageVector = if (expandedMilestone) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = SoftGrey
                )
            }

            if (expandedMilestone) {
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Holding 1
                    AssetHoldingMilestoneItem(
                        propertyName = "The Camellias DLF, Gurgaon",
                        holdingAmount = "₹8.2 Crores",
                        commissionReleased = "₹8.2 Lakhs Released",
                        steps = listOf(
                            "VIP Allotment" to true,
                            "Agreement (BBA)" to true,
                            "Plinth Stage" to true,
                            "Superstructure" to true,
                            "Possession & Registry" to false
                        )
                    )

                    Spacer(Modifier.height(6.dp))
                    Divider(color = Color.White.copy(alpha = 0.05f))
                    Spacer(Modifier.height(6.dp))

                    // Holding 2
                    AssetHoldingMilestoneItem(
                        propertyName = "Godrej Woods, Sector 43 Noida",
                        holdingAmount = "₹4.3 Crores",
                        commissionReleased = "₹4.3 Lakhs In Escrow",
                        steps = listOf(
                            "VIP Allotment" to true,
                            "Agreement (BBA)" to true,
                            "Plinth Stage" to false,
                            "Superstructure" to false,
                            "Possession & Registry" to false
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AssetHoldingMilestoneItem(
    propertyName: String,
    holdingAmount: String,
    commissionReleased: String,
    steps: List<Pair<String, Boolean>>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(propertyName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Asset Size: $holdingAmount", color = SoftGrey, fontSize = 10.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MetallicGold.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(commissionReleased, color = MetallicGold, fontWeight = FontWeight.Bold, fontSize = 9.sp)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Visual Milestone steps indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            steps.forEachIndexed { idx, step ->
                val isDone = step.second
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (isDone) Color.Green else Color(0xFF1E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(Icons.Default.Check, null, tint = Color(0xFF020617), modifier = Modifier.size(10.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = step.first,
                        color = if (isDone) Color.White else SoftGrey,
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 9.sp,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

// ==========================================
// EMPLOYEE SECURITY PERFORMANCE TARGETS & TASKS
// ==========================================
@Composable
fun EmployeeTargetAndTasksCard(viewModel: KingsmenViewModel, tasks: List<TaskItem>) {
    var expandedTasks by remember { mutableStateOf(true) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "PERFORMANCE TARGETS & DAILY CRITICAL TASKS",
                color = MetallicGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Sales Milestone & Duty Core",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                "Execute active assignments and fulfill high-volume capital sales quotas for Delhi NCR.",
                color = SoftGrey,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Monthly quota progress tracker
            val salesQuotaTarget = 10_000_000.0 // 10 Cr
            val salesDone = 8_400_000.0 // 8.4 Cr
            val progressPercent = (salesDone / salesQuotaTarget).toFloat()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Monthly Quota Target Status", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("84% FULFILLED", color = Color.Green, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF020617))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressPercent)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF1E3A8A), MetallicGold)
                                )
                            )
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Volume Closed: ₹8.4 Cr", color = SoftGrey, fontSize = 10.sp)
                    Text("Required: ₹1.6 Cr remaining", color = MetallicGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Task list expander button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedTasks = !expandedTasks }
                    .background(Color(0xFF1E293B).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.List, "Tasks", tint = MetallicGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        val pendingCount = tasks.filter { !it.isCompleted }.size
                        Text("Active Tasks Checklist ($pendingCount Pending)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Advance customer contact logs directly", color = SoftGrey, fontSize = 10.sp)
                    }
                }
                Icon(
                    imageVector = if (expandedTasks) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = SoftGrey
                )
            }

            if (expandedTasks) {
                Spacer(Modifier.height(10.dp))
                if (tasks.isEmpty()) {
                    Text("No chores or tasks assigned to you. Go to Admin to assign.", color = SoftGrey, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF020617).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.02f)), RoundedCornerShape(10.dp))
                                    .clickable { viewModel.toggleTaskCompletion(task) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                    colors = CheckboxDefaults.colors(checkedColor = Color.Green, uncheckedColor = SoftGrey)
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        color = if (task.isCompleted) SoftGrey else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        style = androidx.compose.ui.text.TextStyle(
                                            textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                        )
                                    )
                                    if (task.description.isNotBlank()) {
                                        Text(
                                            task.description,
                                            color = SoftGrey,
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Due: ${task.dueDate}", color = MetallicGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        Text("Ref: ${task.priority} Priority", color = SoftGrey, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


