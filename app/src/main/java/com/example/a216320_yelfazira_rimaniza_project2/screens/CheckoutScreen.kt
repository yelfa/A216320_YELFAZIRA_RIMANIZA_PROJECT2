package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun CheckoutScreen(foodViewModel: FoodViewModel, onBackClick: () -> Unit, onProceedPayment: () -> Unit) {
    val food = foodViewModel.selectedFood
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("Order summary", "Review your order before payment", onBackClick)
        if (food != null) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                            AppFoodImage(food, size = 88)
                            Column(Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("${food.vendorName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(5.dp))
                                AppLocationText(food.location)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        PriceRow("Quantity", "1 portion")
                        PriceRow("Original price", "RM %.2f".format(food.originalPrice))
                        PriceRow("Discounted price", "RM %.2f".format(food.price))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        PriceRow("Total payment", "RM %.2f".format(food.price), true)
                    }
                }
                Spacer(Modifier.weight(1f))
                AppPrimaryButton("Proceed to payment", onProceedPayment, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth().padding(18.dp)) {
                AppEmptyState(title = "Order not found", description = "The selected food could not be loaded.", buttonText = "Go back", onButtonClick = onBackClick)
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold)
    }
}
