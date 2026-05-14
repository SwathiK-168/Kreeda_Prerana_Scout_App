@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.kreeda_prerana_scout.ui

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.kreeda_prerana_scout.data.Athlete
import com.example.kreeda_prerana_scout.data.Trial
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Premium Sports Theme Colors
val SportsBlue = Color(0xFF1565C0)
val SportsGold = Color(0xFFFFC107)
val SportsLightBlue = Color(0xFF42A5F5)
val SportsBackground = Color(0xFFF8F9FA)
val DangerRed = Color(0xFFD32F2F)

// Sports Theme Gradient
val SportsGradient = Brush.verticalGradient(
    colors = listOf(SportsBlue, SportsLightBlue)
)

@Composable
fun commonTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = SportsBlue,
    unfocusedBorderColor = Color.LightGray,
    cursorColor = SportsBlue,
    focusedLabelColor = SportsBlue,
    unfocusedLabelColor = Color.Gray
)

val commonTextStyle = TextStyle(color = Color.Black, fontSize = 16.sp)

@Composable
fun ScreenWrapper(
    title: String,
    navController: NavController,
    showBack: Boolean = true,
    isRoot: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White) },
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = { 
                            if (isRoot) {
                                (context as? Activity)?.finish()
                            } else {
                                navController.popBackStack() 
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SportsBlue)
            )
        },
        floatingActionButton = floatingActionButton,
        containerColor = SportsBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            content(padding)
        }
    }
}

@Composable
fun RegistrationScreen(navController: NavController, viewModel: AppViewModel) {
    var coachId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var schoolName by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(SportsGradient)) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Coach Registration", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Spacer(modifier = Modifier.height(32.dp))
            Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(80.dp), tint = SportsGold)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = coachId, onValueChange = { coachId = it },
                label = { Text("Set Coach ID") },
                modifier = Modifier.fillMaxWidth(),
                colors = commonTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                textStyle = commonTextStyle
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Set Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = commonTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                textStyle = commonTextStyle
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = schoolName, onValueChange = { schoolName = it },
                label = { Text("School/Academy Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = commonTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                textStyle = commonTextStyle
            )

            if (showError.isNotEmpty()) {
                Text(showError, color = Color.White, modifier = Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    if (coachId.isBlank() || password.isBlank() || schoolName.isBlank()) {
                        showError = "All fields are required"
                    } else {
                        scope.launch {
                            val success = viewModel.registerUser(coachId, password, schoolName)
                            if (success) {
                                navController.popBackStack()
                            } else {
                                showError = "Coach ID already taken"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SportsGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CREATE ACCOUNT", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun LoginScreen(navController: NavController, viewModel: AppViewModel) {
    var coachId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(SportsGradient)) {
        IconButton(
            onClick = { (context as? Activity)?.finish() },
            modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Exit", tint = Color.White)
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.SportsScore, null, modifier = Modifier.size(120.dp), tint = SportsGold)
            Text("KREEDA-PRERANA", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text("SCOUT: TALENT TRACKER", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            
            Spacer(modifier = Modifier.height(48.dp))

            OutlinedTextField(
                value = coachId, onValueChange = { coachId = it },
                label = { Text("Coach ID") },
                modifier = Modifier.fillMaxWidth(),
                colors = commonTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                textStyle = commonTextStyle
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = commonTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                textStyle = commonTextStyle
            )

            if (showError) {
                Text("Incorrect Coach ID or Password", color = Color.White, modifier = Modifier.padding(top = 12.dp), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    scope.launch {
                        if (viewModel.authenticate(coachId, password)) {
                            viewModel.setLoggedIn(true)
                            navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                        } else {
                            showError = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SportsGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("LOGIN", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { navController.navigate("registration") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CREATE NEW COACH ACCOUNT", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DashboardScreen(navController: NavController, viewModel: AppViewModel) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirm Logout", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.setLoggedIn(false)
                        navController.navigate("login") { popUpTo("dashboard") { inclusive = true } }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("LOGOUT", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    ScreenWrapper(
        title = "Dashboard",
        navController = navController,
        showBack = true,
        isRoot = true,
        actions = {
            IconButton(onClick = { showLogoutDialog = true }) {
                Icon(Icons.AutoMirrored.Filled.Logout, "Logout", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Digital Scout Overview", style = MaterialTheme.typography.headlineSmall, color = SportsBlue)
            Spacer(modifier = Modifier.height(24.dp))
            
            DashboardCard("Athlete Profiles", Icons.Default.Person, "Manage Student Roster") { navController.navigate("athlete_list") }
            DashboardCard("Trial Logger", Icons.Default.Timer, "Precision Timing & Distance") { navController.navigate("trial_logger") }
            DashboardCard("Batch Entry", Icons.Default.Groups, "Enter Records for Full Class") { navController.navigate("batch_entry") }
            DashboardCard("Leaderboard", Icons.Default.Leaderboard, "School Performance Rankings") { navController.navigate("leaderboard") }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("LOGOUT COACH ACCOUNT", color = Color.White, fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SportsGold.copy(alpha = 0.1f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, SportsGold)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = SportsBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Identify Rural Talent by logging standard athletic tests regularly.", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun DashboardCard(title: String, icon: ImageVector, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, modifier = Modifier.size(44.dp), tint = SportsBlue)
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(title, fontWeight = FontWeight.Black, fontSize = 20.sp, color = SportsBlue)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun AthleteListScreen(viewModel: AppViewModel, navController: NavController) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    val filteredAthletes = athletes.filter { it.name.contains(searchQuery, ignoreCase = true) }

    ScreenWrapper("Athlete Roster", navController, floatingActionButton = {
        FloatingActionButton(onClick = { navController.navigate("add_athlete") }, containerColor = SportsBlue, contentColor = Color.White) {
            Icon(Icons.Default.PersonAdd, "Add")
        }
    }) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it },
                placeholder = { Text("Search by name...") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                leadingIcon = { Icon(Icons.Default.Search, null, tint = SportsBlue) },
                colors = commonTextFieldColors(),
                textStyle = commonTextStyle
            )
            if (filteredAthletes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No athletes found.", color = Color.Gray)
                }
            } else {
                LazyColumn {
                    items(filteredAthletes) { athlete ->
                        ListItem(
                            headlineContent = { Text(athlete.name, fontWeight = FontWeight.Bold, color = SportsBlue) },
                            supportingContent = { Text("${athlete.age} yrs • ${athlete.primarySport}\n${athlete.schoolName}", color = Color.DarkGray) },
                            trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                            leadingContent = {
                                if (athlete.photoUri != null) {
                                    AsyncImage(
                                        model = athlete.photoUri,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            },
                            modifier = Modifier.clickable { navController.navigate("athlete_detail/${athlete.id}") }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun AddAthleteScreen(viewModel: AppViewModel, navController: NavController, athleteId: Int? = null) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    val existingAthlete = remember(athleteId, athletes) { athletes.find { it.id == athleteId } }

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var schoolName by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf("Kabaddi") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    
    var dob by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(existingAthlete) {
        existingAthlete?.let {
            name = it.name
            age = it.age.toString()
            gender = it.gender
            schoolName = it.schoolName
            sport = it.primarySport
            height = it.height.toString()
            weight = it.weight.toString()
            dob = it.dob ?: ""
            address = it.address ?: ""
            qualification = it.qualification ?: ""
            photoUri = it.photoUri?.let { uri -> Uri.parse(uri) }
        }
    }

    var genderExpanded by remember { mutableStateOf(false) }
    val genderOptions = listOf("Male", "Female", "Other")
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> photoUri = uri }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val date = datePickerState.selectedDateMillis?.let {
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        formatter.format(Date(it))
                    } ?: ""
                    dob = date
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("CANCEL") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ScreenWrapper(if (athleteId == null) "Register New Athlete" else "Edit Profile", navController) { padding ->
        Column(modifier = Modifier.padding(padding).padding(horizontal = 24.dp).verticalScroll(rememberScrollState())) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // PHOTO SELECTION
            Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(120.dp).clip(CircleShape).background(Color.LightGray).clickable {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                if (photoUri != null) {
                    AsyncImage(model = photoUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.align(Alignment.Center).size(40.dp), tint = Color.White)
                }
            }
            Text(if (photoUri == null) "Add Photo" else "Change Photo", modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp), style = MaterialTheme.typography.labelSmall, color = SportsBlue)

            Spacer(modifier = Modifier.height(24.dp))
            Text("Personal Details", style = MaterialTheme.typography.titleMedium, color = SportsBlue, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = name, onValueChange = { name = it }, 
                label = { Text("Full Name") }, 
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Row {
                OutlinedTextField(
                    value = age, onValueChange = { age = it }, 
                    label = { Text("Age") }, 
                    modifier = Modifier.weight(1f), 
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), 
                    shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle
                )
                Spacer(modifier = Modifier.width(16.dp))
                
                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = !genderExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gender") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                        colors = commonTextFieldColors(),
                        modifier = Modifier.menuAnchor(),
                        shape = RoundedCornerShape(8.dp),
                        textStyle = commonTextStyle
                    )
                    ExposedDropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false }
                    ) {
                        genderOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    gender = option
                                    genderExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = dob, onValueChange = {}, 
                label = { Text("Date of Birth") }, 
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }, 
                shape = RoundedCornerShape(8.dp), 
                colors = commonTextFieldColors(), 
                textStyle = commonTextStyle,
                readOnly = true,
                trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.clickable { showDatePicker = true }) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = address, onValueChange = { address = it }, 
                label = { Text("Address") }, 
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = qualification, onValueChange = { qualification = it }, 
                label = { Text("Qualification") }, 
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Sports & Metrics", style = MaterialTheme.typography.titleMedium, color = SportsBlue, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("School Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = sport, onValueChange = { sport = it }, label = { Text("Primary Sport") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle)
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle)
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(8.dp), colors = commonTextFieldColors(), textStyle = commonTextStyle)
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && age.isNotBlank()) {
                        if (athleteId == null) {
                            viewModel.addAthlete(
                                name = name, 
                                age = age.toIntOrNull() ?: 0, 
                                gender = gender, 
                                schoolName = schoolName, 
                                sport = sport, 
                                h = height.toDoubleOrNull() ?: 0.0, 
                                w = weight.toDoubleOrNull() ?: 0.0,
                                dob = dob,
                                address = address,
                                qualification = qualification,
                                photoUri = photoUri?.toString()
                            )
                        } else {
                            viewModel.updateAthlete(
                                Athlete(
                                    id = athleteId,
                                    name = name, 
                                    age = age.toIntOrNull() ?: 0, 
                                    gender = gender, 
                                    schoolName = schoolName, 
                                    primarySport = sport, 
                                    height = height.toDoubleOrNull() ?: 0.0, 
                                    weight = weight.toDoubleOrNull() ?: 0.0,
                                    dob = dob,
                                    address = address,
                                    qualification = qualification,
                                    photoUri = photoUri?.toString()
                                )
                            )
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SportsBlue),
                shape = RoundedCornerShape(12.dp)
            ) { Text(if (athleteId == null) "SAVE ATHLETE PROFILE" else "UPDATE PROFILE", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun TrialLoggerScreen(viewModel: AppViewModel, navController: NavController) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    var selectedAthlete by remember { mutableStateOf<Athlete?>(null) }
    var trialType by remember { mutableStateOf("Sprint 100m") }
    var isTimerRunning by remember { mutableStateOf(false) }
    var timeMillis by remember { mutableLongStateOf(0L) }
    var valueStr by remember { mutableStateOf("") }
    val trialTypes = listOf("Sprint 100m", "Long Jump", "High Jump", "Running Distance", "Kabaddi Fitness")

    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            val startTime = System.currentTimeMillis() - timeMillis
            while (isTimerRunning) {
                timeMillis = System.currentTimeMillis() - startTime
                delay(10)
            }
        }
    }

    ScreenWrapper("Digital Scout Logger", navController) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (selectedAthlete == null) {
                Text("Select Athlete to Test:", style = MaterialTheme.typography.titleMedium, color = SportsBlue, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn {
                    items(athletes) { athlete ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { selectedAthlete = athlete },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (athlete.photoUri != null) {
                                    AsyncImage(
                                        model = athlete.photoUri,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(athlete.name, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SportsBlue)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (selectedAthlete?.photoUri != null) {
                            AsyncImage(model = selectedAthlete?.photoUri, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape).border(1.dp, Color.White, CircleShape))
                        } else {
                            Image(imageVector = Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape).border(1.dp, Color.White, CircleShape))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("${selectedAthlete?.name}", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = { selectedAthlete = null }) { Text("Change", color = SportsGold) }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                ScrollableTabRow(selectedTabIndex = trialTypes.indexOf(trialType), containerColor = Color.Transparent, contentColor = SportsBlue, edgePadding = 0.dp) {
                    trialTypes.forEach { type ->
                        Tab(selected = trialType == type, onClick = { trialType = type; timeMillis = 0L; valueStr = "" }) {
                            Text(type, modifier = Modifier.padding(16.dp), fontWeight = if (trialType == type) FontWeight.Bold else FontWeight.Normal, color = if (trialType == type) SportsBlue else Color.Gray)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
                
                if (trialType.contains("Sprint") || trialType.contains("Running")) {
                    Text(String.format("%.2f s", timeMillis / 1000.0), fontSize = 80.sp, fontWeight = FontWeight.Black, color = SportsBlue)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row {
                        Button(
                            onClick = { isTimerRunning = !isTimerRunning },
                            colors = if (isTimerRunning) ButtonDefaults.buttonColors(containerColor = DangerRed) else ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f).height(64.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (isTimerRunning) "STOP" else "START", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        OutlinedButton(
                            onClick = { timeMillis = 0L }, 
                            enabled = !isTimerRunning,
                            modifier = Modifier.weight(1f).height(64.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("RESET", fontWeight = FontWeight.Bold, color = SportsBlue) }
                    }
                    Spacer(modifier = Modifier.height(48.dp))
                    Button(
                        onClick = { viewModel.addTrial(selectedAthlete!!.id, trialType, timeMillis / 1000.0, "s"); navController.popBackStack() }, 
                        enabled = timeMillis > 0 && !isTimerRunning, 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SportsBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("SAVE RECORD", fontWeight = FontWeight.Black, color = Color.White) }
                } else {
                    OutlinedTextField(
                        value = valueStr, onValueChange = { valueStr = it }, 
                        label = { Text("Value (Meters/Points)") }, 
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = commonTextFieldColors(),
                        textStyle = commonTextStyle
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = {
                            val unit = if (trialType.contains("Jump")) "m" else "pts"
                            viewModel.addTrial(selectedAthlete!!.id, trialType, valueStr.toDoubleOrNull() ?: 0.0, unit)
                            navController.popBackStack()
                        }, 
                        enabled = valueStr.isNotEmpty(), 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SportsBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("SAVE RECORD", fontWeight = FontWeight.Black, color = Color.White) }
                }
            }
        }
    }
}

@Composable
fun AthleteDetailScreen(athleteId: Int, viewModel: AppViewModel, navController: NavController) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    val athlete = athletes.find { it.id == athleteId }
    val trials by viewModel.getTrialsForAthlete(athleteId).collectAsState(initial = emptyList())
    val badges by viewModel.getBadgesForAthlete(athleteId).collectAsState(initial = emptyList())
    var selectedGraphType by remember { mutableStateOf("Sprint 100m") }
    val graphTypes = listOf("Sprint 100m", "Long Jump", "High Jump", "Running Distance", "Kabaddi Fitness")
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Profile") },
            text = { Text("Are you sure you want to delete this athlete's entire profile and all their records?") },
            confirmButton = {
                Button(onClick = {
                    athlete?.let { viewModel.deleteAthlete(it) }
                    showDeleteConfirm = false
                    navController.popBackStack()
                }, colors = ButtonDefaults.buttonColors(containerColor = DangerRed)) {
                    Text("DELETE", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("CANCEL") }
            }
        )
    }

    ScreenWrapper(
        title = "Talent Profile", 
        navController = navController,
        actions = {
            IconButton(onClick = { navController.navigate("edit_athlete/${athleteId}") }) {
                Icon(Icons.Default.Edit, "Edit", tint = Color.White)
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(Icons.Default.Delete, "Delete", tint = Color.White)
            }
        }
    ) { padding ->
        if (athlete != null) {
            LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(), 
                        colors = CardDefaults.cardColors(containerColor = SportsBlue), 
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (athlete.photoUri != null) {
                                AsyncImage(
                                    model = athlete.photoUri,
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp).clip(CircleShape).border(2.dp, Color.White, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp).clip(CircleShape).border(2.dp, Color.White, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(20.dp))
                            Column {
                                Text(athlete.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                                Text("${athlete.primarySport} Athlete", color = SportsGold, fontWeight = FontWeight.Bold)
                                Text("School: ${athlete.schoolName}", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Athlete Information", style = MaterialTheme.typography.headlineSmall, color = SportsBlue)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ProfileInfoCard(Icons.Default.Cake, "Date of Birth", athlete.dob ?: "Not Provided")
                    ProfileInfoCard(Icons.Default.LocationOn, "Address", athlete.address ?: "Not Provided")
                    ProfileInfoCard(Icons.Default.School, "Qualification", athlete.qualification ?: "Not Provided")
                    ProfileInfoCard(Icons.Default.Face, "Gender", athlete.gender)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        InfoBox("Age", "${athlete.age}", Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(12.dp))
                        InfoBox("Height", "${athlete.height}cm", Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(12.dp))
                        InfoBox("Weight", "${athlete.weight}kg", Modifier.weight(1f))
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Milestone Badges", style = MaterialTheme.typography.headlineSmall, color = SportsBlue)
                    Row(modifier = Modifier.padding(vertical = 12.dp)) {
                        if (badges.isEmpty()) {
                            Text("No badges earned yet.", color = Color.Gray)
                        } else {
                            badges.forEach { badge ->
                                Surface(color = SportsGold, shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(4.dp)) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Stars, null, modifier = Modifier.size(16.dp), tint = Color.Black)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(badge.badgeName, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Analytics Curve", style = MaterialTheme.typography.headlineSmall, color = SportsBlue, modifier = Modifier.weight(1f))
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { expanded = true }) {
                                Text(selectedGraphType, color = SportsBlue)
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                graphTypes.forEach { type ->
                                    DropdownMenuItem(text = { Text(type) }, onClick = { selectedGraphType = type; expanded = false })
                                }
                            }
                        }
                    }
                    val filteredTrials = trials.filter { it.trialType == selectedGraphType }
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        if (filteredTrials.size >= 2) TalentCurveGraph(filteredTrials.reversed())
                        else Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) { Text("Need at least 2 records for $selectedGraphType", style = MaterialTheme.typography.bodySmall, color = Color.Gray) }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Recent Records", style = MaterialTheme.typography.headlineSmall, color = SportsBlue)
                }
                items(trials) { trial ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, null, tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(trial.trialType, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text(Date(trial.timestamp).toLocaleString(), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text("${trial.value} ${trial.unit}", fontWeight = FontWeight.Black, color = SportsBlue, fontSize = 18.sp)
                            IconButton(onClick = { viewModel.deleteTrial(trial) }) {
                                Icon(Icons.Default.Delete, "Delete Record", tint = DangerRed.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInfoCard(icon: ImageVector, label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, modifier = Modifier.size(24.dp), tint = SportsBlue)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(value, style = MaterialTheme.typography.bodyMedium, color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InfoBox(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Black, color = SportsBlue, fontSize = 18.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}

@Composable
fun TalentCurveGraph(trials: List<Trial>) {
    Canvas(modifier = Modifier.fillMaxWidth().height(180.dp).padding(16.dp)) {
        val maxVal = trials.maxOf { it.value }.toFloat()
        val minVal = trials.minOf { it.value }.toFloat()
        val range = if (maxVal == minVal) 1f else maxVal - minVal
        val stepX = size.width / (trials.size - 1)
        val path = Path()
        trials.forEachIndexed { index, trial ->
            val x = index * stepX
            val y = size.height - ((trial.value.toFloat() - minVal) / range) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(SportsGold, 8f, Offset(x, y))
        }
        drawPath(path, SportsBlue, style = Stroke(8f))
    }
}

@Composable
fun LeaderboardScreen(viewModel: AppViewModel, navController: NavController) {
    var selectedType by remember { mutableStateOf("Sprint 100m") }
    val trialTypes = listOf("Sprint 100m", "Long Jump", "High Jump", "Running Distance", "Kabaddi Fitness")
    val entries by viewModel.getLeaderboard(selectedType).collectAsState(initial = emptyList())

    ScreenWrapper("School Rankings", navController) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            ScrollableTabRow(selectedTabIndex = trialTypes.indexOf(selectedType), containerColor = Color.White, contentColor = SportsBlue) {
                trialTypes.forEach { type ->
                    Tab(selected = selectedType == type, onClick = { selectedType = type }) {
                        Text(type, modifier = Modifier.padding(16.dp), fontWeight = if (selectedType == type) FontWeight.Bold else FontWeight.Normal, color = if (selectedType == type) SportsBlue else Color.Gray)
                    }
                }
            }
            if (entries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No ranking data yet.", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.padding(16.dp)) {
                    items(entries.indices.toList()) { index ->
                        val entry = entries[index]
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = if (index == 0) SportsGold.copy(alpha = 0.1f) else Color.White),
                            border = if (index == 0) androidx.compose.foundation.BorderStroke(1.dp, SportsGold) else null
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("#${index + 1}", fontWeight = FontWeight.Black, fontSize = 24.sp, color = if (index == 0) SportsGold else Color.LightGray)
                                Spacer(modifier = Modifier.width(20.dp))
                                Text(entry.athleteName, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                                Text("${entry.value} ${entry.unit}", fontWeight = FontWeight.Black, color = SportsBlue, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BatchEntryScreen(viewModel: AppViewModel, navController: NavController) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    val values = remember { mutableStateMapOf<Int, String>() }
    var trialType by remember { mutableStateOf("Sprint 100m") }
    val trialTypes = listOf("Sprint 100m", "Long Jump", "High Jump", "Running Distance", "Kabaddi Fitness")
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Batch Entry", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SportsBlue)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SportsBackground
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            ScrollableTabRow(selectedTabIndex = trialTypes.indexOf(trialType), containerColor = Color.White, contentColor = SportsBlue) {
                trialTypes.forEach { type ->
                    Tab(selected = trialType == type, onClick = { trialType = type; values.clear() }) {
                        Text(type, modifier = Modifier.padding(16.dp), color = if (trialType == type) SportsBlue else Color.Gray)
                    }
                }
            }
            if (athletes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Please add athletes first.", color = Color.Gray)
                }
            } else {
                Text("${values.size}/${athletes.size} students entered", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, color = SportsBlue)
                LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                    items(athletes) { athlete ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (athlete.photoUri != null) {
                                    AsyncImage(model = athlete.photoUri, contentDescription = null, modifier = Modifier.size(32.dp).clip(CircleShape))
                                } else {
                                    Image(imageVector = Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(32.dp).clip(CircleShape))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(athlete.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Color.Black)
                                OutlinedTextField(
                                    value = values[athlete.id] ?: "", 
                                    onValueChange = { values[athlete.id] = it }, 
                                    label = { Text("Score") }, 
                                    modifier = Modifier.width(90.dp), 
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = commonTextFieldColors(),
                                    textStyle = commonTextStyle
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val unit = if (trialType.contains("Sprint")) "s" else if (trialType.contains("Jump")) "m" else if (trialType.contains("Running")) "m" else "pts"
                        val trials = values.mapNotNull { (id, value) -> value.toDoubleOrNull()?.let { Trial(athleteId = id, trialType = trialType, value = it, unit = unit) } }
                        viewModel.addBatchTrials(trials)
                        scope.launch {
                            snackbarHostState.showSnackbar("Saved ${trials.size} records successfully")
                            delay(1000)
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SportsBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = values.isNotEmpty()
                ) { Text("SAVE ALL RECORDS", fontWeight = FontWeight.Black, color = Color.White) }
            }
        }
    }
}
