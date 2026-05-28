package com.zestio.core.data.network

import com.zestio.core.data.network.dto.LoginRequestDto
import com.zestio.core.data.network.dto.LoginResponseDto
import com.zestio.core.data.network.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ZestioApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @POST("auth/logout")
    suspend fun logout()

    @GET("auth/me")
    suspend fun getCurrentUser(): UserDto
}
