package com.example.myapplication.ui.screens.hub

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.api.ApplicationStatus
import com.example.myapplication.model.impl.JobApplication
import com.example.myapplication.ui.components.RozGaadiFooter
import com.example.myapplication.ui.components.RozGaadiScreen
import com.example.myapplication.ui.components.ServiceCard

@Composable
fun TalentHubContent(
    userName: String,
    userCity: String,
    myApplications: List<JobApplication>,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Summary") }
    val pendingApps = remember(myApplications) { 
        myApplications.filter { it.status == "Pending" } 
    }
    val approvedApps = remember(myApplications) { 
        myApplications.filter { it.status == "Accepted" } 
    }

    RozGaadiScreen(
        title = remember(selectedTab) { if (selectedTab == "Summary") "My Hunar Hub" else selectedTab },
        navigationIcon = {
            IconButton(onClick = { if (selectedTab == "Summary") onBack() else selectedTab = "Summary" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            ProfileIconButton(userName, onProfileClick)
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (selectedTab == "Summary") {
                TalentSummary(
                    userName = userName,
                    pendingCount = pendingApps.size,
                    approvedCount = approvedApps.size,
                    onFindWork = { onNavigate("NearbyJobs") },
                    onViewRaised = { selectedTab = "Raised Requests" },
                    onViewApproved = { selectedTab = "Approved Work" }
                )
            } else {
                TalentDetailsList(
                    selectedTab = selectedTab,
                    pendingApps = pendingApps,
                    approvedApps = approvedApps
                )
            }
            RozGaadiFooter(showBranding = false, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun ProfileIconButton(userName: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.padding(end = 12.dp)) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = userName.take(1).uppercase(), 
                    style = MaterialTheme.typography.titleSmall, 
                    fontWeight = FontWeight.Bold, 
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun TalentDetailsList(
    selectedTab: String,
    pendingApps: List<JobApplication>,
    approvedApps: List<JobApplication>
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        when (selectedTab) {
            "Raised Requests" -> {
                item { SectionTitle("PENDING APPLICATIONS") }
                if (pendingApps.isEmpty()) item { EmptyState("No pending requests") }
                items(pendingApps, key = { it.id }) { app -> 
                    ApplicationStatusTile(app) 
                }
            }
            "Approved Work" -> {
                item { SectionTitle("CONFIRMED OPPORTUNITIES") }
                if (approvedApps.isEmpty()) item { EmptyState("No approved work") }
                items(approvedApps, key = { it.id }) { app -> 
                    ApplicationStatusTile(app) 
                }
            }
        }
    }
}

@Composable
private fun TalentSummary(
    userName: String,
    pendingCount: Int,
    approvedCount: Int,
    onFindWork: () -> Unit,
    onViewRaised: () -> Unit,
    onViewApproved: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
        Text("MY ACCOUNT", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Surface(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Welcome Back,", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(userName, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("WORKER DASHBOARD", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(8.dp))
        
        SummaryTile("Find Nearby Jobs", "Explore work opportunities in your area", Icons.Default.Search, MaterialTheme.colorScheme.primary, onFindWork)
        SummaryTile("Raised Requests ($pendingCount)", "Track status of your sent interests", Icons.Default.Send, Color(0xFFF59E0B), onViewRaised)
        SummaryTile("Approved Work ($approvedCount)", "Your confirmed upcoming projects", Icons.Default.CheckCircle, Color(0xFF10B981), onViewApproved)
    }
}

@Composable
private fun SummaryTile(title: String, subtitle: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp), color = color.copy(alpha = 0.1f)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = color) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 16.dp, bottom = 12.dp), letterSpacing = 1.sp)
}

@Composable
private fun EmptyState(msg: String) {
    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
        Text(msg, color = Color.Gray, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ApplicationStatusTile(app: JobApplication) {
    val status = ApplicationStatus.fromString(app.status)
    val context = LocalContext.current
    Surface(
        modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, status.color.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = app.jobTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Status: ${status.label}", style = MaterialTheme.typography.labelMedium, color = status.color, fontWeight = FontWeight.ExtraBold)
                if (status == ApplicationStatus.Accepted) {
                    Text(text = "Provider Phone: ${app.providerPhone}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }
            if (status == ApplicationStatus.Accepted) {
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:${app.providerPhone}") }
                        context.startActivity(intent)
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF2E7D32).copy(alpha = 0.1f), contentColor = Color(0xFF2E7D32))
                ) {
                    Icon(Icons.Default.Call, null, modifier = Modifier.size(20.dp))
                }
            } else {
                Icon(
                    imageVector = when(status) {
                        ApplicationStatus.Pending -> Icons.Default.Timer
                        ApplicationStatus.Rejected -> Icons.Default.Cancel
                        else -> Icons.Default.Info
                    },
                    contentDescription = null,
                    tint = status.color
                )
            }
        }
    }
}
