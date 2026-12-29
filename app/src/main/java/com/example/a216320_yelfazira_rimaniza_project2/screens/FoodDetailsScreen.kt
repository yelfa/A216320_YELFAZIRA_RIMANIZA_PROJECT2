package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.utils.decodeFoodBitmap
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun FoodDetailsScreen(foodViewModel: FoodViewModel, onBackClick: () -> Unit, onBookClick: () -> Unit) {
    val food = foodViewModel.selectedFood
    var feedback by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("Food details", "Check the details before booking", onBackClick)
        if (food != null) {
            val available = foodViewModel.getAvailablePortions(food.id)
            val alreadyBooked = foodViewModel.hasUserBookedFood(food.id)
            val isOwner = food.ownerId != null && food.ownerId == foodViewModel.currentUser?.id
            val outOfStock = available <= 0
            val imageBitmap = remember(food.imageUri) { if (food.imageUri.isNotBlank()) runCatching { decodeFoodBitmap(food.imageUri)?.asImageBitmap() }.getOrNull() else null }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                    Column {
                        Box(Modifier.fillMaxWidth().height(220.dp).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            when {
                                imageBitmap != null -> Image(imageBitmap, food.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                food.imageUrl.isNotBlank() -> AsyncImage(model = food.imageUrl, contentDescription = food.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                food.imageRes != null -> Image(painterResource(food.imageRes), food.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                else -> Icon(Icons.Outlined.Fastfood, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                            }
                            if (outOfStock) Surface(Modifier.align(Alignment.BottomCenter).padding(12.dp), shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surface.copy(alpha = .96f)) { Text("OUT OF STOCK", Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold) }
                        }
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppStatusPill(if (food.type == FoodType.FREE) "FREE FOOD" else "REDUCED PRICE", food.type == FoodType.FREE)
                            Text(food.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(food.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            DetailInfoRow("Shared by", food.vendorName)
                            DetailInfoRow("Pickup location", food.location)
                            DetailInfoRow("Available quantity", if (outOfStock) "Out of stock" else "$available portions left")
                            DetailInfoRow("Distance from you", foodViewModel.distanceLabel(food) ?: "Set your current location on Home to see distance")
                            DetailInfoRow("Collection", if (food.type == FoodType.FREE) "Claim a portion and show your Booking ID at pickup." else "Buy a portion and show your Booking ID at pickup.")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Price", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(if (food.type == FoodType.FREE) "FREE" else "RM %.2f".format(food.price), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    if (food.type == FoodType.REDUCED_PRICE) Text("Original RM %.2f".format(food.originalPrice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                AppStatusPill(if (outOfStock) "Out of Stock" else "$available left", !outOfStock)
                            }
                        }
                    }
                }
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Each successful claim or purchase receives its own unique Booking ID. Show it to the donor or vendor when collecting the food.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                feedback?.let { Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary) }
                Spacer(Modifier.height(8.dp))
            }
            val buttonText = when {
                isOwner -> "Your Listing"
                alreadyBooked -> "Already Claimed"
                outOfStock -> "Out of Stock"
                food.type == FoodType.FREE -> "Claim Food"
                else -> "Buy Now"
            }
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
                    AppPrimaryButton(
                        text = when { foodViewModel.isBusy -> "Please wait…"; else -> buttonText },
                        enabled = !foodViewModel.isBusy && !isOwner && !alreadyBooked && !outOfStock,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (food.type == FoodType.FREE) {
                                foodViewModel.claimFood(food.id) { bookingId, error ->
                                    feedback = if (bookingId != null) "Food claimed successfully. Your Booking ID is $bookingId." else error
                                }
                            } else onBookClick()
                        }
                    )
                }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                AppEmptyState(title = "Food details unavailable", description = "This listing may have been removed.", buttonText = "Go back", onButtonClick = onBackClick)
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}
