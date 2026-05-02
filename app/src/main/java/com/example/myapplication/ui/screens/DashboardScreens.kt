package com.example.myapplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.*

@Composable
fun RoleSelectionScreen(onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Choose Your Role", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(48.dp))
        
        RoleCard(
            title = "I am searching for Work", 
            description = "Find opportunities (Avsar) near your location.", 
            icon = Icons.Default.Search, 
            color = Color(0xFF42A5F5), 
            onClick = { onNavigate("WorkerHome") }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        RoleCard(
            title = "I want to provide Work", 
            description = "Post work and find skilled workers (Hunar).", 
            icon = Icons.Default.BusinessCenter, 
            color = Color(0xFF66BB6A), 
            onClick = { onNavigate("ProviderHome") }
        )
    }
}

@Composable
fun RoleCard(title: String, description: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }, 
        shape = RoundedCornerShape(20.dp), 
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)), 
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(56.dp).background(color, CircleShape), contentAlignment = Alignment.Center) { 
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp)) 
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column { 
                Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
                Text(text = description, fontSize = 14.sp, color = Color.DarkGray) 
            }
        }
    }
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
        Text("Current City: ${if(jobViewModel.userCity.isEmpty()) "Not Set" else jobViewModel.userCity}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        if (isFetching) CircularProgressIndicator()
        else {
            Button(onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                } else {
                    isFetching = true
                    // Try getting fresh location instead of just lastLocation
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
        Text("--- OR ENTER MANUALLY ---", color = Color.Gray, fontSize = 12.sp)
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
    val greeting = remember {
        val calendar = Calendar.getInstance()
        when (calendar.get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(36.dp)) }
                Spacer(modifier = Modifier.width(16.dp)); Column { 
                    Text(text = authViewModel.currentUserName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = "Location: ${jobViewModel.userCity}", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary) 
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "$greeting,", fontSize = 22.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
        Text(text = "Worker's Toolkit", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 24.dp))
        
        ServiceCard(title = "Find Nearby Jobs", description = "See work opportunities in ${jobViewModel.userCity}.", icon = Icons.Default.Work, color = Color(0xFFE57373), onClick = { onNavigate("NearbyJobs") })

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun ProviderDashboard(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit) {
    LaunchedEffect(Unit) { jobViewModel.fetchMyJobs(authViewModel.currentUserId) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) { Icon(Icons.Default.Business, contentDescription = "Provider", tint = Color.White, modifier = Modifier.size(36.dp)) }
                Spacer(modifier = Modifier.width(16.dp)); Column { 
                    Text(text = authViewModel.currentUserName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = "Posting from: ${jobViewModel.userCity}", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary) 
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("My Posted Opportunities", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (jobViewModel.isLoadingJobs) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (jobViewModel.myJobs.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("You haven't posted any jobs yet.") }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(jobViewModel.myJobs) { job ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = job.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) { Text(job.type) }
                                IconButton(onClick = { jobViewModel.deleteJob(job.id, authViewModel.currentUserId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Job", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Text(text = "Location: ${job.city}", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = job.description, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Workers needed: ${job.countOfPeople}", fontSize = 12.sp)
                                Text("Cost/Person: ₹${job.laborCostPerPerson}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onNavigate("CreateJob") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.Add, contentDescription = null); Spacer(modifier = Modifier.width(8.dp)); Text("Post a New Job Opportunity")
        }
    }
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
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel) {
    LaunchedEffect(Unit) { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Jobs in ${jobViewModel.userCity}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (jobViewModel.isLoadingJobs) Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        else if (jobViewModel.nearbyJobs.isEmpty()) Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("No jobs found nearby.") }
        else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(jobViewModel.nearbyJobs) { job ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = job.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                Badge(containerColor = MaterialTheme.colorScheme.tertiaryContainer) { Text(job.type) }
                            }
                            Text(text = "By: ${job.providerName}", fontSize = 14.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = job.description, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Workers: ${job.countOfPeople}", fontWeight = FontWeight.SemiBold)
                                Text("Cost: ₹${job.laborCostPerPerson}", fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceCard(title: String, description: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).background(color, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) }
            Spacer(modifier = Modifier.width(16.dp))
            Column { Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color); Text(text = description, fontSize = 14.sp, color = Color.DarkGray) }
            Spacer(modifier = Modifier.weight(1f)); Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = color.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
        }
    }
}
