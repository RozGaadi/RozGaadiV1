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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.RoleCard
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
        title = "Dashboard",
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
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Column {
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
            }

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
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Search", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            RoleCard(
                title = "I want to Earn", 
                description = "Find opportunities (Avsar) and start your project today.", 
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                color = MaterialTheme.colorScheme.secondary,
                onClick = onWorkerHomeClick
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            RoleCard(
                title = "I want to Hire", 
                description = "Post requirements and find skilled talent (Hunar) nearby.", 
                icon = Icons.Default.Groups, 
                color = MaterialTheme.colorScheme.primary,
                onClick = onProviderHomeClick
            )

            Spacer(modifier = Modifier.weight(1f))
            
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Stars, 
                        null, 
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Empowering Hunar, Connecting Avsar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
