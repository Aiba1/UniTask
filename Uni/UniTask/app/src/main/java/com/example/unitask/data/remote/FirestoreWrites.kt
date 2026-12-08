package com.example.unitask.data.remote

import android.util.Log
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "UniTaskFirestore"
private const val SERVER_ACK_TIMEOUT_MS = 2_000L

/**
 * Waits for the server to confirm a write, but not forever. Firestore applies writes to its local
 * cache at once and sends them when the device is back online, so without a network the
 * confirmation may never come although the change is already visible and queued.
 */
suspend fun <T> Task<T>.awaitWrite() {
    addOnFailureListener { e -> Log.e(TAG, "Firestore write rejected", e) }
    withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) { await() }
}
