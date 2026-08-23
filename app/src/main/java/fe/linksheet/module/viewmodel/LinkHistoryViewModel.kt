package fe.linksheet.module.viewmodel

import androidx.lifecycle.viewModelScope
import app.linksheet.api.SensitivePreference
import app.linksheet.api.preference.AppPreferenceRepository
import fe.composekit.preference.asFunction
import fe.linksheet.extension.android.launchIO
import fe.linksheet.module.database.entity.LinkHistory
import fe.linksheet.module.preference.app.AppPreferences
import fe.linksheet.module.raindrop.RaindropApi
import fe.linksheet.module.repository.LinkHistoryRepository
import fe.linksheet.module.viewmodel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class LinkHistoryViewModel(
    preferenceRepository: AppPreferenceRepository,
    private val linkHistoryRepository: LinkHistoryRepository,
    private val raindropApi: RaindropApi,
) : BaseViewModel(preferenceRepository) {
    enum class RaindropEvent {
        Saved,
        Removed,
        Failed,
        NotConfigured
    }

    val recordPrivateBrowsing = preferenceRepository.asViewModelState(AppPreferences.linkHistory.recordPrivateBrowsing)
    val recordLinkHistory = preferenceRepository.asViewModelState(AppPreferences.linkHistory.recordLinkHistory)
    val maxHistoryEntries = preferenceRepository.asViewModelState(AppPreferences.linkHistory.maxHistoryEntries)

    @OptIn(SensitivePreference::class)
    private val raindropApiToken = preferenceRepository.asFunction(AppPreferences.raindrop.apiToken)

    val history = linkHistoryRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    private val _raindropEvents = MutableSharedFlow<RaindropEvent>(extraBufferCapacity = 8)
    val raindropEvents: SharedFlow<RaindropEvent> = _raindropEvents.asSharedFlow()

    private val _raindropInFlight = MutableStateFlow<Set<String>>(emptySet())
    val raindropInFlight: StateFlow<Set<String>> = _raindropInFlight.asStateFlow()

    fun clearAll() = launchIO {
        linkHistoryRepository.deleteAll()
    }

    fun toggleRaindropBookmark(entry: LinkHistory) = launchIO {
        val token = raindropApiToken() ?: run {
            _raindropEvents.emit(RaindropEvent.NotConfigured)
            return@launchIO
        }

        var started = false
        _raindropInFlight.update { current ->
            if (entry.id in current) current else {
                started = true
                current + entry.id
            }
        }
        if (!started) return@launchIO

        try {
            if (entry.raindropSaved && entry.raindropId != null) {
                val result = raindropApi.deleteBookmark(token, entry.raindropId)
                if (result.isSuccess) {
                    linkHistoryRepository.markRaindropUnsaved(entry.id)
                    _raindropEvents.emit(RaindropEvent.Removed)
                } else {
                    _raindropEvents.emit(RaindropEvent.Failed)
                }
            } else {
                val result = raindropApi.createBookmark(token, entry.url)
                val raindropId = result.getOrNull()
                if (raindropId != null) {
                    linkHistoryRepository.markRaindropSaved(entry.id, raindropId.toString())
                    _raindropEvents.emit(RaindropEvent.Saved)
                } else {
                    _raindropEvents.emit(RaindropEvent.Failed)
                }
            }
        } finally {
            _raindropInFlight.update { it - entry.id }
        }
    }
}
