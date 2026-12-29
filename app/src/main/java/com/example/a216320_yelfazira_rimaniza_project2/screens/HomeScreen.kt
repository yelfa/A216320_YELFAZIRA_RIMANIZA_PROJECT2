package com.example.a216320_yelfazira_rimaniza_project2.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216320_yelfazira_rimaniza_project2.R
import com.example.a216320_yelfazira_rimaniza_project2.components.DiscoveryCard
import com.example.a216320_yelfazira_rimaniza_project2.components.FoodCard
import com.example.a216320_yelfazira_rimaniza_project2.components.FoodShareBottomBar
import com.example.a216320_yelfazira_rimaniza_project2.components.SectionTitle
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodItem
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.utils.hasLocationPermission
import com.example.a216320_yelfazira_rimaniza_project2.utils.requestCurrentLocation
import com.example.a216320_yelfazira_rimaniza_project2.ui.theme.FreeFoodBackground
import com.example.a216320_yelfazira_rimaniza_project2.ui.theme.ReducedFoodBackground
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun HomeScreen(
    foodViewModel: FoodViewModel,
    onFoodClick: (FoodItem) -> Unit,
    onAddClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMyClaimsClick: () -> Unit,
    onMyListingsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var isLoadingLocation by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun updateLocation() {
        if (hasLocationPermission(context)) {
            isLoadingLocation = true
            requestCurrentLocation(context) { point ->
                isLoadingLocation = false
                if (point != null) foodViewModel.updateCurrentLocation(point)
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) updateLocation()
    }

    val onLocationClick = {
        if (hasLocationPermission(context)) updateLocation()
        else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    val searchedFoods = foodViewModel.foodList.filter { food ->
        food.name.contains(searchQuery, ignoreCase = true) ||
                food.location.contains(searchQuery, ignoreCase = true) ||
                food.description.contains(searchQuery, ignoreCase = true) ||
                food.vendorName.contains(searchQuery, ignoreCase = true)
    }

    val filteredFoods = when (selectedFilter) {
        "Free" -> searchedFoods.filter { it.type == FoodType.FREE }
        "Reduced" -> searchedFoods.filter { it.type == FoodType.REDUCED_PRICE }
        else -> searchedFoods
    }

    val freeFood = filteredFoods.filter { it.type == FoodType.FREE }
    val reducedFood = filteredFoods.filter { it.type == FoodType.REDUCED_PRICE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --------------------------------------------------
        // HERO HEADER
        // --------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF123D2B),
                            Color(0xFF194B35),
                            Color(0xFF285B40)
                        )
                    ),
                    shape = RoundedCornerShape(
                        bottomStart = 30.dp,
                        bottomEnd = 30.dp
                    )
                )
        ) {
            // Soft decorative shapes stay behind the header content.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            ) {
                Box(
                    modifier = Modifier
                        .size(158.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 66.dp, y = (-58).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.055f))
                )
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 43.dp, y = 38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.045f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 17.dp, end = 17.dp, top = 15.dp, bottom = 15.dp)
            ) {
                // Logo on the left, headline on the right, as in the approved mockup.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.campus_foodshare_logo),
                        contentDescription = "Campus FoodShare logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(19.dp))
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Good food,",
                            color = Color(0xFFFFF9ED),
                            fontSize = 22.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "better community.",
                            color = Color(0xFFF2B544),
                            fontSize = 22.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Share food, reduce waste at UKM.",
                    color = Color(0xFFE5EDDF),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(11.dp))

                Surface(
                    modifier = Modifier.clickable(onClick = onLocationClick),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF9ED)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Set current location",
                            tint = Color(0xFF244E36),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                isLoadingLocation -> "Getting location..."
                                foodViewModel.currentLocation != null -> foodViewModel.currentLocation!!.label
                                else -> "Set current location"
                            },
                            color = Color(0xFF244E36),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // --------------------------------------------------
        // SCROLLABLE HOME CONTENT
        // --------------------------------------------------
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 14.dp)
        ) {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 17.dp)
                    .padding(top = 14.dp, bottom = 7.dp),
                placeholder = {
                    Text(
                        text = "Search food or location...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { searchQuery = "" }) {
                            Text("Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFFE6E3D9),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // Quick filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 17.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Free", "Reduced").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = when (filter) {
                                    "Free" -> "Free Food"
                                    "Reduced" -> "Reduced Price"
                                    else -> "All Food"
                                }
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == filter,
                            borderColor = Color(0xFFE4E6DD),
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Promotional cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 17.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DiscoveryCard(
                    title = "Free Food",
                    subtitle = "Claim meals shared by the campus community.",
                    background = FreeFoodBackground,
                    icon = Icons.Outlined.CardGiftcard,
                    iconTint = MaterialTheme.colorScheme.primary
                )
                DiscoveryCard(
                    title = "Reduced Price",
                    subtitle = "Find good food at a lower price.",
                    background = ReducedFoodBackground,
                    icon = Icons.Outlined.LocalOffer,
                    iconTint = Color(0xFF9A6A12)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Free Food section
            SectionTitle(title = "Free Food")
            if (freeFood.isEmpty()) {
                EmptyFoodMessage(
                    message = if (searchQuery.isBlank()) {
                        "No free food is available right now."
                    } else {
                        "No matching free food found."
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 17.dp),
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    freeFood.forEach { food ->
                        FoodCard(
                            food = food,
                            availablePortions = foodViewModel.getAvailablePortions(food.id),
                            distanceLabel = foodViewModel.distanceLabel(food),
                            alreadyClaimed = foodViewModel.hasUserBookedFood(food.id),
                            onClick = { onFoodClick(food) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Reduced Food section
            SectionTitle(title = "Reduced Price")
            if (reducedFood.isEmpty()) {
                EmptyFoodMessage(
                    message = if (searchQuery.isBlank()) {
                        "No reduced-price food is available right now."
                    } else {
                        "No matching reduced-price food found."
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 17.dp),
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    reducedFood.forEach { food ->
                        FoodCard(
                            food = food,
                            availablePortions = foodViewModel.getAvailablePortions(food.id),
                            distanceLabel = foodViewModel.distanceLabel(food),
                            alreadyClaimed = foodViewModel.hasUserBookedFood(food.id),
                            onClick = { onFoodClick(food) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sustainability message panel
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 17.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Restaurant,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Share more. Waste less.",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Every shared meal helps build a more caring campus community.",
                            color = Color(0xFFE5EDDF),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Bottom navigation: Home, Claims, Add, My Listing, Profile
        FoodShareBottomBar(
            selectedTab = "Home",
            isVendor = false,
            onPrimaryHomeClick = {},
            onSearchClick = onSearchClick,
            onAddClick = onAddClick,
            onSecondaryListClick = onMyClaimsClick,
            onProfileClick = onProfileClick,
            onClaimsClick = onMyClaimsClick,
            onMyListingsClick = onMyListingsClick,
            unreadBookingCount = foodViewModel.getUnreadBookingCount()
        )
    }
}

@Composable
private fun EmptyFoodMessage(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 17.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(15.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
