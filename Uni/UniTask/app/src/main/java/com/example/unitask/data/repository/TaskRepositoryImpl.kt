package com.example.unitask.data.repository

import android.util.Log
import com.example.unitask.data.error.mapErrors
import com.example.unitask.data.error.toAppError
import com.example.unitask.data.error.toAppException
import com.example.unitask.data.mapper.toDomain
import com.example.unitask.data.remote.api.LibraryApi
import com.example.unitask.data.remote.awaitWrite
import com.example.unitask.data.remote.dto.ClassDto
import com.example.unitask.data.remote.dto.TaskDto
import com.example.unitask.domain.analytics.AnalyticsTracker
import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository
import com.google.firebase.analytics.logEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TaskRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val analytics: AnalyticsTracker,
    private val libraryApi: LibraryApi
) : TaskRepository {

    companion object {
        private const val TAG = "UniTaskFirestore"
        private const val TASKS = "tasks"
        private const val CLASSES = "classes"
    }

    override fun getTasksFlow(): Flow<List<TaskItem>> =
        observeUserCollection(TASKS) { it.toObject(TaskDto::class.java)?.toDomain() }

    override fun getClassesFlow(): Flow<List<ClassItem>> =
        observeUserCollection(CLASSES) { it.toObject(ClassDto::class.java)?.toDomain() }

    /** Follows users/{uid}/[name], switching to another user's data when the account changes. */
    private fun <T : Any> observeUserCollection(
        name: String,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<List<T>> = callbackFlow {
        var registration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            registration?.remove()
            val uid = firebaseAuth.currentUser?.uid
            if (uid == null) {
                registration = null
                trySend(emptyList())
                return@AuthStateListener
            }
            registration = userCollection(uid, name).addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Listening to $name failed", error)
                    close(error.toAppException())
                } else if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull(mapper))
                }
            }
        }
        auth.addAuthStateListener(authListener)

        awaitClose {
            registration?.remove()
            auth.removeAuthStateListener(authListener)
        }
    }

    override suspend fun getTaskById(taskId: String): TaskItem? = mapErrors {
        val document = userCollection(TASKS).document(taskId).get().await()
        document.toObject(TaskDto::class.java)?.toDomain()
    }

    override suspend fun addTask(title: String, time: String) = mapErrors {
        val task = mapOf(
            "title" to title,
            "time" to time,
            "isCompleted" to false
        )
        userCollection(TASKS).add(task).awaitWrite()
        analytics.logEvent("task_created", mapOf("length" to if (title.length > 50) "long" else "short"))
    }

    override suspend fun updateTask(taskId: String, title: String, time: String) = mapErrors {
        userCollection(TASKS).document(taskId)
            .update(mapOf("title" to title, "time" to time))
            .awaitWrite()
    }

    override suspend fun toggleTask(taskId: String, currentCompletedState: Boolean) = mapErrors {
        userCollection(TASKS).document(taskId)
            .update("isCompleted", !currentCompletedState)
            .awaitWrite()
        if (!currentCompletedState) {
            analytics.logEvent("task_completed", mapOf("type" to "regular"))
        }
    }

    override suspend fun deleteTask(taskId: String) = mapErrors {
        userCollection(TASKS).document(taskId).delete().awaitWrite()
    }

    override suspend fun addClass(title: String, time: String, room: String, day: String) = mapErrors {
        val classData = mapOf(
            "title" to title,
            "time" to time,
            "room" to room,
            "day" to day
        )
        userCollection(CLASSES).add(classData).awaitWrite()
        analytics.logEvent("class_created", mapOf("day" to day))
    }

    override suspend fun deleteClass(classId: String) = mapErrors {
        userCollection(CLASSES).document(classId).delete().awaitWrite()
    }

    private fun userCollection(name: String): CollectionReference {
        val uid = auth.currentUser?.uid ?: throw AppException(AppError.NOT_SIGNED_IN)
        return userCollection(uid, name)
    }

    private fun userCollection(uid: String, name: String): CollectionReference =
        firestore.collection("users").document(uid).collection(name)

    override suspend fun fetchNearbyLibraries(latitude: Double, longitude: Double): NetworkResult<List<LibraryItem>> {
        return try {
            val overpassQuery = """
                [out:json];
                node(around:5000,$latitude,$longitude)[amenity=library];
                out body 10;
            """.trimIndent()
            val response = libraryApi.getNearbyLibraries(overpassQuery)
            val items = response.elements?.mapNotNull { element ->
                element.toDomain(latitude, longitude)
            } ?: emptyList()
            NetworkResult.Success(items.sortedBy { it.distanceKm })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "fetchNearbyLibraries failed", e)
            NetworkResult.Error(e.toAppError())
        }
    }
}
