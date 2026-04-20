package com.grievease.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.grievease.app.network.ApiService
import com.grievease.app.data.TokenManager
import com.grievease.app.repository.*

/**
 * STEP 3 — ViewModelFactory
 * Manual DI: creates repositories and injects them into ViewModels.
 * In a larger project this would be replaced by Hilt @HiltViewModel.
 */
class ViewModelFactory(
    private val api: ApiService,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(AuthRepository(api, tokenManager)) as T

            modelClass.isAssignableFrom(StudentDashboardViewModel::class.java) ->
                StudentDashboardViewModel(
                    ComplaintRepository(api),
                    ProgressRepository(api)
                ) as T

            modelClass.isAssignableFrom(ComplaintsViewModel::class.java) ->
                ComplaintsViewModel(ComplaintRepository(api)) as T

            modelClass.isAssignableFrom(RaiseComplaintViewModel::class.java) ->
                RaiseComplaintViewModel(ComplaintRepository(api)) as T

            modelClass.isAssignableFrom(ComplaintDetailViewModel::class.java) ->
                ComplaintDetailViewModel(ComplaintRepository(api)) as T

            modelClass.isAssignableFrom(ChatViewModel::class.java) ->
                ChatViewModel(ChatRepository(api)) as T

            modelClass.isAssignableFrom(SyllabusViewModel::class.java) ->
                SyllabusViewModel(SyllabusRepository(api)) as T

            modelClass.isAssignableFrom(ProgressReportViewModel::class.java) ->
                ProgressReportViewModel(ProgressRepository(api)) as T

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(UserRepository(api)) as T

            modelClass.isAssignableFrom(AdminDashboardViewModel::class.java) ->
                AdminDashboardViewModel(ReportsRepository(api)) as T

            modelClass.isAssignableFrom(AdminComplaintsViewModel::class.java) ->
                AdminComplaintsViewModel(ComplaintRepository(api)) as T

            modelClass.isAssignableFrom(UserManagementViewModel::class.java) ->
                UserManagementViewModel(UserRepository(api)) as T

            modelClass.isAssignableFrom(ReportsViewModel::class.java) ->
                ReportsViewModel(ReportsRepository(api)) as T

            modelClass.isAssignableFrom(AnnouncementsViewModel::class.java) ->
                AnnouncementsViewModel(AnnouncementRepository(api)) as T

            modelClass.isAssignableFrom(NotificationsViewModel::class.java) ->
                NotificationsViewModel(NotificationRepository(api)) as T

            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
