package com.zestio.core.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.zestio.core.data.local.ZestioDatabase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Checks for memberships expiring in the next 3 days and triggers
 * WhatsApp reminder notifications.
 *
 * Runs once daily at 10:00 AM (the caller schedules via WorkManager's
 * `setInitialDelay` to align to the desired hour).
 *
 * Input data key [KEY_GYM_ID] scopes queries to a single gym tenant.
 */
@HiltWorker
class MembershipReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val database: ZestioDatabase
) : CoroutineWorker(appContext, params) {

    companion object {
        const val WORK_NAME   = "zestio_membership_reminder"
        const val KEY_GYM_ID  = "gym_id"

        /** Build a daily reminder work request for [gymId]. */
        fun buildDailyRequest(gymId: String) =
            PeriodicWorkRequestBuilder<MembershipReminderWorker>(24, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setInputData(workDataOf(KEY_GYM_ID to gymId))
                .build()

        /** Build a one-time request (useful for testing). */
        fun buildOneTimeRequest(gymId: String) =
            OneTimeWorkRequestBuilder<MembershipReminderWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setInputData(workDataOf(KEY_GYM_ID to gymId))
                .build()
    }

    override suspend fun doWork(): Result {
        return try {
            val gymId = inputData.getString(KEY_GYM_ID)
                ?: return Result.failure(workDataOf("error" to "gym_id missing"))

            // TODO: query Room for memberships where expiresAt BETWEEN NOW and NOW+3days
            //       for each expiring member, call WhatsAppNotificationRepository.sendMembershipReminder(...)
            //
            //   val expiring = database.membershipDao().getExpiringWithin(gymId, daysAhead = 3)
            //   for (m in expiring) {
            //       whatsAppRepo.sendMembershipReminder(m.phone, m.name, m.daysLeft)
            //   }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 2) Result.retry() else Result.failure()
        }
    }
}
