package com.budgetchef.api.recipes.model

import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty

data class GenerateRecipesRequest(
    @field:NotEmpty(message = "ingredients must not be empty")
    val ingredients: List<String> = emptyList(),
    @field:Min(value = 1, message = "maxResults must be at least 1")
    @field:Max(value = 5, message = "maxResults must be at most 5")
    val maxResults: Int = 5,
    @field:Valid
    val preferences: RecipePreferences? = null,
)

data class RecipePreferences(
    val goal: String? = null,
    @field:Min(value = 0, message = "maxMissingIngredients must be at least 0")
    val maxMissingIngredients: Int? = null,
)
