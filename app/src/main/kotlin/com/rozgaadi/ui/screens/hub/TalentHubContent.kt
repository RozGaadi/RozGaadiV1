package com.rozgaadi.ui.screens.hub

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.rozgaadi.R
import com.rozgaadi.model.api.ApplicationStatus
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.ui.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * TalentTile enum defines the different sections of the Worker Dashboard.
 * Adheres to SOLID Open/Closed principle.
 */
private enum class TalentTile {
    None, FindJobs, RaisedRequests, ApprovedWork, RejectedRequests
}

@Composable
fun TalentHubContent(
    userName: String,
    userCity: String,
    myApplications: List<JobApplication>,
    selectedTab: String = "Summary", // New parameter
    onTabSelected: (String) -> Unit = {}, // New parameter
    nearbyJobsCount: Int = 0,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit,
    onChangeLocation: () -> Unit,
    onViewProviderProfile: (String) -> Unit,
    onBack: () -> Unit
) {
    val pendingApps = remember(myApplications) { 
        myApplications.filter { it.status == "Pending" } 
    }
    val approvedApps = remember(myApplications) { 
        myApplications.filter { it.status == "Accepted" } 
    }
    val rejectedApps = remember(myApplications) {
        myApplications.filter { it.status == "Rejected" }
    }

    // RAII: State management for UI effects
    var highlightedTile by remember { mutableStateOf(TalentTile.None) }

    LaunchedEffect(highlightedTile) {
        if (highlightedTile != TalentTile.None) {
            delay(3000)
            highlightedTile = TalentTile.None
        }
    }

    // SOLID: SRP - Internal back stack management
    BackHandler(enabled = selectedTab != "Summary") {
        onTabSelected("Summary")
    }

    val hubTitle = stringResource(R.string.talent_hub_title)
    val raisedRequestsTab = stringResource(R.string.raised_requests_tab)
    val approvedWorkTab = stringResource(R.string.approved_work_tab)
    val rejectedRequestsTab = stringResource(R.string.rejected_requests_tab)

    RozGaadiScreen(
        title = remember(selectedTab) { 
            when(selectedTab) {
                "Summary" -> hubTitle
                "Raised Requests" -> raisedRequestsTab
                "Approved Work" -> approvedWorkTab
                "Rejected Requests" -> rejectedRequestsTab
                else -> selectedTab
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Box(modifier = Modifier.weight(1f)) {
                if (selectedTab == "Summary") {
                    TalentSummary(
                        userName = userName,
                        userCity = userCity,
                        pendingCount = pendingApps.size,
                        approvedCount = approvedApps.size,
                        rejectedCount = rejectedApps.size, // New stat
                        nearbyJobsCount = nearbyJobsCount,
                        highlightedTile = highlightedTile,
                        onFindWork = { onNavigate("NearbyJobs") },
                        onViewRaised = { onTabSelected("Raised Requests") },
                        onViewApproved = { onTabSelected("Approved Work") },
                        onViewRejected = { onTabSelected("Rejected Requests") }, // New action
                        onHighlightTile = { highlightedTile = it },
                        onProfileClick = onProfileClick,
                        onChangeLocation = onChangeLocation
                    )
                } else {
                    TalentDetailsList(
                        selectedTab = selectedTab,
                        pendingApps = pendingApps,
                        approvedApps = approvedApps,
                        rejectedApps = rejectedApps, // Pass rejected list
                        onViewProviderProfile = onViewProviderProfile
                    )
                }
            }
            RozGaadiFooter(showBranding = false, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

@Composable
private fun TalentDetailsList(
    selectedTab: String,
    pendingApps: List<JobApplication>,
    approvedApps: List<JobApplication>,
    rejectedApps: List<JobApplication>, // New list
    onViewProviderProfile: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        when (selectedTab) {
            "Raised Requests" -> {
                if (pendingApps.isEmpty()) item { EmptyState(stringResource(R.string.no_pending_requests), Icons.Default.Timer) }
                items(pendingApps, key = { it.id }) { app -> 
                    ApplicationStatusTile(app, onViewProviderProfile) 
                }
            }
            "Approved Work" -> {
                if (approvedApps.isEmpty()) item { EmptyState(stringResource(R.string.no_approved_work), Icons.Default.CheckCircle) }
                items(approvedApps, key = { it.id }) { app -> 
                    ApplicationStatusTile(app, onViewProviderProfile) 
                }
            }
            "Rejected Requests" -> {
                if (rejectedApps.isEmpty()) item { EmptyState(stringResource(R.string.no_rejected_requests), Icons.Default.Cancel) }
                items(rejectedApps, key = { it.id }) { app ->
                    ApplicationStatusTile(app, onViewProviderProfile)
                }
            }
        }
    }
}

/**
 * TalentSummary follows SRP and uses RAII for scroll state management.
 */
@Composable
private fun TalentSummary(
    userName: String,
    userCity: String,
    pendingCount: Int,
    approvedCount: Int,
    rejectedCount: Int, // New count
    nearbyJobsCount: Int,
    highlightedTile: TalentTile,
    onFindWork: () -> Unit,
    onViewRaised: () -> Unit,
    onViewApproved: () -> Unit,
    onViewRejected: () -> Unit, // New action
    onHighlightTile: (TalentTile) -> Unit,
    onProfileClick: () -> Unit,
    onChangeLocation: () -> Unit
) {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greetingSubtext = when (hour) {
        in 5..11 -> stringResource(R.string.ready_to_showcase)
        in 12..16 -> stringResource(R.string.keep_up_work)
        in 17..20 -> stringResource(R.string.review_progress)
        else -> stringResource(R.string.rest_well)
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp).fillMaxWidth()
    ) {
        item {
            HubWelcomeCard(
                userName = userName,
                greetingSubtext = greetingSubtext,
                onProfileClick = onProfileClick
            )
        }
        
        item { SuccessInspirationCard(stringResource(R.string.success_inspiration_talent)) }

        item { Spacer(modifier = Modifier.height(12.dp)) }
        item { LocationChip(city = userCity, onClick = onChangeLocation) }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item {
            AnalyticsSnapshotCard(
                title = stringResource(R.string.earning_analytics),
                stats = listOf(
                    Triple(stringResource(R.string.openings_stat), nearbyJobsCount.toString(), MaterialTheme.colorScheme.primary),
                    Triple(stringResource(R.string.pending_stat), pendingCount.toString(), Color(0xFFF59E0B)),
                    Triple(stringResource(R.string.approved_stat), approvedCount.toString(), Color(0xFF10B981)),
                    Triple(stringResource(R.string.rejected_stat), rejectedCount.toString(), Color.Red)
                ),
                onStatClick = listOf(
                    { 
                        onHighlightTile(TalentTile.FindJobs)
                        scope.launch { listState.animateScrollToItem(11) } 
                    },
                    { 
                        onHighlightTile(TalentTile.RaisedRequests)
                        scope.launch { listState.animateScrollToItem(12) } 
                    },
                    { 
                        onHighlightTile(TalentTile.ApprovedWork)
                        scope.launch { listState.animateScrollToItem(13) } 
                    },
                    { 
                        onHighlightTile(TalentTile.RejectedRequests)
                        scope.launch { listState.animateScrollToItem(14) }
                    }
                )
            )
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { ProTipCard(stringResource(R.string.pro_tip_talent)) }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { SectionHeader(stringResource(R.string.worker_dashboard)) }
        item { Spacer(modifier = Modifier.height(12.dp)) }
        
        item { SummaryTile(stringResource(R.string.find_nearby_jobs), stringResource(R.string.explore_work_desc), Icons.Default.Search, MaterialTheme.colorScheme.primary, isHighlighted = highlightedTile == TalentTile.FindJobs, onClick = onFindWork) }
        item { SummaryTile(stringResource(R.string.raised_requests_label, pendingCount), stringResource(R.string.track_interests_desc), Icons.Default.Send, Color(0xFFF59E0B), isHighlighted = highlightedTile == TalentTile.RaisedRequests, onClick = onViewRaised) }
        item { SummaryTile(stringResource(R.string.approved_work_label, approvedCount), stringResource(R.string.confirmed_projects_desc), Icons.Default.CheckCircle, Color(0xFF10B981), isHighlighted = highlightedTile == TalentTile.ApprovedWork, onClick = onViewApproved) }
        item { SummaryTile(stringResource(R.string.rejected_requests_label, rejectedCount), stringResource(R.string.not_moved_forward_desc), Icons.Default.Cancel, Color.Red.copy(alpha = 0.7f), isHighlighted = highlightedTile == TalentTile.RejectedRequests, onClick = onViewRejected) }
        
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ApplicationStatusTile(app: JobApplication, onViewProviderProfile: (String) -> Unit) {
    val status = ApplicationStatus.fromString(app.status)
    val context = LocalContext.current
    Surface(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .clickable(enabled = status == ApplicationStatus.Accepted) { 
                onViewProviderProfile(app.providerId) 
            },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, status.color.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = status.color.copy(alpha = 0.1f)) {
                    Box(contentAlignment = Alignment.Center) { Icon(
                        imageVector = when(status) {
                            ApplicationStatus.Pending -> Icons.Default.Timer
                            ApplicationStatus.Accepted -> Icons.Default.CheckCircle
                            ApplicationStatus.Rejected -> Icons.Default.Cancel
                        },
                        contentDescription = null,
                        tint = status.color
                    ) }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = app.jobTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    if (app.providerName.isNotBlank()) {
                        val prefix = if (status == ApplicationStatus.Rejected) stringResource(R.string.rejected_by, "") else stringResource(R.string.by_prefix)
                        Text(text = "$prefix ${app.providerName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text(text = stringResource(R.string.status_label, status.label), style = MaterialTheme.typography.labelMedium, color = status.color, fontWeight = FontWeight.Black)
                    if (status == ApplicationStatus.Accepted) {
                        Text(text = stringResource(R.string.provider_phone_label, app.providerPhone), style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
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
