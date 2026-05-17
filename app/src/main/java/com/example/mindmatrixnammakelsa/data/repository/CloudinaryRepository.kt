package com.example.mindmatrixnammakelsa.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.mindmatrixnammakelsa.data.cloudinary.CloudinaryConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudinaryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val config: CloudinaryConfig
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    init {
        android.util.Log.d("CloudinaryRepository", "Initializing Cloudinary Repository")
        android.util.Log.d("CloudinaryRepository", "Cloud Name: ${config.cloudName}")
        android.util.Log.d("CloudinaryRepository", "Upload Preset: ${config.uploadPreset}")
    }

    suspend fun uploadProfilePhoto(uid: String, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("CloudinaryRepository", "Starting profile photo upload for uid: $uid, uri: $uri")
            
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Unable to open file"))
            
            val file = File(context.cacheDir, "temp_profile_$uid.jpg")
            inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", config.uploadPreset)
                .addFormDataPart("public_id", "profile_$uid")
                .addFormDataPart("folder", "namma_kelsa/profiles")
//                .addFormDataPart("transformation", "w_400,h_400,c_fill,q_auto")
                .addFormDataPart("file", file.name, file.asRequestBody("image/jpeg".toMediaType()))
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/${config.cloudName}/image/upload")
                .post(requestBody)
                .build()

            android.util.Log.d("CloudinaryRepository", "Sending upload request to Cloudinary...")
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                val errorBody = response.body?.string()
                android.util.Log.e("CloudinaryRepository", "Upload failed: ${response.code}")
                android.util.Log.e("CloudinaryRepository", "Error body: $errorBody")
                return@withContext Result.failure(Exception("Upload failed: ${response.code} - $errorBody"))
            }

            val responseBody = response.body?.string()
            val jsonResponse = JSONObject(responseBody ?: "")
            
            if (jsonResponse.has("error")) {
                val error = jsonResponse.getJSONObject("error").getString("message")
                android.util.Log.e("CloudinaryRepository", "Cloudinary error: $error")
                return@withContext Result.failure(Exception(error))
            }

            val secureUrl = jsonResponse.optString("secure_url", "")
            val publicId = jsonResponse.optString("public_id", "")
            
            if (secureUrl.isNotEmpty()) {
                android.util.Log.d("CloudinaryRepository", "Profile photo upload SUCCESS!")
                android.util.Log.d("CloudinaryRepository", "Image URL: $secureUrl")
                android.util.Log.d("CloudinaryRepository", "Public ID: $publicId")
                Result.success(secureUrl)
            } else {
                android.util.Log.e("CloudinaryRepository", "No secure URL in response")
                android.util.Log.e("CloudinaryRepository", "Response: $responseBody")
                Result.failure(Exception("No secure URL in response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("CloudinaryRepository", " Profile photo upload ERROR: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun uploadGalleryImage(uid: String, imageIndex: Int, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("CloudinaryRepository", "Starting gallery image upload for uid: $uid, index: $imageIndex, uri: $uri")
            
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Unable to open file"))
            
            val file = File(context.cacheDir, "temp_gallery_${uid}_$imageIndex.jpg")
            inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", config.uploadPreset)
                .addFormDataPart("public_id", "gallery_${uid}_$imageIndex")
                .addFormDataPart("folder", "namma_kelsa/gallery/$uid")
//                .addFormDataPart("transformation", "w_800,h_800,c_fill,q_auto")
                .addFormDataPart("file", file.name, file.asRequestBody("image/jpeg".toMediaType()))
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/${config.cloudName}/image/upload")
                .post(requestBody)
                .build()

            android.util.Log.d("CloudinaryRepository", "Sending upload request to Cloudinary...")
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                val errorBody = response.body?.string()
                android.util.Log.e("CloudinaryRepository", "Upload failed: ${response.code}")
                android.util.Log.e("CloudinaryRepository", "Error body: $errorBody")
                return@withContext Result.failure(Exception("Upload failed: ${response.code} - $errorBody"))
            }

            val responseBody = response.body?.string()
            val jsonResponse = JSONObject(responseBody ?: "")
            
            if (jsonResponse.has("error")) {
                val error = jsonResponse.getJSONObject("error").getString("message")
                android.util.Log.e("CloudinaryRepository", " Cloudinary error: $error")
                return@withContext Result.failure(Exception(error))
            }

            val secureUrl = jsonResponse.optString("secure_url", "")
            val publicId = jsonResponse.optString("public_id", "")
            
            if (secureUrl.isNotEmpty()) {
                android.util.Log.d("CloudinaryRepository", "Gallery image upload SUCCESS!")
                android.util.Log.d("CloudinaryRepository", "Image URL: $secureUrl")
                android.util.Log.d("CloudinaryRepository", "Public ID: $publicId")
                Result.success(secureUrl)
            } else {
                android.util.Log.e("CloudinaryRepository", " No secure URL in response")
                android.util.Log.e("CloudinaryRepository", "Response: $responseBody")
                Result.failure(Exception("No secure URL in response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("CloudinaryRepository", "Gallery image upload ERROR: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteGalleryImage(publicId: String): Result<Unit> = try {
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteProfilePhoto(publicId: String): Result<Unit> = try {
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
