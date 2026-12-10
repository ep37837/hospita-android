package com.rongchengyishu.his.data.remote

import com.rongchengyishu.his.data.model.ApiEnvelope
import com.rongchengyishu.his.data.model.ConsultCreateDto
import com.rongchengyishu.his.data.model.ConsultItemDto
import com.rongchengyishu.his.data.model.ConsultItemSendDto
import com.rongchengyishu.his.data.model.ConsultSessionDto
import com.rongchengyishu.his.data.model.ConsultSessionPageDto
import com.rongchengyishu.his.data.model.DoctorOptionDto
import com.rongchengyishu.his.data.model.PageResultDto
import com.rongchengyishu.his.data.model.TicketDto
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * 在线咨询 + 实时通道的 Retrofit 接口。
 * 与 [HisApi] 分开，避免把演示版接口混进主 API。
 */
interface ConsultApi {

    @GET("/api/v1/consult-messages")
    suspend fun sessions(
        @Header("Authorization") bearer: String,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
    ): ApiEnvelope<ConsultSessionPageDto>

    @POST("/api/v1/consult-messages")
    suspend fun create(
        @Header("Authorization") bearer: String,
        @Body body: ConsultCreateDto,
    ): ApiEnvelope<ConsultSessionDto>

    @GET("/api/v1/consult-messages/{id}/items")
    suspend fun items(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<List<ConsultItemDto>>

    @POST("/api/v1/consult-messages/{id}/items")
    suspend fun addItem(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: ConsultItemSendDto,
    ): ApiEnvelope<ConsultItemDto>

    @PUT("/api/v1/consult-messages/{id}/read")
    suspend fun markRead(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<ConsultSessionDto>

    @GET("/api/v1/doctors")
    suspend fun doctors(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 100,
    ): ApiEnvelope<PageResultDto<DoctorOptionDto>>

    @POST("/api/v1/realtime/ticket")
    suspend fun ticket(
        @Header("Authorization") bearer: String,
    ): ApiEnvelope<TicketDto>
}

/** 按 baseUrl 缓存 Retrofit 实例；OkHttp 与主 API 复用同一套超时策略。 */
object ConsultApiFactory {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Volatile
    private var cachedUrl: String? = null

    @Volatile
    private var cachedApi: ConsultApi? = null

    fun api(baseUrl: String): ConsultApi {
        val normalized = ApiFactory.normalize(baseUrl)
        val current = cachedApi
        if (current != null && cachedUrl == normalized) return current
        synchronized(this) {
            val again = cachedApi
            if (again != null && cachedUrl == normalized) return again
            val created = Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ConsultApi::class.java)
            cachedUrl = normalized
            cachedApi = created
            return created
        }
    }
}