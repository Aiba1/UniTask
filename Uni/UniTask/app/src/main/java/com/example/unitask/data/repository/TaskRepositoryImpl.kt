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
                    .collection(TASKS)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e(TAG, "getTasksFlow error for uid=$uid", error)
                            close(error.toAppException())
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val items = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(TaskDto::class.java)?.toDomain()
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
                    .collection(CLASSES)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e(TAG, "getClassesFlow error for uid=$uid", error)
                            close(error.toAppException())
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val items = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(ClassDto::class.java)?.toDomain()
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
        return firestore.collection("users").document(uid).collection(name)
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
