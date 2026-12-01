package vn.navimap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.io.File
import java.io.IOException
import java.security.MessageDigest

private const val ONLINE_STYLE_URL =
    "https://tiles.openfreemap.org/styles/liberty"
private const val OFFLINE_ASSET_NAME = "benchmark.mbtiles"
private const val OFFLINE_HASH_ASSET_NAME = "benchmark.mbtiles.sha256"
private const val OFFLINE_FILE_NAME = "benchmark.mbtiles"

class MainActivity : ComponentActivity() {
    private var mapView: MapView? = null
    private var offlineTilesFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        offlineTilesFile = installBundledOfflineTiles()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MapScreen(savedInstanceState, offlineTilesFile)
                }
            }
        }
    }

    private fun installBundledOfflineTiles(): File? {
        val target = File(filesDir, OFFLINE_FILE_NAME)
        return try {
            val expectedHash = assets.open(OFFLINE_HASH_ASSET_NAME)
                .bufferedReader()
                .use { it.readText().trim().lowercase() }
            if (!expectedHash.matches(Regex("[a-f0-9]{64}"))) {
                target.delete()
                return null
            }
            if (!target.isFile || sha256(target) != expectedHash) {
                assets.open(OFFLINE_ASSET_NAME).use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
            if (target.length() == 0L || sha256(target) != expectedHash) {
                target.delete()
                null
            } else {
                target
            }
        } catch (_: IOException) {
            target.delete()
            null
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }
    }

    @Composable
    private fun MapScreen(savedInstanceState: Bundle?, offlineFile: File?) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    MapView(context).also { view ->
                        mapView = view
                        view.onCreate(savedInstanceState)
                        view.getMapAsync { map ->
                            if (offlineFile != null) {
                                map.cameraPosition = CameraPosition.Builder()
                                    .target(LatLng(21.3, 106.2))
                                    .zoom(10.0)
                                    .build()
                                map.setStyle(
                                    Style.Builder().fromJson(offlineStyleJson(offlineFile))
                                )
                            } else {
                                map.cameraPosition = CameraPosition.Builder()
                                    .target(LatLng(16.0, 107.5))
                                    .zoom(5.0)
                                    .build()
                                map.setStyle(ONLINE_STYLE_URL)
                            }
                        }
                    }
                }
            )
            Text(
                text = if (offlineFile != null) {
                    "DỮ LIỆU OFFLINE · © OpenMapTiles © OpenStreetMap contributors\nNhãn biển đảo: UBND Hoàng Sa · Du lịch số Khánh Hòa · OSM Wiki (CC BY-SA 2.0)"
                } else {
                    "Bản đồ online · © OpenFreeMap © OpenStreetMap contributors"
                },
                color = Color.DarkGray,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }

    private fun offlineStyleJson(file: File): String {
        val tileUri = "mbtiles://${file.absolutePath}"
        return """
            {
              "version": 8,
              "name": "Navi-Map offline benchmark",
              "font-faces": {
                "Noto Sans Regular": "asset://fonts/NotoSans-Regular.ttf"
              },
              "sources": {
                "local": {
                  "type": "vector",
                  "url": "$tileUri"
                },
                "vn-sea-island-labels": {
                  "type": "geojson",
                  "data": {
                    "type": "FeatureCollection",
                    "features": [
                      {
                        "type": "Feature",
                        "geometry": { "type": "Point", "coordinates": [110.0004, 13.5] },
                        "properties": { "name:vi": "Biển Đông" }
                      },
                      {
                        "type": "Feature",
                        "geometry": { "type": "Point", "coordinates": [112.035, 16.417] },
                        "properties": { "name:vi": "Quần đảo Hoàng Sa (Việt Nam)" }
                      },
                      {
                        "type": "Feature",
                        "geometry": { "type": "Point", "coordinates": [114.4167, 9.4167] },
                        "properties": { "name:vi": "Quần đảo Trường Sa (Việt Nam)" }
                      }
                    ]
                  }
                }
              },
              "layers": [
                {
                  "id": "background",
                  "type": "background",
                  "paint": { "background-color": "#f1f0e9" }
                },
                {
                  "id": "landcover",
                  "type": "fill",
                  "source": "local",
                  "source-layer": "landcover",
                  "paint": { "fill-color": "#dce8d2", "fill-opacity": 0.55 }
                },
                {
                  "id": "landuse",
                  "type": "fill",
                  "source": "local",
                  "source-layer": "landuse",
                  "paint": { "fill-color": "#e8e2cf", "fill-opacity": 0.45 }
                },
                {
                  "id": "water",
                  "type": "fill",
                  "source": "local",
                  "source-layer": "water",
                  "paint": { "fill-color": "#a9d4e8" }
                },
                {
                  "id": "waterway",
                  "type": "line",
                  "source": "local",
                  "source-layer": "waterway",
                  "paint": { "line-color": "#69a9cf", "line-width": 1.2 }
                },
                {
                  "id": "transportation",
                  "type": "line",
                  "source": "local",
                  "source-layer": "transportation",
                  "paint": { "line-color": "#8b8175", "line-width": 1.1 }
                },
                {
                  "id": "place-labels",
                  "type": "symbol",
                  "source": "local",
                  "source-layer": "place",
                  "minzoom": 5,
                  "filter": [
                    "match",
                    ["get", "class"],
                    ["city", "town", "village", "hamlet", "suburb", "neighbourhood"],
                    true,
                    false
                  ],
                  "layout": {
                    "text-field": ["coalesce", ["get", "name:vi"], ["get", "name"], ["get", "name:latin"]],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 5, 10, 9, 13, 11, 15],
                    "text-max-width": 9,
                    "text-anchor": "center",
                    "text-allow-overlap": false
                  },
                  "paint": {
                    "text-color": "#34495e",
                    "text-halo-color": "#ffffff",
                    "text-halo-width": 1.2
                  }
                },
                {
                  "id": "water-name-labels-vi",
                  "type": "symbol",
                  "source": "local",
                  "source-layer": "water_name",
                  "minzoom": 5,
                  "filter": ["has", "name:vi"],
                  "layout": {
                    "text-field": ["get", "name:vi"],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 5, 10, 9, 13],
                    "text-max-width": 10,
                    "text-allow-overlap": false
                  },
                  "paint": {
                    "text-color": "#52758a",
                    "text-halo-color": "#ffffff",
                    "text-halo-width": 1.3
                  }
                },
                {
                  "id": "island-labels",
                  "type": "symbol",
                  "source": "local",
                  "source-layer": "place",
                  "minzoom": 7,
                  "filter": ["==", ["get", "class"], "island"],
                  "layout": {
                    "text-field": ["coalesce", ["get", "name:vi"], ["get", "name"], ["get", "name:latin"]],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 7, 10, 11, 13],
                    "text-max-width": 9,
                    "text-allow-overlap": false
                  },
                  "paint": {
                    "text-color": "#405d70",
                    "text-halo-color": "#ffffff",
                    "text-halo-width": 1.2
                  }
                },
                {
                  "id": "vn-sea-island-overlay-labels",
                  "type": "symbol",
                  "source": "vn-sea-island-labels",
                  "minzoom": 5,
                  "layout": {
                    "text-field": ["get", "name:vi"],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 5, 11, 9, 15, 13, 17],
                    "text-max-width": 14,
                    "text-anchor": "center",
                    "text-allow-overlap": true,
                    "text-ignore-placement": true
                  },
                  "paint": {
                    "text-color": "#355f78",
                    "text-halo-color": "#ffffff",
                    "text-halo-width": 1.6
                  }
                },
                {
                  "id": "road-labels",
                  "type": "symbol",
                  "source": "local",
                  "source-layer": "transportation_name",
                  "minzoom": 9,
                  "filter": ["has", "name"],
                  "layout": {
                    "symbol-placement": "line",
                    "text-field": ["coalesce", ["get", "name:vi"], ["get", "name"], ["get", "ref"]],
                    "text-font": ["Noto Sans Regular"],
                    "text-size": ["interpolate", ["linear"], ["zoom"], 9, 9, 11, 11],
                    "text-max-angle": 30,
                    "text-keep-upright": true,
                    "text-allow-overlap": false
                  },
                  "paint": {
                    "text-color": "#62584e",
                    "text-halo-color": "#ffffff",
                    "text-halo-width": 1
                  }
                }
              ]
            }
        """.trimIndent()
    }

    override fun onStart() {
        super.onStart()
        mapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        mapView?.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView?.onStop()
        super.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView?.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        mapView?.onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        mapView?.onDestroy()
        mapView = null
        super.onDestroy()
    }
}
