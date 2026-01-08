package com.askitloud.hard75challengetracker.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Helper class for managing progress photos.
 * Handles file creation and URI generation for camera intents.
 */
object PhotoHelper {
    
    private const val AUTHORITY = "com.askitloud.hard75challengetracker.fileprovider"
    private const val PHOTOS_DIR = "progress_photos"
    
    /**
     * Creates a new file for storing a progress photo.
     * Returns a pair of (File, Uri) where Uri is for camera intent.
     */
    fun createPhotoFile(context: Context): Pair<File, Uri>? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "HARD75_${timeStamp}.jpg"
            
            // Use app-specific external storage
            val storageDir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                PHOTOS_DIR
            )
            
            // Create directory if it doesn't exist
            if (!storageDir.exists()) {
                storageDir.mkdirs()
            }
            
            val photoFile = File(storageDir, fileName)
            val photoUri = FileProvider.getUriForFile(context, AUTHORITY, photoFile)
            
            Pair(photoFile, photoUri)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Gets the photos directory path.
     */
    fun getPhotosDirectory(context: Context): File {
        return File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            PHOTOS_DIR
        )
    }
    
    /**
     * Deletes a photo file.
     */
    fun deletePhoto(photoPath: String): Boolean {
        return try {
            File(photoPath).delete()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Gets all progress photos.
     */
    fun getAllPhotos(context: Context): List<File> {
        val dir = getPhotosDirectory(context)
        return dir.listFiles()?.filter { it.extension.lowercase() in listOf("jpg", "jpeg", "png") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }
}

