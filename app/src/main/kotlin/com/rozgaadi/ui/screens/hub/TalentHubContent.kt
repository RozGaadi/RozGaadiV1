package com.rozgaadi.ui.screens.hub

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    selectedTab: String = "Summary",
    onTabSelected: (String) -> Unit = {},
    nearbyJobsCount: Int = 0,
    searchRadius: Double = 15.0,
    onRadiusChange: (Double) -> Unit = {},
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

    RozGaadiScreen(
        title = remember(selectedTab) { if (selectedTab == "Summary") "My Hunar Hub (Earning)" else selectedTab }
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
                        searchRadius = searchRadius,
                        onRadiusChange = onRadiusChange,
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
                if (pendingApps.isEmpty()) item { EmptyState("No pending requests", Icons.Default.Timer) }
                items(pendingApps, key = { it.id }) { app -> 
                    ApplicationStatusTile(app, onViewProviderProfile) 
                }
            }
            "Approved Work" -> {
                if (approvedApps.isEmpty()) item { EmptyState("No approved work", Icons.Default.CheckCircle) }
                items(approvedApps, key = { it.id }) { app -> 
                    ApplicationStatusTile(app, onViewProviderProfile) 
                }
            }
            "Rejected Requests" -> {
                if (rejectedApps.isEmpty()) item { EmptyState("No rejected requests", Icons.Default.Cancel) }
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
    rejectedCount: Int,
    nearbyJobsCount: Int,
    searchRadius: Double,
    onRadiusChange: (Double) -> Unit,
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
        in 5..11 -> "Ready to showcase your skills today?"
        in 12..16 -> "Keep up the great work!"
        in 17..20 -> "Reviewing today's progress?"
        else -> "Rest well, new opportunities await!"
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
        
        item { SuccessInspirationCard("Over 500+ workers found work in your city this week!") }

        item { Spacer(modifier = Modifier.height(12.dp)) }
        item {
            Column {
                LocationChip(city = userCity, onClick = onChangeLocation)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Search Radius: ${searchRadius.toInt()} km",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = searchRadius.toFloat(),
                        onValueChange = { onRadiusChange(it.toDouble()) },
                        valueRange = 5f..150f,
                        steps = 28,
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                    )
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item {
            AnalyticsSnapshotCard(
                title = "Earning Analytics",
                stats = listOf(
                    Triple("Openings", nearbyJobsCount.toString(), MaterialTheme.colorScheme.primary),
                    Triple("Pending", pendingCount.toString(), Color(0xFFF59E0B)),
                    Triple("Approved", approvedCount.toString(), Color(0xFF10B981)),
                    Triple("Rejected", rejectedCount.toString(), Color.Red)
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
        item { ProTipCard("A complete profile with a phone number gets you 3x more job interests!") }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
        item { SectionHeader("WORKER DASHBOARD") }
        item { Spacer(modifier = Modifier.height(12.dp)) }
        
        item { SummaryTile("Find Nearby Jobs", "Explore work opportunities in your area", Icons.Default.Search, MaterialTheme.colorScheme.primary, isHighlighted = highlightedTile == TalentTile.FindJobs, onClick = onFindWork) }
        item { SummaryTile("Raised Requests ($pendingCount)", "Track status of your sent interests", Icons.Default.Send, Color(0xFFF59E0B), isHighlighted = highlightedTile == TalentTile.RaisedRequests, onClick = onViewRaised) }
        item { SummaryTile("Approved Work ($approvedCount)", "Your confirmed upcoming projects", Icons.Default.CheckCircle, Color(0xFF10B981), isHighlighted = highlightedTile == TalentTile.ApprovedWork, onClick = onViewApproved) }
        item { SummaryTile("Rejected Requests ($rejectedCount)", "View interests that were not moved forward", Icons.Default.Cancel, Color.Red.copy(alpha = 0.7f), isHighlighted = highlightedTile == TalentTile.RejectedRequests, onClick = onViewRejected) }
        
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
                        val prefix = if (status == ApplicationStatus.Rejected) "Rejected by" else "By"
                        Text(text = "$prefix ${app.providerName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text(text = "Status: ${status.label}", style = MaterialTheme.typography.labelMedium, color = status.color, fontWeight = FontWeight.Black)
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
                }
            }
            
            if (status == ApplicationStatus.Rejected && !app.rejectionReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.Red.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Reason: ${app.rejectionReason}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Red,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
