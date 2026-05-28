package com.zestio.core.payment.model

/**
 * Provider-agnostic payment order passed into [PaymentProvider.startPayment].
 *
 * @param orderId    Backend-generated Razorpay Order ID (e.g. "order_XXXX").
 * @param amountPaise Amount in the smallest currency unit (paise for INR: ₹100 = 10000).
 * @param currency   ISO 4217 currency code, default "INR".
 * @param description Short text shown in the checkout sheet.
 * @param prefillName   Pre-fill customer name in the Razorpay sheet.
 * @param prefillEmail  Pre-fill customer email.
 * @param prefillPhone  Pre-fill customer phone (E.164 without +91 prefix for India).
 */
data class PaymentOrder(
    val orderId: String,
    val amountPaise: Int,
    val currency: String = "INR",
    val description: String = "Zestio Membership",
    val prefillName: String = "",
    val prefillEmail: String = "",
    val prefillPhone: String = ""
)
