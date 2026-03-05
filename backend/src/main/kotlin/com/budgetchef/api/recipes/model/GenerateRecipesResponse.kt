package com.budgetchef.api.recipes.model

data class GenerateRecipesResponse(
    val recipes: List<Recipe>,
)

data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val ingredientsUsed: List<String>,
    val missingIngredients: List<String>,
    val instructions: List<String>,
    val match: RecipeMatch,
    val image: RecipeImage,
)

data class RecipeMatch(
    val ingredientsUsedCount: Int,
    val missingIngredientsCount: Int,
)

data class RecipeImage(
    val status: String,
    val url: String?,
)
