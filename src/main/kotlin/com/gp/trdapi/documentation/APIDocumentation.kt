package com.gp.trdapi.documentation

/**
 * PRODUCTION-READY POST API FOR TRADES
 * ====================================
 *
 * Endpoint: POST /api/trades
 *
 * ## Request Structure
 *
 * {
 *   "tradeRef": "TRD123",          // Unique identifier, required, non-blank
 *   "instrumentType": "EQUITY",    // EQUITY or FX, required
 *   "quantity": 100,               // Must be > 0, required
 *   "price": 50                    // Must be > 0, required
 * }
 *
 * ## Response Structure (201 Created)
 *
 * {
 *   "id": 1,
 *   "tradeRef": "TRD123",
 *   "instrumentType": "EQUITY",
 *   "quantity": 100,
 *   "price": 50,
 *   "tradeAmount": 5000,          // Auto-calculated: quantity * price
 *   "status": "NEW",               // Auto-set
 *   "createdAt": "2026-02-16T10:30:45.123456",
 *   "version": 0
 * }
 *
 * ## Error Responses
 *
 * ### 400 Bad Request - Validation Error
 * {
 *   "timestamp": "2026-02-16T10:30:45.123456",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Validation failed for one or more fields",
 *   "path": "/api/trades",
 *   "errorCode": "VALIDATION_ERROR",
 *   "fieldErrors": {
 *     "quantity": "Quantity must be greater than zero",
 *     "price": "Price must be greater than zero"
 *   }
 * }
 *
 * ### 400 Bad Request - Invalid Instrument Type
 * {
 *   "timestamp": "2026-02-16T10:30:45.123456",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Invalid instrument type 'CRYPTO'. Valid values are: EQUITY, FX",
 *   "path": "/api/trades",
 *   "errorCode": "INVALID_INSTRUMENT_TYPE"
 * }
 *
 * ### 409 Conflict - Duplicate Trade Reference
 * {
 *   "timestamp": "2026-02-16T10:30:45.123456",
 *   "status": 409,
 *   "error": "Conflict",
 *   "message": "Trade reference 'TRD123' already exists",
 *   "path": "/api/trades",
 *   "errorCode": "DUPLICATE_TRADE_REF"
 * }
 *
 * ### 500 Internal Server Error
 * {
 *   "timestamp": "2026-02-16T10:30:45.123456",
 *   "status": 500,
 *   "error": "Internal Server Error",
 *   "message": "An unexpected error occurred. Please try again later.",
 *   "path": "/api/trades",
 *   "errorCode": "INTERNAL_ERROR"
 * }
 *
 * ## Validation Rules Implemented
 *
 * ✅ tradeRef
 *    - @NotBlank: Cannot be blank
 *    - Unique constraint at database level
 *
 * ✅ instrumentType
 *    - @NotBlank: Cannot be blank
 *    - Enum validation: Only EQUITY or FX
 *
 * ✅ quantity
 *    - @NotNull: Cannot be null
 *    - @Positive: Must be > 0
 *
 * ✅ price
 *    - @NotNull: Cannot be null
 *    - @Positive: Must be > 0
 *
 * ## Service Logic
 *
 * 1. Validate trade reference is unique (query database)
 * 2. Validate and parse instrument type (enum validation)
 * 3. Calculate tradeAmount = quantity * price
 * 4. Create Trade entity with status = NEW
 * 5. Set createdAt to current timestamp
 * 6. Save to database
 * 7. Return TradeResponse with all details
 *
 * ## Production-Ready Features
 *
 * ✅ Separated Request/Response DTOs
 *    - CreateTradeRequest: Input validation only
 *    - TradeResponse: Output data only
 *    - Allows independent evolution
 *
 * ✅ Global Exception Handler (@ControllerAdvice)
 *    - Centralized error handling
 *    - Consistent error response format
 *    - Proper HTTP status codes:
 *      * 400 Bad Request: Validation errors, invalid input
 *      * 409 Conflict: Duplicate trade reference
 *      * 404 Not Found: Resource not found
 *      * 500 Internal Server Error: Unexpected errors
 *
 * ✅ Custom Exception Hierarchy
 *    - TradeException: Base class
 *    - DuplicateTradeReferenceException: For duplicate trades
 *    - InvalidInstrumentTypeException: For invalid enum values
 *    - TradeNotFoundException: For missing trades
 *
 * ✅ Comprehensive Logging
 *    - INFO: Important business events
 *    - WARN: Expected errors (duplicates, invalid input)
 *    - ERROR: Unexpected failures
 *    - DEBUG: Detailed business logic
 *
 * ✅ Transactional Safety
 *    - @Transactional on service layer
 *    - ACID guarantees for database operations
 *
 * ✅ Optimistic Locking
 *    - @Version field prevents concurrent update conflicts
 *    - Automatic version increment on updates
 *
 * ✅ Input Validation
 *    - @Valid annotation on controller
 *    - Bean validation annotations on DTO
 *    - Business logic validation in service
 *
 * ✅ Financial Data Precision
 *    - BigDecimal for all monetary values
 *    - Precision: 19, Scale: 2 for tradeAmount
 *
 * ## Testing Scenarios
 *
 * Success Case:
 * POST /api/trades
 * { "tradeRef": "TRD001", "instrumentType": "EQUITY", "quantity": 100, "price": 50 }
 * Expected: 201 Created with full trade details
 *
 * Validation Error - Zero Quantity:
 * POST /api/trades
 * { "tradeRef": "TRD002", "instrumentType": "EQUITY", "quantity": 0, "price": 50 }
 * Expected: 400 Bad Request with field error
 *
 * Validation Error - Negative Price:
 * POST /api/trades
 * { "tradeRef": "TRD003", "instrumentType": "EQUITY", "quantity": 100, "price": -50 }
 * Expected: 400 Bad Request with field error
 *
 * Validation Error - Invalid Instrument Type:
 * POST /api/trades
 * { "tradeRef": "TRD004", "instrumentType": "CRYPTO", "quantity": 100, "price": 50 }
 * Expected: 400 Bad Request with errorCode INVALID_INSTRUMENT_TYPE
 *
 * Duplicate Trade Reference:
 * POST /api/trades
 * { "tradeRef": "TRD001", "instrumentType": "EQUITY", "quantity": 100, "price": 50 }
 * (when TRD001 already exists)
 * Expected: 409 Conflict with errorCode DUPLICATE_TRADE_REF
 *
 * ## File Structure
 *
 * src/main/kotlin/com/gp/trdapi/
 * ├── controller/
 * │   └── TradeController.kt              # REST endpoint, clean and simple
 * ├── service/
 * │   └── TradeService.kt                 # Business logic and validation
 * ├── repository/
 * │   └── TradeRepository.kt              # Database access layer
 * ├── entity/
 * │   └── Trade.kt                        # JPA entity
 * ├── enum/
 * │   ├── InstrumentType.kt               # Separated enum
 * │   └── TradeStatus.kt                  # Separated enum
 * ├── dto/
 * │   ├── request/
 * │   │   └── CreateTradeRequest.kt       # Request DTO only
 * │   ├── response/
 * │   │   ├── TradeResponse.kt            # Response DTO only
 * │   │   └── ErrorResponse.kt            # Error response DTOs
 * │   └── TradeDTO.kt                     # DEPRECATED: Old combined file
 * └── exception/
 *     ├── TradeExceptions.kt              # Custom exceptions
 *     └── GlobalExceptionHandler.kt       # Centralized error handling
 */
