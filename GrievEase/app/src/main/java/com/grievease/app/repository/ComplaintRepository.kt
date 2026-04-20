package com.grievease.app.repository

import com.grievease.app.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

/**
 * STEP 2 — ComplaintRepository
 */
class ComplaintRepository(private val api: ApiService) : BaseRepository() {

    suspend fun getComplaints(
        status: String? = null,
        category: String? = null,
        priority: String? = null,
        page: Int = 1
    ): Resource<PaginatedData<ComplaintDto>> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.getComplaints(status, category, priority, page) }
        }

    suspend fun getComplaintById(id: String): Resource<ComplaintDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.getComplaintById(id) }
        }

    suspend fun createComplaint(request: CreateComplaintRequest): Resource<ComplaintDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.createComplaint(request) }
        }

    suspend fun updateStatus(id: String, request: UpdateStatusRequest): Resource<ComplaintDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.updateComplaintStatus(id, request) }
        }

    suspend fun assignComplaint(id: String, request: AssignComplaintRequest): Resource<ComplaintDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.assignComplaint(id, request) }
        }

    suspend fun addAdminRemarks(id: String, remarks: String): Resource<ComplaintDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.addAdminRemarks(id, AdminRemarksRequest(remarks)) }
        }

    suspend fun escalate(id: String): Resource<ComplaintDto> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.escalateComplaint(id) }
        }

    suspend fun deleteComplaint(id: String): Resource<MessageData> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.deleteComplaint(id) }
        }

    suspend fun uploadAttachments(id: String, parts: List<MultipartBody.Part>): Resource<AttachmentData> =
        withContext(Dispatchers.IO) {
            safeApiCall { api.uploadAttachments(id, parts) }
        }

    suspend fun getUnassigned(): Resource<List<ComplaintDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getUnassignedComplaints() } }

    suspend fun getOverdue(): Resource<List<ComplaintDto>> =
        withContext(Dispatchers.IO) { safeApiCall { api.getOverdueComplaints() } }
}
