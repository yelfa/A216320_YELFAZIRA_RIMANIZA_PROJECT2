package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.data.BookingStatus
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodItem
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.data.UserRole
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun MyListingsScreen(
    foodViewModel: FoodViewModel,
    onFoodClick: (FoodItem) -> Unit,
    onDashboardClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onClaimsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val listings = foodViewModel.getMyListings()
    val bookingIds = foodViewModel.bookings.map { it.id }
    val isVendor = foodViewModel.currentUser?.role == UserRole.VENDOR
    LaunchedEffect(bookingIds) {
        foodViewModel.markMyListingBookingsAsSeen()
    }
    var search by remember { mutableStateOf("") }
    var foodToDelete by remember { mutableStateOf<FoodItem?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    if (foodToDelete != null) {
        AlertDialog(
            onDismissRequest = { foodToDelete = null }, title = { Text("Delete food listing?") },
            text = { Text("Are you sure you want to delete this food listing?") },
            confirmButton = { TextButton(onClick = { val item = foodToDelete!!; foodViewModel.deleteFood(item.id) { error -> feedback = error ?: "Listing deleted." }; foodToDelete = null }) { Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { foodToDelete = null }) { Text("Cancel") } }
        )
    }

    val filteredListings = listings.filter { food ->
        food.name.contains(search, true) || foodViewModel.getBookingsForFood(food.id).any { booking ->
            booking.id.contains(search, true) || booking.customerName.contains(search, true) || booking.customerEmail.contains(search, true)
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("My Listings", "Manage shared food and pickup bookings")
        OutlinedTextField(
            value = search, onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
            placeholder = { Text("Search Booking ID, student name or food") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true,
            shape = RoundedCornerShape(15.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        feedback?.let { Text(it, modifier = Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        if (filteredListings.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                AppEmptyState(title = if (search.isBlank()) "No listings yet" else "No matching listings", description = if (search.isBlank()) "Food that you add will appear here." else "Try another Booking ID, student name or food name.", buttonText = if (search.isBlank()) "Add food" else null, onButtonClick = if (search.isBlank()) onAddClick else null)
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { AppSectionHeader("Your food", "${listings.size} listing${if (listings.size == 1) "" else "s"}") }
                items(filteredListings, key = { it.id }) { food ->
                    val available = foodViewModel.getAvailablePortions(food.id)
                    val allBookings = foodViewModel.getBookingsForFood(food.id)
                    val shownBookings = if (search.isBlank() || food.name.contains(search, true)) allBookings else allBookings.filter { it.id.contains(search, true) || it.customerName.contains(search, true) || it.customerEmail.contains(search, true) }
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AppFoodImage(food, size = 86)
                                Column(Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(if (food.type == FoodType.FREE) "Free food" else "RM %.2f".format(food.price), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    AppLocationText(food.location)
                                    AppStatusPill(if (available > 0) "Active" else "Out of Stock", available > 0)
                                }
                                IconButton(onClick = { foodToDelete = food }) { Icon(Icons.Outlined.DeleteOutline, "Delete listing", tint = MaterialTheme.colorScheme.error) }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${food.quantity} portions listed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$available remaining", style = MaterialTheme.typography.labelMedium, color = if (available > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text("Bookings (${allBookings.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (shownBookings.isEmpty()) {
                                Text(if (allBookings.isEmpty()) "No bookings yet." else "No booking matches your search." , style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                shownBookings.forEach { booking ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column(Modifier.weight(1f)) {
                                                Text(booking.customerName.ifBlank { "Student" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text(booking.customerEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(booking.id, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                            AppStatusPill(if (booking.status == BookingStatus.COLLECTED) "Collected" else "Pending Pickup", booking.status == BookingStatus.COLLECTED)
                                        }
                                        if (booking.status == BookingStatus.BOOKED) {
                                            OutlinedButton(
                                                onClick = { foodViewModel.markBookingAsCollected(food.id, booking.id) { error -> feedback = error ?: "${booking.id} marked as collected." } },
                                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), enabled = !foodViewModel.isBusy
                                            ) {
                                                Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(6.dp)); Text("Mark as Collected")
                                            }
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        FoodShareBottomBar(
            selectedTab = "My Listings", isVendor = isVendor,
            onPrimaryHomeClick = onDashboardClick, onSearchClick = onSearchClick,
            onAddClick = onAddClick, onSecondaryListClick = onClaimsClick,
            onClaimsClick = onClaimsClick, onMyListingsClick = {}, onProfileClick = onProfileClick,
            unreadBookingCount = foodViewModel.getUnreadBookingCount()
        )
    }
}
