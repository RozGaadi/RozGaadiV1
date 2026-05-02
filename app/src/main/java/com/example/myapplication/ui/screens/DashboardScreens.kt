package com.example.myapplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.example.myapplication.ui.screens.impl.LocationCaptureContent
import com.example.myapplication.ui.screens.impl.WorkerDashboardContent
import com.example.myapplication.ui.screens.impl.ProviderDashboardContent
import com.example.myapplication.ui.screens.impl.JobDetailsContent
import com.example.myapplication.ui.screens.impl.ProfileContent
import com.example.myapplication.ui.components.RozGaadiScreen
import com.example.myapplication.ui.utils.JobUiProvider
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
fun LocationCaptureScreen(jobViewModel: JobViewModel, onLocationCaptured: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var isFetching by remember { mutableStateOf(false) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            Toast.makeText(context, "Permission Granted. Click Auto-Detect again.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permission Denied. Please enter city manually.", Toast.LENGTH_LONG).show()
        }
    }

    LocationCaptureContent(
        userCity = jobViewModel.userCity,
        isFetching = isFetching,
        onAutoDetect = {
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
        onSetManualCity = { city ->
            jobViewModel.userCity = city.trim()
            onLocationCaptured()
        },
        onBack = onBack
    )
}

@Composable
fun WorkerDashboard(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    WorkerDashboardContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") },
        onBack = onBack
    )
}

@Composable
fun ProviderDashboard(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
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
        onEditJob = { job ->
            jobViewModel.prepareEdit(job)
            onNavigate("CreateJob")
        },
        onPostNewClick = {
            jobViewModel.clearForm()
            onNavigate("CreateJob")
        },
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJobScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onJobPosted: () -> Unit, onBack: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val jobTypes = com.example.myapplication.model.impl.JobFactory.availableTypes

    RozGaadiScreen(
        title = "Post New Opportunity",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp), 
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    "Fill in the details to find the right talent (Hunar) for your work.",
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
                    val metadata = JobUiProvider.getMetadata(jobViewModel.jobType)
                    OutlinedTextField(
                        value = jobViewModel.jobType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Work Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(metadata.icon, null) }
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
                                },
                                leadingIcon = {
                                    Icon(JobUiProvider.getMetadata(type).icon, null, modifier = Modifier.size(18.dp))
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
                    leadingIcon = { Icon(Icons.Default.Title, null) },
                    singleLine = true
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
                    label = { Text("Requirements (Optional)") }, 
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
            }
            
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = jobViewModel.countOfPeople, 
                        onValueChange = { jobViewModel.countOfPeople = it }, 
                        label = { Text("Workers") }, 
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Groups, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = jobViewModel.laborCostPerPerson, 
                        onValueChange = { jobViewModel.laborCostPerPerson = it }, 
                        label = { Text("Rate/Head") }, 
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Payments, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                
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
                        Icon(if (jobViewModel.editingJobId != null) Icons.Default.EditNote else Icons.Default.CloudUpload, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            if (jobViewModel.editingJobId != null) "UPDATE OPPORTUNITY" else "POST OPPORTUNITY", 
                            fontSize = 16.sp, 
                            fontWeight = FontWeight.Bold, 
                            letterSpacing = 1.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }

    RozGaadiScreen(
        title = "Available Jobs",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            IconButton(onClick = { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }) {
                Icon(Icons.Default.Refresh, "Refresh")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp)) {
            Text(
                text = "Showing work in ${jobViewModel.userCity}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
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
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 32.dp, top = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    items(jobViewModel.nearbyJobs) { job ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, label = "cardScale")

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(scale)
                                .shadow(
                                    elevation = if (isPressed) 2.dp else 8.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                )
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(),
                                    onClick = {
                                        jobViewModel.selectedJob = job
                                        onNavigate("JobDetails")
                                    }
                                ), 
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val metadata = JobUiProvider.getMetadata(job.type)
                                    Surface(
                                        modifier = Modifier.size(44.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(metadata.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = job.title, 
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                Icons.Default.Verified, 
                                                contentDescription = "Verified", 
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "By ${job.providerName}", 
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = job.type, 
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = job.description, 
                                    style = MaterialTheme.typography.bodyMedium, 
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    lineHeight = 20.sp
                                )
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween, 
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Groups, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.outline)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "${job.countOfPeople} Workers", 
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "₹${job.laborCostPerPerson}/day", 
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF2E7D32)
                                        )
                                    }
                                    
                                    Button(
                                        onClick = {
                                            jobViewModel.applyForJob(
                                                jobId = job.id,
                                                jobTitle = job.title,
                                                workerId = authViewModel.currentUserId,
                                                workerName = authViewModel.currentUserName
                                            ) { success ->
                                                if (success) {
                                                    Toast.makeText(context, "Interest sent successfully!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, "Failed to send interest.", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                    ) {
                                        Text("I'm Interested", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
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
fun ProfileScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onLogout: () -> Unit, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    ProfileContent(
        userName = authViewModel.currentUserName,
        userEmail = authViewModel.currentUserEmail,
        userCity = jobViewModel.userCity,
        onLogout = onLogout,
        onChangeLocation = { onNavigate("LocationCapture") },
        onBack = onBack
    )
}
