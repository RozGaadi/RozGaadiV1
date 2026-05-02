package com.example.myapplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Location Access", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Current City: ${jobViewModel.userCity.ifEmpty { "Not Set" }}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        if (isFetching) CircularProgressIndicator()
        else {
            Button(onClick = {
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
            }, modifier = Modifier.fillMaxWidth()) { Text("Auto-Detect My City") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("--- OR ENTER MANUALLY ---", color = androidx.compose.ui.graphics.Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = manualCity, 
            onValueChange = { manualCity = it }, 
            label = { Text("Type City Name (e.g. Noida)") }, 
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                if (manualCity.isNotBlank()) {
                    jobViewModel.userCity = manualCity.trim()
                    onLocationCaptured()
                } else {
                    Toast.makeText(context, "Please enter a city name", Toast.LENGTH_SHORT).show()
                }
            }, 
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) { Text("Set Location & Continue") }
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

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Post Opportunity", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(24.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = jobViewModel.jobType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Work Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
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
                
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = jobViewModel.jobTitle, onValueChange = { jobViewModel.jobTitle = it }, label = { Text("Job Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = jobViewModel.jobDescription, onValueChange = { jobViewModel.jobDescription = it }, label = { Text("Job Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = jobViewModel.jobAddress, onValueChange = { jobViewModel.jobAddress = it }, label = { Text("Full Address / Landmark") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = jobViewModel.jobRequirements, onValueChange = { jobViewModel.jobRequirements = it }, label = { Text("Special Requirements (e.g. Tools needed)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = jobViewModel.providerPhone, onValueChange = { jobViewModel.providerPhone = it }, label = { Text("Contact Number for Workers") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jobViewModel.countOfPeople, 
                        onValueChange = { jobViewModel.countOfPeople = it }, 
                        label = { Text("Workers Needed") }, 
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = jobViewModel.laborCostPerPerson, 
                        onValueChange = { jobViewModel.laborCostPerPerson = it }, 
                        label = { Text("Cost/Person") }, 
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                if (jobViewModel.isPosting) CircularProgressIndicator()
                else {
                    Button(onClick = {
                        jobViewModel.postJob(authViewModel.currentUserId, authViewModel.currentUserName) { success ->
                            if (success) onJobPosted()
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Post to ${jobViewModel.userCity}") }
                }
            }
        }
    }
}

@Composable
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit) {
    LaunchedEffect(Unit) { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Jobs in ${jobViewModel.userCity}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (jobViewModel.isLoadingJobs) Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        else if (jobViewModel.nearbyJobs.isEmpty()) Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("No jobs found nearby.") }
        else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(jobViewModel.nearbyJobs) { job ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            jobViewModel.selectedJob = job
                            onNavigate("JobDetails")
                        }, 
                        shape = RoundedCornerShape(12.dp), 
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = job.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                Badge(containerColor = MaterialTheme.colorScheme.tertiaryContainer) { Text(job.type) }
                            }
                            Text(text = "By: ${job.providerName}", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = job.description, fontSize = 16.sp, maxLines = 2)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Workers: ${job.countOfPeople}", fontWeight = FontWeight.SemiBold)
                                Text("Cost: ₹${job.laborCostPerPerson}", fontWeight = FontWeight.SemiBold, color = androidx.compose.ui.graphics.Color(0xFF2E7D32))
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
fun ProfileScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onLogout: () -> Unit, onChangeLanguage: () -> Unit, onBack: () -> Unit) {
    ProfileContent(
        userName = authViewModel.currentUserName,
        userEmail = authViewModel.currentUserEmail,
        userCity = jobViewModel.userCity,
        onLogout = onLogout,
        onChangeLanguage = onChangeLanguage,
        onBack = onBack
    )
}
