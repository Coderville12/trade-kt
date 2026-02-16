package com.gp.trdapi.service

import com.gp.trdapi.dto.request.CreateTradeRequest
import com.gp.trdapi.dto.response.TradeResponse
import com.gp.trdapi.entity.Trade
import com.gp.trdapi.enum.InstrumentType
import com.gp.trdapi.enum.TradeStatus
import com.gp.trdapi.exception.DuplicateTradeReferenceException
import com.gp.trdapi.exception.InvalidInstrumentTypeException
import com.gp.trdapi.repository.TradeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.slf4j.LoggerFactory
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
@Transactional
class TradeService(
    private val tradeRepository: TradeRepository
) {
    private val logger = LoggerFactory.getLogger(TradeService::class.java)

    /**
     * Create a new trade
     *
     * Performs the following steps:
     * 1. Validate trade reference is unique
     * 2. Validate and parse instrument type
     * 3. Calculate trade amount (quantity * price)
     * 4. Set status to NEW
     * 5. Save to database
     *
     * @param request CreateTradeRequest containing trade details
     * @return TradeResponse with the created trade data
     * @throws DuplicateTradeReferenceException if trade reference already exists
     * @throws InvalidInstrumentTypeException if instrument type is invalid
     */
    fun createTrade(request: CreateTradeRequest): TradeResponse {
        logger.info("Creating new trade with reference: ${request.tradeRef}")

        // 1️⃣ Validate: Check if trade reference already exists
        if (tradeRepository.existsByTradeRef(request.tradeRef)) {
            logger.error("Trade reference already exists: ${request.tradeRef}")
            throw DuplicateTradeReferenceException(request.tradeRef)
        }

        // 2️⃣ Validate: Parse and validate instrument type
        val instrumentType = try {
            InstrumentType.valueOf(request.instrumentType)
        } catch (e: IllegalArgumentException) {
            logger.error("Invalid instrument type: ${request.instrumentType}")
            throw InvalidInstrumentTypeException(request.instrumentType)
        }

        // 3️⃣ Calculate trade amount (quantity * price)
        val tradeAmount = request.quantity.multiply(request.price)
        logger.debug("Trade amount calculated: $tradeAmount (${request.quantity} * ${request.price})")

        // Create trade entity with default status = NEW
        val trade = Trade(
            tradeRef = request.tradeRef,
            instrumentType = instrumentType,
            quantity = request.quantity,
            price = request.price,
            tradeAmount = tradeAmount,
            status = TradeStatus.NEW,  // 4️⃣ Set status to NEW
            createdAt = LocalDateTime.now()
        )

        // 5️⃣ Save trade to database
        val savedTrade = tradeRepository.save(trade)
        logger.info("Trade created successfully with ID: ${savedTrade.id}")

        return mapToResponse(savedTrade)
    }

    /**
     * Map Trade entity to TradeResponse DTO
     */
    private fun mapToResponse(trade: Trade): TradeResponse {
        return TradeResponse(
            id = trade.id ?: 0,
            tradeRef = trade.tradeRef,
            instrumentType = trade.instrumentType.name,
            quantity = trade.quantity,
            price = trade.price,
            tradeAmount = trade.tradeAmount,
            status = trade.status.name,
            createdAt = trade.createdAt,
            version = trade.version
        )
    }
}
