package com.example.myapplication.ui.screens.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.impl.Job
import com.example.myapplication.ui.components.RoleCard
import com.example.myapplication.ui.components.ServiceCard
import java.util.*

@Composable
fun RoleSelectionContent(onNavigate: (String) -> Unit) {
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
fun WorkerDashboardContent(
    userName: String,
    userCity: String,
    onNavigate: (String) -> Unit
) {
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
                    Text(text = userName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = "Location: $userCity", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary) 
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "$greeting,", fontSize = 22.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
        Text(text = "Worker's Toolkit", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 24.dp))
        
        ServiceCard(title = "Find Nearby Jobs", description = "See work opportunities in $userCity.", icon = Icons.Default.Work, color = Color(0xFFE57373), onClick = { onNavigate("NearbyJobs") })

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun ProviderDashboardContent(
    userName: String,
    userCity: String,
    isLoading: Boolean,
    myJobs: List<Job>,
    onDeleteJob: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) { Icon(Icons.Default.Business, contentDescription = "Provider", tint = Color.White, modifier = Modifier.size(36.dp)) }
                Spacer(modifier = Modifier.width(16.dp)); Column { 
                    Text(text = userName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = "Posting from: $userCity", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary) 
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("My Posted Opportunities", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (myJobs.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("You haven't posted any jobs yet.") }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myJobs) { job ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = job.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) { Text(job.type) }
                                IconButton(onClick = { onDeleteJob(job.id) }) {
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
