package com.example.a216320_yelfazira_rimaniza_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodItem
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodStatus
import com.example.a216320_yelfazira_rimaniza_project2.data.UserRole
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel

@Composable
fun SearchScreen(
    foodViewModel: FoodViewModel,
    onFoodClick: (FoodItem) -> Unit,
    onPrimaryHomeClick: () -> Unit,
    onAddClick: () -> Unit,
    onSecondaryListClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var submittedQuery by rememberSaveable { mutableStateOf("") }
    val isVendor = foodViewModel.currentUser?.role == UserRole.VENDOR
    val searchResults = foodViewModel.foodList.filter { food ->
        food.status == FoodStatus.AVAILABLE && (
            food.name.contains(submittedQuery, ignoreCase = true) ||
            food.description.contains(submittedQuery, ignoreCase = true) ||
            food.location.contains(submittedQuery, ignoreCase = true)
        )
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("Explore food", "Find free meals and reduced-price food")
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    OutlinedTextField(
                        value = searchQuery, onValueChange = { searchQuery = it },
                        label = { Text("Food name or pickup location") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    AppPrimaryButton("Search food", { submittedQuery = searchQuery.trim() }, Modifier.fillMaxWidth(), icon = Icons.Outlined.Search)
                }
            }
            if (submittedQuery.isNotBlank()) {
                AppSectionHeader("Search results", "${searchResults.size} result${if (searchResults.size == 1) "" else "s"} found")
                if (searchResults.isEmpty()) {
                    AppEmptyState(title = "No food found", description = "Try a different food name or pickup location.")
                } else {
                    searchResults.forEach { food ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AppFoodImage(food, size = 88)
                                Column(Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    AppLocationText(food.location)
                                    Spacer(Modifier.height(5.dp))
                                    Text(if (food.type.name == "FREE") "FREE FOOD" else "RM %.2f".format(food.price), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { onFoodClick(food) }, contentPadding = PaddingValues(0.dp)) { Text("View details") }
                                }
                            }
                        }
                    }
                }
            } else {
                AppEmptyState(icon = Icons.Outlined.Search, title = "What are you looking for?", description = "Search by meal name or the location where it can be collected.")
            }
            Spacer(Modifier.height(10.dp))
        }
        FoodShareBottomBar(
            selectedTab = if (isVendor) "Dashboard" else "Home", isVendor = isVendor,
            onPrimaryHomeClick = onPrimaryHomeClick, onSearchClick = {}, onAddClick = onAddClick,
            onSecondaryListClick = onSecondaryListClick, onProfileClick = onProfileClick
        )
    }
}
