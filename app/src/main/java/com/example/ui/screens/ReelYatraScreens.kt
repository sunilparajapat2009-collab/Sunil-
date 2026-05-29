package com.example.ui.screens

import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.BookingEntity
import com.example.data.CreatorEntity
import com.example.ui.theme.*
import com.example.viewmodel.ReelYatraViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReelYatraAppContainer(viewModel: ReelYatraViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val showOtpScreen by viewModel.showOtpScreen.collectAsStateWithLifecycle()
    val currentTrackingStep by viewModel.currentTrackingStep.collectAsStateWithLifecycle()
    
    var activeTab by remember { mutableStateOf("HOME") } // HOME, EXPLORE, AI_STUDIO, CREATOR, ADMIN
    var showDevHub by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!isLoggedIn) {
                // Welcome / Entry Login Screens
                WelcomeAuthScreen(
                    viewModel = viewModel,
                    showOtpScreen = showOtpScreen
                )
            } else {
                // Core Platform interface with fluid tabs
                Scaffold(
                    topBar = {
                        PlatformTopHeader(
                            activeTab = activeTab,
                            viewModel = viewModel,
                            onToggleDevHub = { showDevHub = !showDevHub }
                        )
                    },
                    bottomBar = {
                        PlatformBottomNavigationBar(
                            activeTab = activeTab,
                            onTabSelected = { activeTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (activeTab) {
                            "HOME" -> CustomerHomeScreen(viewModel = viewModel)
                            "EXPLORE" -> CustomerExploreScreen(viewModel = viewModel)
                            "AI_STUDIO" -> AiCreativeStudioScreen(viewModel = viewModel)
                            "CREATOR" -> CreatorPartnerScreen(viewModel = viewModel)
                            "ADMIN" -> AdminDashboardScreen(viewModel = viewModel)
                        }

                        // Realtime interactive tracking overlays for ongoing booking journey
                        if (currentTrackingStep != "NONE") {
                            BookingTrackerOverlay(
                                viewModel = viewModel,
                                step = currentTrackingStep
                            )
                        }

                        // SOS Activator Toast alert
                        val isSosAlertActive by viewModel.isSosAlertActive.collectAsStateWithLifecycle()
                        if (isSosAlertActive) {
                            SosActiveAlarmToast(
                                message = viewModel.sosMessage.value,
                                onDismiss = { viewModel.setSosAlert(false) }
                            )
                        }
                    }
                }
            }

            // High Fidelity Blueprint Dev Hub (Schema, Wireframes, User Flows)
            if (showDevHub) {
                DevHubOverlay(
                    onDismiss = { showDevHub = false }
                )
            }
        }
    }
}

// -----------------------------------------------------
// 1. WELCOME & MOBILE OTP FLOW
// -----------------------------------------------------
@Composable
fun WelcomeAuthScreen(
    viewModel: ReelYatraViewModel,
    showOtpScreen: Boolean
) {
    var phoneInput by remember { mutableStateOf("") }
    var otpCodeInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepBlue, DarkBackground, DarkBackground),
                    startY = 0f
                )
            )
            .padding(24.dp)
    ) {
        // Aesthetic layered background patterns
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = SunsetOrange.copy(alpha = 0.12f), radius = 280f, center = center.copy(x = size.width - 100, y = 150f))
            drawCircle(color = DeepBlue.copy(alpha = 0.12f), radius = 400f, center = center.copy(x = 100f, y = size.height - 300f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section - High-end branding
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(22.dp)),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.5.dp, SunsetOrange)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Camera,
                            contentDescription = "Logo",
                            tint = SunsetOrange,
                            modifier = Modifier.size(45.dp)
                        )
                        Box(
                            modifier = Modifier
                                .offset(y = 16.dp, x = 16.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(SunsetOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "ReelYatra",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "Capture Memories, Create Reels, Explore India",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp)
                )
            }

            // Middle Section - Interactive Input Box
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (!showOtpScreen) "Ready to start your Yatra?" else "Enter Security OTP",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    
                    Text(
                        text = if (!showOtpScreen) 
                            "Login securely using mobile OTP verification" 
                        else 
                            "A verification code has been dispatched to ${phoneInput.take(10)}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    if (!showOtpScreen) {
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Phone Number", color = Color.White.copy(alpha = 0.6f)) },
                            placeholder = { Text("+91 99887 76655") },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = SunsetOrange) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SunsetOrange,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { 
                                if (phoneInput.isNotEmpty()) {
                                    viewModel.submitPhoneForOtp(phoneInput)
                                } else {
                                    viewModel.submitPhoneForOtp("+91 98765 43210")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("send_otp_button")
                        ) {
                            Text("Get OTP Code", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        OutlinedTextField(
                            value = otpCodeInput,
                            onValueChange = { otpCodeInput = it },
                            label = { Text("Enter OTP", color = Color.White.copy(alpha = 0.6f)) },
                            placeholder = { Text("1234") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = SunsetOrange) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SunsetOrange,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { 
                                viewModel.verifyOtpAndLogin(otpCodeInput.ifEmpty { "1234" }) 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("verify_otp_button")
                        ) {
                            Text("Verify & Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = { viewModel.isLoggedIn.value = true }, // Quick skip
                        colors = ButtonDefaults.textButtonColors(contentColor = SunsetOrange)
                    ) {
                        Text("Simulate Quick Google Demo Login", fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    }
                }
            }

            // Bottom Section - Security badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = MintGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Aadhaar & Face verified travel creators safely secured",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.4f)
                )
            }
        }
    }
}

// -----------------------------------------------------
// 2. HEADER & BOTTOM NAVIGATION TABS
// -----------------------------------------------------
@Composable
fun PlatformTopHeader(
    activeTab: String,
    viewModel: ReelYatraViewModel,
    onToggleDevHub: () -> Unit
) {
    val loggedInUser = viewModel.userName.value

    Surface(
        color = Color.White,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, CardBorderGrey.copy(alpha = 0.5f)),
        modifier = Modifier.statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Interactive sleek initial R micro logo in SunsetOrange box
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SunsetOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "R",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ReelYatra",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue,
                        letterSpacing = (-0.5).sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = viewModel.selectedDestination.value.split(",").last().trim(),
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Blueprint Code Overlay toggler in premium thin circular border
                IconButton(
                    onClick = onToggleDevHub,
                    modifier = Modifier
                        .border(1.dp, CardBorderGrey, CircleShape)
                        .size(38.dp)
                        .testTag("dev_hub_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = "Show Database & Wireframes",
                        tint = DeepBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Safety SOS Activator styled exactly like notification button in HTML spec
                Box {
                    IconButton(
                        onClick = { viewModel.setSosAlert(true) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.dp, CardBorderGrey, CircleShape)
                            .background(Color.White)
                            .size(38.dp)
                            .testTag("sos_alert")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "SOS PANIC",
                            tint = DeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    // Pulsing/Glowing Notification badge in top corner
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SunsetOrange)
                            .border(1.5.dp, Color.White, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }
        }
    }
}

@Composable
fun PlatformBottomNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val navItems = listOf(
            Triple("HOME", "Home", Icons.Filled.Home),
            Triple("EXPLORE", "Explore", Icons.Filled.Map),
            Triple("AI_STUDIO", "AI Studio", Icons.Filled.AutoAwesome),
            Triple("CREATOR", "Creator Hub", Icons.Filled.PhotoCamera),
            Triple("ADMIN", "Admin Panel", Icons.Filled.AdminPanelSettings)
        )

        navItems.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = activeTab == route,
                onClick = { onTabSelected(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = DeepBlue,
                    indicatorColor = DeepBlue,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                ),
                modifier = Modifier.testTag("bottom_nav_$route")
            )
        }
    }
}

// -----------------------------------------------------
// 3. CUSTOMER APP - HOME SCREEN
// -----------------------------------------------------
@Composable
fun CustomerHomeScreen(viewModel: ReelYatraViewModel) {
    val creators by viewModel.allCreators.collectAsStateWithLifecycle()
    var searchFieldText by remember { mutableStateOf("") }
    
    // Quick-action destinations list
    val destinations = listOf("Hawa Mahal, Jaipur", "Taj Mahal, Agra", "Lake Pichola, Udaipur", "Ghats, Rishikesh", "Desert dunes, Jaisalmer")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrey)
            .padding(16.dp)
    ) {
        // Welcoming Headline outside card for a sleeker profile
        item {
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Namaste, ${viewModel.userName.value.split(" ").first()}! 👋",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        letterSpacing = (-0.5).sp
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorderGrey),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("₹", color = SunsetOrange, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "India's highest rated creator booking platform.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Rapid sleek target search input
        item {
            OutlinedTextField(
                value = searchFieldText,
                onValueChange = { 
                    searchFieldText = it
                    if (it.isNotEmpty()) viewModel.selectedDestination.value = it
                },
                placeholder = { Text("Search photo spots or creators...", color = Color.Gray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = DeepBlue) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DeepBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = DarkBlueText,
                    unfocusedTextColor = DarkBlueText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(52.dp)
                    .testTag("destination_search_bar")
            )
        }

        // Category booking headers modeled as aesthetic rounded square category button list
        item {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = "Professional Booking Services",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val categories = listOf(
                        Triple("Photography", Icons.Filled.CameraAlt, 800.0),
                        Triple("Reels", Icons.Filled.VideoCameraFront, 1200.0),
                        Triple("Drone", Icons.Filled.Flight, 1900.0),
                        Triple("Local Guide", Icons.Filled.Map, 500.0),
                        Triple("Couple Shoot", Icons.Filled.Favorite, 1500.0),
                        Triple("Solo Shoot", Icons.Filled.Person, 900.0)
                    )

                    categories.forEach { (catName, icon, defaultPrice) ->
                        val isSelected = viewModel.selectedCategory.value == catName
                        Card(
                            onClick = { viewModel.selectedCategory.value = catName },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) DeepBlue else Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isSelected) DeepBlue else CardBorderGrey),
                            modifier = Modifier
                                .width(115.dp)
                                .testTag("service_chip_$catName")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) Color.White else LightGrey),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = catName,
                                        tint = if (isSelected) DeepBlue else DeepBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = catName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else DarkBlueText,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "from ₹${defaultPrice.toInt()}",
                                    fontSize = 9.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.Gray,
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Trending Spot Hero spotlight modeled on HTML "Amber Fort Pass"
        item {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Trending in ${viewModel.selectedDestination.value.split(",").last().trim()}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueText
                        )
                        Text(
                            text = "Best lighting: 5:45 PM Today",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = "VIEW ALL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SunsetOrange,
                        modifier = Modifier
                            .clickable { }
                            .padding(bottom = 2.dp)
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(vertical = 10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Sunset atmospheric canvas with golden accent
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = SunsetOrange.copy(alpha = 0.35f),
                                radius = 350f,
                                center = center.copy(x = size.width, y = 0f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                        )

                        // Top right "12 CREATORS LIVE" pulsing indicator
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80))
                            )
                            Text(
                                text = "12 CREATORS LIVE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }

                        // Bottom content
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Amber Fort Pass",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Row(
                                modifier = Modifier.padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Golden Hour Special",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SunsetOrange,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "POPULAR",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Golden Hour / Sunset Widget inside Home
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SecondaryOrangeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.WbSunny, contentDescription = null, tint = SunsetOrange)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Golden Hour & Sunset Alert (Today)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueText
                        )
                        Text(
                            text = "Best shooting lighting is at 4:50 PM - 5:45 PM. Air quality index: Clean.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MintGreen.copy(alpha = 0.15f),
                        contentColor = MintGreen
                    ) {
                        Text(
                            text = "Optimal",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Nearby online creators matching search location
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Top Nearby Verified Reels & Drone Partners",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText
                )
                Text(
                    text = "See All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SunsetOrange,
                    modifier = Modifier.clickable { }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Creators live listings
        val matchesList = creators.filter { it.isOnline }
        if (matchesList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No creators are online right now. Toggle offline creators in Creator Hub!", color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            items(matchesList) { creator ->
                creatorBookingCard(
                    creator = creator,
                    selectedCat = viewModel.selectedCategory.value,
                    destination = viewModel.selectedDestination.value,
                    onBookClick = { price ->
                        viewModel.startBooking(
                            destination = viewModel.selectedDestination.value,
                            category = viewModel.selectedCategory.value,
                            creatorId = creator.id,
                            price = price,
                            creatorName = creator.name
                        )
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun creatorBookingCard(
    creator: CreatorEntity,
    selectedCat: String,
    destination: String,
    onBookClick: (Double) -> Unit
) {
    // Dynamically scale pricing based on level
    val basePrice = when (selectedCat) {
        "Photography" -> 800.0
        "Reels" -> 1200.0
        "Drone" -> 1900.0
        "Local Guide" -> 500.0
        else -> 1000.0
    }
    val multiplier = when (creator.level) {
        "Platinum" -> 1.3
        "Gold" -> 1.15
        "Silver" -> 1.0
        else -> 0.85
    }
    val pricing = basePrice * multiplier

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, CardBorderGrey),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("creator_card_${creator.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(DeepBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = creator.name,
                            tint = DeepBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = creator.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBlueText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Badge indicating level
                            Surface(
                                color = when (creator.level) {
                                    "Platinum" -> DarkBackground
                                    "Gold" -> SoftGold.copy(alpha = 0.2f)
                                    else -> Color.LightGray.copy(alpha = 0.3f)
                                },
                                contentColor = when (creator.level) {
                                    "Platinum" -> SoftGold
                                    "Gold" -> SunsetOrange
                                    else -> Color.DarkGray
                                },
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Text(
                                    text = creator.level,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = creator.role,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = "rating", tint = SoftGold, modifier = Modifier.size(12.dp))
                            Text(
                                text = " ${creator.rating} (Verified)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBlueText
                            )
                        }
                    }
                }

                // Dynamic pricing showcase
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${pricing.toInt()}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunsetOrange
                    )
                    Text(text = "per session", fontSize = 9.sp, color = Color.Gray)
                }
            }

            // Creator badges loop
            Divider(color = LightGrey, modifier = Modifier.padding(vertical = 10.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MintGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Aadhaar & Face Verification Verified",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MintGreen
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    creator.badges.split(",").forEach { badgeName ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = LightGrey,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = badgeName.trim(),
                                fontSize = 9.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action button to trigger live booking tracker
            Button(
                onClick = { onBookClick(pricing) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("book_now_${creator.id}")
            ) {
                Text(
                    text = "Request Live Book near $destination",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// -----------------------------------------------------
// 4. CUSTOMER APP - EXPLORE SPOTS
// -----------------------------------------------------
@Composable
fun CustomerExploreScreen(viewModel: ReelYatraViewModel) {
    val trendingSpots = listOf(
        SpotInfo("Hawa Mahal", "Jaipur", "Royal architecture with intricate symmetry", 4.9, "Medium", "5:20 PM"),
        SpotInfo("Lake Pichola", "Udaipur", "Sunset boat ride silhouette shooting spot", 4.8, "Low", "5:35 PM"),
        SpotInfo("Desert Dunes", "Jaisalmer", "Spectacular camel caravan backdrops", 4.7, "Low", "5:40 PM"),
        SpotInfo("Ghats", "Rishikesh", "Sacred river rituals & spiritual portrait shooting", 4.9, "High", "5:10 PM"),
        SpotInfo("Har Ki Pauri", "Haridwar", "Ganga Aarti majestic visual capture point", 4.6, "Extreme", "5:08 PM")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrey)
            .padding(16.dp)
    ) {
        // Explaining Header
        item {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                Text(
                    text = "Explore Iconic Photograph Spots",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText
                )
                Text(
                    text = "Discovered hidden spots, live crowd metering, and gold sunrise/sunset hour alerts.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        items(trendingSpots) { spot ->
            Card(
                onClick = {
                    viewModel.selectedDestination.value = "${spot.name}, ${spot.city}"
                },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, CardBorderGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("explore_spot_${spot.name}")
            ) {
                Column {
                    // Scenic Simulated photo slot
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepBlue.copy(alpha = 0.8f), SunsetOrange.copy(alpha = 0.4f))
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color.Black.copy(alpha = 0.5f),
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "📍 ${spot.city}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = SoftGold, modifier = Modifier.size(11.dp))
                                    Text(" ${spot.rating}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Spot main name overlay
                            Text(
                                text = spot.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    // Bottom info block
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = spot.description,
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Spot dynamic flags
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.People, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Crowd: ",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = spot.crowdDensity,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (spot.crowdDensity) {
                                        "Low" -> MintGreen
                                        "Medium" -> SunsetOrange
                                        else -> Color.Red
                                    }
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Sunset Today: ",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = spot.goldenSunHour,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SunsetOrange
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.selectedDestination.value = "${spot.name}, ${spot.city}"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (viewModel.selectedDestination.value == "${spot.name}, ${spot.city}") SunsetOrange else DeepBlue
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (viewModel.selectedDestination.value == "${spot.name}, ${spot.city}") 
                                    "Spot selected for booking! ✔" 
                                else 
                                    "Pick this photography spot",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

data class SpotInfo(
    val name: String,
    val city: String,
    val description: String,
    val rating: Double,
    val crowdDensity: String,
    val goldenSunHour: String
)

// -----------------------------------------------------
// 5. AI CREATIVE STUDIO (GEMINI-POWERED)
// -----------------------------------------------------
@Composable
fun AiCreativeStudioScreen(viewModel: ReelYatraViewModel) {
    val aiResult by viewModel.aiResult.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val activeCategory by viewModel.aiCategory.collectAsStateWithLifecycle()

    val options = listOf(
        Triple("Pose Suggestions", "Suggest poses in front of monuments.", Icons.Filled.Person),
        Triple("Reel Ideas", "Scripts and hooks for vertical video creators.", Icons.Filled.MovieCreation),
        Triple("Captions", "Aesthetic descriptions & tags for posts.", Icons.Filled.TextFormat),
        Triple("Travel Guides", "Sunlight, camera setup, and local tips.", Icons.Filled.CompassCalibration)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrey)
            .padding(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SoftGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ReelYatra AI Creative Studio",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Access live Gemini intelligence tuned for Indian travel influencers and local creators.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    )

                    // Target location input view
                    Text(
                        text = "Current shooting location context:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SunsetOrange
                    )
                    Text(
                        text = "📍 ${viewModel.selectedDestination.value}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "What would you like the AI to generate?",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlueText,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        // Segmented options
        item {
            Column(
                modifier = Modifier.padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (catName, desc, icon) ->
                    val isSelected = activeCategory == catName
                    Card(
                        onClick = { viewModel.aiCategory.value = catName },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) SecondaryOrangeBg else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, if (isSelected) SunsetOrange else CardBorderGrey),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_opt_$catName")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) SunsetOrange else LightGrey),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = catName,
                                    tint = if (isSelected) Color.White else DeepBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = catName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) SunsetOrange else DarkBlueText
                                )
                                Text(
                                    text = desc,
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Trigger
        item {
            Button(
                onClick = { viewModel.runAiQuery() },
                colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillParentMaxWidth()
                    .height(48.dp)
                    .testTag("ai_trigger_button")
            ) {
                if (isAiLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generative Engine Thinking...", color = Color.White)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Construct AI $activeCategory", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Display results box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .fillParentMaxWidth()
                    .padding(vertical = 18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AI Result Output:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (aiResult.isEmpty()) {
                        Text(
                            text = "Result is empty or waiting for query. Click generate above to load insights.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                        )
                    } else {
                        SelectionContainer {
                            Text(
                                text = aiResult,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkBlueText,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------
// 6. CREATOR PARTNER SCREEN (REGISTRATION + STATS)
// -----------------------------------------------------
@Composable
fun CreatorPartnerScreen(viewModel: ReelYatraViewModel) {
    val creators by viewModel.allCreators.collectAsStateWithLifecycle()
    val isOnline by viewModel.creatorAvailability.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedCreatorProfileId.collectAsStateWithLifecycle()

    // Identify current operating creator
    val selfCreator = creators.find { it.id == selectedId } ?: CreatorEntity(
        id = 1, name = "Aarav Sharma", role = "Photo Studio", earnings = 28400.0, level = "Platinum"
    )

    var aadhaarText by remember { mutableStateOf("") }
    var reviewsCount by remember { mutableStateOf(3) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrey)
            .padding(16.dp)
    ) {
        // Creator mode switch header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, CardBorderGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(DeepBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = selfCreator.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkBlueText
                                )
                                Text(
                                    text = "Role: ${selfCreator.role}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Availability Online/Offline switcher
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isOnline) "On Duty" else "Off Duty",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOnline) MintGreen else Color.Gray,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Switch(
                                checked = isOnline,
                                onCheckedChange = { viewModel.toggleCreatorAvailability(selfCreator.id, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MintGreen
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Level and Badges showcase
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Tier", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = "🏆 ${selfCreator.level} Creator",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunsetOrange
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Ratings Score", fontSize = 10.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = " ${selfCreator.rating} / 5.0",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkBlueText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Wallet & Cumulative Earnings Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Creator Wallet & Holdings",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "₹${String.format("%.2f", selfCreator.earnings)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Next settlement scheduled: Wednesday",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )

                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text("Withdraw to UPI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Registration checklist status (Aadhaar & Face check)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Aadhaar & Face Verification Registry",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueText
                    )
                    Text(
                        text = "Required by Tourism Ministry to access heritage sites.",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (selfCreator.aadhaarVerified) Icons.Filled.CheckCircle else Icons.Filled.PendingActions,
                                contentDescription = null,
                                tint = if (selfCreator.aadhaarVerified) MintGreen else SunsetOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aadhaar KYC Upload Checked", fontSize = 12.sp, color = DarkBlueText)
                        }
                        Text(text = "VERIFIED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MintGreen)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (selfCreator.faceVerified) Icons.Filled.CheckCircle else Icons.Filled.PendingActions,
                                contentDescription = null,
                                tint = if (selfCreator.faceVerified) MintGreen else SunsetOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Biometric Face verification passed", fontSize = 12.sp, color = DarkBlueText)
                        }
                        Text(text = "PASSED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MintGreen)
                    }
                }
            }
        }

        // Historical Reviews List
        item {
            Text(
                text = "Recent Client Photo Review Logs",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlueText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        val reviewList = listOf(
            Triple("Ananya Reddy", 5f, "Captured brilliant color shadows. Clean drone pan controls during high crowd!"),
            Triple("Amit Shah", 4f, "Fast dispatch, met me right outside Hawa Mahal. Recommended reel director."),
            Triple("Rajesh K.", 5f, "Exceptional editing. Cleared all photo checklist parameters in 15 mins.")
        )

        items(reviewList) { (customer, rating, text) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = customer, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkBlueText)
                        Row {
                            repeat(rating.toInt()) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = SoftGold, modifier = Modifier.size(11.dp))
                            }
                        }
                    }
                    Text(
                        text = "\"$text\"",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------
// 7. ADMIN DASHBOARD SCREEN
// -----------------------------------------------------
@Composable
fun AdminDashboardScreen(viewModel: ReelYatraViewModel) {
    val bookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val commissionPercent by viewModel.platformCommissionPercent.collectAsStateWithLifecycle()
    val totalVolume by viewModel.platformTotalVolume.collectAsStateWithLifecycle()

    var showSupportRequestIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrey)
            .padding(16.dp)
    ) {
        // Platform Stats Cards
        item {
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "System Operator Headquarters",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText
                )
                Text(
                    text = "Adjust platform fees, inspect commissions, verify creators, and look over transactions.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorderGrey),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Gross Volume", fontSize = 10.sp, color = Color.Gray)
                        Text("₹${totalVolume.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                        Text("+12.4% this week", fontSize = 9.sp, color = MintGreen)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorderGrey),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Commission Fee", fontSize = 10.sp, color = Color.Gray)
                        Text("$commissionPercent%", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SunsetOrange)
                        Text("Platform share", fontSize = 9.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Commission Percentage control sliders
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGrey),
                modifier = Modifier
                    .fillParentMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Adjust Platform Commission Commission",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBlueText
                    )
                    Text(
                        text = "Deducted instantly from UPI client photo transactions.",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Current Rate: $commissionPercent%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SunsetOrange)
                        
                        Row {
                            Button(
                                onClick = { if (commissionPercent > 5) viewModel.platformCommissionPercent.value -= 1 },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LightGrey),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text("-", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { if (commissionPercent < 40) viewModel.platformCommissionPercent.value += 1 },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LightGrey),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text("+", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Pending user bookings queue
        item {
            Text(
                text = "Live Active Bookings Queue Admin Log",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlueText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (bookings.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No bookings registered yet.", color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            items(bookings) { booking ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorderGrey),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Booking ID: YATRA-${booking.id}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = when (booking.status) {
                                    "COMPLETED" -> MintGreen.copy(alpha = 0.15f)
                                    "ONGOING" -> SunsetOrange.copy(alpha = 0.15f)
                                    else -> Color.LightGray.copy(alpha = 0.3f)
                                },
                                contentColor = when (booking.status) {
                                    "COMPLETED" -> MintGreen
                                    "ONGOING" -> SunsetOrange
                                    else -> Color.DarkGray
                                }
                            ) {
                                Text(
                                    text = booking.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "📍 Spot: ${booking.destination}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueText
                        )

                        Text(
                            text = "Creator assigned: ${booking.creatorName}  |  Category: ${booking.serviceCategory}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Amount: ₹${booking.price.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SunsetOrange)
                            Text(
                                text = if (booking.paymentStatus == "PAID") "✔ Settlement Dispatched" else "⏳ Payment Pending",
                                fontSize = 10.sp,
                                color = if (booking.paymentStatus == "PAID") MintGreen else Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------
// 8. ACTIVE BOOKING FLOWS TRACKER & PROGRESS OVERLAY
// -----------------------------------------------------
@Composable
fun BookingTrackerOverlay(
    viewModel: ReelYatraViewModel,
    step: String
) {
    val current = viewModel.activeLiveBooking.collectAsStateWithLifecycle().value ?: return
    var reviewStarsInput by remember { mutableStateOf(5f) }
    var reviewTextInput by remember { mutableStateOf("Stellar heritage shoot angle, thank you ReelYatra creators!") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("booking_tracker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tracking Status Icon Header
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SecondaryOrangeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (step) {
                            "SEARCHING" -> Icons.Filled.WifiTethering
                            "ASSIGNED" -> Icons.Filled.CheckCircle
                            "TRANSIT" -> Icons.Filled.DirectionsWalk
                            "SESSION" -> Icons.Filled.Camera
                            "PAYMENT" -> Icons.Filled.Payments
                            "REVIEW" -> Icons.Filled.RateReview
                            else -> Icons.Filled.PhotoCamera
                        },
                        contentDescription = null,
                        tint = SunsetOrange,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = when (step) {
                        "SEARCHING" -> "Matching Nearest Photographer..."
                        "ASSIGNED" -> "Creator Matched!"
                        "TRANSIT" -> "Creator is Traveling to Monument"
                        "SESSION" -> "Photoshoot Session Ongoing!"
                        "PAYMENT" -> "Confirm UPI / Custom Settlement"
                        "REVIEW" -> "Photoshoot Complete! Rate Session"
                        else -> "Booking Finished"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText
                )

                Text(
                    text = "Ref: YATRA-${current.id} near ${current.destination}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Divider(color = LightGrey, modifier = Modifier.padding(vertical = 14.dp))

                // Detail boxes based on step
                when (step) {
                    "SEARCHING" -> {
                        CircularProgressIndicator(color = SunsetOrange, modifier = Modifier.size(28.dp))
                        Text(
                            text = "Matching you with highest rated verified photographer in ${current.destination}...",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                    "ASSIGNED", "TRANSIT" -> {
                        Text(
                            text = "Operator Matched: ${current.creatorName}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueText
                        )
                        Text(
                            text = "Action: ${current.serviceCategory} Shoot",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        // Verification OTP code display so Customer and Creator can match up safely
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SecondaryOrangeBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(vertical = 14.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("LIVE TRACKING SHIELDS ACTIVE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SunsetOrange)
                                Text(
                                    text = "Share OTP below with partner once arrived:",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = current.trackingOtp,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SunsetOrange,
                                    letterSpacing = 4.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.progressActiveBooking() },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (step == "ASSIGNED") "Start Transit Track" else "Verify Arrival",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    "SESSION" -> {
                        Text(
                            text = "${current.creatorName} is taking photos & reels now!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueText,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Camera, lighting guides, and cinematic drone sweeps configured.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.progressActiveBooking() },
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("simulate_end_session")
                        ) {
                            Text("Arrive & Complete Photoshoot", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    "PAYMENT" -> {
                        Text(
                            text = "Booking Price: ₹${current.price.toInt()}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SunsetOrange
                        )
                        Text(
                            text = "Unified UPI and cards active with secure ministry protocols.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 14.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { viewModel.completeLiveBookingPayment("UPI (Paytm/PhonePe)") },
                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("pay_upi_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pay with UPI Instant", fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { viewModel.completeLiveBookingPayment("Credit Card") },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Pay with Credit/Debit Card", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    "REVIEW" -> {
                        Text(
                            text = "Settle Review Ratings with ${current.creatorName}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlueText
                        )
                        
                        Row(modifier = Modifier.padding(vertical = 10.dp)) {
                            (1..5).forEach { star ->
                                val active = star <= reviewStarsInput
                                Icon(
                                    imageVector = if (active) Icons.Filled.Star else Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = if (active) SoftGold else Color.Gray,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable { reviewStarsInput = star.toFloat() }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = reviewTextInput,
                            onValueChange = { reviewTextInput = it },
                            placeholder = { Text("Write reviews on your ReelYatra experience...") },
                            singleLine = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SunsetOrange,
                                unfocusedBorderColor = CardBorderGrey
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { viewModel.submitBookingReview(reviewStarsInput, reviewTextInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("submit_review_button")
                        ) {
                            Text("Submit Star Review", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Close/Quit active booking option safely
                TextButton(
                    onClick = { viewModel.cancelActiveBooking() },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red),
                    modifier = Modifier.testTag("dismiss_active_booking")
                ) {
                    Text("Exit / Cancel Booking request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -----------------------------------------------------
// 9. DYNAMIC SOS CHANNELS (M3 TOAST DIALOG)
// -----------------------------------------------------
@Composable
fun SosActiveAlarmToast(
    message: String,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Red),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = "SOS", tint = Color.White, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SOS EMERGENCY SIGNAL TRANSMITTED",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Red),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp).align(Alignment.End)
            ) {
                Text("Dismiss Safety Beacon", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -----------------------------------------------------
// 10. HIGH FIDELITY DEV SHOWCASE (SCHEMAS AND WIREFRAMES)
// -----------------------------------------------------
@Composable
fun DevHubOverlay(
    onDismiss: () -> Unit
) {
    var showcaseTab by remember { mutableStateOf("SCHEMA") } // SCHEMA, WIREFRAME, TECH_STACK

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.82f))
            .padding(16.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, SoftGold),
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Code, contentDescription = null, tint = SoftGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Interactive Blueprint Dev Hub",
                            fontSize = 16.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                Text(
                    text = "Tuned models and tech architecture mappings developed in modern Kotlin.",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Selector Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabsList = listOf(
                        "SCHEMA" to "DB Schema",
                        "WIREFRAME" to "Flow/Wireframe",
                        "TECH_STACK" to "Roadmap/Tech"
                    )
                    tabsList.forEach { (route, label) ->
                        val active = showcaseTab == route
                        Button(
                            onClick = { showcaseTab = route },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) SoftGold else Color.White.copy(alpha = 0.08f),
                                contentColor = if (active) Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f).height(32.dp)
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Displaying corresponding spec details
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    when (showcaseTab) {
                        "SCHEMA" -> SchemaDevViewer()
                        "WIREFRAME" -> WireframeFlowViewer()
                        "TECH_STACK" -> TechStackRoadmapViewer()
                    }
                }
            }
        }
    }
}

@Composable
fun SchemaDevViewer() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "📂 Room Database Schema Entities Relation",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGold
        )
        Text(
            text = "Production-grade relational models synchronized locally using KSP compiler structures.",
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Bookings Table diagram
        SpecTableLayout(
            tableName = "bookings",
            columns = listOf(
                "id" to "INTEGER (Primary Key, Autogenerate)",
                "destination" to "TEXT (Hawa Mahal, Pichola Lake, Desert, etc.)",
                "creatorName" to "TEXT (Matched Partner)",
                "serviceCategory" to "TEXT (Photography, Reels, Drone sweeps)",
                "price" to "REAL (calculated dynamically based on Creator Rank)",
                "bookingTime" to "INTEGER (creation timestamp System.currentTimeMillis())",
                "status" to "TEXT (PENDING, ONGOING, COMPLETED, CANCELLED)",
                "trackingOtp" to "TEXT (Secure verification code shared on arrival)",
                "rating" to "REAL (Customer satisfaction index 1-5)",
                "review" to "TEXT (Review textual feedback logs)",
                "paymentStatus" to "TEXT (PENDING, PAID)",
                "paymentMethod" to "TEXT (UPI, Credit Card)"
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Creators Table diagram
        SpecTableLayout(
            tableName = "creators",
            columns = listOf(
                "id" to "INTEGER (Primary Key, Autogenerate)",
                "name" to "TEXT (Full legal entity name)",
                "role" to "TEXT (Specialized skill descriptors)",
                "rating" to "REAL (cumulative ratings averages)",
                "level" to "TEXT (Bronze, Silver, Gold, Platinum ranks)",
                "badges" to "TEXT (Comma-separated achievements lists)",
                "isOnline" to "BOOLEAN (online/offline availability switches)",
                "aadhaarVerified" to "BOOLEAN (verified by Ministry KYC standard)",
                "faceVerified" to "BOOLEAN (verified by local biometric scans)",
                "earnings" to "REAL (aggregate settleable wallet totals)"
            )
        )
    }
}

@Composable
fun SpecTableLayout(
    tableName: String,
    columns: List<Pair<String, String>>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Storage, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Table: $tableName",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            columns.forEach { (columnName, colDataType) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = columnName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SunsetOrange,
                        modifier = Modifier.weight(0.4f)
                    )
                    Text(
                        text = colDataType,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.weight(0.6f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
fun WireframeFlowViewer() {
    Column {
        Text(
            text = "🗺️ Startup Interactive Wireframe & User Flows",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGold
        )
        Text(
            text = "User journeys and system states coordinating customers, creators and admin monitors.",
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val journeys = listOf(
            Triple(
                "1. Safe Customer Flow Onboarding",
                "Input Phone ➔ Request OTP ➔ Simulate Secure Credentials Verify ➔ Render home matching site coordinates.",
                Icons.Filled.DirectionsRun
            ),
            Triple(
                "2. Live Matching & Photoshoot Tracking Session",
                "Select Spot (e.g. Jaipur) ➔ Filter by Category ➔ Hook verified Partner with dynamic rates ➔ Generate secure arrival OTP code (4 digit shield standard) ➔ Photographer verifies client OTP ➔ Shoot Session triggers.",
                Icons.Filled.DirectionsWalk
            ),
            Triple(
                "3. Instant UPI Settlement Workflow",
                "Customer triggers Pay UPI ➔ Transaction passes secure check ➔ commission gets automatically calculated ➔ platform ledger updates ➔ Remaining wallet balance instantly settlement logged for creator withdrawal.",
                Icons.Filled.Payments
            ),
            Triple(
                "4. AI Creative Assistant loop",
                "Trigger AI Creative Studio ➔ Request Category (Pose, Reel Hook, Captions, Sunset guides) ➔ Sends context to Gemini 3.5 Flash ➔ Instant response styling.",
                Icons.Filled.AutoAwesome
            )
        )

        journeys.forEach { (title, description, icon) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            text = description,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TechStackRoadmapViewer() {
    Column {
        Text(
            text = "🚀 Future Technology Stack & Feature Roadmap",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = SoftGold
        )
        Text(
            text = "Future enterprise scaling plans mapping Flutter components securely to native Android structures.",
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val techAndRoadmap = listOf(
            "State & Auth Integration" to "Cross-compatible structure prepared matching Flutter design metrics mapping to Firebase Auth + Secure Firestore synchronization models.",
            "Live Navigation Tracking" to "Employs play-services-location API hooks, and maps markers identifying exact photography spots inside Jaipur or Udaipur.",
            "Unified Payments Engine" to "Simulates razorpay client SDK interactions supporting direct UPI hooks, debit, and commissions settlement logs.",
            "AI Video Editing (Phase II)" to "Employs Gemini multimodal capabilities to parse photos taken at the heritage monuments, automatically applying cinematic video styles and velocity cuts.",
            "Drone Market partnerships" to "Expanding verified drone operators network mapped onto military & civilian low-altitude flight corridors guides."
        )

        techAndRoadmap.forEach { (title, content) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = MintGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(
                        text = content,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 6.dp),
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}
