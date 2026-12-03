package vn.navimap.app

import android.database.sqlite.SQLiteDatabase
import android.util.Log
import java.io.File

data class PlaceSuggestion(
    val osmId: Long,
    val name: String,
    val displayName: String,
    val placeType: String,
    val lat: Double,
    val lon: Double
)

data class PlacesInfo(val placeCount: Int, val dataVersion: String)

/**
 * Đọc places.db (do data-pipeline dựng) để gợi ý địa danh.
 * SQLite trên Android không chắc có module FTS5, nên truy vấn dùng cột
 * `search_terms` đã chuẩn hóa sẵn (LIKE) — cùng kết quả, chạy được mọi máy.
 */
object PlacesIndex {
    private const val TAG = "PlacesIndex"

    private const val SEARCH_SQL = """
        SELECT osm_id,
               name,
               display_name,
               place_type,
               lat,
               lon
        FROM places
        WHERE search_terms LIKE ? ESCAPE '\'
           OR display_name LIKE ? ESCAPE '\'
        ORDER BY rank DESC, name ASC, osm_id ASC
        LIMIT ?
    """

    /** Kiểm places.db hợp lệ (schema_version 1, có địa danh); trả null nếu không dùng được. */
    fun inspect(file: File): PlacesInfo? {
        if (!file.isFile || file.length() == 0L) return null
        return try {
            open(file).use { database ->
                val metadata = mutableMapOf<String, String>()
                database.rawQuery("SELECT key, value FROM metadata", null).use { cursor ->
                    while (cursor.moveToNext()) metadata[cursor.getString(0)] = cursor.getString(1)
                }
                if (metadata["schema_version"] != "1") return null
                val placeCount = database
                    .rawQuery("SELECT COUNT(*) FROM places", null)
                    .use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
                if (placeCount <= 0) return null
                PlacesInfo(
                    placeCount = placeCount,
                    dataVersion = metadata["source"] ?: "không rõ"
                )
            }
        } catch (error: Exception) {
            Log.w(TAG, "places.db không dùng được", error)
            null
        }
    }

    fun search(file: File, text: String, limit: Int = 8): List<PlaceSuggestion> {
        val pattern = PlacesQuery.buildLikePattern(text) ?: return emptyList()
        if (!file.isFile) return emptyList()
        return try {
            open(file).use { database ->
                val results = mutableListOf<PlaceSuggestion>()
                val max = limit.coerceIn(1, 20).toString()
                database.rawQuery(SEARCH_SQL, arrayOf(pattern, pattern, max))
                    .use { cursor ->
                        while (cursor.moveToNext()) {
                            results.add(
                                PlaceSuggestion(
                                    osmId = cursor.getLong(0),
                                    name = cursor.getString(1),
                                    displayName = cursor.getString(2),
                                    placeType = cursor.getString(3),
                                    lat = cursor.getDouble(4),
                                    lon = cursor.getDouble(5)
                                )
                            )
                        }
                    }
                results
            }
        } catch (error: Exception) {
            Log.w(TAG, "Tìm địa danh thất bại", error)
            emptyList()
        }
    }

    private fun open(file: File): SQLiteDatabase =
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
}

/** Hợp đồng tải places.db từ Release `data-latest` (cùng cách với gói MBTiles). */
object PlacesDownload {
    const val MANIFEST_URL =
        "https://github.com/ThanhTaxiXanh/Navi-Map/releases/download/data-latest/places-manifest.json"
    const val FILE_NAME = "places.db"
    const val DIRECTORY = "places"
    const val PREF_SHA256 = "places_sha256"
    const val PREF_SIZE = "places_size_bytes"
    const val PREF_VERSION = "places_data_version"
    const val PREF_PLACE_COUNT = "places_place_count"
    const val UNIQUE_WORK_NAME = "navi-map-places-db"
}
