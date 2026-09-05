package com.rozgaadi.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rozgaadi.R
import com.rozgaadi.ui.components.CountryCodePicker
import com.rozgaadi.ui.components.MandatoryLabel
import com.rozgaadi.viewmodel.impl.AuthViewModel

@Composable
fun SignupScreen(
    viewModel: AuthViewModel,
    onSignupSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.join_rozgaadi),
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = (-1).sp
            )
            Text(
                text = stringResource(R.string.empowering_tagline),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary, 
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    MandatoryLabel(stringResource(R.string.username), hasError = viewModel.validationErrors.contains("username"))
                    OutlinedTextField(
                        value = viewModel.username, 
                        onValueChange = { 
                            viewModel.username = it
                            viewModel.onFieldChanged("username")
                        }, 
                        modifier = Modifier.fillMaxWidth().testTag("username_field"),
                        enabled = !viewModel.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        isError = viewModel.validationErrors.contains("username"),
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    MandatoryLabel(stringResource(R.string.email_address), hasError = viewModel.validationErrors.contains("email"))
                    OutlinedTextField(
                        value = viewModel.email, 
                        onValueChange = { 
                            viewModel.email = it
                            viewModel.onFieldChanged("email")
                        }, 
                        placeholder = { Text(stringResource(R.string.email_hint)) },
                        modifier = Modifier.fillMaxWidth().testTag("email_field"),
                        enabled = !viewModel.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        isError = viewModel.validationErrors.contains("email"),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    MandatoryLabel(stringResource(R.string.mobile_number), hasError = viewModel.validationErrors.contains("mobileNumber"))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CountryCodePicker(
                            selectedCode = viewModel.countryCode, 
                            onCodeSelected = { viewModel.countryCode = it }, 
                            modifier = Modifier.width(110.dp).padding(top = 8.dp)
                        )
                        OutlinedTextField(
                            value = viewModel.mobileNumber, 
                            onValueChange = { 
                                val digitsOnly = it.filter { char -> char.isDigit() }
                                if (digitsOnly.length <= 12) {
                                    viewModel.mobileNumber = digitsOnly
                                    viewModel.onFieldChanged("mobileNumber")
                                }
                            }, 
                            placeholder = { Text(stringResource(R.string.mobile_hint)) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            isError = viewModel.validationErrors.contains("mobileNumber"),
                            leadingIcon = { Icon(Icons.Default.Phone, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    MandatoryLabel(stringResource(R.string.password), hasError = viewModel.validationErrors.contains("password"))
                    OutlinedTextField(
                        value = viewModel.password, 
                        onValueChange = { 
                            viewModel.password = it
                            viewModel.onFieldChanged("password")
                        }, 
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                            }
                        },
                        supportingText = {
                            Text(stringResource(R.string.password_security_hint))
                        },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(), 
                        enabled = !viewModel.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        isError = viewModel.validationErrors.contains("password"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    MandatoryLabel(stringResource(R.string.confirm_password), hasError = viewModel.validationErrors.contains("confirmPassword"))
                    OutlinedTextField(
                        value = viewModel.confirmPassword, 
                        onValueChange = { 
                            viewModel.confirmPassword = it
                            viewModel.onFieldChanged("confirmPassword")
                        }, 
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                            }
                        },
                        leadingIcon = { Icon(Icons.Default.LockClock, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(), 
                        enabled = !viewModel.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        isError = viewModel.validationErrors.contains("confirmPassword"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            if (viewModel.isLoading) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.setting_up_profile), 
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.signup(onSignupSuccess) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(stringResource(R.string.create_account), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            viewModel.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 16.dp), textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.already_have_account), color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(
                    onClick = {
                        viewModel.clearState()
                        onNavigateToLogin()
                    }, 
                    enabled = !viewModel.isLoading
                ) {
                    Text(stringResource(R.string.sign_in), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
