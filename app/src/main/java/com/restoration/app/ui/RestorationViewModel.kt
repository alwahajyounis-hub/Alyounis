package com.restoration.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.restoration.app.data.local.ProjectEntity
import com.restoration.app.data.local.RestorationDatabase
import com.restoration.app.data.local.UserEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RestorationViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = RestorationDatabase.getDatabase(application).restorationDao()
    private val currentUserId = 1L

    val userProfile: StateFlow<UserEntity?> = dao.observeUserProfile(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isDarkMode: StateFlow<Boolean> = userProfile
        .map { it?.isDarkMode ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val projects: StateFlow<List<ProjectEntity>> = dao.observeAllProjects(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var recentlyDeletedProject: ProjectEntity? = null

    init {
        seedInitialDataIfNeeded()
    }

    private fun seedInitialDataIfNeeded() {
        viewModelScope.launch {
            val insertedUserId = dao.insertUser(
                UserEntity(
                    userId = currentUserId,
                    fullName = "م. يونس - اليونس للإكساء",
                    phone = "+963 9XX XXX XXX",
                    city = "حماة - سوريا",
                    isDarkMode = false
                )
            )
            // إضافة المشاريع التجريبية فقط في أول تشغيل للتطبيق
            if (insertedUserId != -1L && dao.getProjectsCount() == 0) {
                dao.insertProject(
                    ProjectEntity(
                        userId = currentUserId,
                        title = "إكساء شقة سكنية - حي الشريعة",
                        serviceType = "إكساء",
                        finishingTier = "وسط",
                        areaSqm = 120.0,
                        status = "قيد التنفيذ",
                        estimatedBudget = 20400.0
                    )
                )
                dao.insertProject(
                    ProjectEntity(
                        userId = currentUserId,
                        title = "ترميم وتحديث منزل - حي الحميدية",
                        serviceType = "ترميم منازل",
                        finishingTier = "ديلوكس",
                        areaSqm = 150.0,
                        status = "قيد التنفيذ",
                        estimatedBudget = 44500.0
                    )
                )
                dao.insertProject(
                    ProjectEntity(
                        userId = currentUserId,
                        title = "إكساء شقة مغترب - طريق حلب",
                        serviceType = "إكساء",
                        finishingTier = "اقتصادي",
                        areaSqm = 85.0,
                        status = "مكتمل",
                        estimatedBudget = 9200.0
                    )
                )
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            dao.updateDarkModePreference(currentUserId, enabled)
        }
    }

    fun updateProfile(fullName: String, phone: String, city: String) {
        viewModelScope.launch {
            dao.updateUserProfile(
                userId = currentUserId,
                fullName = fullName.trim(),
                phone = phone.trim(),
                city = city.trim()
            )
        }
    }

    // CREATE
    fun addProject(
        title: String,
        serviceType: String,
        finishingTier: String,
        areaSqm: Double,
        estimatedBudget: Double,
        status: String = "قيد التنفيذ"
    ) {
        viewModelScope.launch {
            dao.insertProject(
                ProjectEntity(
                    userId = currentUserId,
                    title = title.trim(),
                    serviceType = serviceType,
                    finishingTier = finishingTier,
                    areaSqm = areaSqm,
                    status = status,
                    estimatedBudget = estimatedBudget
                )
            )
        }
    }

    // UPDATE
    fun updateProject(updated: ProjectEntity) {
        viewModelScope.launch {
            dao.updateProject(updated.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    // DELETE + UNDO
    fun deleteProject(project: ProjectEntity) {
        recentlyDeletedProject = project
        viewModelScope.launch {
            dao.deleteProject(project)
        }
    }

    fun undoDelete() {
        val projectToRestore = recentlyDeletedProject ?: return
        recentlyDeletedProject = null
        viewModelScope.launch {
            dao.insertProject(projectToRestore)
        }
    }
}
