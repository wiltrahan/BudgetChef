package com.budgetchef.api.recipes.controller

import com.budgetchef.api.recipes.model.GenerateRecipesRequest
import com.budgetchef.api.recipes.model.GenerateRecipesResponse
import com.budgetchef.api.recipes.model.GetRecipeResponse
import com.budgetchef.api.recipes.service.RecipesService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1")
class RecipesController(
    private val recipesService: RecipesService,
) {

    @PostMapping("/recipes:generate")
    fun generateRecipes(
        @Valid @RequestBody request: GenerateRecipesRequest,
    ): ResponseEntity<GenerateRecipesResponse> =
        ResponseEntity.ok(recipesService.generateRecipes(request))

    @GetMapping("/recipes/{id}")
    fun getRecipe(
        @PathVariable id: String,
    ): ResponseEntity<GetRecipeResponse> =
        ResponseEntity.ok(recipesService.getRecipe(id))
}
