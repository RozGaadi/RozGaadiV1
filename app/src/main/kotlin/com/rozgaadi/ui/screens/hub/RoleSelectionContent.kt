package com.rozgaadi.ui.screens.hub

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.rozgaadi.R
import com.rozgaadi.ui.components.*
import com.rozgaadi.ui.utils.LanguageUtils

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
    
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showHelpDialog) {
        HelpDialog(onDismiss = { showHelpDialog = false })
    }
    
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = LanguageUtils.getAppLocale(context),
            onDismiss = { showLanguageDialog = false },
            onLanguageSelected = { code ->
                LanguageUtils.setAppLocale(context, code)
                showLanguageDialog = false
            }
        )
    }

    RozGaadiScreen(
        title = stringResource(R.string.my_rozgaadi),
        actions = {
            IconButton(onClick = { showHelpDialog = true }) {
                Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = MaterialTheme.colorScheme.primary)
            }
            TextButton(
                onClick = { showLanguageDialog = true },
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
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val greeting = remember {
                        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                        when (hour) {
                            in 5..11 -> R.string.good_morning
                            in 12..16 -> R.string.good_afternoon
                            in 17..20 -> R.string.good_evening
                            else -> R.string.good_night
                        }
                    }
                    
                    val composition by rememberLottieComposition(LottieCompositionSpec.Url("https://assets10.lottiefiles.com/packages/lf20_96bovdur.json"))
                    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProfileClick() },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), Color.Transparent)
                            )
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.02f), Color.Transparent)
                                    )
                                )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = stringResource(greeting) + ",",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            LottieAnimation(
                                                composition = composition,
                                                progress = { progress },
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = userName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            letterSpacing = (-0.5).sp
                                        )
                                        
                                        Spacer(modifier = Modifier.height(2.dp))
                                        
                                        LocationChip(city = userCity, onClick = onLocationClick)
                                    }
                                    
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(40.dp),
                                        shadowElevation = 2.dp,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = userName.take(1).uppercase(),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.your_goal_today),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.explore_hubs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                        fontSize = 10.sp
                                    )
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
                        SectionHeader(stringResource(R.string.community_hub))
                        CommunityPulseCard(
                            city = userCity.ifBlank { stringResource(R.string.not_set) },
                            activeCount = 1240
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        SectionHeader(stringResource(R.string.quick_actions))
                        
                        RoleCard(
                            title = stringResource(R.string.join_to_earn),
                            description = stringResource(R.string.join_to_earn_desc),
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = MaterialTheme.colorScheme.secondary,
                            badgeCount = earnBadgeCount,
                            onClick = onWorkerHomeClick
                        )

                        RoleCard(
                            title = stringResource(R.string.partner_to_hire),
                            description = stringResource(R.string.partner_to_hire_desc),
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
                Text(stringResource(R.string.new_to_rozgaadi), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HelpItem(
                    title = stringResource(R.string.hunar_title),
                    desc = stringResource(R.string.hunar_desc)
                )
                HelpItem(
                    title = stringResource(R.string.avsar_title),
                    desc = stringResource(R.string.avsar_desc)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.got_it)) }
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

@Composable
fun LanguageSelectionDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onLanguageSelected: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Language / भाषा चुनें", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LanguageOption(
                    label = "English",
                    subLabel = "Default",
                    isSelected = currentLanguage.contains("en", ignoreCase = true),
                    onClick = { onLanguageSelected("en") }
                )
                LanguageOption(
                    label = "हिंदी",
                    subLabel = "Hindi",
                    isSelected = currentLanguage.contains("hi", ignoreCase = true),
                    onClick = { onLanguageSelected("hi") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun LanguageOption(
    label: String,
    subLabel: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(subLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (isSelected) {
                Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
