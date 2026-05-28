package com.zestio.core.payment.razorpay

import android.app.Activity
import android.util.Log
import com.zestio.core.payment.PaymentProvider
import com.zestio.core.payment.model.PaymentOrder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Razorpay implementation of [PaymentProvider].
 *
 * ⚠️  STUB — Razorpay Checkout SDK is excluded from the build until the project
 * upgrades to AGP 8.6+ / compileSdk 35.
 *
 * To activate:
 *  1. Upgrade AGP to 8.6+ and set compileSdk = 35 everywhere.
 *  2. Uncomment `implementation(libs.razorpay.checkout)` in core-payment/build.gradle.kts.
 *  3. Replace this file with the full implementation in RazorpayPaymentProvider.full.kt.
 *  4. Re-add `PaymentResultWithDataListener` to MainActivity and the two callback overrides.
 *
 * Setup (when activating):
 *  - Add `RAZORPAY_KEY_ID=rzp_live_xxx` to local.properties.
 *  - `app/build.gradle.kts` already reads it as BuildConfig.RAZORPAY_KEY_ID.
 */
@Singleton
class RazorpayPaymentProvider @Inject constructor() : PaymentProvider {

    override fun startPayment(activity: Activity, order: PaymentOrder) {
        // Stub: log intent and surface a user-visible message via Toast.
        Log.w(
            "RazorpayPaymentProvider",
            "Razorpay SDK not linked yet. Order: ${order.orderId}, " +
                "Amount: ₹${order.amountPaise / 100}"
        )
        android.widget.Toast.makeText(
            activity,
            "Payment gateway not configured (Razorpay stub)",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}
