package com.example.myapplication.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.RozGaadiScreen
import com.example.myapplication.ui.utils.JobUiProvider
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJobScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onJobPosted: () -> Unit, onBack: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val jobTypes = com.example.myapplication.model.impl.JobFactory.availableTypes

    RozGaadiScreen(
        title = "Post New Opportunity",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp), 
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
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
                    val metadata = JobUiProvider.getMetadata(jobViewModel.jobType)
                    OutlinedTextField(
                        value = jobViewModel.jobType,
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
                                    jobViewModel.jobType = type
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
                    value = jobViewModel.jobTitle, 
                    onValueChange = { jobViewModel.jobTitle = it }, 
                    label = { Text("Short Title (e.g. Need Painter)") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Title, null) },
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.jobDescription, 
                    onValueChange = { jobViewModel.jobDescription = it }, 
                    label = { Text("Describe the Work") }, 
                    modifier = Modifier.fillMaxWidth(), 
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Description, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.jobAddress, 
                    onValueChange = { jobViewModel.jobAddress = it }, 
                    label = { Text("Work Location / Address") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Place, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.jobRequirements, 
                    onValueChange = { jobViewModel.jobRequirements = it }, 
                    label = { Text("Requirements (Optional)") }, 
                    placeholder = { Text("e.g. Must bring own tools") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Build, null) }
                )
            }

            item {
                OutlinedTextField(
                    value = jobViewModel.providerPhone, 
                    onValueChange = { jobViewModel.providerPhone = it }, 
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
                        value = jobViewModel.countOfPeople, 
                        onValueChange = { jobViewModel.countOfPeople = it }, 
                        label = { Text("Workers") }, 
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Groups, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = jobViewModel.laborCostPerPerson, 
                        onValueChange = { jobViewModel.laborCostPerPerson = it }, 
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
                
                if (jobViewModel.isPosting) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = {
                            jobViewModel.postJob(authViewModel.currentUserId, authViewModel.currentUserName) { success ->
                                if (success) onJobPosted()
                            }
                        }, 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) { 
                        Icon(if (jobViewModel.editingJobId != null) Icons.Default.EditNote else Icons.Default.CloudUpload, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            if (jobViewModel.editingJobId != null) "UPDATE OPPORTUNITY" else "POST OPPORTUNITY", 
                            fontSize = 16.sp, 
                            fontWeight = FontWeight.Bold, 
                            letterSpacing = 1.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
