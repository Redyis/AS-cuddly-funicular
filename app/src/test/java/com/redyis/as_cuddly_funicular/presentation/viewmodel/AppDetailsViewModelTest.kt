package com.redyis.as_cuddly_funicular.presentation.viewmodel

import com.redyis.as_cuddly_funicular.domain.model.AppItem
import com.redyis.as_cuddly_funicular.domain.repository.AppDetailsRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository: AppDetailsRepository = mockk(relaxed = true)
    private lateinit var viewModel: AppDetailsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeAppDetails(any()) } returns emptyFlow()
        viewModel = AppDetailsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testSetAppPopulatesScreenshots() {
        val app = AppItem(id = "1", iconRes = 0, name = "Vk Play", description = "", category = "")
        viewModel.setApp(app)

        val state = viewModel.state.value as AppDetailsState.Content
        assertEquals(4, state.screenshots.size)
        assertNull(state.selectedScreenshotIndex)
    }

    @Test
    fun testOpenAndCloseScreenshot() {
        val app = AppItem(id = "1", iconRes = 0, name = "Vk Play", description = "", category = "")
        viewModel.setApp(app)

        viewModel.openScreenshot(2)
        var state = viewModel.state.value as AppDetailsState.Content
        assertEquals(2, state.selectedScreenshotIndex)

        viewModel.closeScreenshot()
        state = viewModel.state.value as AppDetailsState.Content
        assertNull(state.selectedScreenshotIndex)
    }

    @Test
    fun testNextAndPreviousScreenshotNavigation() {
        val app = AppItem(id = "1", iconRes = 0, name = "Vk Play", description = "", category = "")
        viewModel.setApp(app)

        viewModel.openScreenshot(0)
        var state = viewModel.state.value as AppDetailsState.Content
        assertEquals(0, state.selectedScreenshotIndex)

        // Previous at index 0 should remain at index 0
        viewModel.previousScreenshot()
        state = viewModel.state.value as AppDetailsState.Content
        assertEquals(0, state.selectedScreenshotIndex)

        // Next moves to index 1
        viewModel.nextScreenshot()
        state = viewModel.state.value as AppDetailsState.Content
        assertEquals(1, state.selectedScreenshotIndex)

        // Move to last index (3)
        viewModel.openScreenshot(3)
        viewModel.nextScreenshot() // Should stay at 3
        state = viewModel.state.value as AppDetailsState.Content
        assertEquals(3, state.selectedScreenshotIndex)

        viewModel.previousScreenshot() // Moves to 2
        state = viewModel.state.value as AppDetailsState.Content
        assertEquals(2, state.selectedScreenshotIndex)
    }

    @Test
    fun testEmptyScreenshotsForApp3() {
        val app = AppItem(id = "3", iconRes = 0, name = "App 3", description = "", category = "")
        viewModel.setApp(app)

        val state = viewModel.state.value as AppDetailsState.Content
        assertEquals(0, state.screenshots.size)
    }
}
