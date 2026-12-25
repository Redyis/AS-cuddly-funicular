package com.redyis.as_cuddly_funicular.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.redyis.as_cuddly_funicular.R
import com.redyis.as_cuddly_funicular.domain.model.AppItem
import com.redyis.as_cuddly_funicular.domain.model.ScreenshotItem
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
        val isInWishlist: Boolean = false,
        val screenshots: List<ScreenshotItem> = emptyList(),
        val selectedScreenshotIndex: Int? = null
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
        val screenshots = getScreenshotsForApp(app.id)
        _state.value = AppDetailsState.Content(
            app = app,
            screenshots = screenshots,
            selectedScreenshotIndex = null
        )
        observeAppDetails()
    }

    private fun getScreenshotsForApp(id: String): List<ScreenshotItem> {
        return when (id) {
            "1", "" -> listOf(
                ScreenshotItem.Resource(R.drawable.vk_play),
                ScreenshotItem.Resource(R.drawable.vk_dzen),
                ScreenshotItem.Resource(R.drawable.vk_marusya),
                ScreenshotItem.Resource(R.drawable.vk_sferum)
            )
            "2" -> listOf(
                ScreenshotItem.Resource(R.drawable.vk_music)
            )
            "3" -> emptyList()
            "4" -> listOf(
                ScreenshotItem.Invalid
            )
            else -> listOf(
                ScreenshotItem.Resource(R.drawable.vk_play),
                ScreenshotItem.Resource(R.drawable.vk_video),
                ScreenshotItem.Resource(R.drawable.vk_mail)
            )
        }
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

    fun openScreenshot(index: Int) {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content && index in currentState.screenshots.indices) {
                currentState.copy(selectedScreenshotIndex = index)
            } else currentState
        }
    }

    fun closeScreenshot() {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                currentState.copy(selectedScreenshotIndex = null)
            } else currentState
        }
    }

    fun nextScreenshot() {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                val currentIndex = currentState.selectedScreenshotIndex ?: return@update currentState
                if (currentIndex < currentState.screenshots.size - 1) {
                    currentState.copy(selectedScreenshotIndex = currentIndex + 1)
                } else currentState
            } else currentState
        }
    }

    fun previousScreenshot() {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                val currentIndex = currentState.selectedScreenshotIndex ?: return@update currentState
                if (currentIndex > 0) {
                    currentState.copy(selectedScreenshotIndex = currentIndex - 1)
                } else currentState
            } else currentState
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
