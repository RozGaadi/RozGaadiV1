package com.example.myapplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel
import com.example.myapplication.ui.screens.impl.RoleSelectionContent
import com.example.myapplication.ui.screens.impl.WorkerDashboardContent
import com.example.myapplication.ui.screens.impl.ProviderDashboardContent
import com.example.myapplication.ui.screens.impl.JobDetailsContent
import com.example.myapplication.ui.screens.impl.ProfileContent
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.*

@Composable
fun RoleSelectionScreen(authViewModel: AuthViewModel, onNavigate: (String) -> Unit) {
    RoleSelectionContent(
        userName = authViewModel.currentUserName,
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") }
    )
}

@Composable
fun LocationCaptureScreen(onLocationCaptured: () -> Unit, jobViewModel: JobViewModel) {
    val context = LocalContext.current
    var isFetching by remember { mutableStateOf(false) }
    var manualCity by remember { mutableStateOf("") }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            Toast.makeText(context, "Permission Granted. Click Auto-Detect again.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permission Denied. Please enter city manually.", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp), 
        horizontalAlignment = Alignment.CenterHorizontally, 
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.LocationOn, 
                    contentDescription = null, 
                    modifier = Modifier.size(64.dp), 
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text("Location Access", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "We need your city to show nearby work opportunities.", 
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Detected City: ${jobViewModel.userCity.ifEmpty { "None" }}", 
            color = MaterialTheme.colorScheme.primary, 
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        if (isFetching) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    } else {
                        isFetching = true
                        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                            .addOnSuccessListener { location ->
                                if (location != null) {
                                    val geocoder = Geocoder(context, Locale.getDefault())
                                    try {
                                        @Suppress("DEPRECATION")
                                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                        val detectedCity = addresses?.firstOrNull()?.locality 
                                            ?: addresses?.firstOrNull()?.subAdminArea 
                                            ?: addresses?.firstOrNull()?.adminArea
                                            ?: "Current City"
                                        jobViewModel.userCity = detectedCity
                                        Toast.makeText(context, "Detected: $detectedCity", Toast.LENGTH_SHORT).show()
                                        onLocationCaptured()
                                    } catch (e: Exception) {
                                        Log.e("Location", "Geocoder failed", e)
                                        Toast.makeText(context, "Automatic detection failed. Please enter manually.", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Location unavailable. Ensure GPS is ON.", Toast.LENGTH_LONG).show()
                                }
                                isFetching = false
                            }
                            .addOnFailureListener { e ->
                                Log.e("Location", "Failed to get location", e)
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                isFetching = false
                            }
                    }
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) { 
                Icon(Icons.Default.MyLocation, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Auto-Detect My City", fontWeight = FontWeight.Bold) 
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text("  OR  ", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(
            value = manualCity, 
            onValueChange = { manualCity = it }, 
            label = { Text("Enter City Manually (e.g. Noida)") }, 
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.EditLocation, contentDescription = null) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (manualCity.isNotBlank()) {
                    jobViewModel.userCity = manualCity.trim()
                    onLocationCaptured()
                } else {
                    Toast.makeText(context, "Please enter a city name", Toast.LENGTH_SHORT).show()
                }
            }, 
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Set Location & Continue", fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun WorkerDashboard(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit) {
    WorkerDashboardContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") }
    )
}

@Composable
fun ProviderDashboard(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit) {
    LaunchedEffect(Unit) { 
        jobViewModel.fetchMyJobs(authViewModel.currentUserId)
        jobViewModel.fetchApplicationsForMyJobs(authViewModel.currentUserId)
    }
    
    ProviderDashboardContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        isLoading = jobViewModel.isLoadingJobs,
        myJobs = jobViewModel.myJobs,
        jobApplications = jobViewModel.jobApplications,
        onDeleteJob = { jobId -> jobViewModel.deleteJob(jobId, authViewModel.currentUserId) },
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJobScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onJobPosted: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val jobTypes = com.example.myapplication.model.impl.JobFactory.availableTypes

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Post New Opportunity", fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp), 
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Fill in the details below to find the right hunar (talent) for your project.",
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = jobViewModel.jobType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Work Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Category, null) }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        jobTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    jobViewModel.jobType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            item {
                OutlinedTextField(
                    value = jobViewModel.jobTitle, 
                    onValueChange = { jobViewModel.jobTitle = it }, 
                    label = { Text("Short Title (e.g. Need Painter)") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Title, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.jobDescription, 
                    onValueChange = { jobViewModel.jobDescription = it }, 
                    label = { Text("Describe the Work") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Description, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.jobAddress, 
                    onValueChange = { jobViewModel.jobAddress = it }, 
                    label = { Text("Work Location / Address") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Place, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.jobRequirements, 
                    onValueChange = { jobViewModel.jobRequirements = it }, 
                    label = { Text("Special Requirements (Optional)") }, 
                    placeholder = { Text("e.g. Must bring own tools") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Build, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.providerPhone, 
                    onValueChange = { jobViewModel.providerPhone = it }, 
                    label = { Text("Your Contact Number") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Phone, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }
            
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = jobViewModel.countOfPeople, 
                        onValueChange = { jobViewModel.countOfPeople = it }, 
                        label = { Text("Workers") }, 
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Groups, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = jobViewModel.laborCostPerPerson, 
                        onValueChange = { jobViewModel.laborCostPerPerson = it }, 
                        label = { Text("Rate/Head") }, 
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Payments, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                if (jobViewModel.isPosting) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = {
                            jobViewModel.postJob(authViewModel.currentUserId, authViewModel.currentUserName) { success ->
                                if (success) onJobPosted()
                            }
                        }, 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) { 
                        Icon(Icons.Default.CloudUpload, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("POST OPPORTUNITY", fontWeight = FontWeight.Bold) 
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit) {
    LaunchedEffect(Unit) { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Available Avsar", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(jobViewModel.userCity, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                },
                actions = {
                    IconButton(onClick = { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp)) {
            if (jobViewModel.isLoadingJobs) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (jobViewModel.nearbyJobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No jobs found in your area yet.", color = Color.Gray)
                        TextButton(onClick = { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }) {
                            Text("Try refreshing")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(jobViewModel.nearbyJobs) { job ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    jobViewModel.selectedJob = job
                                    onNavigate("JobDetails")
                                }, 
                            shape = RoundedCornerShape(16.dp), 
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when(job.type) {
                                                "Farming" -> Icons.Default.Agriculture
                                                "Electrician" -> Icons.Default.ElectricBolt
                                                "Construction" -> Icons.Default.Construction
                                                else -> Icons.Default.Work
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = job.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "By ${job.providerName}", fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Badge(containerColor = MaterialTheme.colorScheme.tertiaryContainer) {
                                        Text(job.type, modifier = Modifier.padding(horizontal = 4.dp))
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = job.description, 
                                    fontSize = 14.sp, 
                                    maxLines = 2,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween, 
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Groups, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${job.countOfPeople} People", fontSize = 13.sp, color = Color.Gray)
                                    }
                                    Text(
                                        text = "₹${job.laborCostPerPerson}/head", 
                                        fontWeight = FontWeight.ExtraBold, 
                                        fontSize = 16.sp,
                                        color = Color(0xFF2E7D32)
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
fun JobDetailsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    jobViewModel.selectedJob?.let { job ->
        JobDetailsContent(
            job = job, 
            onBack = onBack,
            onInterestClick = {
                jobViewModel.applyForJob(
                    jobId = job.id,
                    jobTitle = job.title,
                    workerId = authViewModel.currentUserId,
                    workerName = authViewModel.currentUserName
                ) { success ->
                    if (success) {
                        Toast.makeText(context, "Interest sent to provider!", Toast.LENGTH_SHORT).show()
                        onBack()
                    } else {
                        Toast.makeText(context, "Failed to send interest.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    } ?: run {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Job details not found.")
        }
    }
}

@Composable
fun ProfileScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onLogout: () -> Unit, onBack: () -> Unit) {
    ProfileContent(
        userName = authViewModel.currentUserName,
        userEmail = authViewModel.currentUserEmail,
        userCity = jobViewModel.userCity,
        onLogout = onLogout,
        onBack = onBack
    )
}
