package com.redyis.as_cuddly_funicular.data.repository

import com.redyis.as_cuddly_funicular.data.api.CatalogApi
import com.redyis.as_cuddly_funicular.data.dto.AppDto
import com.redyis.as_cuddly_funicular.data.mapper.AppMapper
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AppRepositoryTest {

    private val catalogApi: CatalogApi = mockk()
    private val appMapper = AppMapper()
    private val repository = AppRepositoryImpl(catalogApi, appMapper)


    @Test
    fun testGetAppsReturnsEmptyListWhenApiIsEmpty(): Unit = runBlocking {
        coEvery { catalogApi.getCatalog() } returns emptyList()

        val result = repository.getApps()

        assertEquals(0, result.size)
    }


    @Test
    fun testGetAppsReturnsMappedListWhenApiHasData(): Unit = runBlocking {
        val mockDto = AppDto(
            id = "1",
            name = "Test App",
            description = "Description",
            category = "Tools",
            iconUrl = ""
        )

        coEvery { catalogApi.getCatalog() } returns listOf(mockDto)

        val result = repository.getApps()

        assertEquals(1, result.size)
        assertEquals("Test App", result.first().name)
    }


    @Test(expected = Exception::class)
    fun testGetAppsThrowsExceptionWhenApiFails(): Unit = runBlocking {
        coEvery { catalogApi.getCatalog() } throws Exception("Network Error")

        repository.getApps()
    }


    @Test
    fun testLoadRatingsSequentiallyReturnsRatingsMap(): Unit = runBlocking {
        coEvery { catalogApi.getRating(any()) } returns 4.5f

        val result = repository.loadRatingsSequentially(listOf("1", "2"))

        assertEquals(2, result.size)
        assertEquals(4.5f, result["1"])
    }


    @Test
    fun testLoadRatingsInParallelReturnsRatingsMap(): Unit = runBlocking {
        coEvery { catalogApi.getRating(any()) } returns 5.0f

        val result = repository.loadRatingsInParallel(listOf("1", "2", "3"))

        assertEquals(3, result.size)
        assertEquals(5.0f, result["2"])
    }
}