package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun FakePaymentScreen(foodViewModel: FoodViewModel, onBackClick: () -> Unit, onPaymentSuccess: () -> Unit) {
    val food = foodViewModel.selectedFood
    var selectedMethod by remember { mutableStateOf("Online Banking") }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("Payment", "Choose how you would like to pay", onBackClick)
        if (food != null) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(21.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOTAL TO PAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("RM %.2f".format(food.price), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(5.dp))
                        Text(food.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Text("Payment method", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                PaymentMethodOption("Online Banking", Icons.Outlined.AccountBalance, selectedMethod == "Online Banking") { selectedMethod = "Online Banking" }
                PaymentMethodOption("Debit / Credit Card", Icons.Outlined.CreditCard, selectedMethod == "Debit / Credit Card") { selectedMethod = "Debit / Credit Card" }
                PaymentMethodOption("E-Wallet", Icons.Outlined.AccountBalanceWallet, selectedMethod == "E-Wallet") { selectedMethod = "E-Wallet" }
                Spacer(Modifier.weight(1f))
                AppPrimaryButton("Pay now · RM %.2f".format(food.price), onPaymentSuccess, Modifier.fillMaxWidth())
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth().padding(18.dp)) { AppEmptyState(title = "Payment unavailable", description = "There is no selected order to pay for.", buttonText = "Go back", onButtonClick = onBackClick) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentMethodOption(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(17.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            RadioButton(selected = selected, onClick = onClick)
        }
    }
}
