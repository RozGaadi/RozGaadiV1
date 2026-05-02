package com.example.myapplication.ui.screens.hub

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.api.ApplicationStatus
import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication
import com.example.myapplication.ui.components.RozGaadiFooter
import com.example.myapplication.ui.components.RozGaadiScreen
import com.example.myapplication.ui.utils.JobUiProvider

@Composable
fun RecruitHubContent(
    userName: String,
    isLoading: Boolean,
    myJobs: List<Job>,
    jobApplications: Map<String, List<JobApplication>>,
    onDeleteJob: (String) -> Unit,
    onEditJob: (Job) -> Unit,
    onUpdateApplicationStatus: (String, String, String) -> Unit,
    onPostNewClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Summary") }
    
    val pendingApps = remember(jobApplications) { 
        jobApplications.values.flatten().filter { it.status == "Pending" } 
    }
    val approvedApps = remember(jobApplications) { 
        jobApplications.values.flatten().filter { it.status == "Accepted" } 
    }

    RozGaadiScreen(
        title = remember(selectedTab) { if (selectedTab == "Summary") "My Avsar Hub" else selectedTab },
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
                RecruitSummary(
                    userName = userName,
                    activePostsCount = myJobs.size,
                    receivedRequestsCount = pendingApps.size,
                    approvedRequestsCount = approvedApps.size,
                    onPostNew = onPostNewClick,
                    onViewActive = { selectedTab = "Active Postings" },
                    onViewReceived = { selectedTab = "Received Interests" },
                    onViewApproved = { selectedTab = "Approved Hires" }
                )
            } else {
                RecruitDetailsList(
                    selectedTab = selectedTab,
                    myJobs = myJobs,
                    pendingApps = pendingApps,
                    approvedApps = approvedApps,
                    onEditJob = onEditJob,
                    onDeleteJob = onDeleteJob,
                    onUpdateApplicationStatus = onUpdateApplicationStatus
                )
            }
            RozGaadiFooter(showBranding = false, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun ProfileIconButton(userName: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.padding(end = 12.dp)) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp), shadowElevation = 4.dp) {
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
private fun RecruitDetailsList(
    selectedTab: String,
    myJobs: List<Job>,
    pendingApps: List<JobApplication>,
    approvedApps: List<JobApplication>,
    onEditJob: (Job) -> Unit,
    onDeleteJob: (String) -> Unit,
    onUpdateApplicationStatus: (String, String, String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        when (selectedTab) {
            "Active Postings" -> {
                item { SectionTitle("MANAGE ACTIVE AVSAR") }
                if (myJobs.isEmpty()) item { EmptyState("No active postings found") }
                items(myJobs, key = { it.id }) { job -> 
                    JobTile(job, onEditJob, onDeleteJob) 
                }
            }
            "Received Interests" -> {
                item { SectionTitle("RECEIVED INTERESTS") }
                if (pendingApps.isEmpty()) item { EmptyState("No new interests received") }
                items(pendingApps, key = { it.id }) { app -> 
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId) 
                }
            }
            "Approved Hires" -> {
                item { SectionTitle("APPROVED HIRES") }
                if (approvedApps.isEmpty()) item { EmptyState("No approved hires yet") }
                items(approvedApps, key = { it.id }) { app -> 
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId) 
                }
            }
        }
    }
}

@Composable
private fun RecruitSummary(
    userName: String,
    activePostsCount: Int,
    receivedRequestsCount: Int,
    approvedRequestsCount: Int,
    onPostNew: () -> Unit,
    onViewActive: () -> Unit,
    onViewReceived: () -> Unit,
    onViewApproved: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
        SectionHeader("MY ACCOUNT")
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp), 
            shape = RoundedCornerShape(32.dp), 
            color = MaterialTheme.colorScheme.surface, 
            shadowElevation = 8.dp, 
            border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), Color.Transparent)))
        ) {
            Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), Color.Transparent)))) {
                Column(modifier = Modifier.padding(28.dp)) {
                    Text("Welcome Back,", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(userName, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface, letterSpacing = (-1).sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        SectionHeader("HIRING WORKFLOW")
        Spacer(modifier = Modifier.height(12.dp))
        
        SummaryTile("Create New Avsar", "Find talent for your next work project", Icons.Default.AddCircle, MaterialTheme.colorScheme.primary, onPostNew)
        SummaryTile("My Active Postings ($activePostsCount)", "Manage your existing job listings", Icons.Default.Assignment, MaterialTheme.colorScheme.secondary, onViewActive)
        SummaryTile("Received Interests ($receivedRequestsCount)", "Review and accept workers", Icons.Default.Inbox, Color(0xFFF59E0B), onViewReceived)
        SummaryTile("Approved Hires ($approvedRequestsCount)", "Contact confirmed talent", Icons.Default.VerifiedUser, Color(0xFF10B981), onViewApproved)
    }
}

@Composable
private fun SummaryTile(title: String, subtitle: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.05f), Color.Transparent)))) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(52.dp), shape = RoundedCornerShape(14.dp), color = color.copy(alpha = 0.15f)) {
                    Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(24.dp)) }
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Default.ChevronRight, null, tint = color.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 8.dp), letterSpacing = 1.sp)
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
private fun JobTile(job: Job, onEdit: (Job) -> Unit, onDelete: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))) {
        Column(modifier = Modifier.padding(20.dp).animateContentSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.WorkOutline, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text("${job.city} • ₹${job.laborCostPerPerson}/day", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                }
                IconButton(onClick = { onEdit(job) }) { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) }
                IconButton(onClick = { onDelete(job.id) }) { Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun ApplicationTile(app: JobApplication, onUpdateStatus: (String, String, String) -> Unit, jobId: String) {
    val status = ApplicationStatus.fromString(app.status)
    val context = LocalContext.current
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, border = androidx.compose.foundation.BorderStroke(1.dp, status.color.copy(alpha = 0.2f))) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = status.color.copy(alpha = 0.1f)) {
                Box(contentAlignment = Alignment.Center) { Text(app.workerName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = status.color) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.workerName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.ExtraBold)
                Text(app.jobTitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                if (app.workerPhone.isNotBlank()) {
                    Text(text = "Worker Phone: ${app.workerPhone}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }
            if (status == ApplicationStatus.Pending) {
                Row {
                    IconButton(onClick = { onUpdateStatus(jobId, app.id, "Rejected") }) { Icon(Icons.Default.Close, null, tint = Color.Red) }
                    IconButton(onClick = { onUpdateStatus(jobId, app.id, "Accepted") }) { Icon(Icons.Default.Check, null, tint = Color(0xFF2E7D32)) }
                }
            } else {
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:${app.workerPhone}") }
                        context.startActivity(intent)
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF2E7D32).copy(alpha = 0.1f), contentColor = Color(0xFF2E7D32))
                ) {
                    Icon(Icons.Default.Call, null, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
