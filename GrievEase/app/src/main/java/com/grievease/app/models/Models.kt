package com.grievease.app.models

import java.io.Serializable

// ============================================================
// USER MODELS
// ============================================================

enum class UserRole { STUDENT, FACULTY, ADMIN }

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val profileImage: String? = null,
    val isActive: Boolean = true,
    // Student specific
    val rollNo: String? = null,
    val branch: String? = null,
    val division: String? = null,
    val semester: Int? = null,
    val academicYear: String? = null,
    // Faculty specific
    val employeeId: String? = null,
    val designation: String? = null,
    val department: String? = null,
    val subjectsAssigned: List<String>? = null,
    val joiningDate: String? = null
) : Serializable

// ============================================================
// COMPLAINT MODELS
// ============================================================

enum class ComplaintStatus {
    PENDING, IN_PROGRESS, RESOLVED
}

enum class ComplaintPriority {
    LOW, MEDIUM, HIGH
}

enum class ComplaintCategory {
    ACADEMIC, INFRASTRUCTURE, FACULTY, HOSTEL, ADMINISTRATION, GENERAL,
    // Faculty-specific categories
    HR_ISSUE, SALARY_PAYROLL, STUDENT_MISCONDUCT, OTHER
}

data class Complaint(
    val id: String,
    val title: String,
    val description: String,
    val category: ComplaintCategory,
    val subCategory: String? = null,
    val status: ComplaintStatus = ComplaintStatus.PENDING,
    val priority: ComplaintPriority = ComplaintPriority.MEDIUM,
    val studentId: String? = null,
    val studentName: String? = null,
    val studentRollNo: String? = null,
    val assignedToId: String? = null,
    val assignedToName: String? = null,
    val createdAt: String,
    val updatedAt: String,
    val attachments: List<String> = emptyList(),
    val chatUnreadCount: Int = 0,
    val adminRemarks: String? = null,
    val resolutionNotes: String? = null,
    val isEscalated: Boolean = false,
    val timeline: List<TimelineNode> = emptyList()
) : Serializable

data class TimelineNode(
    val title: String,
    val description: String,
    val date: String,
    val isCompleted: Boolean = false,
    val isCurrent: Boolean = false
) : Serializable

// ============================================================
// SUBJECT / ACADEMIC MODELS
// ============================================================

data class Subject(
    val id: String,
    val name: String,
    val code: String,
    val facultyName: String,
    val credits: Int,
    val type: SubjectType,
    val internalMarks: Int,
    val internalTotal: Int,
    val externalMarks: Int? = null,
    val externalTotal: Int,
    val attendance: Float,
    val color: String,
    val units: List<SyllabusUnit> = emptyList()
) : Serializable

enum class SubjectType {
    CORE, ELECTIVE, LAB
}

data class SyllabusUnit(
    val unitNumber: Int,
    val title: String,
    val topics: String,
    val hours: Int? = null
) : Serializable

data class SemesterData(
    val semester: Int,
    val sgpa: Float,
    val subjects: List<Subject>,
    val totalCredits: Int,
    val overallAttendance: Float
) : Serializable

// ============================================================
// NOTIFICATION MODEL
// ============================================================

enum class NotificationType {
    STATUS_UPDATE, MESSAGE, ANNOUNCEMENT, GENERAL
}

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val isRead: Boolean = false,
    val timestamp: String,
    val complaintId: String? = null
) : Serializable

// ============================================================
// CHAT MODEL
// ============================================================

enum class MessageType {
    SENT, RECEIVED, SYSTEM, DATE_SEPARATOR
}

data class ChatMessage(
    val id: String,
    val message: String,
    val senderId: String,
    val senderName: String,
    val timestamp: String,
    val type: MessageType,
    val isRead: Boolean = false,
    val attachmentUrl: String? = null
) : Serializable

// ============================================================
// ANNOUNCEMENT MODEL
// ============================================================

enum class AnnouncementTarget {
    ALL, STUDENTS, FACULTY, SPECIFIC_DEPARTMENT
}

enum class AnnouncementStatus {
    SENT, SCHEDULED, DRAFT
}

data class Announcement(
    val id: String,
    val title: String,
    val message: String,
    val targets: List<AnnouncementTarget>,
    val department: String? = null,
    val status: AnnouncementStatus,
    val sentDate: String,
    val scheduledDate: String? = null,
    val seenByCount: Int = 0
) : Serializable

// ============================================================
// FACULTY STAT MODEL (for admin assignment)
// ============================================================

data class FacultyStat(
    val user: User,
    val totalAssigned: Int,
    val totalResolved: Int,
    val avgResolutionDays: Float,
    val activeComplaints: Int
) : Serializable

// ============================================================
// DEPARTMENT MODEL
// ============================================================

data class Department(
    val id: String,
    val name: String,
    val totalComplaints: Int,
    val resolvedComplaints: Int,
    val pendingComplaints: Int
) : Serializable
