package com.example.myapplication.ui.screens.hub

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.myapplication.ui.components.*

@Composable
fun RoleSelectionContent(
    userName: String,
    userCity: String,
    earnBadgeCount: Int = 0,
    hireBadgeCount: Int = 0,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }
    
    val onLocationClick = remember(onNavigate) { { onNavigate("LocationCapture") } }
    val onWorkerHomeClick = remember(onNavigate) { { onNavigate("WorkerHome") } }
    val onProviderHomeClick = remember(onNavigate) { { onNavigate("ProviderHome") } }
    val onLanguageSelectionClick = remember(context) { 
        { Toast.makeText(context, "Translation system coming soon! Switch between English and Hindi.", Toast.LENGTH_SHORT).show() } 
    }
    val onVoiceSearchClick = remember(context) { 
        { Toast.makeText(context, "Voice Search is being trained for local dialects. Stay tuned!", Toast.LENGTH_SHORT).show() } 
    }

    if (showHelpDialog) {
        HelpDialog(onDismiss = { showHelpDialog = false })
    }

    RozGaadiScreen(
        title = "My RozGaadi",
        actions = {
            IconButton(onClick = { showHelpDialog = true }) {
                Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = MaterialTheme.colorScheme.primary)
            }
            TextButton(
                onClick = onLanguageSelectionClick,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Text("EN/हि", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    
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

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProfileClick() },
                        shape = RoundedCornerShape(32.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), Color.Transparent)
                            )
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), Color.Transparent)
                                    )
                                )
                        ) {
                            Column(modifier = Modifier.padding(28.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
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
                                            text = userName,
                                            style = MaterialTheme.typography.displaySmall,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            letterSpacing = (-1).sp
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        LocationChip(city = userCity, onClick = onLocationClick)
                                    }
                                    
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(64.dp),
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

                                Spacer(modifier = Modifier.height(32.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Your Goal Today?",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Tap mic to search by voice",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                        )
                                    }
                                    IconButton(
                                        onClick = onVoiceSearchClick,
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Icon(
                                            Icons.Default.Mic,
                                            contentDescription = "Voice Search",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        SectionHeader("COLLABORATIVE HUB")
                        HubInsightCard(
                            title = "RozGaadi Community",
                            subtitle = "1,240+ workers found jobs this week. Join the movement!",
                            icon = Icons.Default.Public,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.tertiary
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        SectionHeader("QUICK ACTIONS")
                        
                        RoleCard(
                            title = "I want to Earn",
                            description = "Find opportunities (Avsar) and start your project today.",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = MaterialTheme.colorScheme.secondary,
                            badgeCount = earnBadgeCount,
                            onClick = onWorkerHomeClick
                        )

                        RoleCard(
                            title = "I want to Hire",
                            description = "Post requirements and find skilled talent (Hunar) nearby.",
                            icon = Icons.Default.Groups,
                            color = MaterialTheme.colorScheme.primary,
                            badgeCount = hireBadgeCount,
                            onClick = onProviderHomeClick
                        )
                    }
                }
            }
            RozGaadiFooter(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                showBranding = true
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Black,
        modifier = Modifier.padding(start = 8.dp),
        letterSpacing = 1.sp
    )
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("New to RozGaadi?", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HelpItem(
                    title = "Hunar (Skills)",
                    desc = "Are you looking for work? Switch to 'Earn' to find jobs based on your skills."
                )
                HelpItem(
                    title = "Avsar (Opportunities)",
                    desc = "Do you have work to give? Switch to 'Hire' to post jobs and find talent."
                )
                HelpItem(
                    title = "Smart Search",
                    desc = "Use the microphone icon to search for jobs or workers using your voice."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("GOT IT") }
        },
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
private fun HelpItem(title: String, desc: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
