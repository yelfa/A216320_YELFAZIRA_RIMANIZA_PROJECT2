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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.components.AppPrimaryButton
import com.example.a216320_yelfazira_rimaniza_project2.components.AppStatusPill
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun PaymentSuccessScreen(foodViewModel: FoodViewModel, onViewClaims: () -> Unit, onHomeClick: () -> Unit) {
    val food = foodViewModel.selectedFood
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)) }
        }
        Spacer(Modifier.height(18.dp))
        AppStatusPill("PAYMENT CONFIRMED", true)
        Spacer(Modifier.height(12.dp))
        Text("You're all set!", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(7.dp))
        Text("Your food booking has been confirmed. Please collect it at the pickup location.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        if (food != null) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Booking summary", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    SummaryLine("Food", food.name)
                    SummaryLine("Vendor", food.vendorName)
                    SummaryLine("Pickup location", food.location)
                    SummaryLine("Booking ID", foodViewModel.latestBookingId ?: "See My Claims")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryLine("Amount paid", "RM %.2f".format(food.price), true)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        AppPrimaryButton("View my claims / orders", onViewClaims, Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onHomeClick) { Text("Back to home", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = if (emphasize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontWeight = if (emphasize) FontWeight.ExtraBold else FontWeight.SemiBold)
    }
}
