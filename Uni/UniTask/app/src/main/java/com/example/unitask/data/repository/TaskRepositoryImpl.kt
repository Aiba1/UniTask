package com.example.unitask.data.repository

import android.util.Log
import com.example.unitask.data.remote.api.LibraryApi
import com.example.unitask.data.remote.api.OpenLibraryApi
import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class TaskRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val analytics: FirebaseAnalytics,
    private val openLibraryApi: OpenLibraryApi,
    private val libraryApi: LibraryApi
) : TaskRepository {

    companion object {
        private const val TAG = "UniTaskFirestore"
    }

    override fun getTasksFlow(): Flow<List<TaskItem>> = callbackFlow {
        var listenerRegistration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            listenerRegistration?.remove()
            if (uid == null) {
                Log.d(TAG, "getTasksFlow: uid is null, emitting emptyList")
                trySend(emptyList())
            } else {
                Log.d(TAG, "getTasksFlow: subscribing to users/$uid/tasks")
                listenerRegistration = firestore.collection("users")
                    .document(uid)
                    .collection("tasks")
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e(TAG, "getTasksFlow error for uid=$uid", error)
                            close(error)
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val items = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(TaskItem::class.java)
                            }
                            Log.d(TAG, "getTasksFlow: received ${items.size} tasks for uid=$uid")
                            trySend(items)
                        }
                    }
            }
        }

        auth.addAuthStateListener(authListener)

        awaitClose {
            Log.d(TAG, "getTasksFlow: closing subscription listener")
            listenerRegistration?.remove()
            auth.removeAuthStateListener(authListener)
        }
    }

    override fun getClassesFlow(): Flow<List<ClassItem>> = callbackFlow {
        var listenerRegistration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            listenerRegistration?.remove()
            if (uid == null) {
                Log.d(TAG, "getClassesFlow: uid is null, emitting emptyList")
                trySend(emptyList())
            } else {
                Log.d(TAG, "getClassesFlow: subscribing to users/$uid/classes")
                listenerRegistration = firestore.collection("users")
                    .document(uid)
                    .collection("classes")
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e(TAG, "getClassesFlow error for uid=$uid", error)
                            close(error)
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val items = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(ClassItem::class.java)
                            }
                            Log.d(TAG, "getClassesFlow: received ${items.size} classes for uid=$uid")
                            trySend(items)
                        }
                    }
            }
        }

        auth.addAuthStateListener(authListener)

        awaitClose {
            Log.d(TAG, "getClassesFlow: closing subscription listener")
            listenerRegistration?.remove()
            auth.removeAuthStateListener(authListener)
        }
    }

    override suspend fun addTask(title: String, time: String) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            Log.e(TAG, "addTask error: user is null")
            return
        }
        val task = mapOf(
            "title" to title,
            "time" to time,
            "isCompleted" to false
        )
        Log.d(TAG, "addTask: title=$title to users/$uid/tasks")
        firestore.collection("users").document(uid).collection("tasks").add(task).await()

        val lengthParam = if (title.length > 50) "long" else "short"
        analytics.logEvent("task_created") {
            param("length", lengthParam)
        }
    }

    override suspend fun toggleTask(taskId: String, currentCompletedState: Boolean) {
        val uid = auth.currentUser?.uid
        if (uid == null || taskId.isBlank()) return
        val newCompletedState = !currentCompletedState
        Log.d(TAG, "toggleTask: taskId=$taskId to $newCompletedState for users/$uid/tasks")
        firestore.collection("users").document(uid).collection("tasks").document(taskId)
            .update("isCompleted", newCompletedState).await()

        if (!currentCompletedState) {
            analytics.logEvent("task_completed") {
                param("type", "regular")
            }
        }
    }

    override suspend fun deleteTask(taskId: String) {
        val uid = auth.currentUser?.uid
        if (uid == null || taskId.isBlank()) return
        Log.d(TAG, "deleteTask: taskId=$taskId for users/$uid/tasks")
        firestore.collection("users").document(uid).collection("tasks").document(taskId).delete().await()
    }

    override suspend fun addClass(title: String, time: String, room: String, day: String) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            Log.e(TAG, "addClass error: user is null")
            return
        }
        val classData = mapOf(
            "title" to title,
            "time" to time,
            "room" to room,
            "day" to day
        )
        Log.d(TAG, "addClass: title=$title to users/$uid/classes")
        firestore.collection("users").document(uid).collection("classes").add(classData).await()

        analytics.logEvent("class_created") {
            param("day", day)
        }
    }

    override suspend fun deleteClass(classId: String) {
        val uid = auth.currentUser?.uid
        if (uid == null || classId.isBlank()) return
        Log.d(TAG, "deleteClass: classId=$classId for users/$uid/classes")
        firestore.collection("users").document(uid).collection("classes").document(classId).delete().await()
    }

    override suspend fun fetchRecommendedBooks(query: String): NetworkResult<List<BookDoc>> {
        return try {
            val response = openLibraryApi.searchBooks(query = query, limit = 8)
            val books = response.docs?.map { dto ->
                BookDoc(
                    key = dto.key,
                    title = dto.title,
                    authorNames = dto.authorNames,
                    firstPublishYear = dto.firstPublishYear
                )
            } ?: emptyList()
            NetworkResult.Success(books)
        } catch (e: IOException) {
            NetworkResult.Error("No internet connection. Please check your network and try again.")
        } catch (e: HttpException) {
            NetworkResult.Error("Server error (${e.code()}). Please try again later.")
        } catch (e: Exception) {
            NetworkResult.Error("An unexpected error occurred: ${e.localizedMessage}")
        }
    }

    override suspend fun fetchNearbyLibraries(latitude: Double, longitude: Double): NetworkResult<List<LibraryItem>> {
        return try {
            val overpassQuery = """
                [out:json];
                node(around:5000,$latitude,$longitude)[amenity=library];
                out body 10;
            """.trimIndent()
            val response = libraryApi.getNearbyLibraries(overpassQuery)
            val items = response.elements?.mapNotNull { element ->
                val id = element.id?.toString() ?: return@mapNotNull null
                val lat = element.lat ?: return@mapNotNull null
                val lon = element.lon ?: return@mapNotNull null
                val name = element.tags?.name ?: "Public Library"
                val street = element.tags?.street
                val city = element.tags?.city
                val address = listOfNotNull(street, city).joinToString(", ").ifBlank { "Nearby Campus Area" }
                val distance = calculateDistanceKm(latitude, longitude, lat, lon)
                LibraryItem(id, name, address, distance, lat, lon)
            } ?: emptyList()

            if (items.isEmpty()) {
                NetworkResult.Error("No libraries found near your location.")
            } else {
                NetworkResult.Success(items.sortedBy { it.distanceKm })
            }
        } catch (e: IOException) {
            NetworkResult.Error("No internet connection. Turn off Airplane mode and tap Retry.")
        } catch (e: HttpException) {
            NetworkResult.Error("Server error (${e.code()}). Please try again later.")
        } catch (e: Exception) {
            NetworkResult.Error("Could not load libraries: ${e.localizedMessage}")
        }
    }

    private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return Math.round(r * c * 10.0) / 10.0
    }
}
