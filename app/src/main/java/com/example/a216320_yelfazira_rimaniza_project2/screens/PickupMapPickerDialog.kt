package com.example.a216320_yelfazira_rimaniza_project2.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.a216320_yelfazira_rimaniza_project2.data.LocationPoint
import com.example.a216320_yelfazira_rimaniza_project2.data.remote.NominatimApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PickupMapPickerDialog(
    initialPoint: LocationPoint?,
    onDismiss: () -> Unit,
    onConfirm: (LocationPoint) -> Unit
) {
    val scope = rememberCoroutineScope()
    var latitude by remember { mutableDoubleStateOf(initialPoint?.latitude ?: 2.9213) }
    var longitude by remember { mutableDoubleStateOf(initialPoint?.longitude ?: 101.7789) }
    var label by remember { mutableStateOf("Move the map pin to your pickup point") }
    var isResolving by remember { mutableStateOf(false) }
    var mapReady by remember { mutableStateOf(false) }
    var mapFailed by remember { mutableStateOf(false) }
    var retryKey by remember { mutableIntStateOf(0) }

    val startLat = initialPoint?.latitude ?: 2.9213
    val startLon = initialPoint?.longitude ?: 101.7789

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose pickup location", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Tap the map or drag the pin to select where the food will be collected.",
                    style = MaterialTheme.typography.bodySmall
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    key(retryKey) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { viewContext ->
                                WebView(viewContext).apply {
                                    setBackgroundColor(AndroidColor.rgb(239, 244, 239))
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        loadsImagesAutomatically = true
                                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                        allowContentAccess = true
                                        javaScriptCanOpenWindowsAutomatically = false
                                    }
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: android.webkit.WebResourceError?
                                        ) {
                                            super.onReceivedError(view, request, error)
                                            if (request?.isForMainFrame == true) {
                                                Handler(Looper.getMainLooper()).post {
                                                    mapFailed = true
                                                    mapReady = false
                                                }
                                            }
                                        }
                                    }
                                    addJavascriptInterface(object {
                                        @JavascriptInterface
                                        fun selectPoint(lat: Double, lon: Double) {
                                            Handler(Looper.getMainLooper()).post {
                                                latitude = lat
                                                longitude = lon
                                                label = "Selected point: %.5f, %.5f".format(lat, lon)
                                            }
                                        }

                                        @JavascriptInterface
                                        fun onMapReady() {
                                            Handler(Looper.getMainLooper()).post {
                                                mapReady = true
                                                mapFailed = false
                                            }
                                        }

                                        @JavascriptInterface
                                        fun onMapFailed() {
                                            Handler(Looper.getMainLooper()).post {
                                                mapFailed = true
                                                mapReady = false
                                            }
                                        }
                                    }, "AndroidBridge")

                                    val html = """
                                        <!doctype html>
                                        <html>
                                        <head>
                                          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1" />
                                          <style>
                                            html, body, #map { height:100%; width:100%; margin:0; padding:0; }
                                            body { background:#eff4ef; font-family:Arial,sans-serif; }
                                            #map { background:#e6eee7; }
                                            .map-message { padding:18px; color:#405447; text-align:center; }
                                          </style>
                                        </head>
                                        <body>
                                          <div id="map"><div class="map-message">Loading map…</div></div>
                                          <script>
                                            const startLat = $startLat;
                                            const startLon = $startLon;
                                            function loadLeafletCss(index) {
                                              const urls = [
                                                'https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css',
                                                'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
                                              ];
                                              if (index >= urls.length) return;
                                              const link = document.createElement('link');
                                              link.rel = 'stylesheet';
                                              link.href = urls[index];
                                              link.onerror = function() { loadLeafletCss(index + 1); };
                                              document.head.appendChild(link);
                                            }
                                            function initMap() {
                                              try {
                                                const map = L.map('map', { zoomControl:true }).setView([startLat, startLon], 16);
                                                const tiles = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                                                  maxZoom:19,
                                                  subdomains:'abc',
                                                  attribution:'&copy; OpenStreetMap contributors'
                                                }).addTo(map);
                                                let marker = L.marker([startLat, startLon], { draggable:true }).addTo(map);
                                                function send(point) {
                                                  AndroidBridge.selectPoint(point.lat, point.lng);
                                                }
                                                map.on('click', function(event) {
                                                  marker.setLatLng(event.latlng);
                                                  send(event.latlng);
                                                });
                                                marker.on('dragend', function(event) {
                                                  send(event.target.getLatLng());
                                                });
                                                setTimeout(function() { map.invalidateSize(); }, 250);
                                                send({lat:startLat, lng:startLon});
                                                AndroidBridge.onMapReady();
                                              } catch (error) {
                                                document.getElementById('map').innerHTML = '<div class="map-message">The map could not be displayed. Please try again.</div>';
                                                AndroidBridge.onMapFailed();
                                              }
                                            }
                                            function loadLeaflet(index) {
                                              const urls = [
                                                'https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js',
                                                'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
                                              ];
                                              if (index >= urls.length) {
                                                document.getElementById('map').innerHTML = '<div class="map-message">Unable to load the map. Check your internet connection and try again.</div>';
                                                AndroidBridge.onMapFailed();
                                                return;
                                              }
                                              const script = document.createElement('script');
                                              script.src = urls[index];
                                              script.onload = initMap;
                                              script.onerror = function() { loadLeaflet(index + 1); };
                                              document.head.appendChild(script);
                                            }
                                            loadLeafletCss(0);
                                            loadLeaflet(0);
                                          </script>
                                        </body>
                                        </html>
                                    """.trimIndent()
                                    loadDataWithBaseURL("https://campusfoodshare.local/", html, "text/html", "UTF-8", null)
                                }
                            }
                        )
                    }
                    if (!mapReady && !mapFailed) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                    if (mapFailed) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Map unavailable. Check your internet connection.", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = {
                                mapFailed = false
                                mapReady = false
                                retryKey++
                            }) { Text("Try again") }
                        }
                    }
                }
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("Map data © OpenStreetMap contributors", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(enabled = !isResolving && mapReady && !mapFailed, onClick = {
                isResolving = true
                scope.launch {
                    val point = withContext(Dispatchers.IO) {
                        runCatching { NominatimApi.reverseGeocode(latitude, longitude) }
                            .getOrElse {
                                LocationPoint(
                                    latitude = latitude,
                                    longitude = longitude,
                                    label = "Pickup point (%.5f, %.5f)".format(latitude, longitude)
                                )
                            }
                    }
                    isResolving = false
                    onConfirm(point)
                }
            }) { Text(if (isResolving) "Finding place…" else "Confirm location") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
