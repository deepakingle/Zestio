package com.zestio.core.notifications.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.zestio.core.notifications.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Posts local Android notifications on behalf of the Trainer role.
 *
 * In production, these would be replaced by FCM push notifications delivered
 * from the server to the trainer's specific device. For the current mock stage,
 * we simulate the server-push by posting a local notification on the same device
 * so the demo experience is realistic.
 */
@Singleton
class TrainerNotificationService @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID = "trainer_updates"
        const val CHANNEL_NAME = "Trainer Updates"
        const val CHANNEL_DESCRIPTION =
            "Notifications about new subscribers and program activity"
    }

    private val notificationIdCounter = AtomicInteger(1000)

    init {
        createNotificationChannel()
    }

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Fires a "New subscriber" heads-up notification directed at the trainer.
     *
     * @param trainerName  Display name of the subscribed-to trainer.
     * @param traineeName  Display name of the trainee who just subscribed.
     */
    fun notifyNewSubscriber(trainerName: String, traineeName: String) {
        post(
            title = "New subscriber! 🎉",
            body = "$traineeName just subscribed to $trainerName's program.",
            notificationId = notificationIdCounter.getAndIncrement()
        )
    }

    /**
     * Fires a "Program assigned" notification directed at the trainee.
     *
     * @param traineeName  Display name of the trainee receiving the program.
     * @param programName  Name of the assigned workout program.
     */
    fun notifyProgramAssigned(traineeName: String, programName: String) {
        post(
            title = "New program assigned! 💪",
            body = "$traineeName has been assigned \"$programName\".",
            notificationId = notificationIdCounter.getAndIncrement()
        )
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    private fun post(title: String, body: String, notificationId: Int) {
        // On Android 13+ the POST_NOTIFICATIONS runtime permission is required.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return   // silently skip — in-app notification still works
        }

        // Tap notification → open the app (MainActivity)
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP }

        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(
                context, notificationId, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_zestio_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .apply { pendingIntent?.let { setContentIntent(it) } }
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}
