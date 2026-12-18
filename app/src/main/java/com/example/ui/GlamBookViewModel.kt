package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LookEntity
import com.example.data.model.LookCategory
import com.example.data.preferences.StudioSettings
import com.example.data.repository.LookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface FilterSelection {
    data object All : FilterSelection
    data object Favorites : FilterSelection
    data class Category(val category: LookCategory) : FilterSelection
}

sealed interface UiFeedback {
    data class SyncImported(val count: Int) : UiFeedback
    data object SyncUpToDate : UiFeedback
    data object LookCaptured : UiFeedback
    data class PhotosImported(val count: Int) : UiFeedback
    data object LookUpdated : UiFeedback
}

data class PortfolioUiState(
    val allLooks: List<LookEntity> = emptyList(),
    val filteredLooks: List<LookEntity> = emptyList(),
    val filter: FilterSelection = FilterSelection.All,
    val searchQuery: String = "",
    val settings: StudioSettings = StudioSettings(),
    val isSyncing: Boolean = false,
) {
    val totalCount: Int get() = allLooks.size
    val bridalCount: Int get() = allLooks.count { it.categoryKey == LookCategory.BRIDAL.storageKey }
    val favoritesCount: Int get() = allLooks.count { it.isFavorite }
}

class GlamBookViewModel(
    private val repository: LookRepository,
) : ViewModel() {

    private val filterFlow = MutableStateFlow<FilterSelection>(FilterSelection.All)
    private val searchQueryFlow = MutableStateFlow("")
    private val isSyncingFlow = MutableStateFlow(false)

    private val _feedback = MutableSharedFlow<UiFeedback>(extraBufferCapacity = 4)
    val feedback: SharedFlow<UiFeedback> = _feedback.asSharedFlow()

    val uiState: StateFlow<PortfolioUiState> = combine(
        repository.allLooks,
        filterFlow,
        searchQueryFlow,
        repository.studioSettings,
        isSyncingFlow,
    ) { looks, filter, query, settings, syncing ->
        val filtered = filterLooks(looks, filter, query)
        PortfolioUiState(
            allLooks = looks,
            filteredLooks = filtered,
            filter = filter,
            searchQuery = query,
            settings = settings,
            isSyncing = syncing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PortfolioUiState(),
    )

    fun observeLook(id: Long): Flow<LookEntity?> = repository.observeLook(id)

    fun selectFilter(selection: FilterSelection) {
        filterFlow.value = selection
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun createCameraTarget(): Pair<Uri, File> = repository.createCameraTarget()

    fun getShareableUri(localFilePath: String): Uri? =
        repository.getShareableUri(localFilePath)

    fun onPhotoCaptured(
        tempFile: File,
        category: LookCategory,
        localizedCategoryTitle: String,
    ) {
        viewModelScope.launch {
            val insertedId = repository.saveCapturedLook(
                tempFile = tempFile,
                categoryKey = category.storageKey,
                defaultTitlePrefix = localizedCategoryTitle,
            )
            if (insertedId != null) {
                _feedback.tryEmit(UiFeedback.LookCaptured)
            }
        }
    }

    fun onPhotosImported(
        uris: List<Uri>,
        category: LookCategory,
        localizedCategoryTitle: String,
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val count = repository.importGalleryUris(
                uris = uris,
                categoryKey = category.storageKey,
                defaultTitlePrefix = localizedCategoryTitle,
            )
            if (count > 0) {
                _feedback.tryEmit(UiFeedback.PhotosImported(count))
            }
        }
    }

    fun onFolderLinked(treeUri: Uri) {
        viewModelScope.launch {
            isSyncingFlow.value = true
            try {
                val result = repository.linkAndSyncFolder(treeUri)
                if (result.importedCount > 0) {
                    _feedback.tryEmit(UiFeedback.SyncImported(result.importedCount))
                } else {
                    _feedback.tryEmit(UiFeedback.SyncUpToDate)
                }
            } finally {
                isSyncingFlow.value = false
            }
        }
    }

    fun syncOnResume() {
        viewModelScope.launch {
            val settings = repository.studioSettings.first()
            if (!settings.autoSyncOnOpen || settings.linkedFolderUri.isNullOrBlank()) return@launch
            if (isSyncingFlow.value) return@launch

            isSyncingFlow.value = true
            try {
                val result = repository.syncLinkedFolderIfConfigured()
                if (result.importedCount > 0) {
                    _feedback.tryEmit(UiFeedback.SyncImported(result.importedCount))
                }
            } finally {
                isSyncingFlow.value = false
            }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            if (isSyncingFlow.value) return@launch
            isSyncingFlow.value = true
            try {
                val result = repository.syncLinkedFolderIfConfigured()
                if (result.importedCount > 0) {
                    _feedback.tryEmit(UiFeedback.SyncImported(result.importedCount))
                } else if (result.folderAccessible) {
                    _feedback.tryEmit(UiFeedback.SyncUpToDate)
                }
            } finally {
                isSyncingFlow.value = false
            }
        }
    }

    fun unlinkFolder() {
        viewModelScope.launch { repository.unlinkFolder() }
    }

    fun toggleFavorite(look: LookEntity) {
        viewModelScope.launch { repository.setFavorite(look.id, !look.isFavorite) }
    }

    fun toggleClientLiked(look: LookEntity) {
        viewModelScope.launch { repository.setClientLiked(look.id, !look.isClientLiked) }
    }

    fun updateLook(look: LookEntity) {
        viewModelScope.launch {
            repository.updateLook(look)
            _feedback.tryEmit(UiFeedback.LookUpdated)
        }
    }

    fun deleteLook(look: LookEntity) {
        viewModelScope.launch { repository.deleteLook(look) }
    }

    fun setStudioName(name: String) {
        viewModelScope.launch { repository.setStudioName(name) }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch { repository.setLanguageCode(code) }
    }

    fun setAutoSyncOnOpen(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoSyncOnOpen(enabled) }
    }

    fun setDefaultCategory(category: LookCategory) {
        viewModelScope.launch { repository.setDefaultCategory(category.storageKey) }
    }

    fun setRequireShowcasePin(required: Boolean) {
        viewModelScope.launch { repository.setRequireShowcasePin(required) }
    }

    fun setShowcasePin(pin: String) {
        viewModelScope.launch { repository.setShowcasePin(pin) }
    }

    private fun filterLooks(
        looks: List<LookEntity>,
        filter: FilterSelection,
        query: String,
    ): List<LookEntity> {
        val trimmed = query.trim().lowercase()
        return looks.filter { look ->
            val matchesFilter = when (filter) {
                FilterSelection.All -> true
                FilterSelection.Favorites -> look.isFavorite
                is FilterSelection.Category -> look.categoryKey == filter.category.storageKey
            }
            val matchesQuery = trimmed.isEmpty() ||
                look.title.lowercase().contains(trimmed) ||
                look.notes.lowercase().contains(trimmed)
            matchesFilter && matchesQuery
        }
    }

    companion object {
        fun provideFactory(repository: LookRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GlamBookViewModel(repository) as T
                }
            }
    }
}
