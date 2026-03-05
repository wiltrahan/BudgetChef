package com.budgetchef.api.recipes.service

import com.budgetchef.api.recipes.model.GenerateRecipesRequest
import com.budgetchef.api.recipes.model.RecipePreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class MockRecipesServiceTest {

    private val service = MockRecipesService()

    @Test
    fun `generate recipes returns deterministic mock data`() {
        val response = service.generateRecipes(
            GenerateRecipesRequest(
                ingredients = listOf("eggs", "rice", "spinach"),
                maxResults = 3,
                preferences = RecipePreferences(
                    goal = "use_most_ingredients",
                    maxMissingIngredients = 3,
                ),
            ),
        )

        assertEquals(3, response.recipes.size)
        assertEquals("rcp_mock_001", response.recipes[0].id)
        assertEquals("pending", response.recipes[0].image.status)
        assertNull(response.recipes[0].image.url)
        assertEquals(3, response.recipes[0].match.ingredientsUsedCount)
    }

    @Test
    fun `generate recipes throws invalid request when ingredients collapse to empty`() {
        val exception = assertFailsWith<InvalidRequestException> {
            service.generateRecipes(
                GenerateRecipesRequest(
                    ingredients = listOf(" ", "  "),
                ),
            )
        }

        assertEquals("ingredients must not be empty", exception.message)
    }

    @Test
    fun `get recipe returns ready image for rcp_mock_001`() {
        val response = service.getRecipe("rcp_mock_001")

        assertEquals("rcp_mock_001", response.id)
        assertEquals("ready", response.image.status)
        assertEquals("https://images.budgetchef.ai/rcp_mock_001.jpg", response.image.url)
    }

    @Test
    fun `get recipe returns pending image for other known ids`() {
        val response = service.getRecipe("rcp_mock_002")

        assertEquals("rcp_mock_002", response.id)
        assertEquals("pending", response.image.status)
        assertNull(response.image.url)
    }

    @Test
    fun `get recipe throws not found for unknown id`() {
        val exception = assertFailsWith<RecipeNotFoundException> {
            service.getRecipe("rcp_does_not_exist")
        }

        assertEquals("recipe not found: rcp_does_not_exist", exception.message)
    }
}
