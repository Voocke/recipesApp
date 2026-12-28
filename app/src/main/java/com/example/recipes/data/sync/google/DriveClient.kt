package com.example.recipes.data.sync.google

import android.net.Uri
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val API = "https://www.googleapis.com/drive/v3"
private const val UPLOAD_API = "https://www.googleapis.com/upload/drive/v3"
private const val APP_FOLDER = "appDataFolder"
private const val CONNECT_TIMEOUT_MS = 15_000
private const val READ_TIMEOUT_MS = 60_000

data class DriveFile(val id: String, val name: String)

/** @param reason Google's short name of the problem, for example `storageQuotaExceeded`. */
class DriveException(val code: Int, val reason: String?) : IOException("Google Drive: $code $reason")

/**
 * Files in the hidden folder of this app on the user's Google Drive.
 * The access token opens only this folder, not the other files. All calls block the thread.
 */
@Singleton
class DriveClient @Inject constructor() {

    fun listFiles(token: String): List<DriveFile> {
        val files = mutableListOf<DriveFile>()
        var pageToken: String? = null
        do {
            val url = Uri.parse("$API/files").buildUpon()
                .appendQueryParameter("spaces", APP_FOLDER)
                .appendQueryParameter("fields", "nextPageToken,files(id,name)")
                .appendQueryParameter("pageSize", "1000")
                .apply { pageToken?.let { appendQueryParameter("pageToken", it) } }
                .build()
            val page = JSONObject(request(token, "GET", url.toString()).decodeToString())
            val items = page.optJSONArray("files") ?: JSONArray()
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                files += DriveFile(id = item.getString("id"), name = item.getString("name"))
            }
            pageToken = page.optString("nextPageToken").ifEmpty { null }
        } while (pageToken != null)
        return files
    }

    fun download(token: String, fileId: String): ByteArray = request(token, "GET", "$API/files/$fileId?alt=media")

    fun create(token: String, name: String, contentType: String, content: ByteArray) {
        val boundary = UUID.randomUUID().toString()
        val metadata = JSONObject().put("name", name).put("parents", JSONArray().put(APP_FOLDER))
        val body = ByteArrayOutputStream().apply {
            write(
                ("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$metadata\r\n" +
                    "--$boundary\r\nContent-Type: $contentType\r\n\r\n").toByteArray()
            )
            write(content)
            write("\r\n--$boundary--".toByteArray())
        }
        request(
            token = token,
            method = "POST",
            url = "$UPLOAD_API/files?uploadType=multipart",
            contentType = "multipart/related; boundary=$boundary",
            body = body.toByteArray()
        )
    }

    fun update(token: String, fileId: String, contentType: String, content: ByteArray) {
        request(token, "PATCH", "$UPLOAD_API/files/$fileId?uploadType=media", contentType, content)
    }

    fun delete(token: String, fileId: String) {
        request(token, "DELETE", "$API/files/$fileId")
    }

    fun accountEmail(token: String): String {
        val response = request(token, "GET", "$API/about?fields=user(emailAddress)")
        return JSONObject(response.decodeToString()).getJSONObject("user").getString("emailAddress")
    }

    private fun request(
        token: String,
        method: String,
        url: String,
        contentType: String? = null,
        body: ByteArray? = null
    ): ByteArray {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                connection.doOutput = true
                connection.setFixedLengthStreamingMode(body.size)
                connection.setRequestProperty("Content-Type", contentType)
                connection.outputStream.use { it.write(body) }
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                val error = connection.errorStream?.use { it.readBytes().decodeToString() }
                throw DriveException(code, error?.let(::readErrorReason))
            }
            return connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }

    private fun readErrorReason(response: String): String? = try {
        JSONObject(response).getJSONObject("error").getJSONArray("errors").getJSONObject(0).getString("reason")
    } catch (e: JSONException) {
        null
    }
}
