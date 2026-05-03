package com.example.myapplication.ui.screens.hub

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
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
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.utils.JobUiProvider

@Composable
fun RecruitHubContent(
    userName: String,
    isLoading: Boolean,
    myJobs: List<Job>,
    jobApplications: Map<String, List<JobApplication>>,
    pendingAppsCount: Int = 0,
    approvedAppsCount: Int = 0,
    onDeleteJob: (String) -> Unit,
    onEditJob: (Job) -> Unit,
    onUpdateApplicationStatus: (String, String, String) -> Unit,
    onPostNewClick: () -> Unit,
    onProfileClick: () -> Unit,
    onViewWorkerProfile: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Summary") }
    
    // Optimization: These are still needed for the list views, but we use pre-calculated counts for the summary
    val pendingApps = remember(jobApplications) { 
        jobApplications.values.flatten().filter { it.status == "Pending" } 
    }
    val approvedApps = remember(jobApplications) { 
        jobApplications.values.flatten().filter { it.status == "Accepted" } 
    }
    
    val activeJobs = remember(myJobs) { myJobs.filter { it.status == "Open" } }
    val filledJobs = remember(myJobs) { myJobs.filter { it.status == "Filled" } }

    RozGaadiScreen(
        title = remember(selectedTab) { if (selectedTab == "Summary") "My Avsar Hub (Hiring)" else selectedTab },
        navigationIcon = {
            IconButton(onClick = { if (selectedTab == "Summary") onBack() else selectedTab = "Summary" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Box(modifier = Modifier.weight(1f)) {
                if (selectedTab == "Summary") {
                    RecruitSummary(
                        userName = userName,
                        activePostsCount = activeJobs.size,
                        receivedRequestsCount = pendingAppsCount,
                        approvedRequestsCount = approvedAppsCount,
                        totalPostsCount = myJobs.size,
                        onPostNew = onPostNewClick,
                        onViewActive = { selectedTab = "My Postings" },
                        onViewReceived = { selectedTab = "Received Interests" },
                        onViewApproved = { selectedTab = "Approved Hires" },
                        onProfileClick = onProfileClick
                    )
                } else {
                    RecruitDetailsList(
                        selectedTab = selectedTab,
                        activeJobs = activeJobs,
                        filledJobs = filledJobs,
                        pendingApps = pendingApps,
                        approvedApps = approvedApps,
                        onEditJob = onEditJob,
                        onDeleteJob = onDeleteJob,
                        onUpdateApplicationStatus = onUpdateApplicationStatus,
                        onViewWorkerProfile = onViewWorkerProfile
                    )
                }
            }
            RozGaadiFooter(showBranding = false, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun RecruitDetailsList(
    selectedTab: String,
    activeJobs: List<Job>,
    filledJobs: List<Job>,
    pendingApps: List<JobApplication>,
    approvedApps: List<JobApplication>,
    onEditJob: (Job) -> Unit,
    onDeleteJob: (String) -> Unit,
    onUpdateApplicationStatus: (String, String, String) -> Unit,
    onViewWorkerProfile: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        when (selectedTab) {
            "My Postings" -> {
                item {
                    var filterState by remember { mutableStateOf("Open") }
                    Column {
                        SectionTitle("MANAGE YOUR POSTINGS")
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filterState == "Open",
                                onClick = { filterState = "Open" },
                                label = { Text("Open (${activeJobs.size})") },
                                leadingIcon = if (filterState == "Open") {
                                    { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }
                                } else null
                            )
                            FilterChip(
                                selected = filterState == "Filled",
                                onClick = { filterState = "Filled" },
                                label = { Text("Closed (${filledJobs.size})") },
                                leadingIcon = if (filterState == "Filled") {
                                    { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }
                                } else null
                            )
                        }
                        
                        val displayedJobs = if (filterState == "Open") activeJobs else filledJobs
                        if (displayedJobs.isEmpty()) {
                            EmptyState("No ${filterState.lowercase()} postings found")
                        } else {
                            displayedJobs.forEach { job ->
                                JobTile(job, onEditJob, onDeleteJob)
                            }
                        }
                    }
                }
            }
            "Received Interests" -> {
                item { SectionTitle("RECEIVED INTERESTS") }
                if (pendingApps.isEmpty()) item { EmptyState("No new interests received") }
                items(pendingApps, key = { it.id }) { app -> 
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId, onViewWorkerProfile) 
                }
            }
            "Approved Hires" -> {
                item { SectionTitle("APPROVED HIRES") }
                if (approvedApps.isEmpty()) item { EmptyState("No approved hires yet") }
                items(approvedApps, key = { it.id }) { app -> 
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId, onViewWorkerProfile) 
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
    totalPostsCount: Int,
    onPostNew: () -> Unit,
    onViewActive: () -> Unit,
    onViewReceived: () -> Unit,
    onViewApproved: () -> Unit,
    onProfileClick: () -> Unit
) {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greetingSubtext = when (hour) {
        in 5..11 -> "Let's find the best talent today!"
        in 12..16 -> "Hiring for your next big project?"
        in 17..20 -> "Reviewing candidate interests?"
        else -> "Planning your tomorrow's workforce?"
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).fillMaxWidth()) {
        HubWelcomeCard(
            userName = userName,
            greetingSubtext = greetingSubtext,
            onProfileClick = onProfileClick
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        RecruitSnapshotCard(
            activeCount = activePostsCount,
            pendingCount = receivedRequestsCount,
            approvedCount = approvedRequestsCount
        )

        Spacer(modifier = Modifier.height(24.dp))
        HubInsightCard(
            title = if (receivedRequestsCount > 0) "$receivedRequestsCount workers are interested in your posts!" else "No new interests yet.",
            subtitle = "A quick response helps you hire faster.",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        ProTipCard("Adding a fair daily wage (₹) helps you find skilled workers much faster!")
        
        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader("HIRING WORKFLOW")
        Spacer(modifier = Modifier.height(12.dp))
        
        SummaryTile("Create New Avsar", "Find talent for your next work project", Icons.Default.AddCircle, MaterialTheme.colorScheme.primary, onPostNew)
        SummaryTile("My Posts ($totalPostsCount)", "Manage your job listings", Icons.AutoMirrored.Filled.Assignment, MaterialTheme.colorScheme.secondary, onViewActive)
        SummaryTile("Received Interests ($receivedRequestsCount)", "Review and accept workers", Icons.Default.Inbox, Color(0xFFF59E0B), onViewReceived)
        SummaryTile("Approved Hires ($approvedRequestsCount)", "Contact confirmed talent", Icons.Default.VerifiedUser, Color(0xFF10B981), onViewApproved)
    }
}

@Composable
private fun RecruitSnapshotCard(activeCount: Int, pendingCount: Int, approvedCount: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Hiring Analytics",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(label = "Open Posts", value = activeCount.toString(), color = MaterialTheme.colorScheme.primary)
                VerticalDivider(modifier = Modifier.height(32.dp).align(Alignment.CenterVertically))
                StatItem(label = "Interests", value = pendingCount.toString(), color = Color(0xFFF59E0B))
                VerticalDivider(modifier = Modifier.height(32.dp).align(Alignment.CenterVertically))
                StatItem(label = "Hired", value = approvedCount.toString(), color = Color(0xFF10B981))
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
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
private fun ApplicationTile(app: JobApplication, onUpdateStatus: (String, String, String) -> Unit, jobId: String, onViewWorkerProfile: (String) -> Unit) {
    val status = ApplicationStatus.fromString(app.status)
    val context = LocalContext.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onViewWorkerProfile(app.workerId) }, 
        shape = RoundedCornerShape(24.dp), 
        color = MaterialTheme.colorScheme.surface, 
        shadowElevation = 4.dp, 
        border = androidx.compose.foundation.BorderStroke(1.dp, status.color.copy(alpha = 0.2f))
    ) {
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
