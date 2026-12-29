package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.data.BookingStatus
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodItem
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun MyClaimsScreen(
    foodViewModel: FoodViewModel,
    onFoodClick: (FoodItem) -> Unit,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onMyListingsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val claims = foodViewModel.getMyClaimEntries()
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("My Claims", "Keep track of food you have booked")
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppSectionHeader("Your food claims", "${claims.size} booking${if (claims.size == 1) "" else "s"}")
            if (claims.isEmpty()) {
                AppEmptyState(icon = Icons.Outlined.ReceiptLong, title = "No claims yet", description = "Food you claim or buy from the community will appear here.", buttonText = "Explore food", onButtonClick = onHomeClick)
            } else claims.forEach { (food, booking) ->
                Card(Modifier.fillMaxWidth().clickable { onFoodClick(food) }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                    Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppFoodImage(food, size = 86)
                            Column(Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Shared by ${food.vendorName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                AppLocationText(food.location)
                                Text(if (food.type == FoodType.FREE) "FREE FOOD" else "RM %.2f".format(food.price), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            AppStatusPill(if (booking.status == BookingStatus.COLLECTED) "Collected" else "Pending Pickup", booking.status == BookingStatus.COLLECTED)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("YOUR BOOKING ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(booking.id, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                            TextButton(onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Booking ID", booking.id))
                                Toast.makeText(context, "Booking ID copied", Toast.LENGTH_SHORT).show()
                            }) { Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Copy ID") }
                        }
                        Text(if (booking.status == BookingStatus.COLLECTED) "This food has been collected." else "Show this Booking ID to the donor or vendor when you collect your food.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (booking.paid) Text("Payment recorded", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        FoodShareBottomBar(
            selectedTab = "My Claims", isVendor = false,
            onPrimaryHomeClick = onHomeClick, onSearchClick = onSearchClick,
            onAddClick = onAddClick, onSecondaryListClick = onMyListingsClick,
            onProfileClick = onProfileClick, onClaimsClick = {}, onMyListingsClick = onMyListingsClick,
            unreadBookingCount = foodViewModel.getUnreadBookingCount()
        )
    }
}
