package com.zestio.core.payment.model

/** Sealed hierarchy emitted by [PaymentResultBus] after a Razorpay checkout attempt. */
sealed class PaymentResult {

    /**
     * Payment completed successfully.
     * @param razorpayPaymentId Gateway-assigned payment ID (e.g. "pay_XXXX"). Store on backend.
     * @param orderId  The order ID from [PaymentOrder.orderId].
     * @param signature HMAC-SHA256 signature — must be verified server-side.
     */
    data class Success(
        val razorpayPaymentId: String,
        val orderId: String = "",
        val signature: String = ""
    ) : PaymentResult()

    /**
     * Payment was declined, cancelled, or an error occurred.
     * @param code Razorpay error code (e.g. 0 = network, 1 = invalid options, 2 = TLS, 3 = compatibility).
     * @param description Human-readable error from the SDK.
     */
    data class Error(
        val code: Int = -1,
        val description: String
    ) : PaymentResult()

    /** User dismissed the checkout sheet without completing payment. */
    object Cancelled : PaymentResult()
}
