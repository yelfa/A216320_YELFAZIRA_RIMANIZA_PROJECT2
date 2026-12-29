package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodStatus
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun VendorDashboardScreen(
    foodViewModel: FoodViewModel,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onMyListingsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val myListings = foodViewModel.getMyListings()
    val availableCount = myListings.count { foodViewModel.getAvailablePortions(it.id) > 0 }
    val claimedCount = foodViewModel.getVendorAwaitingCollection()
    val totalSales = foodViewModel.getVendorTotalSales()
    val totalBookings = foodViewModel.getVendorTotalBookings()
    val freeFoodShared = foodViewModel.getVendorFreeFoodShared()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("Dashboard", "A quick overview of your food activity")
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp), color = Color(0xFF183C29)) {
                Column(Modifier.fillMaxWidth().padding(19.dp)) {
                    Text("WELCOME BACK", color = Color(0xFFBFD4C4), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(foodViewModel.currentUser?.name ?: "Vendor", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(5.dp))
                    Text("Make every meal count. Manage your listings and bookings here.", color = Color(0xFFE4EDE5), style = MaterialTheme.typography.bodySmall)
                }
            }
            AppSectionHeader("Your performance", "Updated from your current listings")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { AppStatCard("Total sales", "RM %.2f".format(totalSales), Icons.Outlined.AttachMoney, Color(0xFFFFE9B9)) }
                Box(Modifier.weight(1f)) { AppStatCard("Total bookings", totalBookings.toString(), Icons.Outlined.ReceiptLong, Color(0xFFE5EDDF)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { AppStatCard("Active listings", availableCount.toString(), Icons.Outlined.Inventory2, Color(0xFFE5EDDF)) }
                Box(Modifier.weight(1f)) { AppStatCard("Awaiting collection", claimedCount.toString(), Icons.Outlined.CheckCircle, Color(0xFFFFE9B9)) }
            }
            Card(shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Free food shared", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Meals offered to the campus community", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(freeFoodShared.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        FoodShareBottomBar(
            selectedTab = "Dashboard", isVendor = true, onPrimaryHomeClick = {},
            onSearchClick = onSearchClick, onAddClick = onAddClick,
            onSecondaryListClick = onMyListingsClick, onProfileClick = onProfileClick,
            onMyListingsClick = onMyListingsClick, unreadBookingCount = foodViewModel.getUnreadBookingCount()
        )
    }
}

@Composable
fun DashboardCard(title: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    AppStatCard(title = title, value = value, icon = Icons.Outlined.Fastfood)
}
