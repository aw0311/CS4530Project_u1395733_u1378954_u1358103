package com.example.drawingapplication.room

import android.graphics.Bitmap
import androidx.room.util.query
import com.example.drawingapplication.datamodels.CloudDrawing
import com.example.drawingapplication.datamodels.DrawingUploadState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.util.UUID

class FireBaseRepo {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()

    private val uploadState = MutableStateFlow(DrawingUploadState())

    companion object {
        private const val USER_DRAWINGS_COLLECTION = "user_drawings"
        private const val STORAGE_BUCKET_PATH = "user_drawings"
    }

    suspend fun uploadDrawingToCloud(
        bitmap: Bitmap,
        drawingName: String,
        localDrawingId: Long
    ): Result<CloudDrawing> {
        return try {
            uploadState.value = DrawingUploadState(isUploading = true, progress = 0f)
            val currentUser = auth.currentUser

            if (currentUser == null) {
                return Result.failure(Exception("User must be logged in to upload drawings."))
            }

            val imageUrl = uploadImageToStorage(bitmap, drawingName)
            uploadState.value = DrawingUploadState(isUploading = true, progress = 0.5f)

            val cloudDrawing = CloudDrawing(
                name = drawingName,
                timestamp = System.currentTimeMillis(),
                userId = currentUser.uid,
                userEmail = currentUser.email ?: "",
                imageUrl = imageUrl,
                localDrawingId = localDrawingId
            )

            val documentRef = firestore.collection(USER_DRAWINGS_COLLECTION).document()
            val documentId = documentRef.id
            val drawingWithId = cloudDrawing.copy(id = documentId)

            documentRef.set(drawingWithId).await()

            uploadState.value = DrawingUploadState(isUploading = false, isSuccess = true)

            Result.success(drawingWithId)
        } catch (e: Exception) {
            uploadState.value = DrawingUploadState(isUploading = false, error = e.message)
            Result.failure(e)
        }
    }

    private suspend fun uploadImageToStorage(
        bitmap: Bitmap,
        drawingName: String
    ): String {
        val currentUser = auth.currentUser ?: throw Exception("User not authenticated.")

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val imageData = baos.toByteArray()

        val filename = "${currentUser.uid}_${UUID.randomUUID()}_$drawingName.png"
        val storageRef = storage.reference.child("$STORAGE_BUCKET_PATH/$filename")

        val uploadTask = storageRef.putBytes(imageData)
        uploadTask.await()

        return storageRef.downloadUrl.await().toString()
    }

    suspend fun getUserCloudDrawings(): List<CloudDrawing> {
        val currentUser = auth.currentUser ?: return emptyList()

        return try {
            val querySnapshot = firestore.collection(USER_DRAWINGS_COLLECTION)
                .whereEqualTo("userId", currentUser.uid)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            querySnapshot.documents.map { document ->
                document.toObject(CloudDrawing::class.java) ?: CloudDrawing()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun deleteCloudDrawing(cloudDrawingId: String): Result<Unit> {
        return try {
            firestore.collection(USER_DRAWINGS_COLLECTION)
                .document(cloudDrawingId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUploadState(): Flow<DrawingUploadState> = uploadState

suspend fun getSharedDrawingsSentByUser(userId: String): List<CloudDrawing> {
    val querySnapshot = firestore.collection("shared_drawings")
        .whereEqualTo("senderId", userId)
        .get()
        .await()

    return querySnapshot.documents.map { doc ->
        CloudDrawing(
            id = doc.id,
            name = doc.getString("name") ?: "Unnamed Drawing",
            userEmail = doc.getString("receiverEmail") ?: "",
            timestamp = doc.getLong("timestamp") ?: 0L,
            userId = doc.getString("senderId") ?: "",
            imageUrl = doc.getString("imageUrl") ?: ""
        )
    }
}

    suspend fun getSharedDrawingsReceivedByUser(userEmail: String): List<CloudDrawing> {
        val querySnapshot = firestore.collection("shared_drawings")
            .whereEqualTo("receiverEmail", userEmail)
            .get()
            .await()

        return querySnapshot.documents.map { doc ->
            CloudDrawing(
                id = doc.id,
                name = doc.getString("name") ?: "Unnamed Drawing",
                userEmail = doc.getString("senderEmail") ?: "",
                timestamp = doc.getLong("timestamp") ?: 0L,
                userId = doc.getString("senderId") ?: "",
                imageUrl = doc.getString("imageUrl") ?: ""
            )
        }
    }

    //function to share drawing with another user directly through email
    suspend fun shareDrawingWithUser(
        bitmap: Bitmap,
        drawingName: String,
        recipientEmail: String
    ): Result<Unit> {
        return try {

            //begin upload to cloud
            uploadState.value = DrawingUploadState(isUploading = true, progress = 0f)
            //make sure user is authenticated

            val currentUser = auth.currentUser ?: throw Exception("User not authenticated.")

            val imageUrl = uploadImageToStorage(bitmap, drawingName)
            uploadState.value = DrawingUploadState(isUploading = true, progress = 0.5f)

            //make data to share
            val shareData = hashMapOf(
                "name" to drawingName,
                "imageUrl" to imageUrl,
                "senderId" to currentUser.uid,
                "senderEmail" to (currentUser.email ?: ""),
                "receiverEmail" to recipientEmail,
                "timestamp" to System.currentTimeMillis()
            )
            firestore.collection("shared_drawings").add(shareData).await()

            uploadState.value = DrawingUploadState(isUploading = false, isSuccess = true)
            Result.success(Unit)
        } catch (e: Exception) {
            uploadState.value = DrawingUploadState(isUploading = false, error = e.message)
            Result.failure(e)
        }
    }

    suspend fun deleteSharedDrawingByMe(cloudDrawingId: String): Result<Unit> {
        return try {
            firestore.collection("shared_drawings")
                .document(cloudDrawingId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}