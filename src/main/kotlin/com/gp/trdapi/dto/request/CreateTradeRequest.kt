package com.gp.trdapi.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal

/**
 * DTO for creating a new trade
 *
 * Contains only input fields required for trade creation
 * Validation is performed at the field level
 */
data class CreateTradeRequest(
    @field:NotBlank(message = "Trade reference cannot be blank")
    val tradeRef: String,

    @field:NotBlank(message = "Instrument type cannot be blank")
    val instrumentType: String,

    @field:NotNull(message = "Quantity is required")
    @field:Positive(message = "Quantity must be greater than zero")
    val quantity: BigDecimal,

    @field:NotNull(message = "Price is required")
    @field:Positive(message = "Price must be greater than zero")
    val price: BigDecimal
)
