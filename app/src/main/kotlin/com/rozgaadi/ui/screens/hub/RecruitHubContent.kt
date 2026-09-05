package com.rozgaadi.ui.screens.hub

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rozgaadi.R
import com.rozgaadi.model.api.ApplicationStatus
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.ui.components.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * RecruitTile enum defines the different sections of the Hiring Dashboard.
 * This follows the SOLID Open/Closed Principle - new tiles can be added here
 * without modifying the core navigation logic.
 */
private enum class RecruitTile {
    None, Create, MyPosts, ReceivedInterests, ApprovedHires, RejectedInterests
}

@Composable
fun RecruitHubContent(
    userName: String,
    userCity: String,
    isLoading: Boolean,
    myJobs: List<Job>,
    jobApplications: Map<String, List<JobApplication>>,
    selectedTab: String = "Summary",
    onTabSelected: (String) -> Unit = {},
    pendingAppsCount: Int = 0,
    approvedAppsCount: Int = 0,
    rejectedAppsCount: Int = 0,
    onDeleteJob: (String) -> Unit,
    onEditJob: (Job) -> Unit,
    onUpdateApplicationStatus: (String, String, String, String?) -> Unit,
    onPostNewClick: () -> Unit,
    onProfileClick: () -> Unit,
    onChangeLocation: () -> Unit,
    onViewWorkerProfile: (String) -> Unit,
    onBack: () -> Unit
) {
    val pendingApps = remember(jobApplications) { 
        jobApplications.values.flatten().filter { it.status == "Pending" } 
    }
    val approvedApps = remember(jobApplications) { 
        jobApplications.values.flatten().filter { it.status == "Accepted" } 
    }
    val rejectedApps = remember(jobApplications) {
        jobApplications.values.flatten().filter { it.status == "Rejected" }
    }
    
    val activeJobs = remember(myJobs) { myJobs.filter { it.status == "Open" } }
    val filledJobs = remember(myJobs) { myJobs.filter { it.status == "Filled" } }

    var highlightedTile by remember { mutableStateOf(RecruitTile.None) }

    LaunchedEffect(highlightedTile) {
        if (highlightedTile != RecruitTile.None) {
            delay(3000)
            highlightedTile = RecruitTile.None
        }
    }

    var showRejectionDialog by remember { mutableStateOf<JobApplication?>(null) }

    if (showRejectionDialog != null) {
        RejectionReasonDialog(
            onDismiss = { showRejectionDialog = null },
            onConfirm = { reason ->
                showRejectionDialog?.let { app ->
                    onUpdateApplicationStatus(app.jobId, app.id, "Rejected", reason)
                }
                showRejectionDialog = null
            }
        )
    }

    BackHandler(enabled = selectedTab != "Summary") {
        onTabSelected("Summary")
    }

    val hubTitle = stringResource(R.string.recruit_hub_title)
    val myPostingsTab = stringResource(R.string.my_postings_tab)
    val receivedInterestsTab = stringResource(R.string.received_interests_tab)
    val approvedHiresTab = stringResource(R.string.approved_hires_tab)
    val rejectedInterestsTab = stringResource(R.string.rejected_interests_tab)

    RozGaadiScreen(
        title = remember(selectedTab) { 
            when(selectedTab) {
                "Summary" -> hubTitle
                "My Postings" -> myPostingsTab
                "Received Interests" -> receivedInterestsTab
                "Approved Hires" -> approvedHiresTab
                "Rejected Interests" -> rejectedInterestsTab
                else -> selectedTab
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Box(modifier = Modifier.weight(1f)) {
                if (selectedTab == "Summary") {
                    RecruitSummary(
                        userName = userName,
                        userCity = userCity,
                        activePostsCount = activeJobs.size,
                        receivedRequestsCount = pendingAppsCount,
                        approvedRequestsCount = approvedAppsCount,
                        rejectedRequestsCount = rejectedAppsCount,
                        totalPostsCount = myJobs.size,
                        highlightedTile = highlightedTile,
                        onPostNew = onPostNewClick,
                        onViewActive = { onTabSelected("My Postings") },
                        onViewReceived = { onTabSelected("Received Interests") },
                        onViewApproved = { onTabSelected("Approved Hires") },
                        onViewRejected = { onTabSelected("Rejected Interests") },
                        onHighlightTile = { highlightedTile = it },
                        onProfileClick = onProfileClick,
                        onChangeLocation = onChangeLocation
                    )
                } else {
                    RecruitDetailsList(
                        selectedTab = selectedTab,
                        activeJobs = activeJobs,
                        filledJobs = filledJobs,
                        pendingApps = pendingApps,
                        approvedApps = approvedApps,
                        rejectedApps = rejectedApps,
                        onEditJob = onEditJob,
                        onDeleteJob = onDeleteJob,
                        onUpdateApplicationStatus = onUpdateApplicationStatus,
                        onRejectClick = { showRejectionDialog = it },
                        onViewWorkerProfile = onViewWorkerProfile
                    )
                }
            }
            RozGaadiFooter(showBranding = false, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun RejectionReasonDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val hiredSomeone = stringResource(R.string.rejection_hired_someone)
    val profileMismatch = stringResource(R.string.rejection_profile_mismatch)
    val other = stringResource(R.string.rejection_other)
    val notMentioned = stringResource(R.string.rejection_not_mentioned)
    
    var selectedReason by remember { mutableStateOf(hiredSomeone) }
    var otherReason by remember { mutableStateOf("") }
    val reasons = listOf(hiredSomeone, profileMismatch, other)
    
    LaunchedEffect(hiredSomeone) {
        selectedReason = hiredSomeone
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rejection_reason_title)) },
        text = {
            Column {
                reasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedReason == reason, onClick = { selectedReason = reason })
                        Text(reason, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                if (selectedReason == other) {
                    OutlinedTextField(
                        value = otherReason,
                        onValueChange = { otherReason = it },
                        label = { Text(stringResource(R.string.rejection_specify_hint)) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val finalReason = if (selectedReason == other) {
                    if (otherReason.isBlank()) notMentioned else otherReason
                } else {
                    selectedReason
                }
                onConfirm(finalReason)
            }) {
                Text(stringResource(R.string.confirm_rejection))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now_button)) }
        }
    )
}

@Composable
private fun RecruitDetailsList(
    selectedTab: String,
    activeJobs: List<Job>,
    filledJobs: List<Job>,
    pendingApps: List<JobApplication>,
    approvedApps: List<JobApplication>,
    rejectedApps: List<JobApplication>,
    onEditJob: (Job) -> Unit,
    onDeleteJob: (String) -> Unit,
    onUpdateApplicationStatus: (String, String, String, String?) -> Unit,
    onRejectClick: (JobApplication) -> Unit,
    onViewWorkerProfile: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        when (selectedTab) {
            "My Postings" -> {
                item {
                    var filterState by remember { mutableStateOf("Open") }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filterState == "Open",
                                onClick = { filterState = "Open" },
                                label = { Text(stringResource(R.string.open_filter, activeJobs.size)) },
                                leadingIcon = if (filterState == "Open") {
                                    { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }
                                } else null
                            )
                            FilterChip(
                                selected = filterState == "Filled",
                                onClick = { filterState = "Filled" },
                                label = { Text(stringResource(R.string.closed_filter, filledJobs.size)) },
                                leadingIcon = if (filterState == "Filled") {
                                    { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }
                                } else null
                            )
                        }
                        
                        val displayedJobs = if (filterState == "Open") activeJobs else filledJobs
                        if (displayedJobs.isEmpty()) {
                            val filterLabel = if (filterState == "Open") "open" else "closed" 
                            EmptyState(stringResource(R.string.no_postings_found, filterLabel), Icons.AutoMirrored.Filled.Assignment)
                        } else {
                            displayedJobs.forEach { job ->
                                JobTile(job, onEditJob, onDeleteJob)
                            }
                        }
                    }
                }
            }
            "Received Interests" -> {
                if (pendingApps.isEmpty()) item { EmptyState(stringResource(R.string.no_new_interests), Icons.Default.Inbox) }
                items(pendingApps, key = { it.id }) { app -> 
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId, onViewWorkerProfile, onRejectClick) 
                }
            }
            "Approved Hires" -> {
                if (approvedApps.isEmpty()) item { EmptyState(stringResource(R.string.no_approved_hires), Icons.Default.VerifiedUser) }
                items(approvedApps, key = { it.id }) { app -> 
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId, onViewWorkerProfile, onRejectClick) 
                }
            }
            "Rejected Interests" -> {
                if (rejectedApps.isEmpty()) item { EmptyState(stringResource(R.string.no_rejected_interests), Icons.Default.Cancel) }
                items(rejectedApps, key = { it.id }) { app ->
                    ApplicationTile(app, onUpdateApplicationStatus, app.jobId, onViewWorkerProfile, onRejectClick)
                }
            }
        }
    }
}

@Composable
private fun RecruitSummary(
    userName: String,
    userCity: String,
    activePostsCount: Int,
    receivedRequestsCount: Int,
    approvedRequestsCount: Int,
    rejectedRequestsCount: Int,
    totalPostsCount: Int,
    highlightedTile: RecruitTile,
    onPostNew: () -> Unit,
    onViewActive: () -> Unit,
    onViewReceived: () -> Unit,
    onViewApproved: () -> Unit,
    onViewRejected: () -> Unit,
    onHighlightTile: (RecruitTile) -> Unit,
    onProfileClick: () -> Unit,
    onChangeLocation: () -> Unit
) {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greetingSubtext = when (hour) {
        in 5..11 -> stringResource(R.string.find_best_talent)
        in 12..16 -> stringResource(R.string.hiring_next_project)
        in 17..20 -> stringResource(R.string.reviewing_candidate_interests)
        else -> stringResource(R.string.planning_workforce)
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp).fillMaxWidth()
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            HubWelcomeCard(
                userName = userName,
                greetingSubtext = greetingSubtext,
                onProfileClick = onProfileClick
            )
        }
        
        item { SuccessInspirationCard(stringResource(R.string.success_inspiration_recruit)) }
        
        item { Spacer(modifier = Modifier.height(12.dp)) }
        item { LocationChip(city = userCity, onClick = onChangeLocation) }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item {
            AnalyticsSnapshotCard(
                title = stringResource(R.string.hiring_analytics),
                stats = listOf(
                    Triple(stringResource(R.string.open_posts_stat), activePostsCount.toString(), MaterialTheme.colorScheme.primary),
                    Triple(stringResource(R.string.interests_stat), receivedRequestsCount.toString(), Color(0xFFF59E0B)),
                    Triple(stringResource(R.string.hired_stat), approvedRequestsCount.toString(), Color(0xFF10B981)),
                    Triple(stringResource(R.string.rejected_stat), rejectedRequestsCount.toString(), Color.Red)
                ),
                onStatClick = listOf(
                    { 
                        onHighlightTile(RecruitTile.MyPosts)
                        scope.launch { listState.animateScrollToItem(12) } 
                    },
                    { 
                        onHighlightTile(RecruitTile.ReceivedInterests)
                        scope.launch { listState.animateScrollToItem(13) } 
                    },
                    { 
                        onHighlightTile(RecruitTile.ApprovedHires)
                        scope.launch { listState.animateScrollToItem(14) } 
                    },
                    { 
                        onHighlightTile(RecruitTile.RejectedInterests)
                        scope.launch { listState.animateScrollToItem(15) }
                    }
                )
            )
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { ProTipCard(stringResource(R.string.pro_tip_recruit)) }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { SectionHeader(stringResource(R.string.hiring_workflow)) }
        item { Spacer(modifier = Modifier.height(12.dp)) }
        
        item { SummaryTile(stringResource(R.string.create_new_avsar_tile), stringResource(R.string.find_talent_desc), Icons.Default.AddCircle, MaterialTheme.colorScheme.primary, isHighlighted = highlightedTile == RecruitTile.Create, onClick = onPostNew) }
        item { SummaryTile(stringResource(R.string.my_posts_label, totalPostsCount), stringResource(R.string.manage_listings_desc), Icons.AutoMirrored.Filled.Assignment, MaterialTheme.colorScheme.secondary, isHighlighted = highlightedTile == RecruitTile.MyPosts, onClick = onViewActive) }
        item { SummaryTile(stringResource(R.string.received_interests_label, receivedRequestsCount), stringResource(R.string.review_accept_desc), Icons.Default.Inbox, Color(0xFFF59E0B), isHighlighted = highlightedTile == RecruitTile.ReceivedInterests, onClick = onViewReceived) }
        item { SummaryTile(stringResource(R.string.approved_hires_label, approvedRequestsCount), stringResource(R.string.contact_confirmed_talent_desc), Icons.Default.VerifiedUser, Color(0xFF10B981), isHighlighted = highlightedTile == RecruitTile.ApprovedHires, onClick = onViewApproved) }
        item { SummaryTile(stringResource(R.string.rejected_interests_label, rejectedRequestsCount), stringResource(R.string.view_rejected_candidate_desc), Icons.Default.Cancel, Color.Red.copy(alpha = 0.7f), isHighlighted = highlightedTile == RecruitTile.RejectedInterests, onClick = onViewRejected) }
        
        item { Spacer(modifier = Modifier.height(16.dp)) }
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
                    Text("${job.city} • ₹${job.laborCostPerPerson}${stringResource(R.string.day_suffix)}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                }
                IconButton(onClick = { onEdit(job) }) { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) }
                IconButton(onClick = { onDelete(job.id) }) { Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun ApplicationTile(
    app: JobApplication, 
    onUpdateStatus: (String, String, String, String?) -> Unit, 
    jobId: String, 
    onViewWorkerProfile: (String) -> Unit,
    onRejectClick: (JobApplication) -> Unit 
) {
    val status = ApplicationStatus.fromString(app.status)
    val context = LocalContext.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(enabled = status != ApplicationStatus.Rejected) { 
                onViewWorkerProfile(app.workerId) 
            },
        shape = RoundedCornerShape(24.dp), 
        color = MaterialTheme.colorScheme.surface, 
        shadowElevation = 4.dp, 
        border = androidx.compose.foundation.BorderStroke(1.dp, status.color.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = status.color.copy(alpha = 0.1f)) {
                    Box(contentAlignment = Alignment.Center) { Text(app.workerName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = status.color) }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.workerName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.ExtraBold)
                    Text(app.jobTitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    if (app.workerPhone.isNotBlank()) {
                        Text(text = stringResource(R.string.worker_phone_label, app.workerPhone), style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }
                if (status == ApplicationStatus.Pending) {
                    Row {
                        IconButton(onClick = { onRejectClick(app) }) { Icon(Icons.Default.Close, null, tint = Color.Red) }
                        IconButton(onClick = { onUpdateStatus(jobId, app.id, "Accepted", null) }) { Icon(Icons.Default.Check, null, tint = Color(0xFF2E7D32)) }
                    }
                } else if (status == ApplicationStatus.Accepted) {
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
            
            if (status == ApplicationStatus.Rejected && !app.rejectionReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.Red.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reason_label, app.rejectionReason ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Red,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
