package com.zestio.core.notifications.whatsapp

import com.zestio.core.notifications.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/** Result of a WhatsApp send attempt. */
sealed class WaSendResult {
    data class Success(val messageId: String?) : WaSendResult()
    data class Error(val message: String) : WaSendResult()
}

/**
 * Repository for sending WhatsApp Business Cloud API messages.
 *
 * All public functions are `suspend` and safe to call from a ViewModel or WorkManager worker.
 */
@Singleton
class WhatsAppNotificationRepository @Inject constructor(
    private val api: WhatsAppApiService
) {
    private val phoneNumberId get() = BuildConfig.WHATSAPP_PHONE_NUMBER_ID
    private val bearer        get() = "Bearer ${BuildConfig.WHATSAPP_ACCESS_TOKEN}"

    /** Sends a free-form text message to [toPhone] (E.164, e.g. "919876543210"). */
    suspend fun sendText(toPhone: String, message: String): WaSendResult =
        trySend(whatsAppTextMessage(toPhone, message))

    /** Sends the `membership_expiry_reminder` template. */
    suspend fun sendMembershipReminder(
        toPhone: String,
        memberName: String,
        daysLeft: Int
    ): WaSendResult = trySend(membershipReminderRequest(toPhone, memberName, daysLeft))

    /** Sends the `payment_confirmation` template. */
    suspend fun sendPaymentConfirmation(
        toPhone: String,
        memberName: String,
        amountRupees: String
    ): WaSendResult = trySend(paymentConfirmationRequest(toPhone, memberName, amountRupees))

    // ─── Private helpers ─────────────────────────────────────────────────────

    private suspend fun trySend(request: WhatsAppSendRequest): WaSendResult {
        return try {
            if (phoneNumberId.isBlank()) {
                return WaSendResult.Error("WHATSAPP_PHONE_NUMBER_ID not configured")
            }
            val response = api.sendMessage(phoneNumberId, bearer, request)
            if (response.isSuccessful) {
                val msgId = response.body()?.messages?.firstOrNull()?.id
                WaSendResult.Success(msgId)
            } else {
                WaSendResult.Error("HTTP ${response.code()}: ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            WaSendResult.Error(e.message ?: "Unknown error")
        }
    }
}
