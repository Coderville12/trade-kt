package com.gp.trdapi.dto.response

import java.time.LocalDateTime

/**
 * Standard error response DTO
 * Used by global exception handler to provide consistent error responses
 */
data class ErrorResponse(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String? = null,
    val errorCode: String? = null
)

/**
 * Validation error response with field-level details
 */
data class ValidationErrorResponse(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String? = null,
    val errorCode: String = "VALIDATION_ERROR",
    val fieldErrors: Map<String, String> = emptyMap()
)
