package vn.navimap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Observer
import androidx.lifecycle.LifecycleOwner
import androidx.work.BackoffPolicy
import androidx.work.Data
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val ONLINE_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
private const val MANIFEST_URL =
    "https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/manifest.json"
private const val PREFS_NAME = OfflineMbtilesDownloadWorker.PREFS_NAME
private const val PREF_USE_OFFLINE = "use_offline"
private const val UNIQUE_DOWNLOAD_NAME = "navi-map-offline-mbtiles"
private const val PLACES_MARKER_SOURCE = "vn-selected-place"
private const val EMPTY_FEATURE_COLLECTION = "{\"type\":\"FeatureCollection\",\"features\":[]}"

private data class OfflinePackageManifest(
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256: String,
    val dataVersion: String,
    val minZoom: Int,
    val maxZoom: Int
)

private data class PlacesPackageManifest(
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256: String,
    val dataVersion: String,
    val placeCount: Int
)

class MainActivity : ComponentActivity() {
    private var mapView: MapView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)

        val preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val file = offlineTilesFile()
        val savedHash = preferences.getString(OfflineMbtilesDownloadWorker.PREF_SHA256, null)
        val offlineReady = file.isFile && savedHash != null && sha256(file) == savedHash
        val initialOffline = preferences.getBoolean(PREF_USE_OFFLINE, false) && offlineReady
        if (!offlineReady && preferences.getBoolean(PREF_USE_OFFLINE, false)) {
            preferences.edit().putBoolean(PREF_USE_OFFLINE, false).apply()
        }

        val placesFile = placesDatabaseFile()
        val savedPlacesHash = preferences.getString(PlacesDownload.PREF_SHA256, null)
        val placesReady = placesFile.isFile && savedPlacesHash != null &&
            sha256(placesFile) == savedPlacesHash && PlacesIndex.inspect(placesFile) != null
        if (!placesReady) {
            preferences.edit()
                .remove(PlacesDownload.PREF_SHA256)
                .remove(PlacesDownload.PREF_SIZE)
                .remove(PlacesDownload.PREF_VERSION)
                .remove(PlacesDownload.PREF_PLACE_COUNT)
                .apply()
        }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MapScreen(savedInstanceState, initialOffline, offlineReady, placesReady)
                }
            }
        }
    }

    private fun placesDatabaseFile(): File =
        File(File(filesDir, PlacesDownload.DIRECTORY), PlacesDownload.FILE_NAME)

    private fun offlineTilesFile(): File {
        val directory = getExternalFilesDir("maps") ?: filesDir
        return File(directory, OfflineMbtilesDownloadWorker.FILE_NAME)
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(128 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun fetchOfflineManifest(): OfflinePackageManifest {
        val connection = (URL(MANIFEST_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IOException("Chưa có gói Offline được phát hành (HTTP " + connection.responseCode + ")")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            if (json.getInt("schema_version") != 1) throw IOException("Phiên bản manifest không được hỗ trợ")
            val downloadUrl = json.getString("download_url")
            val parsedUrl = URL(downloadUrl)
            val hash = json.getString("sha256").lowercase()
            val size = json.getLong("size_bytes")
            val minZoom = json.getInt("min_zoom")
            val maxZoom = json.getInt("max_zoom")
            if (parsedUrl.protocol != "https" || parsedUrl.host != "github.com" ||
                !parsedUrl.path.startsWith("/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/")
            ) {
                throw IOException("Manifest chứa URL tải không được phép")
            }
            if (!hash.matches(Regex("[a-f0-9]{64}")) || size <= 0L || minZoom != 0 || maxZoom < 14) {
                throw IOException("Thông tin gói Offline trong manifest không hợp lệ")
            }
            return OfflinePackageManifest(
                downloadUrl = downloadUrl,
                sizeBytes = size,
                sha256 = hash,
                dataVersion = json.getString("data_version"),
                minZoom = minZoom,
                maxZoom = maxZoom
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchPlacesManifest(): PlacesPackageManifest {
        val connection = (URL(PlacesDownload.MANIFEST_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IOException("Chưa có places.db được phát hành (HTTP " + connection.responseCode + ")")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            if (json.getInt("schema_version") != 1) throw IOException("Phiên bản places.db không được hỗ trợ")
            if (json.optString("package_id") != "navi-map-places") throw IOException("Gói places.db không đúng")
            val downloadUrl = json.getString("download_url")
            val parsedUrl = URL(downloadUrl)
            val hash = json.getString("sha256").lowercase()
            val size = json.getLong("size_bytes")
            val placeCount = json.getInt("place_count")
            if (parsedUrl.protocol != "https" || parsedUrl.host != "github.com" ||
                !parsedUrl.path.startsWith("/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/")
            ) {
                throw IOException("Manifest chứa URL tải places.db không được phép")
            }
            if (!hash.matches(Regex("[a-f0-9]{64}")) || size <= 0L || placeCount <= 0) {
                throw IOException("Thông tin places.db trong manifest không hợp lệ")
            }
            return PlacesPackageManifest(
                downloadUrl = downloadUrl,
                sizeBytes = size,
                sha256 = hash,
                dataVersion = json.optString("source", "không rõ"),
                placeCount = placeCount
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun markerFeatureCollection(place: PlaceSuggestion): String {
        val feature = JSONObject()
            .put("type", "Feature")
            .put(
                "geometry",
                JSONObject()
                    .put("type", "Point")
                    .put("coordinates", JSONArray().put(place.lon).put(place.lat))
            )
            .put("properties", JSONObject().put("name:vi", place.displayName))
        return JSONObject()
            .put("type", "FeatureCollection")
            .put("features", JSONArray().put(feature))
            .toString()
    }

    @Composable
    private fun MapScreen(
        savedInstanceState: Bundle?,
        initialOffline: Boolean,
        initialOfflineReady: Boolean,
        initialPlacesReady: Boolean
    ) {
        var mapReference by remember { mutableStateOf<MapLibreMap?>(null) }
        var useOffline by remember { mutableStateOf(initialOffline) }
        var offlineReady by remember { mutableStateOf(initialOfflineReady) }
        var offlineFile by remember {
            mutableStateOf(if (initialOfflineReady) offlineTilesFile() else null)
        }
        var showSettings by remember { mutableStateOf(false) }
        var loadingManifest by remember { mutableStateOf(false) }
        var downloadStatus by remember {
            mutableStateOf(if (initialOfflineReady) "Đã có dữ liệu bản đồ Offline trên thiết bị." else "Bản đồ mặc định sử dụng dữ liệu Online.")
        }
        var downloadProgress by remember { mutableStateOf(0) }
        var workId by remember { mutableStateOf<UUID?>(null) }
        var placesReady by remember { mutableStateOf(initialPlacesReady) }
        var placesInfo by remember {
            mutableStateOf(if (initialPlacesReady) PlacesIndex.inspect(placesDatabaseFile()) else null)
        }
        var placesWorkId by remember { mutableStateOf<UUID?>(null) }
        var placesProgress by remember { mutableStateOf(0) }
        var loadingPlacesManifest by remember { mutableStateOf(false) }
        var placesStatus by remember {
            mutableStateOf(
                if (initialPlacesReady) "Đã có places.db tìm kiếm địa danh trên thiết bị."
                else "Chưa có dữ liệu tìm kiếm địa danh."
            )
        }
        var searchQuery by remember { mutableStateOf("") }
        var suggestions by remember { mutableStateOf<List<PlaceSuggestion>>(emptyList()) }
        var searching by remember { mutableStateOf(false) }
        var searchError by remember { mutableStateOf<String?>(null) }
        var selectedPlace by remember { mutableStateOf<PlaceSuggestion?>(null) }
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val keyboard = LocalSoftwareKeyboardController.current
        val preferences = remember { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }

        LaunchedEffect(mapReference, useOffline, offlineFile) {
            val map = mapReference ?: return@LaunchedEffect
            val localFile = offlineFile
            if (useOffline && localFile != null && localFile.isFile) {
                map.setStyle(Style.Builder().fromJson(offlineStyleJson()))
            } else {
                map.setStyle(ONLINE_STYLE_URL) { style ->
                    addOnlineIslandOverlay(style)
                }
            }
        }

        LaunchedEffect(searchQuery, placesReady) {
            if (!placesReady || searchQuery.isBlank()) {
                suggestions = emptyList()
                searching = false
                return@LaunchedEffect
            }
            delay(150)
            searching = true
            try {
                val query = searchQuery
                suggestions = withContext(Dispatchers.IO) {
                    PlacesIndex.search(placesDatabaseFile(), query, 8)
                }
                searchError = null
            } catch (error: Exception) {
                suggestions = emptyList()
                searchError = error.message ?: error.javaClass.simpleName
            } finally {
                searching = false
            }
        }

        LaunchedEffect(selectedPlace, mapReference) {
            val map = mapReference ?: return@LaunchedEffect
            val style = map.style ?: return@LaunchedEffect
            val source = style.getSource(PLACES_MARKER_SOURCE) as? GeoJsonSource
                ?: return@LaunchedEffect
            val place = selectedPlace
            source.setGeoJson(
                if (place == null) EMPTY_FEATURE_COLLECTION else markerFeatureCollection(place)
            )
        }

        DisposableEffect(workId) {
            val id = workId
            if (id == null) {
                onDispose { }
            } else {
                val liveData = WorkManager.getInstance(context).getWorkInfoByIdLiveData(id)
                val observer = Observer<WorkInfo?> { info ->
                    if (info != null) {
                        downloadProgress = info.progress.getInt(OfflineMbtilesDownloadWorker.KEY_PROGRESS, downloadProgress)
                        when (info.state) {
                            WorkInfo.State.ENQUEUED, WorkInfo.State.RUNNING, WorkInfo.State.BLOCKED -> {
                                downloadStatus = if (info.state == WorkInfo.State.RUNNING) {
                                    "Đang tải dữ liệu Offline: " + downloadProgress + "%"
                                } else {
                                    "Đang chờ tải dữ liệu Offline..."
                                }
                            }
                            WorkInfo.State.SUCCEEDED -> {
                                offlineFile = offlineTilesFile()
                                offlineReady = offlineFile?.isFile == true
                                downloadStatus = "Đã tải và xác minh SHA-256 thành công."
                                workId = null
                            }
                            WorkInfo.State.FAILED -> {
                                downloadStatus = info.outputData.getString(OfflineMbtilesDownloadWorker.KEY_ERROR)
                                    ?: "Tải bản đồ Offline thất bại."
                                workId = null
                            }
                            WorkInfo.State.CANCELLED -> {
                                downloadStatus = "Đã hủy tải bản đồ Offline."
                                workId = null
                            }
                        }
                    }
                }
                liveData.observe(this@MainActivity as LifecycleOwner, observer)
                onDispose { liveData.removeObserver(observer) }
            }
        }

        DisposableEffect(placesWorkId) {
            val id = placesWorkId
            if (id == null) {
                onDispose { }
            } else {
                val liveData = WorkManager.getInstance(context).getWorkInfoByIdLiveData(id)
                val observer = Observer<WorkInfo?> { info ->
                    if (info != null) {
                        placesProgress = info.progress.getInt(
                            OfflineMbtilesDownloadWorker.KEY_PROGRESS,
                            placesProgress
                        )
                        when (info.state) {
                            WorkInfo.State.ENQUEUED, WorkInfo.State.RUNNING, WorkInfo.State.BLOCKED -> {
                                placesStatus = if (info.state == WorkInfo.State.RUNNING) {
                                    "Đang tải places.db: " + placesProgress + "%"
                                } else {
                                    "Đang chờ tải places.db..."
                                }
                            }
                            WorkInfo.State.SUCCEEDED -> {
                                placesInfo = PlacesIndex.inspect(placesDatabaseFile())
                                placesReady = placesInfo != null
                                placesStatus = "Đã tải và xác minh places.db."
                                placesWorkId = null
                            }
                            WorkInfo.State.FAILED -> {
                                placesStatus = info.outputData.getString(OfflineMbtilesDownloadWorker.KEY_ERROR)
                                    ?: "Tải places.db thất bại."
                                placesWorkId = null
                            }
                            WorkInfo.State.CANCELLED -> {
                                placesStatus = "Đã hủy tải places.db."
                                placesWorkId = null
                            }
                        }
                    }
                }
                liveData.observe(this@MainActivity as LifecycleOwner, observer)
                onDispose { liveData.removeObserver(observer) }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    MapView(viewContext).also { view ->
                        mapView = view
                        view.onCreate(savedInstanceState)
                        view.getMapAsync { map ->
                            map.cameraPosition = CameraPosition.Builder()
                                .target(LatLng(16.0, 107.5))
                                .zoom(5.0)
                                .build()
                            mapReference = map
                        }
                    }
                }
            )

            if (!showSettings) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 56.dp)
                        .background(Color.White.copy(alpha = 0.95f))
                        .padding(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        label = { Text("Tìm địa danh") },
                        modifier = Modifier.width(240.dp)
                    )
                    if (!placesReady) {
                        Text(
                            "Chưa có dữ liệu tìm kiếm — tải trong ⚙ Cài đặt.",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }
                    suggestions.forEach { place ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPlace = place
                                    searchQuery = place.displayName
                                    suggestions = emptyList()
                                    keyboard?.hide()
                                    mapReference?.animateCamera(
                                        CameraUpdateFactory.newLatLngZoom(
                                            LatLng(place.lat, place.lon),
                                            13.0
                                        )
                                    )
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            Text(
                                place.displayName,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                place.placeType + " · OSM " + place.osmId,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    if (selectedPlace != null) {
                        TextButton(onClick = { selectedPlace = null }) {
                            Text("Bỏ ghim")
                        }
                    }
                    if (placesReady && searchQuery.isNotBlank()) {
                        if (searching) {
                            Text("Đang tìm...", fontSize = 11.sp, color = Color.Gray)
                        } else if (suggestions.isEmpty()) {
                            Text(
                                "Không tìm thấy địa danh phù hợp.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        } else {
                            Text(
                                suggestions.size.toString() + " gợi ý",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    searchError?.let { message ->
                        Text(
                            "Lỗi tìm kiếm: " + message,
                            fontSize = 11.sp,
                            color = Color(0xFFB00020)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.White.copy(alpha = 0.94f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (useOffline) "OFFLINE" else "ONLINE",
                        color = if (useOffline) Color(0xFF276749) else Color(0xFF245B85),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showSettings = true }) {
                        Text("⚙ Cài đặt")
                    }
                }
                Text(
                    text = if (useOffline) {
                        "DỮ LIỆU OFFLINE · © OpenMapTiles · © OpenStreetMap contributors\nĐịa danh: UBND TP Đà Nẵng · Sở VHTTDL Khánh Hòa"
                    } else {
                        "BẢN ĐỒ ONLINE · © OpenFreeMap · © OpenStreetMap contributors\nĐịa danh: UBND TP Đà Nẵng · Sở VHTTDL Khánh Hòa"
                    },
                    color = Color.DarkGray,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF7F8FA))
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(onClick = { showSettings = false }) {
                        Text("← Quay lại bản đồ")
                    }
                    Text(
                        text = "Cài đặt bản đồ",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Mặc định: Online", fontWeight = FontWeight.SemiBold)
                    Text("Bản đồ Online dùng OpenFreeMap. Bạn chỉ tải dữ liệu MBTiles khi muốn sử dụng bản đồ Offline.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                useOffline = false
                                preferences.edit().putBoolean(PREF_USE_OFFLINE, false).apply()
                                downloadStatus = "Đã chuyển sang bản đồ Online."
                            }
                        ) {
                            Text("Dùng Online")
                        }
                        Button(
                            onClick = {
                                if (offlineReady && offlineFile?.isFile == true) {
                                    useOffline = true
                                    preferences.edit().putBoolean(PREF_USE_OFFLINE, true).apply()
                                    downloadStatus = "Đã chuyển sang bản đồ Offline."
                                } else {
                                    downloadStatus = "Bạn cần tải dữ liệu Offline trước."
                                }
                            },
                            enabled = offlineReady && offlineFile?.isFile == true
                        ) {
                            Text("Dùng Offline")
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Dữ liệu Offline", fontWeight = FontWeight.SemiBold)
                    Text(if (offlineReady) "Đã có gói bản đồ Offline trên thiết bị." else "Chưa tải bản đồ Offline.")
                    Button(
                        onClick = {
                            scope.launch {
                                loadingManifest = true
                                downloadStatus = "Đang kiểm tra phiên bản dữ liệu..."
                                try {
                                    val packageManifest = withContext(Dispatchers.IO) {
                                        fetchOfflineManifest()
                                    }
                                    val input = Data.Builder()
                                        .putString(OfflineMbtilesDownloadWorker.KEY_URL, packageManifest.downloadUrl)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_SHA256, packageManifest.sha256)
                                        .putLong(OfflineMbtilesDownloadWorker.KEY_SIZE, packageManifest.sizeBytes)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_VERSION, packageManifest.dataVersion)
                                        .build()
                                    val request = OneTimeWorkRequestBuilder<OfflineMbtilesDownloadWorker>()
                                        .setInputData(input)
                                        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                                        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                                        .build()
                                    WorkManager.getInstance(context).enqueueUniqueWork(
                                        UNIQUE_DOWNLOAD_NAME,
                                        ExistingWorkPolicy.KEEP,
                                        request
                                    )
                                    workId = request.id
                                    downloadProgress = 0
                                    downloadStatus = "Đã bắt đầu tải gói " + packageManifest.dataVersion +
                                        " (zoom " + packageManifest.minZoom + "–" + packageManifest.maxZoom + ")."
                                } catch (error: Exception) {
                                    downloadStatus = error.message ?: "Không kiểm tra được gói Offline."
                                } finally {
                                    loadingManifest = false
                                }
                            }
                        },
                        enabled = !loadingManifest && workId == null
                    ) {
                        Text(if (loadingManifest) "Đang kiểm tra..." else "Tải bản đồ Offline")
                    }
                    if (workId != null) {
                        Text("Tiến độ tải: " + downloadProgress + "%")
                    }
                    Text(downloadStatus, color = Color(0xFF34495E))
                    if (offlineReady) {
                        TextButton(
                            onClick = {
                                if (useOffline) {
                                    useOffline = false
                                    preferences.edit().putBoolean(PREF_USE_OFFLINE, false).apply()
                                }
                                offlineTilesFile().delete()
                                File(offlineTilesFile().parentFile, OfflineMbtilesDownloadWorker.FILE_NAME + ".previous").delete()
                                preferences.edit()
                                    .remove(OfflineMbtilesDownloadWorker.PREF_SHA256)
                                    .remove(OfflineMbtilesDownloadWorker.PREF_DATA_VERSION)
                                    .putBoolean(PREF_USE_OFFLINE, false)
                                    .apply()
                                offlineFile = null
                                offlineReady = false
                                downloadStatus = "Đã xóa dữ liệu Offline khỏi thiết bị."
                            }
                        ) {
                            Text("Xóa dữ liệu Offline")
                        }
                    }
                    Text(
                        "Gói Offline được tải nền, kiểm tra kích thước và SHA-256 trước khi cài. Nếu tải lỗi, bản dữ liệu cũ vẫn được giữ lại.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tìm kiếm địa danh", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (placesReady) {
                            "Đã có places.db trên thiết bị" +
                                (placesInfo?.let { " (" + it.placeCount + " địa danh)" } ?: "") + "."
                        } else {
                            "Chưa có places.db trên thiết bị."
                        }
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                loadingPlacesManifest = true
                                placesStatus = "Đang kiểm tra phiên bản places.db..."
                                try {
                                    val packageManifest = withContext(Dispatchers.IO) {
                                        fetchPlacesManifest()
                                    }
                                    val input = Data.Builder()
                                        .putString(OfflineMbtilesDownloadWorker.KEY_URL, packageManifest.downloadUrl)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_SHA256, packageManifest.sha256)
                                        .putLong(OfflineMbtilesDownloadWorker.KEY_SIZE, packageManifest.sizeBytes)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_VERSION, packageManifest.dataVersion)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_FILE_NAME, PlacesDownload.FILE_NAME)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_DIRECTORY, PlacesDownload.DIRECTORY)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_PREF_SHA256, PlacesDownload.PREF_SHA256)
                                        .putString(OfflineMbtilesDownloadWorker.KEY_PREF_VERSION, PlacesDownload.PREF_VERSION)
                                        .build()
                                    val request = OneTimeWorkRequestBuilder<OfflineMbtilesDownloadWorker>()
                                        .setInputData(input)
                                        .setConstraints(
                                            Constraints.Builder()
                                                .setRequiredNetworkType(NetworkType.CONNECTED)
                                                .build()
                                        )
                                        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                                        .build()
                                    WorkManager.getInstance(context).enqueueUniqueWork(
                                        PlacesDownload.UNIQUE_WORK_NAME,
                                        ExistingWorkPolicy.KEEP,
                                        request
                                    )
                                    placesWorkId = request.id
                                    placesProgress = 0
                                    placesStatus = "Đã bắt đầu tải places.db (" +
                                        packageManifest.placeCount + " địa danh)."
                                } catch (error: Exception) {
                                    placesStatus = error.message ?: "Không kiểm tra được places.db."
                                } finally {
                                    loadingPlacesManifest = false
                                }
                            }
                        },
                        enabled = !loadingPlacesManifest && placesWorkId == null
                    ) {
                        Text(
                            if (loadingPlacesManifest) "Đang kiểm tra..."
                            else "Tải dữ liệu tìm kiếm (3 MB)"
                        )
                    }
                    if (placesWorkId != null) {
                        Text("Tiến độ tải places.db: " + placesProgress + "%")
                    }
                    Text(placesStatus, color = Color(0xFF34495E))
                    if (placesReady) {
                        TextButton(
                            onClick = {
                                placesDatabaseFile().delete()
                                File(
                                    placesDatabaseFile().parentFile,
                                    PlacesDownload.FILE_NAME + ".previous"
                                ).delete()
                                preferences.edit()
                                    .remove(PlacesDownload.PREF_SHA256)
                                    .remove(PlacesDownload.PREF_SIZE)
                                    .remove(PlacesDownload.PREF_VERSION)
                                    .remove(PlacesDownload.PREF_PLACE_COUNT)
                                    .apply()
                                placesReady = false
                                placesInfo = null
                                suggestions = emptyList()
                                selectedPlace = null
                                searchQuery = ""
                                placesStatus = "Đã xóa dữ liệu tìm kiếm địa danh."
                            }
                        ) {
                            Text("Xóa dữ liệu tìm kiếm")
                        }
                    }
                    Text(
                        "places.db được tải từ Release data-latest, kiểm tra SHA-256 trước khi dùng; nếu tải lỗi, dữ liệu cũ vẫn được giữ.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }

    private fun addOnlineIslandOverlay(style: Style) {
        style.addSource(GeoJsonSource("vn-sea-labels", SEA_LABELS_GEOJSON))
        style.addSource(GeoJsonSource("vn-major-islands", MAJOR_ISLANDS_GEOJSON))
        style.addSource(GeoJsonSource(PLACES_MARKER_SOURCE, EMPTY_FEATURE_COLLECTION))

        val archipelagoLabels = SymbolLayer("vn-archipelago-labels", "vn-sea-labels")
            .withProperties(
                PropertyFactory.textField(Expression.get("name:vi")),
                PropertyFactory.textFont(arrayOf("Open Sans Regular")),
                PropertyFactory.textSize(14f),
                PropertyFactory.textColor("#355f78"),
                PropertyFactory.textHaloColor("#ffffff"),
                PropertyFactory.textHaloWidth(1.6f),
                PropertyFactory.textAllowOverlap(true),
                PropertyFactory.textIgnorePlacement(true)
            )
        archipelagoLabels.setMinZoom(5f)
        style.addLayer(archipelagoLabels)

        val islandDots = CircleLayer("vn-major-island-dots", "vn-major-islands")
            .withProperties(
                PropertyFactory.circleRadius(3.5f),
                PropertyFactory.circleColor("#a34f35"),
                PropertyFactory.circleStrokeColor("#ffffff"),
                PropertyFactory.circleStrokeWidth(1.2f)
            )
        islandDots.setMinZoom(7f)
        style.addLayer(islandDots)

        val islandLabels = SymbolLayer("vn-major-island-labels", "vn-major-islands")
            .withProperties(
                PropertyFactory.textField(Expression.get("name:vi")),
                PropertyFactory.textFont(arrayOf("Open Sans Regular")),
                PropertyFactory.textSize(12f),
                PropertyFactory.textColor("#68452f"),
                PropertyFactory.textHaloColor("#ffffff"),
                PropertyFactory.textHaloWidth(1.4f),
                PropertyFactory.textAllowOverlap(true),
                PropertyFactory.textIgnorePlacement(true)
            )
        islandLabels.setMinZoom(7f)
        style.addLayer(islandLabels)

        val selectedDot = CircleLayer("vn-selected-place-dot", PLACES_MARKER_SOURCE)
            .withProperties(
                PropertyFactory.circleRadius(7f),
                PropertyFactory.circleColor("#d1453b"),
                PropertyFactory.circleStrokeColor("#ffffff"),
                PropertyFactory.circleStrokeWidth(2f)
            )
        style.addLayer(selectedDot)

        val selectedLabel = SymbolLayer("vn-selected-place-label", PLACES_MARKER_SOURCE)
            .withProperties(
                PropertyFactory.textField(Expression.get("name:vi")),
                PropertyFactory.textFont(arrayOf("Open Sans Regular")),
                PropertyFactory.textSize(13f),
                PropertyFactory.textColor("#8b2f27"),
                PropertyFactory.textHaloColor("#ffffff"),
                PropertyFactory.textHaloWidth(1.6f),
                PropertyFactory.textOffset(arrayOf(0f, 1.6f)),
                PropertyFactory.textAllowOverlap(true),
                PropertyFactory.textIgnorePlacement(true)
            )
        style.addLayer(selectedLabel)
    }

    private fun offlineStyleJson(): String {
        return OFFLINE_STYLE_JSON.replace("__TILE_URI__", "mbtiles://" + offlineTilesFile().absolutePath)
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

private const val SEA_LABELS_GEOJSON = """
{
  "type": "FeatureCollection",
  "features": [
    {"type":"Feature","geometry":{"type":"Point","coordinates":[110.0004,13.5]},"properties":{"name:vi":"Biển Đông"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[112.035,16.417]},"properties":{"name:vi":"Quần đảo Hoàng Sa"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[114.4167,9.4167]},"properties":{"name:vi":"Quần đảo Trường Sa"}}
  ]
}
"""

private const val MAJOR_ISLANDS_GEOJSON = """
{
  "type": "FeatureCollection",
  "features": [
    {"type":"Feature","geometry":{"type":"Point","coordinates":[111.601944,16.533333]},"properties":{"name:vi":"Đảo Hoàng Sa"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[112.333333,16.833889]},"properties":{"name:vi":"Đảo Phú Lâm"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[112.718333,16.667500]},"properties":{"name:vi":"Đảo Linh Côn"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[111.931944,8.641667]},"properties":{"name:vi":"Đảo Trường Sa"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[114.300000,11.431944]},"properties":{"name:vi":"Đảo Song Tử Tây"}},
    {"type":"Feature","geometry":{"type":"Point","coordinates":[114.366667,10.179167]},"properties":{"name:vi":"Đảo Nam Yết"}}
  ]
}
"""

private const val OFFLINE_STYLE_JSON = """
{
  "version": 8,
  "name": "Navi-Map Offline",
  "font-faces": {
    "Noto Sans Regular": "asset://fonts/NotoSans-Regular.ttf"
  },
  "sources": {
    "local": {"type":"vector","url":"__TILE_URI__"},
    "vn-selected-place": {"type":"geojson","data":{"type":"FeatureCollection","features":[]}},
    "vn-sea-labels": {
      "type":"geojson",
      "data": {
        "type":"FeatureCollection",
        "features": [
          {"type":"Feature","geometry":{"type":"Point","coordinates":[110.0004,13.5]},"properties":{"name:vi":"Biển Đông"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[112.035,16.417]},"properties":{"name:vi":"Quần đảo Hoàng Sa"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[114.4167,9.4167]},"properties":{"name:vi":"Quần đảo Trường Sa"}}
        ]
      }
    },
    "vn-major-islands": {
      "type":"geojson",
      "data": {
        "type":"FeatureCollection",
        "features": [
          {"type":"Feature","geometry":{"type":"Point","coordinates":[111.601944,16.533333]},"properties":{"name:vi":"Đảo Hoàng Sa"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[112.333333,16.833889]},"properties":{"name:vi":"Đảo Phú Lâm"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[112.718333,16.667500]},"properties":{"name:vi":"Đảo Linh Côn"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[111.931944,8.641667]},"properties":{"name:vi":"Đảo Trường Sa"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[114.300000,11.431944]},"properties":{"name:vi":"Đảo Song Tử Tây"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[114.366667,10.179167]},"properties":{"name:vi":"Đảo Nam Yết"}}
        ]
      }
    }
  },
  "layers": [
    {"id":"background","type":"background","paint":{"background-color":"#f1f0e9"}},
    {"id":"landcover","type":"fill","source":"local","source-layer":"landcover","paint":{"fill-color":"#dce8d2","fill-opacity":0.55}},
    {"id":"landuse","type":"fill","source":"local","source-layer":"landuse","paint":{"fill-color":"#e8e2cf","fill-opacity":0.45}},
    {"id":"water","type":"fill","source":"local","source-layer":"water","paint":{"fill-color":"#a9d4e8"}},
    {"id":"waterway","type":"line","source":"local","source-layer":"waterway","paint":{"line-color":"#69a9cf","line-width":1.2}},
    {"id":"transportation","type":"line","source":"local","source-layer":"transportation","paint":{"line-color":"#8b8175","line-width":1.1}},
    {"id":"boundary","type":"line","source":"local","source-layer":"boundary",
      "paint":{"line-color":"#b09fbf","line-width":["interpolate",["linear"],["zoom"],3,0.6,8,1.2],"line-dasharray":[3,2]}},
    {"id":"park-fill","type":"fill","source":"local","source-layer":"park",
      "paint":{"fill-color":"#d3e6c4","fill-opacity":0.55}},
    {"id":"building-fill","type":"fill","source":"local","source-layer":"building","minzoom":14,
      "paint":{"fill-color":"#e3dccd","fill-opacity":0.6}},
    {
      "id":"place-labels","type":"symbol","source":"local","source-layer":"place","minzoom":3,
      "filter":["match",["get","class"],["country","state","province","region","city","town","village","hamlet","suburb","quarter","neighbourhood"],true,false],
      "layout":{"text-field":["coalesce",["get","name:vi"],["get","name"],["get","name:latin"]],"text-font":["Noto Sans Regular"],"text-size":["interpolate",["linear"],["zoom"],3,11,6,12,10,13,14,15],"text-max-width":9,"text-anchor":"center","text-allow-overlap":false},
      "paint":{"text-color":"#34495e","text-halo-color":"#ffffff","text-halo-width":1.2}
    },
    {
      "id":"water-name-labels-vi","type":"symbol","source":"local","source-layer":"water_name","minzoom":5,
      "filter":["any",["has","name:vi"],["has","name"]],
      "layout":{"text-field":["coalesce",["get","name:vi"],["get","name"]],"text-font":["Noto Sans Regular"],"text-size":["interpolate",["linear"],["zoom"],5,10,9,13,14,15],"text-max-width":10,"text-allow-overlap":false},
      "paint":{"text-color":"#52758a","text-halo-color":"#ffffff","text-halo-width":1.3}
    },
    {
      "id":"vn-archipelago-labels","type":"symbol","source":"vn-sea-labels","minzoom":5,
      "layout":{"text-field":["get","name:vi"],"text-font":["Noto Sans Regular"],"text-size":["interpolate",["linear"],["zoom"],5,12,9,16,13,18],"text-max-width":16,"text-anchor":"center","text-allow-overlap":true,"text-ignore-placement":true},
      "paint":{"text-color":"#355f78","text-halo-color":"#ffffff","text-halo-width":1.6}
    },
    {
      "id":"vn-major-island-dots","type":"circle","source":"vn-major-islands","minzoom":7,
      "paint":{"circle-radius":3.5,"circle-color":"#a34f35","circle-stroke-color":"#ffffff","circle-stroke-width":1.2}
    },
    {
      "id":"vn-major-island-labels","type":"symbol","source":"vn-major-islands","minzoom":7,
      "layout":{"text-field":["get","name:vi"],"text-font":["Noto Sans Regular"],"text-size":["interpolate",["linear"],["zoom"],7,10,11,12,14,13],"text-max-width":10,"text-allow-overlap":true,"text-ignore-placement":true},
      "paint":{"text-color":"#68452f","text-halo-color":"#ffffff","text-halo-width":1.4}
    },
    {
      "id":"vn-selected-place-dot","type":"circle","source":"vn-selected-place",
      "paint":{"circle-radius":7,"circle-color":"#d1453b","circle-stroke-color":"#ffffff","circle-stroke-width":2}
    },
    {
      "id":"vn-selected-place-label","type":"symbol","source":"vn-selected-place",
      "layout":{"text-field":["get","name:vi"],"text-font":["Noto Sans Regular"],"text-size":13,"text-offset":[0,1.6],"text-allow-overlap":true,"text-ignore-placement":true},
      "paint":{"text-color":"#8b2f27","text-halo-color":"#ffffff","text-halo-width":1.6}
    },
    {
      "id":"poi-labels","type":"symbol","source":"local","source-layer":"poi","minzoom":14,
      "filter":["all",["any",["has","name"],["has","name:vi"]],["match",["get","class"],["shop","restaurant","hospital","school","university","airport","railway","bus","town_hall","park","museum","attraction","lodging","grocery","fuel","place_of_worship","college"],true,false]],
      "layout":{"text-field":["coalesce",["get","name:vi"],["get","name"]],"text-font":["Noto Sans Regular"],"text-size":["interpolate",["linear"],["zoom"],14,10,16,12],"text-max-width":8,"text-anchor":"top","text-offset":[0,0.6],"text-allow-overlap":false},
      "paint":{"text-color":"#5d4a3f","text-halo-color":"#ffffff","text-halo-width":1.1}
    },
    {
      "id":"road-labels","type":"symbol","source":"local","source-layer":"transportation_name","minzoom":10,
      "filter":["any",["has","name"],["has","name:vi"],["has","ref"]],
      "layout":{"symbol-placement":"line","text-field":["coalesce",["get","name:vi"],["get","name"],["get","name:latin"],["get","ref"]],"text-font":["Noto Sans Regular"],"text-size":["interpolate",["linear"],["zoom"],10,9,12,11,14,13.5],"text-max-angle":30,"text-keep-upright":true,"text-allow-overlap":false,"symbol-spacing":300},
      "paint":{"text-color":"#62584e","text-halo-color":"#ffffff","text-halo-width":1}
    }
  ]
}
"""

// CI validation: Online is the default; Offline MBTiles is downloaded on demand from Settings.
// User-selected Offline data is never packaged into the APK.
