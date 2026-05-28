package com.zestio.core.notifications.whatsapp

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ─── Request DTOs ─────────────────────────────────────────────────────────────

@JsonClass(generateAdapter = true)
data class WhatsAppSendRequest(
    @Json(name = "messaging_product") val messagingProduct: String = "whatsapp",
    @Json(name = "recipient_type")    val recipientType: String = "individual",
    @Json(name = "to")                val to: String,
    @Json(name = "type")              val type: String,          // "template" | "text"
    @Json(name = "template")          val template: WaTemplate? = null,
    @Json(name = "text")              val text: WaTextBody? = null
)

@JsonClass(generateAdapter = true)
data class WaTemplate(
    @Json(name = "name")       val name: String,
    @Json(name = "language")   val language: WaLanguage,
    @Json(name = "components") val components: List<WaComponent> = emptyList()
)

@JsonClass(generateAdapter = true)
data class WaLanguage(@Json(name = "code") val code: String = "en")

@JsonClass(generateAdapter = true)
data class WaComponent(
    @Json(name = "type")       val type: String,           // "body" | "header"
    @Json(name = "parameters") val parameters: List<WaParameter>
)

@JsonClass(generateAdapter = true)
data class WaParameter(
    @Json(name = "type") val type: String = "text",
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class WaTextBody(@Json(name = "body") val body: String)

// ─── Response DTOs ────────────────────────────────────────────────────────────

@JsonClass(generateAdapter = true)
data class WhatsAppSendResponse(
    @Json(name = "messaging_product") val messagingProduct: String?,
    @Json(name = "contacts")          val contacts: List<WaContact>?,
    @Json(name = "messages")          val messages: List<WaMessageId>?
)

@JsonClass(generateAdapter = true)
data class WaContact(
    @Json(name = "input") val input: String?,
    @Json(name = "wa_id") val waId: String?
)

@JsonClass(generateAdapter = true)
data class WaMessageId(@Json(name = "id") val id: String?)

// ─── Convenience factory functions ───────────────────────────────────────────

/** Builds a plain text WhatsApp message request. */
fun whatsAppTextMessage(to: String, body: String) = WhatsAppSendRequest(
    to = to,
    type = "text",
    text = WaTextBody(body)
)

/** Builds a template message request for membership reminders. */
fun membershipReminderRequest(to: String, memberName: String, daysLeft: Int) =
    WhatsAppSendRequest(
        to = to,
        type = "template",
        template = WaTemplate(
            name = "membership_expiry_reminder",
            language = WaLanguage("en"),
            components = listOf(
                WaComponent(
                    type = "body",
                    parameters = listOf(
                        WaParameter(text = memberName),
                        WaParameter(text = daysLeft.toString())
                    )
                )
            )
        )
    )

/** Builds a payment success notification. */
fun paymentConfirmationRequest(to: String, memberName: String, amountRupees: String) =
    WhatsAppSendRequest(
        to = to,
        type = "template",
        template = WaTemplate(
            name = "payment_confirmation",
            language = WaLanguage("en"),
            components = listOf(
                WaComponent(
                    type = "body",
                    parameters = listOf(
                        WaParameter(text = memberName),
                        WaParameter(text = "₹$amountRupees")
                    )
                )
            )
        )
    )
