
package com.example.a216320_yelfazira_rimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.a216320_yelfazira_rimaniza_project2.navigation.AppNavigation
import com.example.a216320_yelfazira_rimaniza_project2.ui.theme.AppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Gunakan tema warna asal aplikasi.
            AppTheme {
                // Paparkan sistem navigasi aplikasi.
                AppNavigation()
            }
        }
    }
}
