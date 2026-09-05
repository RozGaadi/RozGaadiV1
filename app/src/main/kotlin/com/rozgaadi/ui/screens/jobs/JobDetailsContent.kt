package com.rozgaadi.ui.screens.jobs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.rozgaadi.R
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.User
import com.rozgaadi.ui.components.RozGaadiFooter
import com.rozgaadi.ui.utils.JobUiProvider

@Composable
fun JobDetailsContent(
    job: Job,
    providerProfile: User? = null,
    hasApplied: Boolean = false,
    onBack: () -> Unit,
    onInterestClick: () -> Unit
) {
    val metadata = remember(job.type) { JobUiProvider.getMetadata(job.type) }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                    )
                )
        ) {
            if (!job.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = job.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                            )
                        )
                )
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier.padding(16.dp).statusBarsPadding().background(Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(8.dp)
                ) { 
                    Text(
                        stringResource(metadata.titleRes).uppercase(), 
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White, 
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        letterSpacing = 1.sp
                    ) 
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = job.title, 
                    style = MaterialTheme.typography.headlineLarge, 
                    fontWeight = FontWeight.Black, 
                    color = Color.White
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.by_prefix) + job.providerName, 
                        style = MaterialTheme.typography.titleMedium, 
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
        
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-24).dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    contentPadding = PaddingValues(top = 32.dp, bottom = 32.dp)
                ) {
                    item {
                        Text(stringResource(R.string.work_overview), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(text = job.description, style = MaterialTheme.typography.bodyLarge, lineHeight = 26.sp)
                                if (job.requirements.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Text(stringResource(R.string.special_requirements), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = job.requirements, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Text(stringResource(R.string.job_details), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        DetailItem(icon = Icons.Default.LocationOn, label = stringResource(R.string.work_location), value = job.city)
                        DetailItem(icon = Icons.Default.Home, label = stringResource(R.string.address_landmark), value = job.address.ifEmpty { stringResource(R.string.contact_for_location) })
                        DetailItem(icon = Icons.Default.Groups, label = stringResource(R.string.team_size_needed), value = "${job.countOfPeople} " + stringResource(R.string.workers_label))
                        DetailItem(icon = Icons.Default.Payments, label = stringResource(R.string.daily_wage_offering), value = "₹${job.laborCostPerPerson} " + stringResource(R.string.per_person))
                        if (job.foodProvided) {
                            DetailItem(icon = Icons.Default.Restaurant, label = stringResource(R.string.food_provided), value = stringResource(R.string.yes))
                        }
                        if (job.hiringType != "One-time") {
                            val hiringTypeRes = when(job.hiringType) {
                                "Daily" -> R.string.hiring_daily
                                "Weekly" -> R.string.hiring_weekly
                                "Monthly" -> R.string.hiring_monthly
                                else -> R.string.hiring_one_time
                            }
                            DetailItem(icon = Icons.Default.CalendarToday, label = stringResource(R.string.hiring_type), value = stringResource(hiringTypeRes))
                        }
                        if (job.secondaryPhone.isNotBlank()) {
                            DetailItem(icon = Icons.Default.PhoneIphone, label = stringResource(R.string.alternative_contact), value = job.secondaryPhone)
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Text(stringResource(R.string.about_provider), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(56.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(job.providerName.take(1).uppercase(), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = job.providerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                    val registrationDate = providerProfile?.getFormattedRegistrationDate() ?: "January 2024"
                                    Text(text = stringResource(R.string.verified_provider_since, registrationDate), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                    
                    item {
                        RozGaadiFooter(
                            infoText = stringResource(R.string.review_details_hint),
                            showBranding = false
                        )
                    }
                }
                
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 16.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Button(
                        onClick = onInterestClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !hasApplied,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                        colors = if (hasApplied) ButtonDefaults.buttonColors(containerColor = Color.Gray) else ButtonDefaults.buttonColors()
                    ) {
                        Text(
                            if (hasApplied) stringResource(R.string.interest_already_sent) else stringResource(R.string.im_interested),
                            style = MaterialTheme.typography.labelLarge, 
                            fontWeight = FontWeight.Black, 
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
        Box(
            modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
