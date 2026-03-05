package com.budgetchef.api.recipes.service

import com.budgetchef.api.recipes.model.GenerateRecipesRequest
import com.budgetchef.api.recipes.model.GenerateRecipesResponse
import com.budgetchef.api.recipes.model.GetRecipeResponse

interface RecipesService {
    fun generateRecipes(request: GenerateRecipesRequest): GenerateRecipesResponse
    fun getRecipe(id: String): GetRecipeResponse
}
