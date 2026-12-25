package com.redyis.as_cuddly_funicular.domain.usecase

import com.redyis.as_cuddly_funicular.domain.model.AppItem
import com.redyis.as_cuddly_funicular.domain.repository.AppRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAppsUseCase(private val repository: AppRepository) {
    suspend fun execute(): List<AppItem> {
        return repository.getApps()
    }
}

class GetAppsUseCaseTest {

    private val repository: AppRepository = mockk()
    private val useCase = GetAppsUseCase(repository)


    @Test
    fun testExecuteReturnsEmptyListWhenRepositoryIsEmpty(): Unit = runBlocking {
        coEvery { repository.getApps() } returns emptyList()

        val result = useCase.execute()

        assertEquals(0, result.size)
    }


    @Test
    fun testExecuteReturnsAppsListFromRepository(): Unit = runBlocking {
        val appList = listOf(
            AppItem(
                id = "1",
                iconRes = 0,
                name = "VK",
                description = "Social network",
                category = "Social",
                iconUrl = ""
            ),
            AppItem(
                id = "2",
                iconRes = 0,
                name = "VK Music",
                description = "Music player",
                category = "Audio",
                iconUrl = ""
            )
        )
        coEvery { repository.getApps() } returns appList

        val result = useCase.execute()

        assertEquals(2, result.size)
        assertEquals("VK", result.first().name)
    }


    @Test
    fun testExecuteCallsRepositoryGetAppsOnce(): Unit = runBlocking {
        coEvery { repository.getApps() } returns emptyList()

        useCase.execute()

        coVerify(exactly = 1) { repository.getApps() }
    }


    @Test(expected = Exception::class)
    fun testExecuteThrowsExceptionWhenRepositoryFails(): Unit = runBlocking {
        coEvery { repository.getApps() } throws Exception("Data Error")

        useCase.execute()
    }


    @Test
    fun testExecuteReturnsCorrectFirstItemCategory(): Unit = runBlocking {
        val appList = listOf(
            AppItem(
                id = "1",
                iconRes = 0,
                name = "App",
                description = "Desc",
                category = "Tools",
                iconUrl = ""
            )
        )
        coEvery { repository.getApps() } returns appList

        val result = useCase.execute()

        assertEquals("Tools", result.first().category)
    }
}