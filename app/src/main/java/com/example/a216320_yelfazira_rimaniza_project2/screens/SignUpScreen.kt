package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.R
import com.example.a216320_yelfazira_rimaniza_project2.components.AppPrimaryButton
import com.example.a216320_yelfazira_rimaniza_project2.data.UserRole
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun SignUpScreen(foodViewModel: FoodViewModel, onSignUpSuccess: () -> Unit, onBackClick: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var businessName by remember { mutableStateOf("") }
    var ssmNumber by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.USER) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
    )

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) { Icon(Icons.Outlined.ArrowBack, "Back", tint = MaterialTheme.colorScheme.primary) }
            Image(painterResource(R.drawable.campus_foodshare_logo), "Campus FoodShare logo", Modifier.size(66.dp), contentScale = ContentScale.Fit)
            Column(Modifier.weight(1f)) {
                Text("Create account", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                Text("Join Campus FoodShare", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp)) {
            Card(shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Personal information", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMessage = null },
                        label = { Text(if (selectedRole == UserRole.VENDOR) "Contact person name" else "Full name") },
                        leadingIcon = { Icon(Icons.Outlined.Person, null) },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = colors
                    )
                    OutlinedTextField(email, { email = it; errorMessage = null }, label = { Text("Email address") }, leadingIcon = { Icon(Icons.Outlined.Email, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), colors = colors)
                    OutlinedTextField(password, { password = it; errorMessage = null }, label = { Text("Password") }, placeholder = { Text("Minimum 8 characters") }, leadingIcon = { Icon(Icons.Outlined.Lock, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true, colors = colors)
                    OutlinedTextField(confirmPassword, { confirmPassword = it; errorMessage = null }, label = { Text("Confirm password") }, leadingIcon = { Icon(Icons.Outlined.Lock, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true, colors = colors)

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Choose account type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RoleOption("Student", selectedRole == UserRole.USER, Modifier.weight(1f)) { selectedRole = UserRole.USER; errorMessage = null }
                        RoleOption("Vendor", selectedRole == UserRole.VENDOR, Modifier.weight(1f)) { selectedRole = UserRole.VENDOR; errorMessage = null }
                    }

                    if (selectedRole == UserRole.VENDOR) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("Business information", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = businessName,
                            onValueChange = { businessName = it; errorMessage = null },
                            label = { Text("Business / outlet name") },
                            leadingIcon = { Icon(Icons.Outlined.Business, null) },
                            placeholder = { Text("e.g. Cafe Seri UKM") },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = colors
                        )
                        OutlinedTextField(
                            value = ssmNumber,
                            onValueChange = { ssmNumber = it; errorMessage = null },
                            label = { Text("SSM registration number (optional)") },
                            leadingIcon = { Icon(Icons.Outlined.Business, null) },
                            placeholder = { Text("Enter SSM number, if registered") },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = colors
                        )
                        Text("The SSM number is optional for vendors who are not registered businesses.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    AppPrimaryButton(
                        text = if (foodViewModel.isBusy) "Creating account…" else "Create account",
                        onClick = {
                            foodViewModel.registerUser(
                                name, email, password, confirmPassword, selectedRole,
                                businessName, ssmNumber
                            ) { error -> if (error == null) onSignUpSuccess() else errorMessage = error }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank() &&
                            (selectedRole != UserRole.VENDOR || businessName.isNotBlank()) && !foodViewModel.isBusy
                    )
                    if (foodViewModel.isBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text("Already have an account?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = onBackClick) { Text("Log in", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleOption(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.padding(horizontal = 7.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            RadioButton(selected = selected, onClick = onClick)
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
