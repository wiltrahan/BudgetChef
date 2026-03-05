package com.budgetchef.api.recipes.controller

import com.budgetchef.api.recipes.model.ApiError
import com.budgetchef.api.recipes.model.ErrorResponse
import com.budgetchef.api.recipes.service.InvalidRequestException
import com.budgetchef.api.recipes.service.RecipeNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class RecipesExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationError(exception: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val message = exception.bindingResult.fieldErrors.firstOrNull()?.defaultMessage
            ?: exception.bindingResult.globalErrors.firstOrNull()?.defaultMessage
            ?: "invalid request"
        return badRequest(message)
    }

    @ExceptionHandler(InvalidRequestException::class)
    fun handleInvalidRequest(exception: InvalidRequestException): ResponseEntity<ErrorResponse> =
        badRequest(exception.message ?: "invalid request")

    @ExceptionHandler(RecipeNotFoundException::class)
    fun handleNotFound(exception: RecipeNotFoundException): ResponseEntity<ErrorResponse> =
        notFound(exception.message ?: "recipe not found")

    private fun badRequest(message: String): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    error = ApiError(
                        code = "INVALID_REQUEST",
                        message = message,
                    ),
                ),
            )

    private fun notFound(message: String): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(
                ErrorResponse(
                    error = ApiError(
                        code = "NOT_FOUND",
                        message = message,
                    ),
                ),
            )
}
