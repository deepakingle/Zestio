package com.zestio.core.payment

import android.app.Activity
import com.zestio.core.payment.model.PaymentOrder

/**
 * Abstraction over a payment gateway.
 * Swap [RazorpayPaymentProvider] for a PhonePe or Stripe implementation without touching feature code.
 */
interface PaymentProvider {

    /**
     * Opens the native payment checkout UI.
     *
     * This call is fire-and-forget; the result is delivered asynchronously via [PaymentResultBus].
     *
     * @param activity The foreground Activity required by the gateway SDK.
     * @param order    The pre-created order from your backend.
     */
    fun startPayment(activity: Activity, order: PaymentOrder)
}
