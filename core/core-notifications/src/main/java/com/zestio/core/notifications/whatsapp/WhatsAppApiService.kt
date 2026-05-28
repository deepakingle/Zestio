package com.zestio.core.notifications.whatsapp

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit interface for the WhatsApp Business Cloud API.
 *
 * Base URL: `https://graph.facebook.com/v19.0/`
 *
 * API keys are stored in `local.properties`:
 *   WHATSAPP_PHONE_NUMBER_ID=<your-phone-number-id>
 *   WHATSAPP_ACCESS_TOKEN=<your-system-user-token>
 *
 * These are injected as `BuildConfig` fields in `core-notifications/build.gradle.kts`.
 */
interface WhatsAppApiService {

    /**
     * Sends a text or template message via the Cloud API.
     *
     * @param phoneNumberId  The phone number ID from WhatsApp Business Manager.
     * @param authorization  "Bearer <access_token>"
     * @param body           Message payload — use factory helpers in [WhatsAppMessage].
     */
    @POST("{phoneNumberId}/messages")
    suspend fun sendMessage(
        @Path("phoneNumberId") phoneNumberId: String,
        @Header("Authorization") authorization: String,
        @Body body: WhatsAppSendRequest
    ): Response<WhatsAppSendResponse>
}
