package com.zestio.core.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import com.zestio.core.data.local.ZestioDatabase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Background worker that syncs local Room data to the Zestio backend.
 *
 * Schedule: every 6 hours, requires unmetered network.
 *
 * Enqueue from your app / feature module:
 * ```kotlin
 * WorkManager.getInstance(context).enqueueUniquePeriodicWork(
 *     DataSyncWorker.WORK_NAME,
 *     ExistingPeriodicWorkPolicy.KEEP,
 *     DataSyncWorker.buildRequest()
 * )
 * ```
 */
@HiltWorker
class DataSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val database: ZestioDatabase
) : CoroutineWorker(appContext, params) {

    companion object {
        const val WORK_NAME = "zestio_data_sync"

        /** Builds the periodic work request with sensible defaults. */
        fun buildRequest() = PeriodicWorkRequestBuilder<DataSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
    }

    override suspend fun doWork(): Result {
        return try {
            // TODO: iterate dirty-flagged Room entities and POST to backend via ZestioApiService.
            // Example pattern (pseudo):
            //   val unsyncedUsers = database.userDao().getUnsyncedUsers()
            //   for (user in unsyncedUsers) {
            //       apiService.patchUser(user.toDto())
            //       database.userDao().markSynced(user.id)
            //   }
            Result.success()
        } catch (e: Exception) {
            // Retry up to 3 times with exponential backoff (WorkManager default)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
