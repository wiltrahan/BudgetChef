package com.budgetchef.api.recipes.model

data class ErrorResponse(
    val error: ApiError,
)

data class ApiError(
    val code: String,
    val message: String,
)
