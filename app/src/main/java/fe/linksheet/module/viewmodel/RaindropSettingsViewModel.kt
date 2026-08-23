package fe.linksheet.module.viewmodel

import app.linksheet.api.SensitivePreference
import app.linksheet.api.preference.AppPreferenceRepository
import fe.composekit.preference.asFunction
import fe.linksheet.extension.android.launchIO
import fe.linksheet.module.preference.app.AppPreferences
import fe.linksheet.module.raindrop.RaindropApi
import fe.linksheet.module.viewmodel.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RaindropSettingsViewModel(
    preferenceRepository: AppPreferenceRepository,
    private val raindropApi: RaindropApi,
) : BaseViewModel(preferenceRepository) {

    sealed interface VerificationState {
        data object Idle : VerificationState
        data object Verifying : VerificationState
        data class Verified(val accountName: String) : VerificationState
        data object Failed : VerificationState
    }

    @OptIn(SensitivePreference::class)
    val apiToken = preferenceRepository.asViewModelState(AppPreferences.raindrop.apiToken)

    @OptIn(SensitivePreference::class)
    private val currentApiToken = preferenceRepository.asFunction(AppPreferences.raindrop.apiToken)

    private val _verificationState = MutableStateFlow<VerificationState>(VerificationState.Idle)
    val verificationState: StateFlow<VerificationState> = _verificationState.asStateFlow()

    fun setApiToken(token: String?) = launchIO {
        apiToken(token?.trim()?.takeUnless { it.isNullOrEmpty() })
        _verificationState.value = VerificationState.Idle
    }

    fun verifyConnection() = launchIO {
        val token = currentApiToken() ?: return@launchIO
        _verificationState.value = VerificationState.Verifying

        val result = raindropApi.verifyToken(token)
        _verificationState.value = result.fold(
            onSuccess = { VerificationState.Verified(it) },
            onFailure = { VerificationState.Failed }
        )
    }
}
