package com.barbar.app.data.remote

import com.barbar.app.BuildConfig
import com.barbar.app.data.model.*
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface BarbarApiService {
    @POST("auth/send-otp")
    suspend fun sendOtp(@Body req: SendOtpRequest): SendOtpResponse

    @POST("auth/resend-otp")
    suspend fun resendOtp(@Body req: SendOtpRequest): SendOtpResponse

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body req: VerifyOtpRequest): AuthResponse

    @POST("auth/guest")
    suspend fun guestLogin(): GuestResponse

    @DELETE("auth/account")
    suspend fun deleteAccount(): SimpleResponse

    @PUT("users/profile")
    suspend fun updateProfile(@Body req: UpdateProfileRequest): UserResponse

    @PATCH("users/settings")
    suspend fun updateSettings(@Body req: UpdateSettingsRequest): UserResponse

    @POST("zones/check")
    suspend fun checkZone(@Body req: ZoneCheckRequest): ZoneCheckResponse

    @GET("locations/search")
    suspend fun searchLocations(@Query("q") query: String): LocationSearchResponse

    @GET("locations/reverse")
    suspend fun reverseGeocode(@Query("lat") lat: Double, @Query("lng") lng: Double): ReverseGeocodeResponse

    @GET("addresses")
    suspend fun getAddresses(): AddressesResponse

    @POST("addresses")
    suspend fun addAddress(@Body req: UserAddressDto): AddAddressResponse

    @GET("services")
    suspend fun getServices(@Query("mode") mode: String? = null): ServicesResponse

    @GET("salons")
    suspend fun getSalons(@Query("city") city: String? = null): SalonsResponse

    @GET("slots")
    suspend fun getSlots(): SlotsResponse

    @GET("bookings")
    suspend fun getBookings(): BookingsResponse

    @POST("bookings")
    suspend fun createBooking(@Body req: CreateBookingRequest): CreateBookingResponse

    @GET("memberships/plans")
    suspend fun getMembershipPlans(): MembershipPlansResponse

    @GET("memberships/me")
    suspend fun getMyMembership(): UserMembershipResponse

    @POST("memberships/subscribe")
    suspend fun subscribeMembership(@Body req: SubscribeMembershipRequest): UserMembershipResponse

    @GET("notifications")
    suspend fun getNotifications(
        @Query("mode") mode: String? = null,
        @Query("category") category: String? = null
    ): NotificationsResponse

    @GET("support/tickets")
    suspend fun getTickets(@Query("status") status: String? = null): TicketsResponse

    @POST("support/tickets")
    suspend fun createTicket(@Body req: CreateTicketRequest): CreateTicketResponse

    @POST("safety/report")
    suspend fun reportSafety(@Body req: SafetyReportRequest): SimpleResponse

    @GET("cms/{slug}")
    suspend fun getCmsPage(@Path("slug") slug: String): CmsResponse

    // --- SALON PARTNER LIVE SYNC ENDPOINTS ---
    @PATCH("partner/bookings/{id}/status")
    suspend fun updatePartnerBookingStatus(
        @Path("id") id: Long,
        @Body body: Map<String, String>
    ): SimpleResponse

    @POST("partner/bookings/{id}/verify-otp")
    suspend fun verifyPartnerBookingOtp(
        @Path("id") id: Long,
        @Body body: Map<String, String>
    ): SimpleResponse

    @POST("partner/store/products")
    suspend fun addPartnerProduct(@Body body: Map<String, Any>): SimpleResponse

    @POST("partner/store/services")
    suspend fun addPartnerService(@Body body: Map<String, Any>): SimpleResponse

    @PUT("partner/schedule")
    suspend fun updatePartnerSchedule(@Body body: Map<String, Any>): SimpleResponse

    @POST("partner/tally")
    suspend fun addDailyTally(@Body body: Map<String, Any>): SimpleResponse

    @DELETE("partner/tally/{id}")
    suspend fun deleteDailyTally(@Path("id") id: Long): SimpleResponse

    @POST("referrals/claim")
    suspend fun claimReferral(): SimpleResponse

    @GET("wallet/me")
    suspend fun getCustomerWallet(): Map<String, Any>

    @POST("wallet/add")
    suspend fun addCustomerWalletBalance(@Body body: Map<String, Any>): SimpleResponse

    @GET("partner/wallet")
    suspend fun getSalonWallet(): Map<String, Any>

    @POST("partner/wallet/withdraw")
    suspend fun withdrawSalonWallet(@Body body: Map<String, Any>): SimpleResponse

    @POST("bookings/{id}/selfie")
    suspend fun uploadHaircutSelfie(@Path("id") id: Long, @Body body: Map<String, @JvmSuppressWildcards Any>): SimpleResponse

    @PUT("partner/profile")
    suspend fun updateSalonProfile(@Body body: Map<String, Any>): SimpleResponse

    @DELETE("partner/profile")
    suspend fun deleteSalonProfile(): SimpleResponse

    @POST("partner/memberships")
    suspend fun addPartnerMembership(@Body body: Map<String, Any>): SimpleResponse

    @GET("partner/billing")
    suspend fun getPartnerBilling(): Map<String, Any>

    @POST("partner/billing/autopay/setup")
    suspend fun setupPartnerAutoPay(@Body body: Map<String, String>): SimpleResponse

    @POST("partner/billing/pay-now")
    suspend fun payPartnerBilling(@Body body: Map<String, String>): SimpleResponse

    @POST("payments/razorpay/order")
    suspend fun createRazorpayOrder(@Body body: Map<String, Any>): Map<String, Any>

    @POST("payments/razorpay/verify")
    suspend fun verifyRazorpayPayment(@Body body: Map<String, String>): SimpleResponse

    @POST("salons/{id}/reviews")
    suspend fun rateSalon(@Path("id") id: Long, @Body body: Map<String, Int>): SimpleResponse
}

object ApiClient {
    @Volatile
    var authToken: String? = null

    private val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder()
        authToken?.let { builder.addHeader("Authorization", "Bearer $it") }
        chain.proceed(builder.build())
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    val service: BarbarApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BarbarApiService::class.java)
    }
}
