package com.budgetchef.api.recipes.model

data class GetRecipeResponse(
    val id: String,
    val title: String,
    val description: String,
    val ingredientsUsed: List<String>,
    val missingIngredients: List<String>,
    val instructions: List<String>,
    val image: RecipeImage,
)
