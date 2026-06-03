package com.rozgaadi.ui.screens.jobs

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    onBack: () -> Unit,
    onAddressQueryChange: (String) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }
    val jobTypes = com.rozgaadi.model.impl.JobFactory.availableTypes

    RozGaadiScreen(
        title = "Create New Avsar"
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
                        "Fill in the details to find the right talent (Hunar) for your work.",
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel("Work Category", hasError = jobPosting.validationErrors.contains("jobType"))
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val metadata = JobUiProvider.getMetadata(jobPosting.jobType)
                            OutlinedTextField(
                                value = jobPosting.jobType,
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
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            jobPosting.jobType = type
                                            jobPosting.onFieldChanged("jobType")
                                            expanded = false
                                        },
                                        leadingIcon = {
                                            Icon(JobUiProvider.getMetadata(type).icon, null, modifier = Modifier.size(18.dp))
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
                                Text("Work City", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(userCity, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel("Short Title", hasError = jobPosting.validationErrors.contains("jobTitle"))
                        OutlinedTextField(
                            value = jobPosting.jobTitle, 
                            onValueChange = { 
                                jobPosting.jobTitle = it
                                jobPosting.onFieldChanged("jobTitle")
                            }, 
                            placeholder = { Text("e.g. Need Painter") }, 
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
                        MandatoryLabel("Describe the Work", hasError = jobPosting.validationErrors.contains("jobDescription"))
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
                        MandatoryLabel("Exact Work Address", hasError = jobPosting.validationErrors.contains("jobAddress"))
                        OutlinedTextField(
                            value = jobPosting.jobAddress, 
                            onValueChange = { 
                                jobPosting.jobAddress = it
                                jobPosting.onFieldChanged("jobAddress")
                                onAddressQueryChange(it)
                                showSuggestions = true
                            }, 
                            placeholder = { Text("Enter street, landmark, etc.") },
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

                        if (showSuggestions && jobPosting.addressSuggestions.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column {
                                    jobPosting.addressSuggestions.forEach { suggestion ->
                                        ListItem(
                                            headlineContent = { Text(suggestion, style = MaterialTheme.typography.bodyMedium) },
                                            modifier = Modifier.clickable {
                                                jobPosting.jobAddress = suggestion
                                                showSuggestions = false
                                                val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
                                                jobPosting.resolveAddress(suggestion, geocoder)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (jobPosting.jobLatitude != null) {
                                Icon(Icons.Default.GpsFixed, null, modifier = Modifier.size(14.dp), tint = Color(0xFF2E7D32))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Location Captured", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32))
                                Spacer(modifier = Modifier.weight(1f))
                            } else if (jobPosting.jobAddress.isNotBlank()) {
                                Icon(Icons.Default.GpsOff, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Location missing", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            Text("Don't know the address?", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            if (jobPosting.isDetectingAddress) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Detecting...", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            } else {
                                TextButton(
                                    onClick = onAutoDetectAddress,
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.MyLocation, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Auto-detect", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel("Requirements", isMandatory = false)
                        OutlinedTextField(
                            value = jobPosting.jobRequirements, 
                            onValueChange = { jobPosting.jobRequirements = it }, 
                            placeholder = { Text("e.g. Must bring own tools") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Build, null) }
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MandatoryLabel("Your Contact Number", hasError = jobPosting.validationErrors.contains("providerPhone"))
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
                        MandatoryLabel("Secondary Mobile Number (Optional)", isMandatory = false)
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
                                placeholder = { Text("Secondary number") },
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
                            MandatoryLabel("Workers")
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
                            MandatoryLabel("Rate/Head")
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
                                if (jobPosting.editingJobId != null) "UPDATE OPPORTUNITY" else "POST OPPORTUNITY", 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold, 
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
            RozGaadiFooter(
                infoText = "Post accurate details to get better responses from talent.",
                showBranding = false,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
            )
        }
    }
}
