package com.rozgaadi.ui.screens.jobs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.rozgaadi.R
import com.rozgaadi.ui.components.CountryCodePicker
import com.rozgaadi.ui.components.MandatoryLabel
import com.rozgaadi.ui.components.RozGaadiFooter
import com.rozgaadi.ui.components.RozGaadiScreen
import com.rozgaadi.ui.utils.JobUiProvider
import com.rozgaadi.viewmodel.api.IJobPosting

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJobContent(
    jobPosting: IJobPosting,
    userCity: String,
    onPostJob: () -> Unit,
    onAutoDetectAddress: () -> Unit,
    onBack: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var hiringExpanded by remember { mutableStateOf(false) }
    val jobTypes = com.rozgaadi.model.impl.JobFactory.availableTypes
    val hiringTypes = listOf("Daily", "Weekly", "Monthly", "One-time")
    
    val context = LocalContext.current
    val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        jobPosting.selectedImageUri = uri
    }

    RozGaadiScreen(
        title = stringResource(R.string.create_new_avsar)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp), 
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)
            ) {
                item {
                    Text(
                        stringResource(R.string.fill_details_talent),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.work_category), hasError = jobPosting.validationErrors.contains("jobType"))
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val metadata = JobUiProvider.getMetadata(jobPosting.jobType)
                            OutlinedTextField(
                                value = stringResource(metadata.titleRes),
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = { Icon(metadata.icon, null) }
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                jobTypes.forEach { type ->
                                    val itemMetadata = JobUiProvider.getMetadata(type)
                                    DropdownMenuItem(
                                        text = { Text(stringResource(itemMetadata.titleRes)) },
                                        onClick = {
                                            jobPosting.jobType = type
                                            jobPosting.onFieldChanged("jobType")
                                            expanded = false
                                        },
                                        leadingIcon = {
                                            Icon(itemMetadata.icon, null, modifier = Modifier.size(18.dp))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(stringResource(R.string.work_city), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(userCity, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.short_title), hasError = jobPosting.validationErrors.contains("jobTitle"))
                        OutlinedTextField(
                            value = jobPosting.jobTitle, 
                            onValueChange = { 
                                jobPosting.jobTitle = it
                                jobPosting.onFieldChanged("jobTitle")
                            }, 
                            placeholder = { Text(stringResource(R.string.title_hint)) }, 
                            modifier = Modifier.fillMaxWidth().testTag("job_title_field"),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Title, null) },
                            isError = jobPosting.validationErrors.contains("jobTitle"),
                            singleLine = true
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.describe_work), hasError = jobPosting.validationErrors.contains("jobDescription"))
                        OutlinedTextField(
                            value = jobPosting.jobDescription, 
                            onValueChange = { 
                                jobPosting.jobDescription = it
                                jobPosting.onFieldChanged("jobDescription")
                            }, 
                            modifier = Modifier.fillMaxWidth(), 
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            isError = jobPosting.validationErrors.contains("jobDescription"),
                            leadingIcon = { Icon(Icons.Default.Description, null) }
                        )
                    }
                }

                item {
                    Column {
                        MandatoryLabel(stringResource(R.string.exact_address), hasError = jobPosting.validationErrors.contains("jobAddress"))
                        OutlinedTextField(
                            value = jobPosting.jobAddress, 
                            onValueChange = { 
                                jobPosting.jobAddress = it
                                jobPosting.onFieldChanged("jobAddress")
                            }, 
                            placeholder = { Text(stringResource(R.string.address_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            isError = jobPosting.validationErrors.contains("jobAddress"),
                            leadingIcon = { Icon(Icons.Default.Place, null, tint = MaterialTheme.colorScheme.primary) },
                            trailingIcon = {
                                if (jobPosting.jobAddress.isNotBlank()) {
                                    Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = androidx.compose.ui.text.input.ImeAction.Next
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.dont_know_address), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            if (jobPosting.isDetectingAddress) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.detecting), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            } else {
                                TextButton(
                                    onClick = onAutoDetectAddress,
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.MyLocation, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.auto_detect), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.requirements), isMandatory = false)
                        OutlinedTextField(
                            value = jobPosting.jobRequirements, 
                            onValueChange = { jobPosting.jobRequirements = it }, 
                            placeholder = { Text(stringResource(R.string.req_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Build, null) }
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.contact_number), hasError = jobPosting.validationErrors.contains("providerPhone"))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CountryCodePicker(
                                selectedCode = jobPosting.countryCode, 
                                onCodeSelected = { jobPosting.countryCode = it }, 
                                modifier = Modifier.width(110.dp).padding(top = 8.dp)
                            )
                            OutlinedTextField(
                                value = jobPosting.providerPhone, 
                                onValueChange = { 
                                    val digitsOnly = it.filter { char -> char.isDigit() }
                                    if (digitsOnly.length <= 12) {
                                        jobPosting.providerPhone = digitsOnly
                                        jobPosting.onFieldChanged("providerPhone")
                                    }
                                }, 
                                placeholder = { Text("9876543210") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                isError = jobPosting.validationErrors.contains("providerPhone"),
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                            )
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.secondary_number_opt), isMandatory = false)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CountryCodePicker(
                                selectedCode = jobPosting.secondaryCountryCode, 
                                onCodeSelected = { jobPosting.secondaryCountryCode = it }, 
                                modifier = Modifier.width(110.dp).padding(top = 8.dp)
                            )
                            OutlinedTextField(
                                value = jobPosting.secondaryPhone, 
                                onValueChange = { 
                                    val digitsOnly = it.filter { char -> char.isDigit() }
                                    if (digitsOnly.length <= 12) {
                                        jobPosting.secondaryPhone = digitsOnly
                                    }
                                }, 
                                placeholder = { Text(stringResource(R.string.secondary_hint)) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = { Icon(Icons.Default.PhoneIphone, null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                            )
                        }
                    }
                }
                
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            MandatoryLabel(stringResource(R.string.workers))
                            OutlinedTextField(
                                value = jobPosting.countOfPeople, 
                                onValueChange = { 
                                    jobPosting.countOfPeople = it
                                    jobPosting.onFieldChanged("countOfPeople")
                                }, 
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = { Icon(Icons.Default.Groups, null) },
                                isError = jobPosting.validationErrors.contains("countOfPeople"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            MandatoryLabel(stringResource(R.string.rate_head))
                            OutlinedTextField(
                                value = jobPosting.laborCostPerPerson, 
                                onValueChange = { 
                                    jobPosting.laborCostPerPerson = it
                                    jobPosting.onFieldChanged("laborCostPerPerson")
                                }, 
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = { Icon(Icons.Default.Payments, null) },
                                isError = jobPosting.validationErrors.contains("laborCostPerPerson"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }
                }
                
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel(stringResource(R.string.hiring_type))
                        ExposedDropdownMenuBox(
                            expanded = hiringExpanded,
                            onExpandedChange = { hiringExpanded = !hiringExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val displayTextRes = when(jobPosting.hiringType) {
                                "Daily" -> R.string.hiring_daily
                                "Weekly" -> R.string.hiring_weekly
                                "Monthly" -> R.string.hiring_monthly
                                else -> R.string.hiring_one_time
                            }
                            OutlinedTextField(
                                value = stringResource(displayTextRes),
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hiringExpanded) },
                                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = { Icon(Icons.Default.CalendarToday, null) }
                            )
                            ExposedDropdownMenu(
                                expanded = hiringExpanded,
                                onDismissRequest = { hiringExpanded = false }
                            ) {
                                hiringTypes.forEach { type ->
                                    val itemTextRes = when(type) {
                                        "Daily" -> R.string.hiring_daily
                                        "Weekly" -> R.string.hiring_weekly
                                        "Monthly" -> R.string.hiring_monthly
                                        else -> R.string.hiring_one_time
                                    }
                                    DropdownMenuItem(
                                        text = { Text(stringResource(itemTextRes)) },
                                        onClick = {
                                            jobPosting.hiringType = type
                                            hiringExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restaurant, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.food_provided), style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(
                            checked = jobPosting.foodProvided,
                            onCheckedChange = { jobPosting.foodProvided = it }
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(R.string.add_work_image),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (jobPosting.selectedImageUri != null) {
                                AsyncImage(
                                    model = jobPosting.selectedImageUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.5f),
                                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                ) {
                                    Text(
                                        stringResource(R.string.change_image),
                                        color = Color.White,
                                        modifier = Modifier.padding(8.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Tap to pick image", color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (jobPosting.isPosting) {
                        CircularProgressIndicator()
                    } else {
                        Button(
                            onClick = onPostJob, 
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) { 
                            Icon(if (jobPosting.editingJobId != null) Icons.Default.EditNote else Icons.Default.CloudUpload, null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                if (jobPosting.editingJobId != null) stringResource(R.string.update_opportunity) else stringResource(R.string.post_opportunity), 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold, 
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
            RozGaadiFooter(
                infoText = stringResource(R.string.post_accurate_details),
                showBranding = false,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
            )
        }
    }
}
