package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.ColorGoldDust
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SakoonApp(viewModel: SakoonViewModel = viewModel()) {
    val userProfile by viewModel.userProfile.collectAsState()
    val todayLog by viewModel.todayLog.collectAsState()
    val prescriptions by viewModel.prescriptions.collectAsState()
    val supportMessages by viewModel.supportMessages.collectAsState()
    val favoriteNames by viewModel.favoriteNames.collectAsState()
    val babyNames by viewModel.babyNames.collectAsState()

    var showOnboarding by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (userProfile == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val role = userProfile?.role ?: "None"
            val isProfileCompleted = userProfile?.fullName?.isNotEmpty() == true

            when {
                role == "None" -> {
                    RoleSelectionScreen(
                        onRoleSelected = { selected ->
                            viewModel.selectRole(selected)
                            if (selected == "Mother") {
                                showOnboarding = true
                            }
                        }
                    )
                }
                role == "Mother" && !isProfileCompleted && showOnboarding -> {
                    OnboardingScreen(
                        onSubmit = { completeProfile ->
                            viewModel.saveOnboardingProfile(completeProfile)
                            showOnboarding = false
                        },
                        onSkip = {
                            viewModel.saveOnboardingProfile(UserProfile(fullName = "Mother-to-be"))
                            showOnboarding = false
                        }
                    )
                }
                else -> {
                    MainApplicationContent(
                        role = role,
                        userProfile = userProfile!!,
                        todayLog = todayLog,
                        prescriptions = prescriptions,
                        supportMessages = supportMessages,
                        favoriteNames = favoriteNames,
                        babyNames = babyNames,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

// ========================
// 1. ROLE SELECTION SCREEN
// ========================
@Composable
fun RoleSelectionScreen(onRoleSelected: (String) -> Unit) {
    val gradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        // App Minimal Logo Center
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Blessed Motherhood",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "An Islamic pregnancy wellness companion and maternal support platform designed with clinical & spiritual care.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Who is logged into this device?",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Role Option 1: Mother
        RoleChoiceButton(
            title = "Mother / Mother To-Be",
            description = "Track growth, log vitals, reminders, and daily Sunnah steps.",
            icon = Icons.Default.Face,
            onClick = { onRoleSelected("Mother") },
            testTag = "role_mother"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Role Option 2: Husband
        RoleChoiceButton(
            title = "Loving Husband",
            description = "Keep track of up to 4 wives, medicines, appointments & send Duas.",
            icon = Icons.Default.Favorite,
            onClick = { onRoleSelected("Husband") },
            testTag = "role_husband"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Role Option 3: Doctor / Midwife
        RoleChoiceButton(
            title = "Midwife / Doctor",
            description = "Track patient grid sheets, conditions, vitals and publish prescriptions.",
            icon = Icons.Default.MedicalServices,
            onClick = { onRoleSelected("Doctor") },
            testTag = "role_doctor"
        )

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun RoleChoiceButton(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

// =======================
// 2. ONBOARDING SCREEN
// =======================
@Composable
fun OnboardingScreen(
    onSubmit: (UserProfile) -> Unit,
    onSkip: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("26") }
    var currentWeekStr by remember { mutableStateOf("12") }
    var originalWeightStr by remember { mutableStateOf("60") }
    var languageSelected by remember { mutableStateOf("English") }
    var locationCity by remember { mutableStateOf("Karachi") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Set Up Your Companion",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "This allows Blessed: Motherhood to secure personalized week milestones.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Your Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, null) },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = ageStr,
            onValueChange = { ageStr = it },
            label = { Text("Your Age") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = currentWeekStr,
            onValueChange = { currentWeekStr = it },
            label = { Text("Current Pregnancy Week (1 - 40)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = originalWeightStr,
            onValueChange = { originalWeightStr = it },
            label = { Text("Body weight today (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = locationCity,
            onValueChange = { locationCity = it },
            label = { Text("City location (for accurate prayer tracking)") },
            leadingIcon = { Icon(Icons.Default.Map, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val ageVal = ageStr.toIntOrNull() ?: 26
                val weekVal = currentWeekStr.toIntOrNull() ?: 12
                val weightVal = originalWeightStr.toFloatOrNull() ?: 60f
                onSubmit(
                    UserProfile(
                        fullName = fullName,
                        role = "Mother",
                        age = ageVal,
                        pregnancyWeek = weekVal,
                        weight = weightVal,
                        preferredLanguage = languageSelected,
                        city = locationCity,
                        waterGoalGlasses = 8
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("onboarding_submit"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Begin Blessed Journey")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onSkip) {
            Text("Skip and set defaults")
        }
    }
}

// ===================================
// 3. MAIN PORTAL SCAFFOLD CONTAINER
// ===================================
@Composable
fun MainApplicationContent(
    role: String,
    userProfile: UserProfile,
    todayLog: DailyLog?,
    prescriptions: List<Prescription>,
    supportMessages: List<SupportMessage>,
    favoriteNames: List<BabyNameEntity>,
    babyNames: List<BabyNameEntity>,
    viewModel: SakoonViewModel
) {
    var selectedTab by remember { mutableStateOf("dashboard") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == "dashboard",
                    onClick = { selectedTab = "dashboard" },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Home") },
                    modifier = Modifier.testTag("tab_sakoon")
                )

                NavigationBarItem(
                    selected = selectedTab == "spiritual",
                    onClick = { selectedTab = "spiritual" },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Spiritual") },
                    label = { Text("NUR Hub") },
                    modifier = Modifier.testTag("tab_nur")
                )

                NavigationBarItem(
                    selected = selectedTab == "health",
                    onClick = { selectedTab = "health" },
                    icon = { Icon(Icons.Default.FavoriteBorder, contentDescription = "Health") },
                    label = { Text("Vitals") },
                    modifier = Modifier.testTag("tab_vitals")
                )

                NavigationBarItem(
                    selected = selectedTab == "medication",
                    onClick = { selectedTab = "medication" },
                    icon = { Icon(Icons.Default.Medication, contentDescription = "Medication") },
                    label = { Text("Pills") },
                    modifier = Modifier.testTag("tab_pills")
                )

                NavigationBarItem(
                    selected = selectedTab == "info",
                    onClick = { selectedTab = "info" },
                    icon = { Icon(Icons.Default.GridView, contentDescription = "Vaults") },
                    label = { Text("Vaults") },
                    modifier = Modifier.testTag("tab_vaults")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HeaderArea(
                role = role,
                userName = userProfile.fullName,
                onRoleChange = { newRole ->
                    viewModel.selectRole(newRole)
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (role) {
                    "Mother" -> {
                        when (selectedTab) {
                            "dashboard" -> MotherDashboardScreen(todayLog, prescriptions, supportMessages, viewModel)
                            "spiritual" -> NurHubScreen(todayLog, viewModel)
                            "health" -> VitalsScreen(todayLog, userProfile, viewModel)
                            "medication" -> PillsScreen(prescriptions, viewModel)
                            "info" -> VaultsScreen(babyNames, favoriteNames, viewModel)
                        }
                    }
                    "Husband" -> {
                        HusbandDashboardScreen(todayLog, prescriptions, userProfile, viewModel)
                    }
                    "Doctor" -> {
                        DoctorDashboardScreen(userProfile, todayLog, prescriptions, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderArea(role: String, userName: String, onRoleChange: (String) -> Unit) {
    var expandedMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Blessed",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )
            )
            val greetingName = when (role) {
                "Mother" -> "Ummi $userName"
                "Husband" -> "Brother $userName"
                "Doctor" -> "Dr. $userName"
                else -> userName
            }
            Text(
                text = "Assalamualaikum, $greetingName ✨",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
            )
        }

        // Quick Role Changer
        Box {
            IconButton(
                onClick = { expandedMenu = true },
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        CircleShape
                    )
                    .testTag("role_switcher_button")
            ) {
                Icon(
                    imageVector = Icons.Default.SwitchAccount,
                    contentDescription = "Switch Profiles",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            DropdownMenu(
                expanded = expandedMenu,
                onDismissRequest = { expandedMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Mother Profile") },
                    onClick = {
                        expandedMenu = false
                        onRoleChange("Mother")
                    }
                )
                DropdownMenuItem(
                    text = { Text("Husband Profile") },
                    onClick = {
                        expandedMenu = false
                        onRoleChange("Husband")
                    }
                )
                DropdownMenuItem(
                    text = { Text("Doctor Profile") },
                    onClick = {
                        expandedMenu = false
                        onRoleChange("Doctor")
                    }
                )
            }
        }
    }
}

// ========================
// 4. MOTHER DASHBOARD TAB
// ========================
@Composable
fun MotherDashboardScreen(
    todayLog: DailyLog?,
    prescriptions: List<Prescription>,
    supportMessages: List<SupportMessage>,
    viewModel: SakoonViewModel
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsState()
    val appointments by viewModel.appointments.collectAsState()
    val pWeek = userProfile?.pregnancyWeek ?: 12

    val correspondingWeekData = StaticData.timeline.find { it.week == pWeek }
        ?: StaticData.timeline.find { it.week == 12 }!!

    var showJourneyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Welcoming Card (Pregnancy Week Tab) -> Clicking Opens 40 Week Timeline
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showJourneyDialog = true },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = correspondingWeekData.babySizeIcon,
                            fontSize = 32.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pregnancy Week $pWeek ↗",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Your baby represents a ${correspondingWeekData.babySize}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Tap to open and view the full 40-week timeline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hadith and Quranic verse on first page
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ColorGoldDust.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, ColorGoldDust.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, "Star", tint = ColorGoldDust, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Quranic & Hadith Comfort",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "“My Lord, grant me from Yourself a good offspring. Indeed, You are the Hearer of supplication.” (3:38)",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = ColorGoldDust.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Prophet (SAW) said: “Paradise lies beneath the feet of mothers.” (Sunan an-Nasa'i)",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Husband Supportive Notes
        if (supportMessages.isNotEmpty()) {
            val latestMessage = supportMessages.first()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Message",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Urgent note from husband:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "“${latestMessage.messageText}”",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Namaz Checklist Bar on Main screen
        Text(
            text = "Obligatory Prayers Checklist",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val prayers = listOf(
                    "Fajr" to (todayLog?.fajrCompleted ?: false),
                    "Dhuhr" to (todayLog?.dhuhrCompleted ?: false),
                    "Asr" to (todayLog?.asrCompleted ?: false),
                    "Maghrib" to (todayLog?.maghribCompleted ?: false),
                    "Isha" to (todayLog?.ishaCompleted ?: false)
                )
                prayers.forEach { (name, completed) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.toggleNamaz(name) }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (completed) ColorGoldDust else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (completed) {
                                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            } else {
                                Text(name.first().toString(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(name, fontSize = 11.sp, color = if (completed) ColorGoldDust else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual Progress Rings Horizontal Row
        Text(
            text = "Daily Wellness Rings",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val targetG = userProfile?.waterGoalGlasses ?: 8
            val waterLitres = (todayLog?.waterIntakeMl ?: 0) / (targetG * 250f)
            val prayersToday = countPrayers(todayLog) / 5f
            val vitaminsFraction = if (prescriptions.isEmpty()) 1f else prescriptions.count { it.isTakenToday } / prescriptions.size.toFloat()

            ProgressRingIndicator(progress = waterLitres.coerceIn(0f, 1f), color = Color(0xFF3B92CE), label = "Water")
            ProgressRingIndicator(progress = prayersToday, color = ColorGoldDust, label = "Namaz")
            ProgressRingIndicator(progress = vitaminsFraction, color = Color(0xFFC07A7A), label = "Vitamins")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Water Card (Adjustable Goal 8 to 20 classes)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val targetGlasses = userProfile?.waterGoalGlasses ?: 8
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalCafe, "Water", tint = Color(0xFF3B92CE), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Hydration Diary", fontWeight = FontWeight.Bold)
                            val loggedGl = (todayLog?.waterIntakeMl ?: 0) / 250f
                            Text("${String.format("%.1f", loggedGl)} / $targetGlasses glasses (${todayLog?.waterIntakeMl ?: 0} ml)", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.adjustWater(-250) },
                            modifier = Modifier.testTag("water_minus_button")
                        ) {
                            Icon(Icons.Default.RemoveCircleOutline, "-", tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = "${(todayLog?.waterIntakeMl ?: 0) / 250}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        IconButton(
                            onClick = { viewModel.adjustWater(250) },
                            modifier = Modifier.testTag("water_plus_button")
                        ) {
                            Icon(Icons.Default.AddCircle, "+", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val targetGlasses = userProfile?.waterGoalGlasses ?: 8
                    Text("Dehydration Risk Target Plan:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { viewModel.updateWaterGoal(targetGlasses - 1) },
                            enabled = targetGlasses > 8
                        ) {
                            Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("$targetGlasses classes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        TextButton(
                            onClick = { viewModel.updateWaterGoal(targetGlasses + 1) },
                            enabled = targetGlasses < 20
                        ) {
                            Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Medicine Reminder on first page
        Text(
            text = "Medicine Check list",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (prescriptions.isEmpty()) {
                    Text("No prenatals scheduled today. Configure in Medications tab.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    prescriptions.forEach { med ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Checkbox(
                                    checked = med.isTakenToday,
                                    onCheckedChange = { viewModel.togglePrescriptionTaken(med) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(med.medicineName, fontWeight = FontWeight.Bold)
                                    Text("${med.dosage} • Time: ${med.timing}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                            }
                            if (med.frequencyJson.contains("Morning") || med.frequencyJson.contains("Night")) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Due Scheduled", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appointments Reminder on First page
        AppointmentsReminderCard(appointments, viewModel, "Mother")

        Spacer(modifier = Modifier.height(16.dp))

        // Mood Tracker & Kick Button
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Your Maternal Mood Today", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val moods = listOf(
                        "Peaceful" to "🌸",
                        "Blessed" to "✨",
                        "Happy" to "🎀",
                        "Neutral" to "🧸",
                        "Tired" to "🥱",
                        "Anxious" to "🌱"
                    )

                    moods.forEach { (moodName, emoji) ->
                        val isSelected = todayLog?.moodValue == moodName
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { viewModel.updateMood(moodName) }
                                .padding(8.dp)
                        ) {
                            Text(emoji, fontSize = 24.sp)
                            Text(moodName, fontSize = 10.sp, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Emergency Panel Red
        EmergencyFloatingCard(context)

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Comprehensive 40 Weeks pregnancy journey Dialog
    if (showJourneyDialog) {
        Dialog(onDismissRequest = { showJourneyDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(550.dp)
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "40-Week Pregnancy Journey",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { showJourneyDialog = false }) {
                            Icon(Icons.Default.Close, "Close")
                        }
                    }
                    Text("Interactive milestones from cellular blastocyst to baby's full-term birth.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Dynamically generate all 40 weeks list based on staticData gaps
                        items(40) { index ->
                            val currentW = index + 1
                            val weekData = StaticData.timeline.find { it.week == currentW } ?: WeeklyJourney(
                                week = currentW,
                                title = "Continuing Formation Phase",
                                babySize = "Sweet Pea",
                                sizeComparison = "Steady development and safe progression",
                                babySizeIcon = "🌻",
                                babyDevelopment = "The baby's bone structure, heart chambers, and minor nervous links solidify day-by-day.",
                                motherChanges = "Safe hormonal balances and minor fatigue adjustments.",
                                nutritionTip = "Consume iron elements, fresh dates, and high calcium inputs.",
                                sunnahDua = "Praise: 'Allahu Akbar' and invoke protection for the baby.",
                                emotionalWellness = "Remain completely calm and talk warmly to your womb."
                            )

                            val isCurrentWeek = pWeek == currentW

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (isCurrentWeek) 2.dp else 0.dp,
                                        color = if (isCurrentWeek) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentWeek) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = weekData.babySizeIcon,
                                            fontSize = 24.sp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Week ${weekData.week}: ${weekData.title}",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Size of a ${weekData.babySize} (${weekData.sizeComparison})",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = "Development: ${weekData.babyDevelopment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Sunnah Dua / Tip: ${weekData.sunnahDua}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC59F45), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper count prayers completed
fun countPrayers(log: DailyLog?): Int {
    if (log == null) return 0
    var c = 0
    if (log.fajrCompleted) c++
    if (log.dhuhrCompleted) c++
    if (log.asrCompleted) c++
    if (log.maghribCompleted) c++
    if (log.ishaCompleted) c++
    return c
}

// Progress Ring Indicator Component
@Composable
fun ProgressRingIndicator(progress: Float, color: Color, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(6.dp)
    ) {
        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = color.copy(alpha = 0.15f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), fontSize = 11.sp)
    }
}

// Inline appointments list renderer helper
@Composable
fun AppointmentsReminderCard(appointmentsList: List<Appointment>, viewModel: SakoonViewModel, displayRole: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Event, "Calendar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Doctor Appointment Reminders", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (appointmentsList.isEmpty()) {
                Text("No upcoming appointments scheduled yet.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            } else {
                appointmentsList.forEach { appt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${appt.patientName} with ${appt.doctorName}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, "Time", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${appt.appointmentDate} at ${appt.appointmentTime} - Reason: ${appt.condition}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            if (appt.notes.isNotEmpty()) {
                                Text("Remarks: ${appt.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        IconButton(onClick = { viewModel.deleteDoctorAppointment(appt) }) {
                            Icon(Icons.Default.Delete, "Cancel", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                }
            }
        }
    }
}

// =======================
// 5. SPIRITUAL NUR HUB
// =======================
@Composable
fun NurHubScreen(todayLog: DailyLog?, viewModel: SakoonViewModel) {
    var expandedRuling by remember { mutableStateOf<Int?>(null) }
    var selectedTabSpiritual by remember { mutableStateOf("dua") }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = if (selectedTabSpiritual == "dua") 0 else 1) {
            Tab(selected = selectedTabSpiritual == "dua", onClick = { selectedTabSpiritual = "dua" }) {
                Text("Sunnah Duas", modifier = Modifier.padding(14.dp))
            }
            Tab(selected = selectedTabSpiritual == "rulings", onClick = { selectedTabSpiritual = "rulings" }) {
                Text("Islamic Pregnancy Rulings", modifier = Modifier.padding(14.dp))
            }
        }

        if (selectedTabSpiritual == "dua") {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BookmarkBorder, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Recite Duas listed below for fetal protection & simple labor pain reliefs.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                items(StaticData.duas.size) { idx ->
                    val dua = StaticData.duas[idx]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    dua.title,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ColorGoldDust.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(dua.category, fontSize = 9.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                dua.arabic,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(dua.translation, style = MaterialTheme.typography.bodyMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(dua.reference, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Scholarly Dispensations for Expectant Mothers", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                items(StaticData.prayerRulings.size) { idx ->
                    val rule = StaticData.prayerRulings[idx]
                    val isExpanded = expandedRuling == idx
                    Card(
                        onClick = { expandedRuling = if (isExpanded) null else idx },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (idx == 0) "Sitting Prayer Guidance" else if (idx == 1) "Maternal Fatigue Dispensation" else "Spotting & Purification",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null
                                )
                            }
                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ========================
// 6. VITALS & HEALTH SCENE
// ========================
@Composable
fun VitalsScreen(todayLog: DailyLog?, userProfile: UserProfile, viewModel: SakoonViewModel) {
    var weightInput by remember { mutableStateOf(userProfile.weight.toString()) }
    var sysInput by remember { mutableStateOf((todayLog?.systoleBp ?: 120).toString()) }
    var diaInput by remember { mutableStateOf((todayLog?.diastoleBp ?: 80).toString()) }
    var sugarInput by remember { mutableStateOf((todayLog?.sugarLevelMgDl ?: 90f).toString()) }

    // Multi-upload state
    val medicalReports by viewModel.selectedWifeReports.collectAsState()
    var reportTitle by remember { mutableStateOf("") }
    var diagnosticLab by remember { mutableStateOf("") }
    var observationsRecord by remember { mutableStateOf("") }

    // Profile options edition state
    var showProfileEditor by remember { mutableStateOf(false) }
    var pName by remember { mutableStateOf(userProfile.fullName) }
    var pAge by remember { mutableStateOf(userProfile.age.toString()) }
    var pWeek by remember { mutableStateOf(userProfile.pregnancyWeek.toString()) }
    var pBlood by remember { mutableStateOf(userProfile.bloodGroup) }
    var pAllergies by remember { mutableStateOf(userProfile.allergies) }
    var pHighRisk by remember { mutableStateOf(userProfile.isHighRisk) }
    var pDiabetes by remember { mutableStateOf(userProfile.hasDiabetes) }
    var pThyroid by remember { mutableStateOf(userProfile.hasThyroid) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Core Profile view & edit section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pregnancy Health Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { showProfileEditor = !showProfileEditor }) {
                        Text(if (showProfileEditor) "Collapse" else "Update Options")
                    }
                }

                if (!showProfileEditor) {
                    Text("Gestational Patient Name: ${userProfile.fullName}", fontWeight = FontWeight.SemiBold)
                    Text("Blood Group: ${userProfile.bloodGroup} • Age: ${userProfile.age} Check")
                    Text("Pregnancy Phase: Week ${userProfile.pregnancyWeek}")
                    Text("Chronic Conditions: " +
                            (if (userProfile.hasDiabetes) "Gestational Diabetes (Sugar) " else "") +
                            (if (userProfile.hasThyroid) "Thyroid " else "") +
                            if (!userProfile.hasDiabetes && !userProfile.hasThyroid) "None Tracked" else ""
                    )
                    if (userProfile.allergies.isNotEmpty()) {
                        Text("Allergies: ${userProfile.allergies}", color = Color.Red.copy(alpha = 0.7f))
                    }
                } else {
                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Maternal Full Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        OutlinedTextField(value = pAge, onValueChange = { pAge = it }, label = { Text("Age") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(value = pWeek, onValueChange = { pWeek = it }, label = { Text("Milestone Week") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = pBlood, onValueChange = { pBlood = it }, label = { Text("Blood Group (e.g. A+, B-, O-)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = pAllergies, onValueChange = { pAllergies = it }, label = { Text("Allergies") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pHighRisk, onCheckedChange = { pHighRisk = it })
                        Text("High Pregnancy Risk Profile ⚠️")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pDiabetes, onCheckedChange = { pDiabetes = it })
                        Text("Gestational Diabetes status")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pThyroid, onCheckedChange = { pThyroid = it })
                        Text("Thyroid imbalance history")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val updatedPr = userProfile.copy(
                                fullName = pName,
                                age = pAge.toIntOrNull() ?: userProfile.age,
                                pregnancyWeek = pWeek.toIntOrNull() ?: userProfile.pregnancyWeek,
                                bloodGroup = pBlood,
                                allergies = pAllergies,
                                isHighRisk = pHighRisk,
                                hasDiabetes = pDiabetes,
                                hasThyroid = pThyroid
                            )
                            viewModel.updateWifeProfile(updatedPr)
                            showProfileEditor = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Profile Choices")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Kick Counter Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Baby Kick Counter (Fetal health)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Target check: 10 kicks in 2 restful hours per day",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${todayLog?.kicksCounted ?: 0}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Kicks Felt Today", style = MaterialTheme.typography.bodyLarge)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.trackKicks() },
                        modifier = Modifier
                            .weight(2f)
                            .height(48.dp)
                            .testTag("kick_count_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Log Kick", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = { viewModel.resetKicks() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Vitals Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Log Vitals Tracker",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = sysInput,
                        onValueChange = { sysInput = it },
                        label = { Text("BP Systolic") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedTextField(
                        value = diaInput,
                        onValueChange = { diaInput = it },
                        label = { Text("BP Diastolic") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = sugarInput,
                    onValueChange = { sugarInput = it },
                    label = { Text("Sugar Level (mg/dL)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val w = weightInput.toFloatOrNull() ?: userProfile.weight
                        val sys = sysInput.toIntOrNull() ?: 120
                        val dia = diaInput.toIntOrNull() ?: 80
                        val sug = sugarInput.toFloatOrNull() ?: 90.0f
                        viewModel.updateVitals(w, sys, dia, sug)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_vitals_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Vitals Metrics")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Profile & Lab PDF Report uploads section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.UploadFile, "Upload", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Medical Lab Reports Upload", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Text("Digitize your clinical blood challenges & scan files for midwife reference.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(value = reportTitle, onValueChange = { reportTitle = it }, label = { Text("Report Title (e.g. Glucose test)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    OutlinedTextField(value = diagnosticLab, onValueChange = { diagnosticLab = it }, label = { Text("Lab Name") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = observationsRecord, onValueChange = { observationsRecord = it }, label = { Text("Observations (Observations notes)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (reportTitle.isNotBlank()) {
                            viewModel.addMedicalReport(
                                title = reportTitle,
                                date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                                lab = if (diagnosticLab.isBlank()) "Blessed Laboratory Services" else diagnosticLab,
                                observations = observationsRecord,
                                attachment = "Scan_Document_Checked_Signed.pdf"
                            )
                            reportTitle = ""
                            diagnosticLab = ""
                            observationsRecord = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudUpload, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload and Certify Lab report")
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                Spacer(modifier = Modifier.height(10.dp))

                Text("Available Digital Uploads:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                if (medicalReports.isEmpty()) {
                    Text("No lab reports uploaded yet.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    medicalReports.forEach { rep ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rep.reportTitle, fontWeight = FontWeight.SemiBold)
                                    Text("${rep.diagnosticLab} • Date: ${rep.date}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text("Observations: ${rep.observations}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    Text("Attachment: 📄 ${rep.attachmentName}", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { viewModel.deleteMedicalReport(rep) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.Red.copy(alpha = 0.5f))
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Contraction Timer Component
        ContractionTimerWidget()
    }
}

@Composable
fun ContractionTimerWidget() {
    var timerRunning by remember { mutableStateOf(false) }
    var durationSec by remember { mutableStateOf(0) }
    var logs = remember { mutableStateListOf<String>() }

    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            while (true) {
                delay(1000)
                durationSec++
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timer, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Labor Contraction Clock", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text("Track contraction gaps so you can prepare for hospital transit timely.", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format("%02d:%02d", durationSec / 60, durationSec % 60),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (timerRunning) {
                            // Stop & log
                            val stamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                            logs.add(0, "Contraction at $stamp length: $durationSec seconds")
                            durationSec = 0
                        }
                        timerRunning = !timerRunning
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerRunning) Color(0xFFC07A7A) else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (timerRunning) "Stop and Log Clock" else "Start Contraction timer")
                }
            }

            if (logs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Recent Clock Logs:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Column(modifier = Modifier.fillMaxWidth().height(100.dp).verticalScroll(rememberScrollState())) {
                    logs.forEach { logText ->
                        Text("• $logText", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}

// =====================================
// 7. MEDICATIONS TAB (PILLS SCREEN)
// =====================================
@Composable
fun PillsScreen(prescriptions: List<Prescription>, viewModel: SakoonViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }
    var medName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("1 Tablet") }
    var timing by remember { mutableStateOf("After Meal") }
    var notes by remember { mutableStateOf("") }

    // Due-time checkboxes checklist
    var morningChecked by remember { mutableStateOf(true) }
    var afternoonChecked by remember { mutableStateOf(false) }
    var nightChecked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Medication Planner",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .testTag("add_medication_fab_trigger")
            ) {
                Icon(Icons.Default.Add, "Add Med", tint = Color.White)
            }
        }

        Text(
            text = "Track safe vitamins, minerals & prescribed medicines with check-times.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (prescriptions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Medication,
                        "Omit",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No prenatals configured. Tap + to add vitamins.")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(prescriptions) { med ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (med.isTakenToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            else Color(0xFFC07A7A).copy(alpha = 0.15f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (med.isTakenToday) Icons.Default.CheckCircle else Icons.Default.Circle,
                                        contentDescription = null,
                                        tint = if (med.isTakenToday) MaterialTheme.colorScheme.primary else Color(0xFFC07A7A)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(med.medicineName, fontWeight = FontWeight.Bold)
                                        if (med.prescriberName != "Self") {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(ColorGoldDust.copy(alpha = 0.15f))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text("Midwife Directed", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text("Dose: ${med.dosage} • Timing: ${med.timing}", style = MaterialTheme.typography.bodySmall)
                                    Text("Times: ${med.frequencyJson.replace("\"", "").replace("[", "").replace("]", "")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row {
                                IconButton(onClick = { viewModel.togglePrescriptionTaken(med) }) {
                                    Icon(
                                        imageVector = if (med.isTakenToday) Icons.Default.Undo else Icons.Default.Check,
                                        contentDescription = "Complete Taken",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteMedication(med) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.Gray.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add Medication Planner") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = medName,
                            onValueChange = { medName = it },
                            label = { Text("Pill / Vitamin Name") },
                            modifier = Modifier.fillMaxWidth().testTag("add_med_name_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = dosage,
                            onValueChange = { dosage = it },
                            label = { Text("Dosage (e.g. 5mg, 1 Capsule)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = timing,
                            onValueChange = { timing = it },
                            label = { Text("Timing guidelines (After meal / Empty stomach)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Special notes") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Medicine checklist of due times
                        Text("Select Times Check: (Due checklist)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = morningChecked, onCheckedChange = { morningChecked = it })
                                Text("Morning", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = afternoonChecked, onCheckedChange = { afternoonChecked = it })
                                Text("Noon", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = nightChecked, onCheckedChange = { nightChecked = it })
                                Text("Night", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (medName.isNotBlank()) {
                                val dueTimes = mutableListOf<String>()
                                if (morningChecked) dueTimes.add("Morning")
                                if (afternoonChecked) dueTimes.add("Afternoon")
                                if (nightChecked) dueTimes.add("Night")
                                if (dueTimes.isEmpty()) dueTimes.add("As needed")

                                viewModel.addNewMedicationWithTimes(medName, dosage, timing, notes, dueTimes, "Self", 1)
                                medName = ""
                                showAddDialog = false
                            }
                        },
                        modifier = Modifier.testTag("add_medication_submit_button")
                    ) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// ===============================================
// 8. VAULTS TAB (BABY NAMES, DIETS, INTEL ASSIST)
// ===============================================
@Composable
fun VaultsScreen(
    babyNames: List<BabyNameEntity>,
    favoriteNames: List<BabyNameEntity>,
    viewModel: SakoonViewModel
) {
    var selectedSubTab by remember { mutableStateOf("names") }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = if (selectedSubTab == "names") 0 else if (selectedSubTab == "diet") 1 else 2) {
            Tab(selected = selectedSubTab == "names", onClick = { selectedSubTab = "names" }, modifier = Modifier.testTag("vault_names_tab")) {
                Text("Names Vault", modifier = Modifier.padding(14.dp))
            }
            Tab(selected = selectedSubTab == "diet", onClick = { selectedSubTab = "diet" }) {
                Text("Diets Planner", modifier = Modifier.padding(14.dp))
            }
            Tab(selected = selectedSubTab == "assistant", onClick = { selectedSubTab = "assistant" }, modifier = Modifier.testTag("vault_ai_tab")) {
                Text("Pregnancy AI", modifier = Modifier.padding(14.dp))
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedSubTab) {
                "names" -> BabyNamesVaultComponent(babyNames, favoriteNames, viewModel)
                "diet" -> DietsPlannerComponent()
                "assistant" -> PregnancyAIAssistantComponent(viewModel)
            }
        }
    }
}

@Composable
fun BabyNamesVaultComponent(
    babyNames: List<BabyNameEntity>,
    favoriteNames: List<BabyNameEntity>,
    viewModel: SakoonViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGenderFilter by remember { mutableStateOf("All") }

    // Option to add custom names logic
    var customNameInput by remember { mutableStateOf("") }
    var customMeaningInput by remember { mutableStateOf("") }
    var customArabicRoot by remember { mutableStateOf("") }
    var customGender by remember { mutableStateOf("Boys") }
    var showAddForm by remember { mutableStateOf(false) }

    // Delete Suggestions Mode Selection
    var deleteSuggestionsMode by remember { mutableStateOf(false) }

    val filteredList = babyNames.filter {
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) || it.meaning.contains(searchQuery, ignoreCase = true)
        val matchesGender = selectedGenderFilter == "All" || it.gender == selectedGenderFilter
        matchesSearch && matchesGender
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search delicate Islamic names") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.weight(1f).testTag("name_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { deleteSuggestionsMode = !deleteSuggestionsMode },
                modifier = Modifier.background(if (deleteSuggestionsMode) Color.Red.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), CircleShape)
            ) {
                Icon(Icons.Default.DeleteSweep, "Delete Mode Toggle", tint = if (deleteSuggestionsMode) Color.Red else MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Boys", "Girls").forEach { filter ->
                    FilterChip(
                        selected = selectedGenderFilter == filter,
                        onClick = { selectedGenderFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }

            TextButton(onClick = { showAddForm = !showAddForm }) {
                Text(if (showAddForm) "Hide Form" else "+ Custom Name")
            }
        }

        if (showAddForm) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Add Custom Name to database", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = customNameInput, onValueChange = { customNameInput = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = customArabicRoot, onValueChange = { customArabicRoot = it }, label = { Text("Arabic calligraphy") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = customMeaningInput, onValueChange = { customMeaningInput = it }, label = { Text("Meaning") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = customGender == "Boys", onClick = { customGender = "Boys" })
                            Text("Boy")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = customGender == "Girls", onClick = { customGender = "Girls" })
                            Text("Girl")
                        }
                    }

                    Button(
                        onClick = {
                            if (customNameInput.isNotBlank()) {
                                viewModel.addCustomBabyName(
                                    name = customNameInput,
                                    gender = customGender,
                                    meaning = customMeaningInput,
                                    origin = "Custom Upload",
                                    arabicRoot = customArabicRoot
                                )
                                customNameInput = ""
                                customMeaningInput = ""
                                customArabicRoot = ""
                                showAddForm = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("Save Custom Name")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (deleteSuggestionsMode) {
            Text(
                text = "⚠️ DELETE SUGGESTIONS MODE ENABLED. Tapping trash will permanently remove suggestion.",
                color = Color.Red,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No matching names found in database.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList) { nameObj ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        nameObj.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (nameObj.gender == "Boys") Color(0xFF3B92CE) else Color(0xFFC07A7A)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "(${nameObj.arabicRoot})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (deleteSuggestionsMode) {
                                        IconButton(onClick = { viewModel.deleteBabyName(nameObj) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.Red
                                            )
                                        }
                                    } else {
                                        IconButton(onClick = { viewModel.toggleNameFavorite(nameObj) }) {
                                            Icon(
                                                imageVector = if (nameObj.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Save",
                                                tint = if (nameObj.isFavorite) Color(0xFFC07A7A) else Color.Gray
                                            )
                                        }
                                    }
                                }
                            }

                            Text(nameObj.meaning, style = MaterialTheme.typography.bodyMedium)
                            Text("Origin: ${nameObj.origin} • Appearance: ${nameObj.quranicAppearance}", fontSize = 11.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Saved Priority Voting System (0 - 5 stars)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Priority level: ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                (1..5).forEach { star ->
                                    Icon(
                                        imageVector = if (nameObj.priorityScore >= star) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Priority",
                                        tint = if (nameObj.priorityScore >= star) ColorGoldDust else Color.Gray,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.setBabyNamePriority(nameObj, star) }
                                    )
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
fun DietsPlannerComponent() {
    var selectedCategory by remember { mutableStateOf("Summer") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf("Summer", "Winter", "Pakistani Desi", "Sunnah", "Avoid")
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val dietList = StaticData.dietPlans.filter { it.category == selectedCategory }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(dietList) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedCategory == "Avoid") Color(0xFFFBEAEA) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.foodName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedCategory == "Avoid") Color.Red else MaterialTheme.colorScheme.primary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(item.category, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.benefit, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun PregnancyAIAssistantComponent(viewModel: SakoonViewModel) {
    val responseText by viewModel.assistantResponse.collectAsState()
    val loading by viewModel.assistantLoading.collectAsState()
    var prompt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Islamic & Clinical AI Assistant", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Powered by Server-side Gemini for custom safe advice.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Query Output Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (loading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Consulting Blessed AI references...", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                } else if (responseText.isNotEmpty()) {
                    Text(responseText, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        "Ask any question regarding: safe pregnancy diets, Sunnah remedies, fatigue dispensations, labor milestones or custom names meaning.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Consult Blessed Companion AI...") },
                modifier = Modifier.weight(1f).testTag("gemini_prompt_input"),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (prompt.isNotBlank()) {
                        viewModel.askGemini(prompt)
                        prompt = ""
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .testTag("gemini_send_btn")
            ) {
                Icon(Icons.Default.Send, "Send", tint = Color.White)
            }
        }
    }
}

// ==============================
// 9. HUSBAND SUPPORT MODE SCREEN
// ==============================
@Composable
fun HusbandDashboardScreen(
    todayLog: DailyLog?,
    prescriptions: List<Prescription>,
    userProfile: UserProfile,
    viewModel: SakoonViewModel
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var inputCustomMessage by remember { mutableStateOf("") }

    // Polygamous wife tracking values
    val currentWifeId by viewModel.selectedWifeId.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()
    val activeWifeProfile by viewModel.selectedWifeProfile.collectAsState()
    val activeWifeLog by viewModel.selectedWifeTodayLog.collectAsState()
    val activeWifeMeds by viewModel.selectedWifePrescriptions.collectAsState()
    val activeWifeAppts by viewModel.selectedWifeAppointments.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Multi-wives Tab selector representing up to 4 wives maximum
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Track Wives Hub (Max 4 wives tracking)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val wifeNames = listOf("Wife 1 (Amina)", "Wife 2 (Fatima)", "Wife 3 (Aisha)", "Wife 4 (Mariam)")
                    for (i in 1..4) {
                        val isSelected = currentWifeId == i
                        val matchingProf = allProfiles.find { it.id == i }
                        val dName = matchingProf?.fullName ?: "Wife $i"
                        Button(
                            onClick = { viewModel.selectWife(i) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("wife_selector_$i"),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = dName.substringBefore(" "),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Core Tracking profile details of selected wife
        val activeName = activeWifeProfile?.fullName ?: "Wife 1"
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, "Profile", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Vitals Sheet: $activeName",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("• BLOOD GROUP: ${activeWifeProfile?.bloodGroup ?: "Not Specified"}", fontWeight = FontWeight.Bold)
                Text("• GESTATIONAL PROGRESSION: Pregnancy Week ${activeWifeProfile?.pregnancyWeek ?: 12}")
                Text("• PREGNANCY CONSTITUTION: ${if (activeWifeProfile?.isHighRisk == true) "⚠️ High Risk Monitoring" else "Normal Pregnancy"}", color = if (activeWifeProfile?.isHighRisk == true) Color.Red else Color.Unspecified)
                Text("• AGE: ${activeWifeProfile?.age ?: 26} Years Old Check")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Vitals Overview Row of selected wife
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val loggedWater = activeWifeLog?.waterIntakeMl ?: 0
            val goalWater = (activeWifeProfile?.waterGoalGlasses ?: 8) * 250
            StatusIndicatorCard(
                label = "Water Intake",
                value = "$loggedWater / $goalWater ml",
                tint = Color(0xFF3B92CE),
                modifier = Modifier.weight(1f)
            )
            StatusIndicatorCard(
                label = "Salah Completed",
                value = "${countPrayers(activeWifeLog)}/5 Prayers",
                tint = ColorGoldDust,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusIndicatorCard(
                label = "Maternal Mood",
                value = activeWifeLog?.moodValue ?: "No Entry yet",
                tint = Color(0xFFC07A7A),
                modifier = Modifier.weight(1f)
            )
            val weekVal = activeWifeProfile?.pregnancyWeek ?: 12
            val journeyData = StaticData.timeline.find { it.week == weekVal } ?: StaticData.timeline[0]
            StatusIndicatorCard(
                label = "Baby Size (Journey)",
                value = "Size: ${journeyData.babySize}",
                tint = Color(0xFF5A6961),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Medicine reminder Alerts for selected wife
        val missedMeds = activeWifeMeds.filter { !it.isTakenToday }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (missedMeds.isNotEmpty()) Color(0xFFFBEAEA) else Color(0xFFEAFBEA)),
            border = BorderStroke(1.dp, if (missedMeds.isNotEmpty()) Color(0xFFE29B9B) else Color(0xFF9BE29E))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (missedMeds.isNotEmpty()) {
                    Text("⚠️ Missed Dose Warning of $activeName", color = Color(0xFF8A5C5C), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    missedMeds.forEach { med ->
                        Text("• She has NOT taken her: ${med.medicineName} (${med.dosage}) due times: ${med.timing} yet.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Text("✅ $activeName Medications completed", color = Color(0xFF5C8A60), fontWeight = FontWeight.Bold)
                    Text("Excellent, she has completed standard safe vitals & vitamins for today.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appointments Reminder and Check-up tracker
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Event, "Calendar", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check-up Reminders ($activeName)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Text("Stay coordinated with upcoming midwife visits.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))

                if (activeWifeAppts.isEmpty()) {
                    Text("No upcoming doctor visits.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    activeWifeAppts.forEach { appt ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(appt.doctorName, fontWeight = FontWeight.Bold)
                                Text("${appt.appointmentDate} at ${appt.appointmentTime} - Reason: ${appt.condition}", style = MaterialTheme.typography.bodySmall)
                                if (appt.notes.isNotEmpty()) {
                                    Text("Note: ${appt.notes}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Encouragement & Support message Station
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Encouragement & Support Station", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Send a preset blessing support card or write custom note.", style = MaterialTheme.typography.bodySmall)

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickDuas = listOf(
                        "May Allah grant you easy labor and relief! ❤️",
                        "May Allah protect you and our precious baby.",
                        "Please rest, I am doing all home chores, Ummi."
                    )

                    quickDuas.forEach { text ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                                .clickable {
                                    viewModel.sendEncouragement(text)
                                    inputCustomMessage = ""
                                }
                                .padding(10.dp)
                        ) {
                            Text(text, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputCustomMessage,
                    onValueChange = { inputCustomMessage = it },
                    label = { Text("Write custom support card...") },
                    modifier = Modifier.fillMaxWidth().testTag("husband_encourage_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (inputCustomMessage.isNotBlank()) {
                            viewModel.sendEncouragement(inputCustomMessage)
                            inputCustomMessage = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("husband_send_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Push Support Message")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        EmergencyFloatingCard(context)
    }
}

@Composable
fun StatusIndicatorCard(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = tint)
        }
    }
}

// ============================
// 10. CLINICIAN & DOCTOR PANEL
// ============================
@Composable
fun DoctorDashboardScreen(
    userProfile: UserProfile,
    todayLog: DailyLog?,
    prescriptions: List<Prescription>,
    viewModel: SakoonViewModel
) {
    val scrollState = rememberScrollState()
    val allPatients by viewModel.allProfiles.collectAsState()
    val allAppointments by viewModel.appointments.collectAsState()
    val allReports by viewModel.medicalReports.collectAsState()

    var selectedPatientId by remember { mutableStateOf<Int?>(null) }
    val activeSelection = allPatients.find { it.id == selectedPatientId }

    // Prescription publishing state
    var newPillName by remember { mutableStateOf("") }
    var scaleDosage by remember { mutableStateOf("1 Tablet") }
    var spacingMeal by remember { mutableStateOf("After Meal") }
    var docNote by remember { mutableStateOf("") }
    var mChecked by remember { mutableStateOf(true) }
    var aChecked by remember { mutableStateOf(false) }
    var nChecked by remember { mutableStateOf(false) }

    // Appointment addition state
    var apptDocName by remember { mutableStateOf("") }
    var apptDate by remember { mutableStateOf("") }
    var apptTime by remember { mutableStateOf("11:00") }
    var apptReason by remember { mutableStateOf("") }
    var showAddApptForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Doctor & Midwife Care Portal",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Track high risk conditions, chronic metrics and publish digital prescriptions.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // PATIENT LIST TABLE/GRID
        Text("Active Patient Monitoring Grid", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Columns: Name • Week • Appointment • Condition (Tap Row to Open Details)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))

        // Table Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Name", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
            Text("Week", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text("Appointment", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(2f))
            Text("Condition", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
        }

        // Table Rows
        allPatients.forEach { pat ->
            val appt = allAppointments.find { it.wifeId == pat.id }
            val apptDisplay = if (appt != null) "${appt.appointmentDate} (${appt.appointmentTime})" else "No Visit"
            val isSelected = selectedPatientId == pat.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { selectedPatientId = pat.id },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pat.fullName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1.5f))
                    Text("Week ${pat.pregnancyWeek}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(apptDisplay, style = MaterialTheme.typography.bodySmall, maxLines = 1, modifier = Modifier.weight(2f))
                    
                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (pat.isHighRisk) Color(0xFFFBEAEA) else Color(0xFFEAFBEA))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (pat.isHighRisk) "⚠️ High Risk" else "Normal",
                            color = if (pat.isHighRisk) Color.Red else Color(0xFF326E3C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SELECTED PATIENT DETAIL SHEET
        if (activeSelection != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Complete Info: ${activeSelection.fullName}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = { selectedPatientId = null }) {
                            Icon(Icons.Default.Close, "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("• GESTATIONAL AGE: Week ${activeSelection.pregnancyWeek} Progression")
                    Text("• CHRONIC ISSUES: Gestational Diabetes: ${if (activeSelection.hasDiabetes) "Verified ⚠️" else "Negative"}, Thyroid: ${if (activeSelection.hasThyroid) "Positive" else "Negative"}")
                    Text("• WEIGHED MASS: ${activeSelection.weight} kg")
                    Text("• BLOOD GROUP: ${activeSelection.bloodGroup}")
                    if (activeSelection.allergies.isNotEmpty()) {
                        Text("• ALLERGIES LISTED: ${activeSelection.allergies}", color = Color.Red.copy(alpha = 0.7f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Patient's Digitized Lab Reports
                    val patientReports = allReports.filter { it.wifeId == activeSelection.id }
                    Text("Digital Certified Lab Results:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    if (patientReports.isEmpty()) {
                        Text("No upload files recorded.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    } else {
                        patientReports.forEach { rep ->
                            Text("📁 ${rep.reportTitle} (${rep.diagnosticLab}) - Observations: ${rep.observations}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Publish direct custom script of selected patient
                    Text("Publish Direct Prescription to patient:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newPillName, onValueChange = { newPillName = it }, label = { Text("Pill / Vitamin Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Row {
                        OutlinedTextField(value = scaleDosage, onValueChange = { scaleDosage = it }, label = { Text("Dosage") }, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(value = spacingMeal, onValueChange = { spacingMeal = it }, label = { Text("Meal spacing") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = docNote, onValueChange = { docNote = it }, label = { Text("Special directives") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Due checklists:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = mChecked, onCheckedChange = { mChecked = it })
                            Text("Morning", fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = aChecked, onCheckedChange = { aChecked = it })
                            Text("Noon", fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = nChecked, onCheckedChange = { nChecked = it })
                            Text("Night", fontSize = 11.sp)
                        }
                    }

                    Button(
                        onClick = {
                            if (newPillName.isNotBlank()) {
                                val times = mutableListOf<String>()
                                if (mChecked) times.add("Morning")
                                if (aChecked) times.add("Afternoon")
                                if (nChecked) times.add("Night")
                                if (times.isEmpty()) times.add("Morning")

                                viewModel.addNewMedicationWithTimes(
                                    name = newPillName,
                                    dosage = scaleDosage,
                                    timing = spacingMeal,
                                    notes = docNote,
                                    times = times,
                                    prescriber = "Dr. Khan (Midwife Clinic)",
                                    targetWifeId = activeSelection.id
                                )
                                newPillName = ""
                                docNote = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Publish Direct Prescription")
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Schedule New Midwife Appointment Form
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Schedule Midwife Visit Care:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { showAddApptForm = !showAddApptForm }) {
                            Text(if (showAddApptForm) "Hide Form" else "Add Visit Form")
                        }
                    }

                    if (showAddApptForm) {
                        OutlinedTextField(value = apptDocName, onValueChange = { apptDocName = it }, label = { Text("Clinician / Clinic Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(4.dp))
                        Row {
                            OutlinedTextField(value = apptDate, onValueChange = { apptDate = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(4.dp))
                            OutlinedTextField(value = apptTime, onValueChange = { apptTime = it }, label = { Text("Time (HH:MM)") }, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(value = apptReason, onValueChange = { apptReason = it }, label = { Text("Reason / Condition") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (apptDocName.isNotBlank() && apptDate.isNotBlank()) {
                                    viewModel.createDoctorAppointment(
                                        patientName = activeSelection.fullName,
                                        doctorName = apptDocName,
                                        date = apptDate,
                                        time = apptTime,
                                        condition = apptReason,
                                        notes = "Booked via Clinician Panel Reference",
                                        targetWifeId = activeSelection.id
                                    )
                                    apptDocName = ""
                                    apptDate = ""
                                    apptReason = ""
                                    showAddApptForm = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Confirm Appointment Visit")
                        }
                    }
                }
            }
        }
    }
}

// =============================
// 11. EMERGENCY CARD FLOATING
// =============================
@Composable
fun EmergencyFloatingCard(context: Context) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("emergency_floating_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE8E8)),
        border = BorderStroke(1.5.dp, Color(0xFFD63333).copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.MedicalServices,
                    contentDescription = "Hospital",
                    tint = Color(0xFFD63333),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    "Emergency Maternal Mode",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9E1F1F),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Instantly dial husband, your midwife doctor, emergency crew or discover closest ER.",
                color = Color(0xFF7A2020),
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4 Column Call buttons representing full emergency support features
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Call Husband
                    Button(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:+923001234567")
                            }
                            context.startActivity(dialIntent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD63333))
                    ) {
                        Icon(Icons.Default.Favorite, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Husband", color = Color.White, fontSize = 11.sp)
                    }

                    // Call Doctor
                    Button(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:+923219876543")
                            }
                            context.startActivity(dialIntent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD63333))
                    ) {
                        Icon(Icons.Default.MedicalServices, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Doctor", color = Color.White, fontSize = 11.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Call 1122 Helpline
                    Button(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:1122")
                            }
                            context.startActivity(dialIntent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD63333))
                    ) {
                        Icon(Icons.Default.Phone, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dial 1122", color = Color.White, fontSize = 11.sp)
                    }

                    // Discover Nearest ER Map Routing
                    OutlinedButton(
                        onClick = {
                            val mapsIntentUri = Uri.parse("geo:30.3753,69.3451?q=maternity+hospital")
                            val mapIntent = Intent(Intent.ACTION_VIEW, mapsIntentUri).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            try {
                                context.startActivity(mapIntent)
                            } catch (e: Exception) {
                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/maternity+hospital"))
                                context.startActivity(webIntent)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF9E1F1F)),
                        border = BorderStroke(1.dp, Color(0xFFE29B9B))
                    ) {
                        Icon(Icons.Default.Map, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ER Routes", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
