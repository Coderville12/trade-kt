package com.gp.trdapi.exception

import com.gp.trdapi.dto.response.ErrorResponse
import com.gp.trdapi.dto.response.ValidationErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.slf4j.LoggerFactory
import java.time.LocalDateTime

@ControllerAdvice
class GlobalExceptionHandler {
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    /**
     * Handle duplicate trade reference exception
     * Returns 409 CONFLICT
     */
    @ExceptionHandler(DuplicateTradeReferenceException::class)
    fun handleDuplicateTradeReference(
        ex: DuplicateTradeReferenceException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("Duplicate trade reference attempt: ${ex.tradeRef}")

        val errorResponse = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = HttpStatus.CONFLICT.value(),
            error = HttpStatus.CONFLICT.reasonPhrase,
            message = ex.message ?: "Trade reference already exists",
            path = request.getDescription(false).replace("uri=", ""),
            errorCode = ex.errorCode
        )
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse)
    }

    /**
     * Handle invalid instrument type exception
     * Returns 400 BAD_REQUEST
     */
    @ExceptionHandler(InvalidInstrumentTypeException::class)
    fun handleInvalidInstrumentType(
        ex: InvalidInstrumentTypeException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("Invalid instrument type: ${ex.instrumentType}")

        val errorResponse = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = HttpStatus.BAD_REQUEST.value(),
            error = HttpStatus.BAD_REQUEST.reasonPhrase,
            message = ex.message ?: "Invalid instrument type",
            path = request.getDescription(false).replace("uri=", ""),
            errorCode = ex.errorCode
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse)
    }

    /**
     * Handle trade not found exception
     * Returns 404 NOT_FOUND
     */
    @ExceptionHandler(TradeNotFoundException::class)
    fun handleTradeNotFound(
        ex: TradeNotFoundException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.info("Trade not found: ${ex.tradeId}")

        val errorResponse = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = HttpStatus.NOT_FOUND.value(),
            error = HttpStatus.NOT_FOUND.reasonPhrase,
            message = ex.message ?: "Trade not found",
            path = request.getDescription(false).replace("uri=", ""),
            errorCode = ex.errorCode
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse)
    }

    /**
     * Handle validation errors from @Valid annotation
     * Returns 400 BAD_REQUEST with field-level error details
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(
        ex: MethodArgumentNotValidException,
        request: WebRequest
    ): ResponseEntity<ValidationErrorResponse> {
        logger.warn("Validation error: ${ex.bindingResult.errorCount} field(s) failed validation")

        val fieldErrors = mutableMapOf<String, String>()
        ex.bindingResult.fieldErrors.forEach { error ->
            fieldErrors[error.field] = error.defaultMessage ?: "Invalid value"
        }

        val errorResponse = ValidationErrorResponse(
            timestamp = LocalDateTime.now(),
            status = HttpStatus.BAD_REQUEST.value(),
            error = HttpStatus.BAD_REQUEST.reasonPhrase,
            message = "Validation failed for one or more fields",
            path = request.getDescription(false).replace("uri=", ""),
            fieldErrors = fieldErrors
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse)
    }

    /**
     * Handle generic exceptions
     * Returns 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception::class)
    fun handleGenericException(
        ex: Exception,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.error("Unexpected error occurred", ex)

        val errorResponse = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            error = HttpStatus.INTERNAL_SERVER_ERROR.reasonPhrase,
            message = "An unexpected error occurred. Please try again later.",
            path = request.getDescription(false).replace("uri=", ""),
            errorCode = "INTERNAL_ERROR"
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
    }
}
