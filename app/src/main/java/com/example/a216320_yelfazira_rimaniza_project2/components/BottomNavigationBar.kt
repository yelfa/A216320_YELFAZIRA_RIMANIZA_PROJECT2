
package com.example.a216320_yelfazira_rimaniza_project2.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

// Bottom Navigation Bar untuk User dan Vendor
@Composable
fun BottomNavigationBar(
    selectedItem: String,
    isVendor: Boolean,
    onItemSelected: (String) -> Unit
) {

    // Senarai menu berbeza mengikut jenis akaun
    val navigationItems = if (isVendor) {
        listOf(
            Triple("Dashboard", Icons.Default.Store, "Dashboard"),
            Triple("Add Food", Icons.Default.Add, "Add Food"),
            Triple("My Listings", Icons.Default.List, "My Listings"),
            Triple("Profile", Icons.Default.Person, "Profile")
        )
    } else {
        listOf(
            Triple("Home", Icons.Default.Home, "Home"),
            Triple("Add Food", Icons.Default.Add, "Add Food"),
            Triple("My Claims", Icons.Default.List, "My Claims"),
            Triple("Profile", Icons.Default.Person, "Profile")
        )
    }

    // Paparkan menu navigasi di bahagian bawah
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        navigationItems.forEach { item ->

            NavigationBarItem(
                selected = selectedItem == item.first,

                // Hantar nama page apabila menu ditekan
                onClick = {
                    onItemSelected(item.first)
                },

                // Paparkan icon menu
                icon = {
                    Icon(
                        imageVector = item.second,
                        contentDescription = item.third
                    )
                },

                // Paparkan nama menu
                label = {
                    Text(item.third)
                },

                // Gunakan warna tema aplikasi
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
