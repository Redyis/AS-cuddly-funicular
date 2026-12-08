package com.redyis.as_cuddly_funicular.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.redyis.as_cuddly_funicular.domain.model.AppItem
import com.redyis.as_cuddly_funicular.domain.repository.AppDetailsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface InstallState {
    data object NotInstalled : InstallState
    data class Installing(val progress: Int) : InstallState
    data object Installed : InstallState
}

sealed interface AppDetailsState {
    data object Loading : AppDetailsState
    data object Error : AppDetailsState
    data class Content(
        val app: AppItem,
        val installState: InstallState = InstallState.NotInstalled,
        val isInWishlist: Boolean = false
    ) : AppDetailsState
}

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val appDetailsRepository: AppDetailsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private var installJob: Job? = null
    private var appId: String = ""

    fun setApp(app: AppItem) {
        appId = app.id
        _state.value = AppDetailsState.Content(app = app)
        observeAppDetails()
    }

    private fun observeAppDetails() {
        if (appId.isEmpty()) return
        viewModelScope.launch {
            appDetailsRepository.observeAppDetails(appId)
                .catch { _state.value = AppDetailsState.Error }
                .collect { appDetails ->
                    _state.update { currentState ->
                        if (currentState is AppDetailsState.Content) {
                            currentState.copy(
                                isInWishlist = appDetails.isInWishlist
                            )
                        } else currentState
                    }
                }
        }
    }

    fun toggleWishlist() {
        if (appId.isEmpty()) return
        viewModelScope.launch {
            appDetailsRepository.toggleWishlist(appId)
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            installJob = null
            _state.update { state ->
                if (state is AppDetailsState.Content) {
                    state.copy(installState = InstallState.NotInstalled)
                } else state
            }
        } else if (current.installState is InstallState.NotInstalled) {
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private suspend fun emulateInstall() {
        updateInstallState(InstallState.Installing(progress = 0))

        for (progress in 5..100 step 5) {
            delay(150)
            updateInstallState(InstallState.Installing(progress = progress))
        }

        updateInstallState(InstallState.Installed)
        installJob = null
    }

    private fun updateInstallState(newInstallState: InstallState) {
        _state.update { state ->
            if (state is AppDetailsState.Content) {
                state.copy(installState = newInstallState)
            } else state
        }
    }
}