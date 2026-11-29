// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.backup

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * The few Drive v3 calls backup needs, over the platform's own HTTP client so the app adds no
 * networking library. With the `drive.file` scope Drive only shows the app files it created, so
 * these calls can never see the rest of the animator's Drive.
 */
internal class DriveHttp {
    private val json = Json { ignoreUnknownKeys = true }

    /** The ID of the KinetiFrame folder in the animator's Drive, created the first time. */
    fun folder(token: String): String {
        val query = "mimeType='$FOLDER_TYPE' and name='$FOLDER_NAME' and trashed=false"
        files(token, query, "files(id)").firstOrNull()?.let { return it.string("id") }
        val body = buildJsonObject {
            put("name", FOLDER_NAME)
            put("mimeType", FOLDER_TYPE)
        }
        return request(token, "POST", "$API/files?fields=id", body.toString()).string("id")
    }

    fun list(token: String, folderId: String): List<CloudProject> =
        files(token, "'$folderId' in parents and trashed=false", "files(id,name,size,appProperties)")
            .map { file ->
                val properties = file["appProperties"]?.jsonObject
                CloudProject(
                    fileId = file.string("id"),
                    name = file.string("name"),
                    projectId = properties?.get(PROJECT_ID)?.jsonPrimitive?.content,
                    updatedAtEpochMs = properties?.get(UPDATED_AT)?.jsonPrimitive?.content?.toLongOrNull(),
                    sizeBytes = file["size"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L,
                )
            }

    /**
     * Uploads [content] as a new file in [folderId], or as a new version of [existingId]. A
     * resumable upload, so a large project goes up as one stream instead of in memory.
     */
    fun upload(
        token: String,
        content: File,
        name: String,
        properties: Map<String, String>,
        folderId: String,
        existingId: String?,
    ) {
        val metadata = buildJsonObject {
            put("name", name)
            putJsonObject("appProperties") { properties.forEach { (key, value) -> put(key, value) } }
            if (existingId == null) putJsonArray("parents") { add(kotlinx.serialization.json.JsonPrimitive(folderId)) }
        }
        val start = URL(
            if (existingId ==
                null
            ) {
                "$UPLOAD/files?uploadType=resumable"
            } else {
                "$UPLOAD/files/$existingId?uploadType=resumable"
            },
        ).openConnection() as HttpURLConnection
        val session = try {
            start.requestMethod = "POST"
            // HttpURLConnection has no PATCH; Google's APIs accept it as an override.
            if (existingId != null) start.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            start.authorize(token)
            start.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            start.setRequestProperty("X-Upload-Content-Type", "application/octet-stream")
            start.setRequestProperty("X-Upload-Content-Length", content.length().toString())
            start.doOutput = true
            start.outputStream.use { it.write(metadata.toString().toByteArray()) }
            start.check()
            start.getHeaderField("Location") ?: throw IOException("Drive did not start the upload")
        } finally {
            start.disconnect()
        }
        val put = URL(session).openConnection() as HttpURLConnection
        try {
            put.requestMethod = "PUT"
            put.setFixedLengthStreamingMode(content.length())
            put.setRequestProperty("Content-Type", "application/octet-stream")
            put.doOutput = true
            put.outputStream.use { out -> content.inputStream().use { it.copyTo(out) } }
            put.check()
        } finally {
            put.disconnect()
        }
    }

    fun download(token: String, fileId: String, destination: File) {
        val connection = URL("$API/files/$fileId?alt=media").openConnection() as HttpURLConnection
        try {
            connection.authorize(token)
            connection.check()
            connection.inputStream.use { input -> destination.outputStream().use { input.copyTo(it) } }
        } finally {
            connection.disconnect()
        }
    }

    private fun files(token: String, query: String, fields: String): List<JsonObject> {
        val url = "$API/files?q=${query.encoded()}&fields=${fields.encoded()}&pageSize=1000&spaces=drive" +
            "&orderBy=${"modifiedTime desc".encoded()}"
        return request(token, "GET", url, null)["files"]?.jsonArray.orEmpty().map { it.jsonObject }
    }

    private fun request(token: String, method: String, url: String, body: String?): JsonObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.authorize(token)
            if (body != null) {
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.doOutput = true
                connection.outputStream.use { it.write(body.toByteArray()) }
            }
            connection.check()
            return json.parseToJsonElement(connection.inputStream.bufferedReader().readText()).jsonObject
        } finally {
            connection.disconnect()
        }
    }

    private fun HttpURLConnection.authorize(token: String) = setRequestProperty("Authorization", "Bearer $token")

    private fun HttpURLConnection.check() {
        val code = responseCode
        if (code !in 200..299) {
            val detail = errorStream?.bufferedReader()?.readText().orEmpty().take(MAX_ERROR)
            throw DriveException(code, detail)
        }
    }

    private fun JsonObject.string(key: String) = getValue(key).jsonPrimitive.content
    private fun String.encoded() = URLEncoder.encode(this, "UTF-8")

    companion object {
        const val PROJECT_ID = "kfProjectId"
        const val UPDATED_AT = "kfUpdatedAt"
        private const val API = "https://www.googleapis.com/drive/v3"
        private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3"
        private const val FOLDER_NAME = "KinetiFrame"
        private const val FOLDER_TYPE = "application/vnd.google-apps.folder"
        private const val MAX_ERROR = 400
    }
}

/** Drive refused a request; [code] is its HTTP status. 401 means access has to be granted again. */
internal class DriveException(val code: Int, detail: String) : IOException("Drive returned $code: $detail")
