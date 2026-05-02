package com.example.myapplication.ui.screens.hub

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.RoleCard
import com.example.myapplication.ui.components.RozGaadiFooter
import com.example.myapplication.ui.components.RozGaadiScreen

@Composable
fun RoleSelectionContent(
    userName: String,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val onWorkerHomeClick = remember(onNavigate) { { onNavigate("WorkerHome") } }
    val onProviderHomeClick = remember(onNavigate) { { onNavigate("ProviderHome") } }
    val onLanguageSelectionClick = remember(context) { 
        { Toast.makeText(context, "Future feature implementation: Language Selection", Toast.LENGTH_SHORT).show() } 
    }
    val onVoiceSearchClick = remember(context) { 
        { Toast.makeText(context, "Future feature implementation: Voice Search", Toast.LENGTH_SHORT).show() } 
    }

    RozGaadiScreen(
        title = "My RozGaadi",
        actions = {
            TextButton(
                onClick = onLanguageSelectionClick,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Text("EN/हि", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = userName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "MY ACCOUNT",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(start = 8.dp, top = 16.dp),
                        letterSpacing = 1.sp
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text(
                                text = "Welcome Back,",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = userName,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Your Goal Today",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onVoiceSearchClick,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.Mic,
                                        contentDescription = "Voice Search",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "QUICK ACTIONS",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
                            letterSpacing = 1.sp
                        )
                        RoleCard(
                            title = "I want to Earn",
                            description = "Find opportunities (Avsar) and start your project today.",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = MaterialTheme.colorScheme.secondary,
                            onClick = onWorkerHomeClick
                        )

                        RoleCard(
                            title = "I want to Hire",
                            description = "Post requirements and find skilled talent (Hunar) nearby.",
                            icon = Icons.Default.Groups,
                            color = MaterialTheme.colorScheme.primary,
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
