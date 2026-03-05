package com.budgetchef.api.recipes.service

import com.budgetchef.api.recipes.model.GenerateRecipesRequest
import com.budgetchef.api.recipes.model.GenerateRecipesResponse
import com.budgetchef.api.recipes.model.GetRecipeResponse
import com.budgetchef.api.recipes.model.Recipe
import com.budgetchef.api.recipes.model.RecipeImage
import com.budgetchef.api.recipes.model.RecipeMatch
import org.springframework.stereotype.Service

@Service
class MockRecipesService : RecipesService {

    override fun generateRecipes(request: GenerateRecipesRequest): GenerateRecipesResponse {
        val normalizedIngredients = normalizeIngredients(request.ingredients)
        if (normalizedIngredients.isEmpty()) {
            throw InvalidRequestException("ingredients must not be empty")
        }

        val candidates = listOf(
            buildRecipe(
                id = "rcp_mock_001",
                title = "Pantry Power Bowl",
                description = "A quick bowl that uses your pantry ingredients with simple stovetop prep.",
                ingredientsUsed = normalizedIngredients,
                missingIngredients = listOf("salt", "cooking oil"),
                instructions = listOf(
                    "Prep the ingredients and heat a pan.",
                    "Cook the main ingredients until tender.",
                    "Season, combine, and serve warm.",
                ),
            ),
            buildRecipe(
                id = "rcp_mock_002",
                title = "Weeknight Skillet Mix",
                description = "A one-pan skillet recipe focused on using most of what you already have.",
                ingredientsUsed = normalizedIngredients.take((normalizedIngredients.size - 1).coerceAtLeast(1)),
                missingIngredients = listOf("garlic"),
                instructions = listOf(
                    "Heat oil in a skillet and add aromatics.",
                    "Add ingredients and cook until done.",
                    "Adjust seasoning and plate.",
                ),
            ),
            buildRecipe(
                id = "rcp_mock_003",
                title = "Simple Budget Stir-Fry",
                description = "A budget-friendly stir-fry with minimal steps and flexible ingredient usage.",
                ingredientsUsed = normalizedIngredients.take(2.coerceAtMost(normalizedIngredients.size)),
                missingIngredients = listOf("soy sauce", "black pepper"),
                instructions = listOf(
                    "Stir-fry ingredients over medium-high heat.",
                    "Add sauce and toss to coat.",
                    "Finish and serve immediately.",
                ),
            ),
            buildRecipe(
                id = "rcp_mock_004",
                title = "Quick Pantry Soup",
                description = "A light soup that stretches ingredients into an inexpensive meal.",
                ingredientsUsed = normalizedIngredients.take(1),
                missingIngredients = listOf("vegetable broth", "dried herbs"),
                instructions = listOf(
                    "Bring broth to a simmer.",
                    "Add ingredients and cook until soft.",
                    "Taste, season, and serve.",
                ),
            ),
            buildRecipe(
                id = "rcp_mock_005",
                title = "Minimalist Rice Plate",
                description = "A no-frills meal that emphasizes simplicity and low cost.",
                ingredientsUsed = normalizedIngredients.take(1),
                missingIngredients = listOf("butter"),
                instructions = listOf(
                    "Cook the base ingredient until ready.",
                    "Fold in remaining ingredients.",
                    "Serve hot.",
                ),
            ),
        )

        val maxMissing = request.preferences?.maxMissingIngredients
        val filteredCandidates = if (maxMissing != null) {
            candidates.filter { it.match.missingIngredientsCount <= maxMissing }
        } else {
            candidates
        }

        val limitedResults = filteredCandidates
            .sortedWith(
                compareByDescending<Recipe> { it.match.ingredientsUsedCount }
                    .thenBy { it.match.missingIngredientsCount }
                    .thenBy { it.instructions.size },
            )
            .take(request.maxResults)

        return GenerateRecipesResponse(recipes = limitedResults)
    }

    override fun getRecipe(id: String): GetRecipeResponse {
        val recipe = recipeCatalog[id]
            ?: throw RecipeNotFoundException("recipe not found: $id")

        val image = if (id == "rcp_mock_001") {
            RecipeImage(
                status = "ready",
                url = "https://images.budgetchef.ai/rcp_mock_001.jpg",
            )
        } else {
            RecipeImage(
                status = "pending",
                url = null,
            )
        }

        return GetRecipeResponse(
            id = recipe.id,
            title = recipe.title,
            description = recipe.description,
            ingredientsUsed = recipe.ingredientsUsed,
            missingIngredients = recipe.missingIngredients,
            instructions = recipe.instructions,
            image = image,
        )
    }

    private fun normalizeIngredients(ingredients: List<String>): List<String> =
        ingredients
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()

    private fun buildRecipe(
        id: String,
        title: String,
        description: String,
        ingredientsUsed: List<String>,
        missingIngredients: List<String>,
        instructions: List<String>,
    ): Recipe = Recipe(
        id = id,
        title = title,
        description = description,
        ingredientsUsed = ingredientsUsed,
        missingIngredients = missingIngredients,
        instructions = instructions,
        match = RecipeMatch(
            ingredientsUsedCount = ingredientsUsed.size,
            missingIngredientsCount = missingIngredients.size,
        ),
        image = RecipeImage(
            status = "pending",
            url = null,
        ),
    )

    private data class RecipeDetailSeed(
        val id: String,
        val title: String,
        val description: String,
        val ingredientsUsed: List<String>,
        val missingIngredients: List<String>,
        val instructions: List<String>,
    )

    private val recipeCatalog: Map<String, RecipeDetailSeed> = listOf(
        RecipeDetailSeed(
            id = "rcp_mock_001",
            title = "Spinach Egg Fried Rice",
            description = "A quick and inexpensive fried rice using eggs and spinach.",
            ingredientsUsed = listOf("eggs", "rice", "spinach"),
            missingIngredients = listOf("soy sauce", "garlic"),
            instructions = listOf(
                "Cook rice",
                "Scramble eggs",
                "Add spinach and combine",
                "Season and serve",
            ),
        ),
        RecipeDetailSeed(
            id = "rcp_mock_002",
            title = "Weeknight Skillet Mix",
            description = "A one-pan skillet recipe focused on using most of what you already have.",
            ingredientsUsed = listOf("eggs", "rice"),
            missingIngredients = listOf("garlic"),
            instructions = listOf(
                "Heat oil in a skillet and add aromatics.",
                "Add ingredients and cook until done.",
                "Adjust seasoning and plate.",
            ),
        ),
        RecipeDetailSeed(
            id = "rcp_mock_003",
            title = "Simple Budget Stir-Fry",
            description = "A budget-friendly stir-fry with minimal steps and flexible ingredient usage.",
            ingredientsUsed = listOf("rice", "spinach"),
            missingIngredients = listOf("soy sauce", "black pepper"),
            instructions = listOf(
                "Stir-fry ingredients over medium-high heat.",
                "Add sauce and toss to coat.",
                "Finish and serve immediately.",
            ),
        ),
        RecipeDetailSeed(
            id = "rcp_mock_004",
            title = "Quick Pantry Soup",
            description = "A light soup that stretches ingredients into an inexpensive meal.",
            ingredientsUsed = listOf("onion", "rice"),
            missingIngredients = listOf("vegetable broth", "dried herbs"),
            instructions = listOf(
                "Bring broth to a simmer.",
                "Add ingredients and cook until soft.",
                "Taste, season, and serve.",
            ),
        ),
        RecipeDetailSeed(
            id = "rcp_mock_005",
            title = "Minimalist Rice Plate",
            description = "A no-frills meal that emphasizes simplicity and low cost.",
            ingredientsUsed = listOf("rice"),
            missingIngredients = listOf("butter"),
            instructions = listOf(
                "Cook the base ingredient until ready.",
                "Fold in remaining ingredients.",
                "Serve hot.",
            ),
        ),
    ).associateBy { it.id }
}
