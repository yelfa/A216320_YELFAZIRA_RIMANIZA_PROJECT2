package com.example.a216320_yelfazira_rimaniza_project2.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodItem
import com.example.a216320_yelfazira_rimaniza_project2.utils.decodeFoodBitmap
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.ui.theme.DeepGreen
import com.example.a216320_yelfazira_rimaniza_project2.ui.theme.FreeFoodBackground
import com.example.a216320_yelfazira_rimaniza_project2.ui.theme.ReducedFoodBackground

@Composable
fun FoodCard(
    food: FoodItem,
    availablePortions: Int = food.quantity,
    distanceLabel: String? = null,
    alreadyClaimed: Boolean = false,
    onClick: () -> Unit
) {
    val isFree = food.type == FoodType.FREE
    val isOutOfStock = availablePortions <= 0
    val storedBitmap = remember(food.imageUri) {
        if (food.imageUri.isNotBlank()) runCatching { decodeFoodBitmap(food.imageUri)?.asImageBitmap() }.getOrNull() else null
    }
    Card(
        modifier = Modifier.width(224.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(134.dp).background(MaterialTheme.colorScheme.surfaceVariant)) {
                when {
                    storedBitmap != null -> Image(bitmap = storedBitmap, contentDescription = food.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    food.imageUrl.isNotBlank() -> AsyncImage(model = food.imageUrl, contentDescription = food.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    food.imageRes != null -> Image(painter = painterResource(food.imageRes), contentDescription = food.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else -> Box(Modifier.fillMaxSize().background(FreeFoodBackground), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Fastfood, contentDescription = null, tint = DeepGreen, modifier = Modifier.size(42.dp))
                    }
                }
                Surface(modifier = Modifier.align(Alignment.TopStart).padding(10.dp), shape = CircleShape, color = if (isFree) FreeFoodBackground else ReducedFoodBackground) {
                    Text(if (isFree) "FREE FOOD" else "REDUCED PRICE", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = DeepGreen, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.3.sp)
                }
                if (food.isNew) {
                    Surface(modifier = Modifier.align(Alignment.TopEnd).padding(10.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.95f)) {
                        Text("NEW", modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = DeepGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (isOutOfStock) {
                    Box(Modifier.fillMaxSize().background(Color(0x990F2419)), contentAlignment = Alignment.Center) {
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.96f)) {
                            Text("OUT OF STOCK", modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = Color(0xFF8D3029), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else if (alreadyClaimed) {
                    Surface(modifier = Modifier.align(Alignment.BottomEnd).padding(9.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.95f)) {
                        Text("CLAIMED BY YOU", modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = DeepGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(Modifier.padding(14.dp)) {
                Text(food.name, style = MaterialTheme.typography.titleMedium, color = DeepGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    Text(food.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (distanceLabel != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(distanceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(11.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(if (isFree) "FREE" else "RM %.2f".format(food.price), style = MaterialTheme.typography.titleMedium, color = DeepGreen, fontWeight = FontWeight.ExtraBold)
                        if (!isFree) Text("RM %.2f".format(food.originalPrice), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textDecoration = TextDecoration.LineThrough)
                    }
                    Surface(shape = CircleShape, color = if (isOutOfStock) Color(0xFFF4E5E1) else MaterialTheme.colorScheme.surfaceVariant) {
                        Text(if (isOutOfStock) "Out of Stock" else "$availablePortions portions left", modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = if (isOutOfStock) Color(0xFF9B4038) else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoveryCard(
    title: String,
    subtitle: String,
    background: Color,
    icon: ImageVector = Icons.Outlined.Fastfood,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Card(
        modifier = Modifier.width(184.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Surface(shape = RoundedCornerShape(13.dp), color = Color.White.copy(alpha = 0.76f)) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(13.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = DeepGreen, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = DeepGreen.copy(alpha = 0.78f), lineHeight = 17.sp)
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepGreen)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    badgeCount: Int = 0
) {
    Column(
        modifier = Modifier.widthIn(min = 52.dp, max = 72.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 3.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        BadgedBox(badge = {
            if (badgeCount > 0) {
                Badge(containerColor = Color(0xFFD94A3D), contentColor = Color.White) { Text(if (badgeCount > 9) "9+" else badgeCount.toString()) }
            }
        }) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
            ) {
                Box(Modifier.size(width = 42.dp, height = 32.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = label, tint = if (selected) DeepGreen else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(21.dp))
                }
            }
        }
        Text(label, fontSize = 9.sp, lineHeight = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) DeepGreen else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun FoodShareBottomBar(
    selectedTab: String,
    isVendor: Boolean,
    onPrimaryHomeClick: () -> Unit,
    onSearchClick: () -> Unit = {},
    onAddClick: () -> Unit,
    onSecondaryListClick: () -> Unit,
    onProfileClick: () -> Unit,
    onClaimsClick: () -> Unit = onSecondaryListClick,
    onMyListingsClick: () -> Unit = onSecondaryListClick,
    unreadBookingCount: Int = 0
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isVendor) {
                BottomNavItem(Icons.Filled.Store, "Dashboard", selectedTab == "Dashboard", onPrimaryHomeClick)
                AddFoodNavButton(selectedTab == "Add Food", "Add Food", onAddClick)
                BottomNavItem(Icons.Filled.List, "My Listings", selectedTab == "My Listings", onMyListingsClick, unreadBookingCount)
            } else {
                BottomNavItem(Icons.Filled.Home, "Home", selectedTab == "Home", onPrimaryHomeClick)
                BottomNavItem(Icons.Filled.ShoppingBag, "Claims", selectedTab == "My Claims" || selectedTab == "Claims", onClaimsClick)
                AddFoodNavButton(selectedTab == "Add Food", "Add", onAddClick)
                BottomNavItem(Icons.Filled.List, "My Listing", selectedTab == "My Listings" || selectedTab == "My Listing", onMyListingsClick, unreadBookingCount)
            }
            BottomNavItem(Icons.Filled.Person, "Profile", selectedTab == "Profile", onProfileClick)
        }
    }
}

@Composable
private fun AddFoodNavButton(selected: Boolean, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.widthIn(min = 55.dp, max = 72.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 3.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
        ) {
            Box(Modifier.size(35.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = label,
                    tint = if (selected) DeepGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
        Text(label, fontSize = 9.sp, lineHeight = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) DeepGreen else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
