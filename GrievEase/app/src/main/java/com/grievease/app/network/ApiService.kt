package com.grievease.app.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * STEP 1 — ApiService
 * Complete Retrofit interface covering all endpoints:
 * Auth, Complaints, Users, Chat, Reports, Announcements, Syllabus, Notifications
 */
interface ApiService {

    // =====================================================================
    // AUTH ENDPOINTS
    // =====================================================================

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponseDto>>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: OtpVerifyRequest): Response<ApiResponse<AuthData>>

    @POST("auth/resend-otp")
    suspend fun resendOtp(@Body request: ResendOtpRequest): Response<ApiResponse<MessageData>>

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<ApiResponse<TokenData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<MessageData>>

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<MessageData>>

    @POST("auth/register-fcm-token")
    suspend fun registerFcmToken(@Body request: FcmTokenRequest): Response<ApiResponse<MessageData>>

    // =====================================================================
    // COMPLAINT ENDPOINTS
    // =====================================================================

    /** Get all complaints (Admin: all | Student: own | Faculty: assigned) */
    @GET("complaints")
    suspend fun getComplaints(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("priority") priority: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<PaginatedData<ComplaintDto>>>

    @GET("complaints/{id}")
    suspend fun getComplaintById(@Path("id") id: String): Response<ApiResponse<ComplaintDto>>

    @POST("complaints")
    suspend fun createComplaint(@Body request: CreateComplaintRequest): Response<ApiResponse<ComplaintDto>>

    @PUT("complaints/{id}/status")
    suspend fun updateComplaintStatus(
        @Path("id") id: String,
        @Body request: UpdateStatusRequest
    ): Response<ApiResponse<ComplaintDto>>

    @PUT("complaints/{id}/assign")
    suspend fun assignComplaint(
        @Path("id") id: String,
        @Body request: AssignComplaintRequest
    ): Response<ApiResponse<ComplaintDto>>

    @PUT("complaints/{id}/admin-remarks")
    suspend fun addAdminRemarks(
        @Path("id") id: String,
        @Body request: AdminRemarksRequest
    ): Response<ApiResponse<ComplaintDto>>

    @PUT("complaints/{id}/escalate")
    suspend fun escalateComplaint(@Path("id") id: String): Response<ApiResponse<ComplaintDto>>

    @DELETE("complaints/{id}")
    suspend fun deleteComplaint(@Path("id") id: String): Response<ApiResponse<MessageData>>

    /** Upload attachments for a complaint */
    @Multipart
    @POST("complaints/{id}/attachments")
    suspend fun uploadAttachments(
        @Path("id") id: String,
        @Part files: List<MultipartBody.Part>
    ): Response<ApiResponse<AttachmentData>>

    /** Get unassigned complaints (Admin only) */
    @GET("complaints/unassigned")
    suspend fun getUnassignedComplaints(): Response<ApiResponse<List<ComplaintDto>>>

    /** Get overdue complaints (Admin only) */
    @GET("complaints/overdue")
    suspend fun getOverdueComplaints(): Response<ApiResponse<List<ComplaintDto>>>

    // =====================================================================
    // USER / PROFILE ENDPOINTS
    // =====================================================================

    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>

    @PUT("users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @Multipart
    @POST("users/me/profile-photo")
    suspend fun uploadProfilePhoto(
        @Part photo: MultipartBody.Part
    ): Response<ApiResponse<PhotoData>>

    /** Admin: get all students */
    @GET("users/students")
    suspend fun getAllStudents(
        @Query("branch") branch: String? = null,
        @Query("semester") semester: Int? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30
    ): Response<ApiResponse<PaginatedData<UserDto>>>

    /** Admin: get all faculty */
    @GET("users/faculty")
    suspend fun getAllFaculty(
        @Query("department") department: String? = null
    ): Response<ApiResponse<List<UserDto>>>

    /** Admin: get pending faculty approvals */
    @GET("users/faculty/pending")
    suspend fun getPendingFacultyApprovals(): Response<ApiResponse<List<UserDto>>>

    /** Admin: approve faculty */
    @PUT("users/{id}/approve")
    suspend fun approveUser(@Path("id") id: String): Response<ApiResponse<UserDto>>

    /** Admin: reject/deactivate user */
    @PUT("users/{id}/deactivate")
    suspend fun deactivateUser(@Path("id") id: String): Response<ApiResponse<UserDto>>

    /** Faculty stats for admin assignment panel */
    @GET("users/faculty/stats")
    suspend fun getFacultyStats(): Response<ApiResponse<List<FacultyStatDto>>>

    // =====================================================================
    // CHAT ENDPOINTS
    // =====================================================================

    @GET("chat/{complaintId}/messages")
    suspend fun getChatMessages(
        @Path("complaintId") complaintId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<PaginatedData<ChatMessageDto>>>

    @POST("chat/{complaintId}/messages")
    suspend fun sendMessage(
        @Path("complaintId") complaintId: String,
        @Body request: SendMessageRequest
    ): Response<ApiResponse<ChatMessageDto>>

    @PUT("chat/{complaintId}/read")
    suspend fun markMessagesRead(@Path("complaintId") complaintId: String): Response<ApiResponse<MessageData>>

    @Multipart
    @POST("chat/{complaintId}/attachments")
    suspend fun sendChatAttachment(
        @Path("complaintId") complaintId: String,
        @Part file: MultipartBody.Part,
        @Part("caption") caption: RequestBody? = null
    ): Response<ApiResponse<ChatMessageDto>>

    // =====================================================================
    // REPORTS ENDPOINTS (Admin)
    // =====================================================================

    @GET("reports/dashboard-stats")
    suspend fun getDashboardStats(): Response<ApiResponse<DashboardStatsDto>>

    @GET("reports/category-breakdown")
    suspend fun getCategoryBreakdown(): Response<ApiResponse<Map<String, Int>>>

    @GET("reports/department-stats")
    suspend fun getDepartmentStats(): Response<ApiResponse<List<DepartmentStatDto>>>

    @GET("reports/weekly-summary")
    suspend fun getWeeklySummary(): Response<ApiResponse<WeeklySummaryDto>>

    @GET("reports/monthly-trend")
    suspend fun getMonthlyTrend(): Response<ApiResponse<List<MonthlyTrendDto>>>

    @GET("reports/faculty-performance")
    suspend fun getFacultyPerformance(): Response<ApiResponse<List<FacultyPerformanceDto>>>

    // =====================================================================
    // ANNOUNCEMENT ENDPOINTS
    // =====================================================================

    @GET("announcements")
    suspend fun getAnnouncements(
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<AnnouncementDto>>>

    @POST("announcements")
    suspend fun createAnnouncement(@Body request: CreateAnnouncementRequest): Response<ApiResponse<AnnouncementDto>>

    @PUT("announcements/{id}")
    suspend fun updateAnnouncement(
        @Path("id") id: String,
        @Body request: CreateAnnouncementRequest
    ): Response<ApiResponse<AnnouncementDto>>

    @DELETE("announcements/{id}")
    suspend fun deleteAnnouncement(@Path("id") id: String): Response<ApiResponse<MessageData>>

    // =====================================================================
    // SYLLABUS ENDPOINTS
    // =====================================================================

    @GET("syllabus")
    suspend fun getSyllabus(
        @Query("semester") semester: Int? = null,
        @Query("branch") branch: String? = null
    ): Response<ApiResponse<List<SubjectDto>>>

    @GET("syllabus/{subjectId}")
    suspend fun getSubjectDetail(@Path("subjectId") subjectId: String): Response<ApiResponse<SubjectDto>>

    // =====================================================================
    // NOTIFICATION ENDPOINTS
    // =====================================================================

    @GET("notifications")
    suspend fun getNotifications(
        @Query("type") type: String? = null,
        @Query("read") read: Boolean? = null
    ): Response<ApiResponse<List<NotificationDto>>>

    @PUT("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Response<ApiResponse<MessageData>>

    @PUT("notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<ApiResponse<MessageData>>

    @GET("notifications/unread-count")
    suspend fun getUnreadNotificationCount(): Response<ApiResponse<CountData>>

    // =====================================================================
    // PROGRESS / ACADEMIC ENDPOINTS (Student)
    // =====================================================================

    @GET("academic/progress")
    suspend fun getStudentProgress(@Query("semester") semester: Int? = null): Response<ApiResponse<StudentProgressDto>>

    @GET("academic/semester-data")
    suspend fun getSemesterData(): Response<ApiResponse<List<SemesterDataDto>>>
}
