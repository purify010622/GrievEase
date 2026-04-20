package com.grievease.app.network

import com.google.gson.annotations.SerializedName

// =====================================================================
// GENERIC API RESPONSE WRAPPER
// =====================================================================

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("errors") val errors: List<String>? = null
)

data class PaginatedData<T>(
    @SerializedName("items") val items: List<T>,
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("totalPages") val totalPages: Int
)

// =====================================================================
// AUTH REQUEST / RESPONSE DTOs
// =====================================================================

data class LoginRequest(
    @SerializedName("universityId") val universityId: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String
)

data class OtpVerifyRequest(
    @SerializedName("universityId") val universityId: String,
    @SerializedName("otp") val otp: String
)

data class ResendOtpRequest(
    @SerializedName("universityId") val universityId: String
)

data class ChangePasswordRequest(
    @SerializedName("currentPassword") val currentPassword: String,
    @SerializedName("newPassword") val newPassword: String
)

data class FcmTokenRequest(
    @SerializedName("fcmToken") val fcmToken: String,
    @SerializedName("platform") val platform: String = "android"
)

data class LoginResponseDto(
    @SerializedName("universityId") val universityId: String,
    @SerializedName("maskedEmail") val maskedEmail: String,
    @SerializedName("devOtp") val devOtp: String? = null
)

data class AuthData(
    @SerializedName("user") val user: UserDto,
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class TokenData(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class MessageData(
    @SerializedName("message") val message: String
)

data class CountData(
    @SerializedName("count") val count: Int
)

// =====================================================================
// USER DTOs
// =====================================================================

data class UserDto(
    @SerializedName("_id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("role") val role: String,         // "student" | "faculty" | "admin"
    @SerializedName("profilePhoto") val profilePhoto: String? = null,
    @SerializedName("isActive") val isActive: Boolean = true,
    // Student-specific
    @SerializedName("rollNo") val rollNo: String? = null,
    @SerializedName("branch") val branch: String? = null,
    @SerializedName("division") val division: String? = null,
    @SerializedName("semester") val semester: Int? = null,
    @SerializedName("academicYear") val academicYear: String? = null,
    // Faculty-specific
    @SerializedName("employeeId") val employeeId: String? = null,
    @SerializedName("designation") val designation: String? = null,
    @SerializedName("department") val department: String? = null,
    @SerializedName("joiningDate") val joiningDate: String? = null
)

data class UpdateProfileRequest(
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("email") val email: String? = null
)

data class PhotoData(
    @SerializedName("profilePhoto") val profilePhoto: String
)

data class FacultyStatDto(
    @SerializedName("faculty") val faculty: UserDto,
    @SerializedName("totalAssigned") val totalAssigned: Int,
    @SerializedName("totalResolved") val totalResolved: Int,
    @SerializedName("avgResolutionDays") val avgResolutionDays: Float,
    @SerializedName("activeComplaints") val activeComplaints: Int
)

// =====================================================================
// COMPLAINT DTOs
// =====================================================================

data class ComplaintDto(
    @SerializedName("_id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("subCategory") val subCategory: String? = null,
    @SerializedName("status") val status: String,      // "pending" | "in_progress" | "resolved"
    @SerializedName("priority") val priority: String,  // "low" | "medium" | "high"
    @SerializedName("student") val student: UserDto? = null,
    @SerializedName("assignedTo") val assignedTo: UserDto? = null,
    @SerializedName("attachments") val attachments: List<String> = emptyList(),
    @SerializedName("chatUnreadCount") val chatUnreadCount: Int = 0,
    @SerializedName("adminRemarks") val adminRemarks: String? = null,
    @SerializedName("resolutionNotes") val resolutionNotes: String? = null,
    @SerializedName("isEscalated") val isEscalated: Boolean = false,
    @SerializedName("timeline") val timeline: List<TimelineNodeDto> = emptyList(),
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class TimelineNodeDto(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("date") val date: String,
    @SerializedName("isCompleted") val isCompleted: Boolean = false,
    @SerializedName("isCurrent") val isCurrent: Boolean = false
)

data class CreateComplaintRequest(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("subCategory") val subCategory: String? = null,
    @SerializedName("priority") val priority: String,
    @SerializedName("relatedSubjectId") val relatedSubjectId: String? = null
)

data class UpdateStatusRequest(
    @SerializedName("status") val status: String,
    @SerializedName("resolutionNotes") val resolutionNotes: String? = null,
    @SerializedName("internalRemarks") val internalRemarks: String? = null
)

data class AssignComplaintRequest(
    @SerializedName("facultyId") val facultyId: String,
    @SerializedName("adminNote") val adminNote: String? = null
)

data class AdminRemarksRequest(
    @SerializedName("adminRemarks") val adminRemarks: String
)

data class AttachmentData(
    @SerializedName("attachments") val attachments: List<String>
)

// =====================================================================
// CHAT DTOs
// =====================================================================

data class ChatMessageDto(
    @SerializedName("_id") val id: String,
    @SerializedName("complaintId") val complaintId: String,
    @SerializedName("sender") val sender: UserDto,
    @SerializedName("message") val message: String,
    @SerializedName("type") val type: String,         // "text" | "image" | "system"
    @SerializedName("attachmentUrl") val attachmentUrl: String? = null,
    @SerializedName("isRead") val isRead: Boolean = false,
    @SerializedName("createdAt") val createdAt: String
)

data class SendMessageRequest(
    @SerializedName("message") val message: String,
    @SerializedName("type") val type: String = "text"
)

// =====================================================================
// REPORT DTOs
// =====================================================================

data class DashboardStatsDto(
    @SerializedName("total") val total: Int,
    @SerializedName("pending") val pending: Int,
    @SerializedName("inProgress") val inProgress: Int,
    @SerializedName("resolved") val resolved: Int,
    @SerializedName("overdue") val overdue: Int,
    @SerializedName("totalToday") val totalToday: Int,
    @SerializedName("resolutionRate") val resolutionRate: Float
)

data class DepartmentStatDto(
    @SerializedName("_id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("totalComplaints") val totalComplaints: Int,
    @SerializedName("resolvedComplaints") val resolvedComplaints: Int,
    @SerializedName("pendingComplaints") val pendingComplaints: Int
)

data class WeeklySummaryDto(
    @SerializedName("newThisWeek") val newThisWeek: Int,
    @SerializedName("resolvedThisWeek") val resolvedThisWeek: Int,
    @SerializedName("avgResolutionHours") val avgResolutionHours: Float
)

data class MonthlyTrendDto(
    @SerializedName("month") val month: String,
    @SerializedName("received") val received: Int,
    @SerializedName("resolved") val resolved: Int
)

data class FacultyPerformanceDto(
    @SerializedName("faculty") val faculty: UserDto,
    @SerializedName("assigned") val assigned: Int,
    @SerializedName("resolved") val resolved: Int,
    @SerializedName("avgDays") val avgDays: Float
)

// =====================================================================
// ANNOUNCEMENT DTOs
// =====================================================================

data class AnnouncementDto(
    @SerializedName("_id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("targets") val targets: List<String>,
    @SerializedName("department") val department: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("sentDate") val sentDate: String,
    @SerializedName("scheduledDate") val scheduledDate: String? = null,
    @SerializedName("seenByCount") val seenByCount: Int = 0,
    @SerializedName("createdBy") val createdBy: UserDto? = null
)

data class CreateAnnouncementRequest(
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("targets") val targets: List<String>,
    @SerializedName("department") val department: String? = null,
    @SerializedName("scheduledDate") val scheduledDate: String? = null
)

// =====================================================================
// SYLLABUS DTOs
// =====================================================================

data class SubjectDto(
    @SerializedName("_id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String,
    @SerializedName("faculty") val faculty: UserDto? = null,
    @SerializedName("credits") val credits: Int,
    @SerializedName("type") val type: String,         // "core" | "elective" | "lab"
    @SerializedName("semester") val semester: Int,
    @SerializedName("branch") val branch: String,
    @SerializedName("internalMarks") val internalMarks: Int? = null,
    @SerializedName("internalTotal") val internalTotal: Int,
    @SerializedName("externalTotal") val externalTotal: Int,
    @SerializedName("attendance") val attendance: Float? = null,
    @SerializedName("color") val color: String = "#5B4FE8",
    @SerializedName("units") val units: List<UnitDto> = emptyList()
)

data class UnitDto(
    @SerializedName("unitNumber") val unitNumber: Int,
    @SerializedName("title") val title: String,
    @SerializedName("topics") val topics: String,
    @SerializedName("hours") val hours: Int? = null
)

// =====================================================================
// NOTIFICATION DTOs
// =====================================================================

data class NotificationDto(
    @SerializedName("_id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
    @SerializedName("type") val type: String,         // "status_update" | "message" | "announcement"
    @SerializedName("isRead") val isRead: Boolean = false,
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("complaintId") val complaintId: String? = null
)

// =====================================================================
// ACADEMIC / PROGRESS DTOs
// =====================================================================

data class StudentProgressDto(
    @SerializedName("currentSemester") val currentSemester: Int,
    @SerializedName("currentSgpa") val currentSgpa: Float?,    // null when semester in-progress
    @SerializedName("overallCgpa") val overallCgpa: Float,
    @SerializedName("overallAttendance") val overallAttendance: Float,
    @SerializedName("subjects") val subjects: List<SubjectDto>
)

data class SemesterDataDto(
    @SerializedName("semester") val semester: Int,
    @SerializedName("sgpa") val sgpa: Float?,    // null if in progress
    @SerializedName("cgpa") val cgpa: Float?,    // null if in progress
    @SerializedName("examYear") val examYear: String? = null,
    @SerializedName("division") val division: String? = null,
    @SerializedName("totalCredits") val totalCredits: Int,
    @SerializedName("overallAttendance") val overallAttendance: Float
)
