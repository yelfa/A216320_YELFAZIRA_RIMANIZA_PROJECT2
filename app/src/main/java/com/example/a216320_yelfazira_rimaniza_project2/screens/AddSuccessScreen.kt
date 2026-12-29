package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.components.AppPrimaryButton
import com.example.a216320_yelfazira_rimaniza_project2.components.AppStatusPill
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun AddSuccessScreen(foodViewModel: FoodViewModel, onHomeClick: () -> Unit) {
    val food = foodViewModel.latestAddedFood
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.fillMaxWidth().padding(23.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(82.dp), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp)) }
                }
                Spacer(Modifier.height(18.dp))
                AppStatusPill("SUCCESSFULLY LISTED", true)
                Spacer(Modifier.height(12.dp))
                Text("Your food is on the list!", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(7.dp))
                Text("Your listing has been added for the campus community to discover.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(19.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(16.dp))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    SuccessInfoRow("Food name", food?.name ?: "N/A")
                    SuccessInfoRow("Category", when (food?.type) { FoodType.FREE -> "Free food"; FoodType.REDUCED_PRICE -> "Reduced price"; null -> "N/A" })
                    SuccessInfoRow("Shared by", food?.vendorName ?: "N/A")
                }
                Spacer(Modifier.height(22.dp))
                AppPrimaryButton("Back to home", onHomeClick, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SuccessInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}
