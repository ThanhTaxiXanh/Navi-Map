package vn.navimap.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.StatFs
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class OfflineMbtilesDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val downloadUrl = inputData.getString(KEY_URL) ?: return failure("Thiếu URL dữ liệu")
        val expectedHash = inputData.getString(KEY_SHA256)?.lowercase()
            ?: return failure("Thiếu SHA-256")
        val expectedBytes = inputData.getLong(KEY_SIZE, -1L)
        if (!expectedHash.matches(Regex("[a-f0-9]{64}")) || expectedBytes <= 0L) {
            return failure("Manifest dữ liệu không hợp lệ")
        }
        val url = try {
            URL(downloadUrl)
        } catch (_: Exception) {
            return failure("URL tải dữ liệu không hợp lệ")
        }
        if (url.protocol != "https" || url.host != "github.com") {
            return failure("Chỉ chấp nhận URL HTTPS từ GitHub Releases")
        }

        val directory = applicationContext.getExternalFilesDir("maps") ?: applicationContext.filesDir
        if (!directory.exists() && !directory.mkdirs()) return failure("Không tạo được thư mục bản đồ")
        val stats = StatFs(directory.absolutePath)
        val requiredBytes = (expectedBytes * 1.2).toLong()
        if (stats.availableBytes < requiredBytes) {
            return failure("Không đủ dung lượng trống. Cần tối thiểu " + (requiredBytes / 1_000_000_000.0).formatGb() + " GB")
        }

        val target = File(directory, FILE_NAME)
        val part = File(directory, "$FILE_NAME.part")
        val backup = File(directory, "$FILE_NAME.previous")
        if (target.isFile && target.length() == expectedBytes && sha256(target) == expectedHash) {
            return Result.success(Data.Builder().putString(KEY_SHA256, expectedHash).build())
        }

        var connection: HttpURLConnection? = null
        return try {
            setForeground(createForegroundInfo())
            part.delete()
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 30_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "application/octet-stream")
                connect()
            }
            if (connection.responseCode !in 200..299) {
                throw IOException("Máy chủ trả HTTP " + connection.responseCode)
            }

            var downloaded = 0L
            var lastProgress = -1
            connection.inputStream.buffered().use { input ->
                FileOutputStream(part).buffered().use { output ->
                    val buffer = ByteArray(128 * 1024)
                    while (true) {
                        if (isStopped) throw IOException("Tải bản đồ đã bị dừng")
                        val count = input.read(buffer)
                        if (count < 0) break
                        downloaded += count
                        if (downloaded > expectedBytes) throw IOException("Kích thước tải vượt manifest")
                        output.write(buffer, 0, count)
                        val progress = ((downloaded * 100) / expectedBytes).toInt().coerceIn(0, 100)
                        if (progress != lastProgress) {
                            setProgress(Data.Builder().putInt(KEY_PROGRESS, progress).build())
                            lastProgress = progress
                        }
                    }
                }
            }

            if (downloaded != expectedBytes) {
                throw IOException("Kích thước không khớp: nhận " + downloaded + " / " + expectedBytes + " bytes")
            }
            val actualHash = sha256(part)
            if (actualHash != expectedHash) throw IOException("SHA-256 không khớp; đã hủy gói tải")

            backup.delete()
            if (target.exists() && !target.renameTo(backup)) {
                throw IOException("Không thể bảo toàn gói Offline hiện tại")
            }
            if (!part.renameTo(target)) {
                if (backup.exists()) backup.renameTo(target)
                throw IOException("Không thể cài gói Offline mới")
            }
            backup.delete()

            applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(PREF_SHA256, expectedHash)
                .putString(PREF_DATA_VERSION, inputData.getString(KEY_VERSION) ?: "unknown")
                .apply()

            setProgress(Data.Builder().putInt(KEY_PROGRESS, 100).build())
            Result.success(
                Data.Builder()
                    .putString(KEY_SHA256, expectedHash)
                    .putString(KEY_VERSION, inputData.getString(KEY_VERSION))
                    .build()
            )
        } catch (error: Exception) {
            part.delete()
            if (!target.exists() && backup.exists()) backup.renameTo(target)
            failure(error.message ?: "Không tải được bản đồ Offline")
        } finally {
            connection?.disconnect()
        }
    }

    private fun failure(message: String): Result =
        Result.failure(Data.Builder().putString(KEY_ERROR, message).build())

    private fun createForegroundInfo(): ForegroundInfo {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Tải bản đồ Offline", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Navi-Map đang tải bản đồ Offline")
            .setContentText("Đang tải dữ liệu bản đồ Việt Nam")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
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

    private fun Double.formatGb(): String = String.format("%.1f", this)

    companion object {
        const val KEY_URL = "download_url"
        const val KEY_SHA256 = "sha256"
        const val KEY_SIZE = "size_bytes"
        const val KEY_VERSION = "data_version"
        const val KEY_PROGRESS = "progress"
        const val KEY_ERROR = "error"
        const val PREFS_NAME = "navi_map_settings"
        const val PREF_SHA256 = "offline_sha256"
        const val PREF_DATA_VERSION = "offline_data_version"
        const val FILE_NAME = "vietnam-national.mbtiles"
        private const val CHANNEL_ID = "navi_map_offline_download"
        private const val NOTIFICATION_ID = 3401
    }
}
