package com.example.myapplication.ui.screens.jobs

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.RozGaadiFooter
import com.example.myapplication.ui.components.RozGaadiScreen
import com.example.myapplication.ui.utils.JobUiProvider
import com.example.myapplication.viewmodel.api.IJobPosting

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
    val jobTypes = com.example.myapplication.model.impl.JobFactory.availableTypes

    RozGaadiScreen(
        title = "Create New Avsar",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                            label = { Text("Work Category") },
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
                
                item {
                    OutlinedTextField(
                        value = jobPosting.jobTitle, 
                        onValueChange = { jobPosting.jobTitle = it }, 
                        label = { Text("Short Title (e.g. Need Painter)") }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Title, null) },
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = jobPosting.jobDescription, 
                        onValueChange = { jobPosting.jobDescription = it }, 
                        label = { Text("Describe the Work") }, 
                        modifier = Modifier.fillMaxWidth(), 
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Description, null) }
                    )
                }

                item {
                    Column {
                        OutlinedTextField(
                            value = jobPosting.jobAddress, 
                            onValueChange = { jobPosting.jobAddress = it }, 
                            label = { Text("Exact Work Address") }, 
                            placeholder = { Text("Enter street, landmark, etc.") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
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
                    OutlinedTextField(
                        value = jobPosting.jobRequirements, 
                        onValueChange = { jobPosting.jobRequirements = it }, 
                        label = { Text("Requirements (Optional)") }, 
                        placeholder = { Text("e.g. Must bring own tools") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Build, null) }
                    )
                }

                item {
                    OutlinedTextField(
                        value = jobPosting.providerPhone, 
                        onValueChange = { jobPosting.providerPhone = it }, 
                        label = { Text("Your Contact Number") }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }
                
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = jobPosting.countOfPeople, 
                            onValueChange = { jobPosting.countOfPeople = it }, 
                            label = { Text("Workers") }, 
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Groups, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = jobPosting.laborCostPerPerson, 
                            onValueChange = { jobPosting.laborCostPerPerson = it }, 
                            label = { Text("Rate/Head") }, 
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = { Icon(Icons.Default.Payments, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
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
