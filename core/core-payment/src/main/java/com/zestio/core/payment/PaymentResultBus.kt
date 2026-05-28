package com.zestio.core.payment

import com.zestio.core.payment.model.PaymentResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton event bus that bridges the Razorpay Activity callbacks (in [MainActivity])
 * to any ViewModel that needs to react to payment outcomes.
 *
 * Usage:
 *  - [MainActivity] calls [notifySuccess]/[notifyError]/[notifyCancelled] in its
 *    [PaymentResultWithDataListener] overrides.
 *  - ViewModels inject this bus and collect [results].
 */
@Singleton
class PaymentResultBus @Inject constructor() {

    private val _results = MutableSharedFlow<PaymentResult>(extraBufferCapacity = 1)
    val results: SharedFlow<PaymentResult> = _results.asSharedFlow()

    fun notifySuccess(razorpayPaymentId: String, orderId: String = "", signature: String = "") {
        _results.tryEmit(PaymentResult.Success(razorpayPaymentId, orderId, signature))
    }

    fun notifyError(code: Int, description: String) {
        _results.tryEmit(PaymentResult.Error(code, description))
    }

    fun notifyCancelled() {
        _results.tryEmit(PaymentResult.Cancelled)
    }
}
