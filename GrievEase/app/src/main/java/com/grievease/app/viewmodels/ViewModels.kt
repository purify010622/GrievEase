package com.grievease.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grievease.app.network.*
import com.grievease.app.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// STEP 3 — ViewModels with StateFlow
// Pattern: each ViewModel exposes a UiState sealed class via StateFlow.
// Fragments collect the flow with collectLatest inside lifecycleScope.
// Auth errors (Unauthorized) bubble up via a shared authError event.
// ─────────────────────────────────────────────────────────────────────────────

// Generic UI state helper
sealed class UiState<out T> {
    object Idle    : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Unauthorized : UiState<Nothing>()
}

// ─────────────────────────────────────────────────────────────────────────────
// LoginViewModel
// ─────────────────────────────────────────────────────────────────────────────
class LoginViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _loginState  = MutableStateFlow<UiState<LoginResponseDto>>(UiState.Idle)
    val loginState: StateFlow<UiState<LoginResponseDto>> = _loginState.asStateFlow()

    private val _otpState = MutableStateFlow<UiState<AuthData>>(UiState.Idle)
    val otpState: StateFlow<UiState<AuthData>> = _otpState.asStateFlow()

    private val _resendState = MutableStateFlow<UiState<MessageData>>(UiState.Idle)
    val resendState: StateFlow<UiState<MessageData>> = _resendState.asStateFlow()

    fun login(universityId: String, password: String, role: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            _loginState.value = when (val r = repo.login(universityId, password, role)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Error("Unexpected error")
            }
        }
    }

    fun verifyOtp(universityId: String, otp: String) {
        viewModelScope.launch {
            _otpState.value = UiState.Loading
            _otpState.value = when (val r = repo.verifyOtp(universityId, otp)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                else -> UiState.Error("Verification failed")
            }
        }
    }

    fun resendOtp(universityId: String) {
        viewModelScope.launch {
            _resendState.value = UiState.Loading
            _resendState.value = when (val r = repo.resendOtp(universityId)) {
                is Resource.Success -> UiState.Success(r.data)
                is Resource.Error   -> UiState.Error(r.message)
                else -> UiState.Error("Could not resend OTP")
            }
        }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// StudentDashboardViewModel
// ─────────────────────────────────────────────────────────────────────────────
class StudentDashboardViewModel(
    private val complaintRepo: ComplaintRepository,
    private val progressRepo: ProgressRepository
) : ViewModel() {

    private val _stats = MutableStateFlow<UiState<DashboardStatsDto>>(UiState.Idle)
    val stats: StateFlow<UiState<DashboardStatsDto>> = _stats.asStateFlow()

    private val _recentComplaints = MutableStateFlow<UiState<List<ComplaintDto>>>(UiState.Idle)
    val recentComplaints: StateFlow<UiState<List<ComplaintDto>>> = _recentComplaints.asStateFlow()

    fun loadDashboard() {
        loadStats()
        loadRecentComplaints()
    }

    private fun loadStats() {
        viewModelScope.launch {
            _stats.value = UiState.Loading
            // Stats derived from complaints list
            val result = complaintRepo.getComplaints(page = 1)
            _stats.value = when (result) {
                is Resource.Success -> {
                    val all = result.data.items
                    UiState.Success(
                        DashboardStatsDto(
                            total = all.size,
                            pending = all.count { it.status == "pending" },
                            inProgress = all.count { it.status == "in_progress" },
                            resolved = all.count { it.status == "resolved" },
                            overdue = 0,
                            totalToday = 0,
                            resolutionRate = if (all.isNotEmpty()) all.count { it.status == "resolved" }.toFloat() / all.size * 100 else 0f
                        )
                    )
                }
                is Resource.Error        -> UiState.Error(result.message)
                is Resource.NetworkError -> UiState.Error(result.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    private fun loadRecentComplaints() {
        viewModelScope.launch {
            _recentComplaints.value = UiState.Loading
            _recentComplaints.value = when (val r = complaintRepo.getComplaints()) {
                is Resource.Success      -> UiState.Success(r.data.items.take(3))
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ComplaintsViewModel  (Student: own complaints | Faculty: assigned | Admin: all)
// ─────────────────────────────────────────────────────────────────────────────
class ComplaintsViewModel(private val repo: ComplaintRepository) : ViewModel() {

    private val _complaints = MutableStateFlow<UiState<List<ComplaintDto>>>(UiState.Idle)
    val complaints: StateFlow<UiState<List<ComplaintDto>>> = _complaints.asStateFlow()

    private var currentPage = 1
    private var currentStatus: String? = null

    fun loadComplaints(status: String? = null, refresh: Boolean = false) {
        if (refresh) currentPage = 1
        currentStatus = status
        viewModelScope.launch {
            _complaints.value = UiState.Loading
            _complaints.value = when (val r = repo.getComplaints(status = currentStatus, page = currentPage)) {
                is Resource.Success      -> UiState.Success(r.data.items)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// RaiseComplaintViewModel
// ─────────────────────────────────────────────────────────────────────────────
class RaiseComplaintViewModel(private val repo: ComplaintRepository) : ViewModel() {

    private val _submitState = MutableStateFlow<UiState<ComplaintDto>>(UiState.Idle)
    val submitState: StateFlow<UiState<ComplaintDto>> = _submitState.asStateFlow()

    private val _uploadState = MutableStateFlow<UiState<AttachmentData>>(UiState.Idle)
    val uploadState: StateFlow<UiState<AttachmentData>> = _uploadState.asStateFlow()

    fun submitComplaint(
        title: String, description: String, category: String,
        subCategory: String?, priority: String, subjectId: String?
    ) {
        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val request = CreateComplaintRequest(title, description, category, subCategory, priority, subjectId)
            _submitState.value = when (val r = repo.createComplaint(request)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun uploadAttachments(complaintId: String, parts: List<okhttp3.MultipartBody.Part>) {
        viewModelScope.launch {
            _uploadState.value = UiState.Loading
            _uploadState.value = when (val r = repo.uploadAttachments(complaintId, parts)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ComplaintDetailViewModel
// ─────────────────────────────────────────────────────────────────────────────
class ComplaintDetailViewModel(private val repo: ComplaintRepository) : ViewModel() {

    private val _detail = MutableStateFlow<UiState<ComplaintDto>>(UiState.Idle)
    val detail: StateFlow<UiState<ComplaintDto>> = _detail.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<ComplaintDto>>(UiState.Idle)
    val actionState: StateFlow<UiState<ComplaintDto>> = _actionState.asStateFlow()

    fun loadDetail(id: String) {
        viewModelScope.launch {
            _detail.value = UiState.Loading
            _detail.value = when (val r = repo.getComplaintById(id)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun updateStatus(id: String, status: String, notes: String? = null) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = when (val r = repo.updateStatus(id, UpdateStatusRequest(status, notes))) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun assignComplaint(id: String, facultyId: String, adminNote: String? = null) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = when (val r = repo.assignComplaint(id, AssignComplaintRequest(facultyId, adminNote))) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun escalate(id: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = when (val r = repo.escalate(id)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ChatViewModel  (pairs with SocketManager for real-time)
// ─────────────────────────────────────────────────────────────────────────────
class ChatViewModel(private val repo: ChatRepository) : ViewModel() {

    private val _messages = MutableStateFlow<UiState<List<ChatMessageDto>>>(UiState.Idle)
    val messages: StateFlow<UiState<List<ChatMessageDto>>> = _messages.asStateFlow()

    private val _sendState = MutableStateFlow<UiState<ChatMessageDto>>(UiState.Idle)
    val sendState: StateFlow<UiState<ChatMessageDto>> = _sendState.asStateFlow()

    // Buffer for socket-received messages (appended live)
    private val _liveMessages = MutableStateFlow<List<ChatMessageDto>>(emptyList())
    val liveMessages: StateFlow<List<ChatMessageDto>> = _liveMessages.asStateFlow()

    fun loadMessages(complaintId: String) {
        viewModelScope.launch {
            _messages.value = UiState.Loading
            when (val r = repo.getMessages(complaintId)) {
                is Resource.Success -> {
                    _messages.value = UiState.Success(r.data.items)
                    _liveMessages.value = r.data.items.toMutableList()
                }
                is Resource.Error        -> _messages.value = UiState.Error(r.message)
                is Resource.NetworkError -> _messages.value = UiState.Error(r.message)
                is Resource.Unauthorized -> _messages.value = UiState.Unauthorized
                else -> {}
            }
            repo.markRead(complaintId)
        }
    }

    fun sendMessage(complaintId: String, text: String) {
        viewModelScope.launch {
            _sendState.value = UiState.Loading
            when (val r = repo.sendMessage(complaintId, text)) {
                is Resource.Success      -> _sendState.value = UiState.Success(r.data)
                is Resource.Error        -> _sendState.value = UiState.Error(r.message)
                is Resource.NetworkError -> _sendState.value = UiState.Error(r.message)
                else -> {}
            }
        }
    }

    /** Called by SocketManager listener when a new message arrives via socket */
    fun onSocketMessage(msg: ChatMessageDto) {
        _liveMessages.value = _liveMessages.value + msg
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Remaining ViewModels (SyllabusViewModel, etc.)
// ─────────────────────────────────────────────────────────────────────────────

class SyllabusViewModel(private val repo: SyllabusRepository) : ViewModel() {

    private val _subjects = MutableStateFlow<UiState<List<SubjectDto>>>(UiState.Idle)
    val subjects: StateFlow<UiState<List<SubjectDto>>> = _subjects.asStateFlow()

    private val _subjectDetail = MutableStateFlow<UiState<SubjectDto>>(UiState.Idle)
    val subjectDetail: StateFlow<UiState<SubjectDto>> = _subjectDetail.asStateFlow()

    fun loadSyllabus(semester: Int? = null, branch: String? = null) {
        viewModelScope.launch {
            _subjects.value = UiState.Loading
            _subjects.value = when (val r = repo.getSyllabus(semester, branch)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun loadSubjectDetail(id: String) {
        viewModelScope.launch {
            _subjectDetail.value = UiState.Loading
            _subjectDetail.value = when (val r = repo.getSubjectDetail(id)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }
}

class ProgressReportViewModel(private val repo: ProgressRepository) : ViewModel() {

    private val _progress = MutableStateFlow<UiState<StudentProgressDto>>(UiState.Idle)
    val progress: StateFlow<UiState<StudentProgressDto>> = _progress.asStateFlow()

    private val _semesterData = MutableStateFlow<UiState<List<SemesterDataDto>>>(UiState.Idle)
    val semesterData: StateFlow<UiState<List<SemesterDataDto>>> = _semesterData.asStateFlow()

    fun load(semester: Int? = null) {
        viewModelScope.launch {
            _progress.value = UiState.Loading
            _progress.value = when (val r = repo.getStudentProgress(semester)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
        viewModelScope.launch {
            _semesterData.value = when (val r = repo.getSemesterData()) {
                is Resource.Success -> UiState.Success(r.data)
                else -> UiState.Idle
            }
        }
    }
}

class ProfileViewModel(private val repo: UserRepository) : ViewModel() {

    private val _profile = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val profile: StateFlow<UiState<UserDto>> = _profile.asStateFlow()

    private val _updateState = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val updateState: StateFlow<UiState<UserDto>> = _updateState.asStateFlow()

    private val _changePasswordState = MutableStateFlow<UiState<MessageData>>(UiState.Idle)
    val changePasswordState: StateFlow<UiState<MessageData>> = _changePasswordState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _profile.value = UiState.Loading
            _profile.value = when (val r = repo.getMyProfile()) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun changePassword(current: String, new: String) {
        viewModelScope.launch {
            _changePasswordState.value = UiState.Loading
            _changePasswordState.value = when (val r = repo.changePassword(ChangePasswordRequest(current, new))) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }
}

class AdminDashboardViewModel(private val reportsRepo: ReportsRepository) : ViewModel() {

    private val _stats = MutableStateFlow<UiState<DashboardStatsDto>>(UiState.Idle)
    val stats: StateFlow<UiState<DashboardStatsDto>> = _stats.asStateFlow()

    fun loadStats() {
        viewModelScope.launch {
            _stats.value = UiState.Loading
            _stats.value = when (val r = reportsRepo.getDashboardStats()) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }
}

class AdminComplaintsViewModel(private val repo: ComplaintRepository) : ViewModel() {

    private val _complaints = MutableStateFlow<UiState<List<ComplaintDto>>>(UiState.Idle)
    val complaints: StateFlow<UiState<List<ComplaintDto>>> = _complaints.asStateFlow()

    private val _unassigned = MutableStateFlow<UiState<List<ComplaintDto>>>(UiState.Idle)
    val unassigned: StateFlow<UiState<List<ComplaintDto>>> = _unassigned.asStateFlow()

    fun loadAll(status: String? = null) {
        viewModelScope.launch {
            _complaints.value = UiState.Loading
            _complaints.value = when (val r = repo.getComplaints(status = status)) {
                is Resource.Success      -> UiState.Success(r.data.items)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun loadUnassigned() {
        viewModelScope.launch {
            _unassigned.value = UiState.Loading
            _unassigned.value = when (val r = repo.getUnassigned()) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }
}

class UserManagementViewModel(private val repo: UserRepository) : ViewModel() {

    private val _students = MutableStateFlow<UiState<List<UserDto>>>(UiState.Idle)
    val students: StateFlow<UiState<List<UserDto>>> = _students.asStateFlow()

    private val _faculty = MutableStateFlow<UiState<List<UserDto>>>(UiState.Idle)
    val faculty: StateFlow<UiState<List<UserDto>>> = _faculty.asStateFlow()

    private val _pending = MutableStateFlow<UiState<List<UserDto>>>(UiState.Idle)
    val pending: StateFlow<UiState<List<UserDto>>> = _pending.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val actionState: StateFlow<UiState<UserDto>> = _actionState.asStateFlow()

    fun loadAll() {
        loadStudents(); loadFaculty(); loadPending()
    }

    fun loadStudents() {
        viewModelScope.launch {
            _students.value = UiState.Loading
            _students.value = when (val r = repo.getAllStudents()) {
                is Resource.Success      -> UiState.Success(r.data.items)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun loadFaculty() {
        viewModelScope.launch {
            _faculty.value = UiState.Loading
            _faculty.value = when (val r = repo.getAllFaculty()) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }

    fun loadPending() {
        viewModelScope.launch {
            _pending.value = UiState.Loading
            _pending.value = when (val r = repo.getPendingApprovals()) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }

    fun approveUser(id: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = when (val r = repo.approveUser(id)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }

    fun deactivateUser(id: String) {
        viewModelScope.launch {
            repo.deactivateUser(id)
        }
    }
}

class ReportsViewModel(private val repo: ReportsRepository) : ViewModel() {

    private val _weekly = MutableStateFlow<UiState<WeeklySummaryDto>>(UiState.Idle)
    val weekly: StateFlow<UiState<WeeklySummaryDto>> = _weekly.asStateFlow()

    private val _breakdown = MutableStateFlow<UiState<Map<String, Int>>>(UiState.Idle)
    val breakdown: StateFlow<UiState<Map<String, Int>>> = _breakdown.asStateFlow()

    private val _departments = MutableStateFlow<UiState<List<DepartmentStatDto>>>(UiState.Idle)
    val departments: StateFlow<UiState<List<DepartmentStatDto>>> = _departments.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            _weekly.value = UiState.Loading
            _weekly.value = when (val r = repo.getWeeklySummary()) {
                is Resource.Success -> UiState.Success(r.data)
                is Resource.Error   -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
        viewModelScope.launch {
            _breakdown.value = UiState.Loading
            _breakdown.value = when (val r = repo.getCategoryBreakdown()) {
                is Resource.Success -> UiState.Success(r.data)
                is Resource.Error   -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
        viewModelScope.launch {
            _departments.value = UiState.Loading
            _departments.value = when (val r = repo.getDepartmentStats()) {
                is Resource.Success -> UiState.Success(r.data)
                is Resource.Error   -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }
}

class AnnouncementsViewModel(private val repo: AnnouncementRepository) : ViewModel() {

    private val _announcements = MutableStateFlow<UiState<List<AnnouncementDto>>>(UiState.Idle)
    val announcements: StateFlow<UiState<List<AnnouncementDto>>> = _announcements.asStateFlow()

    private val _createState = MutableStateFlow<UiState<AnnouncementDto>>(UiState.Idle)
    val createState: StateFlow<UiState<AnnouncementDto>> = _createState.asStateFlow()

    fun load(status: String? = null) {
        viewModelScope.launch {
            _announcements.value = UiState.Loading
            _announcements.value = when (val r = repo.getAnnouncements(status)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun createAnnouncement(title: String, message: String, targets: List<String>) {
        viewModelScope.launch {
            _createState.value = UiState.Loading
            _createState.value = when (val r = repo.createAnnouncement(CreateAnnouncementRequest(title, message, targets))) {
                is Resource.Success -> UiState.Success(r.data)
                is Resource.Error   -> UiState.Error(r.message)
                else -> UiState.Idle
            }
        }
    }
}

class NotificationsViewModel(private val repo: NotificationRepository) : ViewModel() {

    private val _notifications = MutableStateFlow<UiState<List<NotificationDto>>>(UiState.Idle)
    val notifications: StateFlow<UiState<List<NotificationDto>>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    fun load(type: String? = null) {
        viewModelScope.launch {
            _notifications.value = UiState.Loading
            _notifications.value = when (val r = repo.getNotifications(type)) {
                is Resource.Success      -> UiState.Success(r.data)
                is Resource.Error        -> UiState.Error(r.message)
                is Resource.NetworkError -> UiState.Error(r.message)
                is Resource.Unauthorized -> UiState.Unauthorized
                else -> UiState.Idle
            }
        }
    }

    fun markRead(id: String) {
        viewModelScope.launch { repo.markRead(id) }
    }

    fun markAllRead() {
        viewModelScope.launch {
            repo.markAllRead()
            load() // refresh list
        }
    }

    fun loadUnreadCount() {
        viewModelScope.launch {
            when (val r = repo.getUnreadCount()) {
                is Resource.Success -> _unreadCount.value = r.data.count
                else -> {}
            }
        }
    }
}
