package com.example.myapplication.ui.screens.hub

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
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
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Box(modifier = Modifier.weight(1f)) {
                if (selectedTab == "Summary") {
                    TalentSummary(
                        userName = userName,
                        pendingCount = pendingApps.size,
                        approvedCount = approvedApps.size,
                        onFindWork = { onNavigate("NearbyJobs") },
                        onViewRaised = { selectedTab = "Raised Requests" },
                        onViewApproved = { selectedTab = "Approved Work" },
                        onProfileClick = onProfileClick
                    )
                } else {
                    TalentDetailsList(
                        selectedTab = selectedTab,
                        pendingApps = pendingApps,
                        approvedApps = approvedApps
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
    onViewApproved: () -> Unit,
    onProfileClick: () -> Unit
) {
    val greeting = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }
    
    val composition by rememberLottieComposition(LottieCompositionSpec.Url("https://assets10.lottiefiles.com/packages/lf20_96bovdur.json"))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(), 
            shape = RoundedCornerShape(32.dp), 
            color = MaterialTheme.colorScheme.surface, 
            shadowElevation = 8.dp, 
            border = androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), Color.Transparent)))
        ) {
            Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), Color.Transparent)))) {
                Row(
                    modifier = Modifier.padding(28.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$greeting,", 
                                style = MaterialTheme.typography.titleMedium, 
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            LottieAnimation(
                                composition = composition,
                                progress = { progress },
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = when(greeting) {
                                "Good Morning" -> "Ready to showcase your skills today?"
                                "Good Afternoon" -> "Keep up the great work!"
                                "Good Evening" -> "Reviewing today's progress?"
                                else -> "Rest well, new opportunities await!"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(userName, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface, letterSpacing = (-1).sp)
                    }
                    
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(64.dp)
                            .clickable { onProfileClick() },
                        shadowElevation = 6.dp,
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = userName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        QuickInsightCard(pendingCount)
        
        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader("WORKER DASHBOARD")
        Spacer(modifier = Modifier.height(12.dp))
        
        SummaryTile("Find Nearby Jobs", "Explore work opportunities in your area", Icons.Default.Search, MaterialTheme.colorScheme.primary, onFindWork)
        SummaryTile("Raised Requests ($pendingCount)", "Track status of your sent interests", Icons.Default.Send, Color(0xFFF59E0B), onViewRaised)
        SummaryTile("Approved Work ($approvedCount)", "Your confirmed upcoming projects", Icons.Default.CheckCircle, Color(0xFF10B981), onViewApproved)
    }
}

@Composable
private fun QuickInsightCard(pendingCount: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = if (pendingCount > 0) "You have $pendingCount active applications." else "No active applications right now.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Keep applying to increase your chances!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
private fun ApplicationStatusTile(app: JobApplication) {
    val status = ApplicationStatus.fromString(app.status)
    val context = LocalContext.current
    Surface(
        modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, status.color.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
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
    }
}
