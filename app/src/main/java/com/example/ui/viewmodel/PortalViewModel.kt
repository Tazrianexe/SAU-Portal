package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Notice
import com.example.data.repository.NoticeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class PortalTab(val title: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    INFO("About SAU", Icons.Outlined.Info, Icons.Filled.Info),
    NOTICES("Notices", Icons.Outlined.Notifications, Icons.Filled.Notifications),
    BOOKMARKS("Saved", Icons.Outlined.BookmarkBorder, Icons.Filled.Bookmark),
    DIRECTORY("Directory", Icons.Outlined.Language, Icons.Filled.Language)
}

class PortalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoticeRepository

    // Search and filter states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    // Screen selection tab
    private val _currentTab = MutableStateFlow(PortalTab.INFO)
    val currentTab = _currentTab.asStateFlow()

    // Selected notice for dynamic bottom sheet or full details view Dialog
    private val _selectedNoticeForDetails = MutableStateFlow<Notice?>(null)
    val selectedNoticeForDetails = _selectedNoticeForDetails.asStateFlow()

    val allNotices: StateFlow<List<Notice>>
    val bookmarkedNotices: StateFlow<List<Notice>>
    val filteredNotices: StateFlow<List<Notice>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NoticeRepository(database.noticeDao())

        // Fetch flows
        allNotices = repository.allNotices.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        bookmarkedNotices = repository.bookmarkedNotices.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Combine filter flows
        filteredNotices = combine(allNotices, _searchQuery, _selectedCategory) { notices, query, category ->
            notices.filter { notice ->
                val matchesQuery = notice.title.contains(query, ignoreCase = true) ||
                        notice.shortDescription.contains(query, ignoreCase = true) ||
                        notice.fullBody.contains(query, ignoreCase = true)
                val matchesCategory = category == "All" || notice.category.equals(category, ignoreCase = true)
                matchesQuery && matchesCategory
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Populate database asynchronously and refresh from the portal on startup
        viewModelScope.launch {
            repository.populateInitialDataIfNeeded()
            try {
                _isRefreshing.value = true
                repository.syncLiveNotices()
            } catch (e: Exception) {
                android.util.Log.e("PortalViewModel", "Initial sync failed: ${e.message}")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun refreshLiveNotices() {
        viewModelScope.launch {
            try {
                _isRefreshing.value = true
                repository.syncLiveNotices()
            } catch (e: Exception) {
                android.util.Log.e("PortalViewModel", "Refresh sync failed: ${e.message}")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun selectTab(tab: PortalTab) {
        _currentTab.value = tab
    }

    fun showNoticeDetails(notice: Notice?) {
        _selectedNoticeForDetails.value = notice
    }

    fun toggleBookmark(notice: Notice) {
        viewModelScope.launch {
            repository.updateBookmarkState(notice.id, !notice.isBookmarked)
            // If the currently open detailed notice is bookmarked or unbookmarked, update the selectedNotice details state so UI updates
            val currentSelected = _selectedNoticeForDetails.value
            if (currentSelected != null && currentSelected.id == notice.id) {
                _selectedNoticeForDetails.value = currentSelected.copy(isBookmarked = !notice.isBookmarked)
            }
        }
    }
}
