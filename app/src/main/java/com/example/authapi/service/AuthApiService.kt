//package com.example.authapi.service
//
//import retrofit2.Response
//import retrofit2.Retrofit
//import retrofit2.converter.gson.GsonConverterFactory
//import retrofit2.http.Body
//import retrofit2.http.POST
//
//// Data class untuk request & response
//data class LoginRequest(
//    val email: String,
//    val password: String
//)
//
//data class LoginResponse(
//    val accessToken: String,
//    val refreshToken: String
//)
//
//data class RegisterRequest(
//    val username: String,
//    val email: String,
//    val password: String
//)
//
//data class RegisterResponse(
//    val message: String
//)
//
//// Retrofit API service
//interface AuthApiService {
//    @POST("api/auth/login")
//    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>
//
//    @POST("api/auth/register")
//    suspend fun register(@Body registerRequest: RegisterRequest): Response<RegisterResponse>
//
//    companion object {
//        fun create(useEmulator: Boolean = true): AuthApiService {
//            val baseUrl = if (useEmulator) {
//                "http://10.0.2.2:5229/"
//            } else {
//                "http://10.120.254.241:5229/"
//            }
//
//            return Retrofit.Builder()
//                .baseUrl(baseUrl)
//                .addConverterFactory(GsonConverterFactory.create())
//                .build()
//                .create(AuthApiService::class.java)
//        }
//    }
//}

package com.example.authapi.service

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// Request & Response untuk Login/Register
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val username: String,   // tambahkan ini
    val role: String        // tambahkan ini
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String
)

// Model banned user
data class UserBanned(
    val id: String,
    val username: String,
    val email: String
)

interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<RegisterResponse>

    @GET("api/auth/banned-users")
    suspend fun getBannedUsers(@Header("Authorization") token: String): Response<List<UserBanned>>

    companion object {
        fun create(useEmulator: Boolean = true): AuthApiService {
            val baseUrl = "http://10.0.2.2:5229/"

//            val baseUrl = if (useEmulator) {
//                "http://10.0.2.2:5229/" // HTTP, bukan HTTPS
//            } else {
//                "http://10.120.254.241:5229/"
//            }


            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AuthApiService::class.java)
        }
    }
}
