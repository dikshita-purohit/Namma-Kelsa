package com.example.mindmatrixnammakelsa.di

import com.example.mindmatrixnammakelsa.data.cloudinary.CloudinaryConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = Firebase.firestore

    @Provides
    @Singleton
    fun provideCloudinaryConfig(): CloudinaryConfig {
        val cloudName = com.example.mindmatrixnammakelsa.BuildConfig.CLOUDINARY_CLOUD_NAME
        val uploadPreset = com.example.mindmatrixnammakelsa.BuildConfig.CLOUDINARY_UPLOAD_PRESET
        
        android.util.Log.d("AppModule", "Cloudinary Cloud Name: $cloudName")
        android.util.Log.d("AppModule", "Cloudinary Upload Preset: $uploadPreset")
        
        if (cloudName.isEmpty() || uploadPreset.isEmpty()) {
            android.util.Log.e("AppModule", "❌ Cloudinary credentials not set. Please add CLOUDINARY_CLOUD_NAME and CLOUDINARY_UPLOAD_PRESET to local.properties")
        }
        
        return CloudinaryConfig(
            cloudName = cloudName,
            uploadPreset = uploadPreset
        )
    }
}
