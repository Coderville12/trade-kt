package com.gp.trdapi.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * DTO for trade response after creation
 *
 * Contains all trade details including system-generated fields
 * This DTO is independent from CreateTradeRequest and can evolve separately
 */
data class TradeResponse(
    val id: Long,
    val tradeRef: String,
    val instrumentType: String,
    val quantity: BigDecimal,
    val price: BigDecimal,
    val tradeAmount: BigDecimal,
    val status: String,
    val createdAt: LocalDateTime,
    val version: Long
)
