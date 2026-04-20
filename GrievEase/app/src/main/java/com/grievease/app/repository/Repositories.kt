package com.grievease.app.repository

import com.grievease.app.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

/**
 * STEP 2 — UserRepository, ChatRepository, ReportsRepository,
 *            AnnouncementRepository, NotificationRepository
 */

// ─────────────────────────────────────────────────────────────────────────────
class UserRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getMyProfile(): Resource<UserDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.getMyProfile() } }

    suspend fun updateMyProfile(request: UpdateProfileRequest): Resource<UserDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.updateMyProfile(request) } }

    suspend fun uploadProfilePhoto(part: MultipartBody.Part): Resource<PhotoData> =
        withContext(Dispatchers.IO) { safeApiCall { api.uploadProfilePhoto(part) } }

    suspend fun changePassword(request: ChangePasswordRequest): Resource<MessageData> =
        withContext(Dispatchers.IO) { safeApiCall { api.changePassword(request) } }

    suspend fun getAllStudents(branch: String? = null, semester: Int? = null): Resource<PaginatedData<UserDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getAllStudents(branch, semester) } }

    suspend fun getAllFaculty(dept: String? = null): Resource<List<UserDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getAllFaculty(dept) } }

    suspend fun getPendingApprovals(): Resource<List<UserDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getPendingFacultyApprovals() } }

    suspend fun approveUser(id: String): Resource<UserDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.approveUser(id) } }

    suspend fun deactivateUser(id: String): Resource<UserDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.deactivateUser(id) } }

    suspend fun getFacultyStats(): Resource<List<FacultyStatDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getFacultyStats() } }
}

// ─────────────────────────────────────────────────────────────────────────────
class ChatRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getMessages(complaintId: String, page: Int = 1): Resource<PaginatedData<ChatMessageDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getChatMessages(complaintId, page) } }

    suspend fun sendMessage(complaintId: String, text: String): Resource<ChatMessageDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.sendMessage(complaintId, SendMessageRequest(text)) }
        }

    suspend fun markRead(complaintId: String): Resource<MessageData> =
        withContext(Dispatchers.IO) { safeApiCall { api.markMessagesRead(complaintId) } }

    suspend fun sendAttachment(complaintId: String, part: MultipartBody.Part): Resource<ChatMessageDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.sendChatAttachment(complaintId, part) } }
}

// ─────────────────────────────────────────────────────────────────────────────
class ReportsRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getDashboardStats(): Resource<DashboardStatsDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.getDashboardStats() } }

    suspend fun getCategoryBreakdown(): Resource<Map<String, Int>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getCategoryBreakdown() } }

    suspend fun getDepartmentStats(): Resource<List<DepartmentStatDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getDepartmentStats() } }

    suspend fun getWeeklySummary(): Resource<WeeklySummaryDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.getWeeklySummary() } }

    suspend fun getMonthlyTrend(): Resource<List<MonthlyTrendDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getMonthlyTrend() } }
}

// ─────────────────────────────────────────────────────────────────────────────
class AnnouncementRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getAnnouncements(status: String? = null): Resource<List<AnnouncementDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getAnnouncements(status) } }

    suspend fun createAnnouncement(request: CreateAnnouncementRequest): Resource<AnnouncementDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.createAnnouncement(request) } }

    suspend fun deleteAnnouncement(id: String): Resource<MessageData> =
        withContext(Dispatchers.IO) { safeApiCall { api.deleteAnnouncement(id) } }
}

// ─────────────────────────────────────────────────────────────────────────────
class NotificationRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getNotifications(type: String? = null): Resource<List<NotificationDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getNotifications(type) } }

    suspend fun markRead(id: String): Resource<MessageData> =
        withContext(Dispatchers.IO) { safeApiCall { api.markNotificationRead(id) } }

    suspend fun markAllRead(): Resource<MessageData> =
        withContext(Dispatchers.IO) { safeApiCall { api.markAllNotificationsRead() } }

    suspend fun getUnreadCount(): Resource<CountData> =
        withContext(Dispatchers.IO) { safeApiCall { api.getUnreadNotificationCount() } }
}

// ─────────────────────────────────────────────────────────────────────────────
class SyllabusRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getSyllabus(semester: Int? = null, branch: String? = null): Resource<List<SubjectDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getSyllabus(semester, branch) } }

    suspend fun getSubjectDetail(id: String): Resource<SubjectDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.getSubjectDetail(id) } }
}

// ─────────────────────────────────────────────────────────────────────────────
class ProgressRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getStudentProgress(semester: Int? = null): Resource<StudentProgressDto> =
        withContext(Dispatchers.IO) { safeApiCall { api.getStudentProgress(semester) } }

    suspend fun getSemesterData(): Resource<List<SemesterDataDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getSemesterData() } }
}
