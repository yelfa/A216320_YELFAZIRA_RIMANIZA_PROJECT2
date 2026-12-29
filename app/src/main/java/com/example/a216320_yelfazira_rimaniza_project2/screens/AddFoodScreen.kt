package com.example.a216320_yelfazira_rimaniza_project2.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216320_yelfazira_rimaniza_project2.components.*
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodItem
import com.example.a216320_yelfazira_rimaniza_project2.data.FoodType
import com.example.a216320_yelfazira_rimaniza_project2.data.LocationPoint
import com.example.a216320_yelfazira_rimaniza_project2.data.UserRole
import com.example.a216320_yelfazira_rimaniza_project2.utils.*
import com.example.a216320_yelfazira_rimaniza_project2.viewmodel.FoodViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AddFoodScreen(
    foodViewModel: FoodViewModel,
    onSubmit: (FoodItem, (String?) -> Unit) -> Unit,
    onSubmitSuccess: () -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onClaimsClick: () -> Unit,
    onMyListingsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = foodViewModel.currentUser
    val isVendor = user?.role == UserRole.VENDOR

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var selectedType by remember { mutableStateOf(FoodType.FREE) }
    var price by remember { mutableStateOf("") }
    var originalPrice by remember { mutableStateOf("") }
    var imagePath by remember { mutableStateOf("") }
    var pendingCameraPath by remember { mutableStateOf("") }
    var pickupPoint by remember { mutableStateOf<LocationPoint?>(null) }
    var showMap by remember { mutableStateOf(false) }
    var isResolvingLocation by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    fun onPickupPermissionGranted() {
        isResolvingLocation = true
        requestCurrentLocation(context) { point ->
            isResolvingLocation = false
            if (point != null) {
                pickupPoint = point
                foodViewModel.updateCurrentLocation(point)
                feedback = "Current location selected."
                feedbackIsError = false
            } else {
                feedback = "Could not obtain GPS location. Turn on Location Services and try again."
                feedbackIsError = true
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) onPickupPermissionGranted()
        else { feedback = "Location permission is needed to use your current location."; feedbackIsError = true }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val path = withContext(Dispatchers.IO) { copyUriToAppStorage(context, uri) }
            if (path != null) { imagePath = path; feedback = "Photo added."; feedbackIsError = false }
            else { feedback = "Unable to open that image. Please try another photo."; feedbackIsError = true }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved && pendingCameraPath.isNotBlank()) imagePath = pendingCameraPath
        else { runCatching { java.io.File(pendingCameraPath).delete() }; feedback = "Photo capture was cancelled."; feedbackIsError = true }
    }

    val previewBitmap = remember(imagePath) {
        if (imagePath.isNotBlank()) runCatching { decodeFoodBitmap(imagePath)?.asImageBitmap() }.getOrNull() else null
    }

    if (showMap) {
        PickupMapPickerDialog(
            initialPoint = pickupPoint ?: foodViewModel.currentLocation,
            onDismiss = { showMap = false },
            onConfirm = { point -> pickupPoint = point; showMap = false; feedback = "Pickup location selected."; feedbackIsError = false }
        )
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AppPageHeader("Add Food", "Share a meal with the campus community", onBackClick)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.78f)) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Fastfood, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp)) }
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Good food deserves to be shared", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Complete the details and choose a pickup point on the map.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Food information", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = name, onValueChange = { name = it; feedback = null },
                        label = { Text("Food name") }, placeholder = { Text("e.g. Chicken rice") },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = fieldColors,

                    )
                    OutlinedTextField(value = quantity, onValueChange = { quantity = it.filter(Char::isDigit) }, label = { Text("Quantity / portions") }, placeholder = { Text("e.g. 5") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = fieldColors)
                    if (isVendor) {
                        Text("Food type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FoodTypeOption("Free food", selectedType == FoodType.FREE, Modifier.weight(1f)) { selectedType = FoodType.FREE; price = ""; originalPrice = "" }
                            FoodTypeOption("Reduced price", selectedType == FoodType.REDUCED_PRICE, Modifier.weight(1f)) { selectedType = FoodType.REDUCED_PRICE }
                        }
                        if (selectedType == FoodType.REDUCED_PRICE) {
                            OutlinedTextField(value = price, onValueChange = { price = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("Selling price (RM)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = fieldColors)
                            OutlinedTextField(value = originalPrice, onValueChange = { originalPrice = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("Original price (RM)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true, colors = fieldColors)
                        }
                    } else {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text("Students can share free food only.", modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, placeholder = { Text("Describe the food and any helpful details") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), minLines = 3, colors = fieldColors)
                }
            }

            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pickup location", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Choose the exact place where the food will be collected.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (hasLocationPermission(context)) onPickupPermissionGranted()
                                else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), enabled = !isResolvingLocation
                        ) {
                            Icon(Icons.Outlined.LocationOn, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Current Location")
                        }
                        OutlinedButton(onClick = { showMap = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Outlined.Map, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Choose on Map")
                        }
                    }
                    if (isResolvingLocation) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (pickupPoint != null) {
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                                Column(Modifier.weight(1f)) {
                                    Text(pickupPoint!!.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("%.5f, %.5f".format(pickupPoint!!.latitude, pickupPoint!!.longitude), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                TextButton(onClick = { pickupPoint = null }) { Text("Change") }
                            }
                        }
                    } else {
                        Text("No pickup point selected yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Photo actions intentionally appear at the bottom of the form.
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Food photo", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    if (previewBitmap != null) {
                        Box(Modifier.fillMaxWidth().height(180.dp)) {
                            Image(previewBitmap, contentDescription = "Selected food photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            TextButton(onClick = { imagePath = "" }, modifier = Modifier.align(Alignment.TopEnd)) { Text("Remove", color = Color.White) }
                        }
                    } else {
                        Surface(Modifier.fillMaxWidth().height(118.dp), shape = RoundedCornerShape(17.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Outlined.AddAPhoto, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("Add a clear photo of your food", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            val request = createCameraImageRequest(context)
                            if (request != null) {
                                pendingCameraPath = request.filePath
                                runCatching { cameraLauncher.launch(request.uri) }.onFailure { feedback = "No camera app is available. Use Gallery instead."; feedbackIsError = true }
                            } else { feedback = "Unable to open the camera."; feedbackIsError = true }
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp)) {
                            Icon(Icons.Outlined.AddAPhoto, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Take Photo")
                        }
                        OutlinedButton(onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp)) {
                            Icon(Icons.Outlined.Collections, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(5.dp)); Text("Upload Gallery")
                        }
                    }
                }
            }

            feedback?.let { Text(it, color = if (feedbackIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
            AppPrimaryButton(
                text = if (isSubmitting) "Publishing…" else "Add Food Listing",
                enabled = !isSubmitting && name.isNotBlank() && quantity.toIntOrNull()?.let { it > 0 } == true && pickupPoint != null && (!isVendor || selectedType == FoodType.FREE || (price.toDoubleOrNull() ?: 0.0) > 0.0 && (originalPrice.toDoubleOrNull() ?: 0.0) > (price.toDoubleOrNull() ?: 0.0)),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val pickup = pickupPoint ?: return@AppPrimaryButton
                    val food = FoodItem(
                        id = "", name = name.trim(), description = description.trim(), quantity = quantity.toInt(),
                        location = pickup.label, imageUrl = "", imageUri = imagePath, pickupLatitude = pickup.latitude,
                        pickupLongitude = pickup.longitude, type = selectedType,
                        price = price.toDoubleOrNull() ?: 0.0, originalPrice = originalPrice.toDoubleOrNull() ?: 0.0,
                        vendorName = user?.let { if (it.role == UserRole.VENDOR) it.businessName.ifBlank { it.name } else it.name } ?: "Student"
                    )
                    isSubmitting = true
                    onSubmit(food) { error ->
                        isSubmitting = false
                        if (error == null) onSubmitSuccess()
                        else { feedback = error; feedbackIsError = true }
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
        }
        FoodShareBottomBar(
            selectedTab = "Add Food", isVendor = isVendor,
            onPrimaryHomeClick = onHomeClick, onSearchClick = {}, onAddClick = {},
            onSecondaryListClick = if (isVendor) onMyListingsClick else onClaimsClick,
            onProfileClick = onProfileClick, onClaimsClick = onClaimsClick, onMyListingsClick = onMyListingsClick,
            unreadBookingCount = foodViewModel.getUnreadBookingCount()
        )
    }
}


@Composable
private fun FoodTypeOption(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            RadioButton(selected = selected, onClick = null)
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
