package fe.linksheet.module.viewmodel

import androidx.lifecycle.viewModelScope
import app.linksheet.api.preference.AppPreferenceRepository
import fe.linksheet.extension.android.launchIO
import fe.linksheet.module.preference.app.AppPreferences
import fe.linksheet.module.repository.LinkHistoryRepository
import fe.linksheet.module.viewmodel.base.BaseViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class LinkHistoryViewModel(
    preferenceRepository: AppPreferenceRepository,
    private val linkHistoryRepository: LinkHistoryRepository,
) : BaseViewModel(preferenceRepository) {
    val recordPrivateBrowsing = preferenceRepository.asViewModelState(AppPreferences.linkHistory.recordPrivateBrowsing)
    val recordLinkHistory = preferenceRepository.asViewModelState(AppPreferences.linkHistory.recordLinkHistory)
    val maxHistoryEntries = preferenceRepository.asViewModelState(AppPreferences.linkHistory.maxHistoryEntries)

    val history = linkHistoryRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun clearAll() = launchIO {
        linkHistoryRepository.deleteAll()
    }

    fun deleteById(id: String) = launchIO {
        linkHistoryRepository.deleteById(id)
    }
}
