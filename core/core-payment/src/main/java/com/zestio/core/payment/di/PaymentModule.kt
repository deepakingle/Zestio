package com.zestio.core.payment.di

import com.zestio.core.payment.PaymentProvider
import com.zestio.core.payment.razorpay.RazorpayPaymentProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PaymentModule {

    @Binds
    @Singleton
    abstract fun bindPaymentProvider(impl: RazorpayPaymentProvider): PaymentProvider
}
