package com.redyis.as_cuddly_funicular.data.mapper

import com.redyis.as_cuddly_funicular.data.dto.AppDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppMapperTest {

    private val mapper = AppMapper()


    @Test
    fun testToDomainMapsAllFieldsCorrectly() {
        val dto = AppDto(
            id = "app_1",
            name = "VK Music",
            description = "Music app",
            category = "Audio",
            iconUrl = "https://example.com/icon.png"
        )

        val domain = mapper.toDomain(dto)

        assertEquals("app_1", domain.id)
        assertEquals("VK Music", domain.name)
        assertEquals("Music app", domain.description)
        assertEquals("Audio", domain.category)
    }


    @Test
    fun testToDomainListReturnsEmptyListWhenInputIsEmpty() {
        val emptyDtoList = emptyList<AppDto>()

        val result = mapper.toDomainList(emptyDtoList)

        assertTrue(result.isEmpty())
    }


    @Test
    fun testToDomainListMapsMultipleElements() {
        val dtoList = listOf(
            AppDto("1", "App 1", "Desc 1", "Cat 1", ""),
            AppDto("2", "App 2", "Desc 2", "Cat 2", "")
        )

        val result = mapper.toDomainList(dtoList)

        assertEquals(2, result.size)
        assertEquals("App 1", result[0].name)
        assertEquals("App 2", result[1].name)
    }


    @Test
    fun testToDomainListPreservesOrder() {
        val dtoList = listOf(
            AppDto("id_1", "First", "", "", ""),
            AppDto("id_2", "Second", "", "", "")
        )

        val result = mapper.toDomainList(dtoList)

        assertEquals("id_1", result.first().id)
        assertEquals("id_2", result.last().id)
    }


    @Test
    fun testToDomainHandlesEmptyStrings() {
        val dto = AppDto(id = "", name = "", description = "", category = "", iconUrl = "")

        val domain = mapper.toDomain(dto)

        assertEquals("", domain.id)
        assertEquals("", domain.name)
    }
}