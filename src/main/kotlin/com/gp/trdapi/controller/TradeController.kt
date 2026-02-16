package com.gp.trdapi.controller

import com.gp.trdapi.dto.request.CreateTradeRequest
import com.gp.trdapi.dto.response.TradeResponse
import com.gp.trdapi.service.TradeService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.slf4j.LoggerFactory

@RestController
@RequestMapping("/api/trades")
class TradeController(
    private val tradeService: TradeService
) {
    private val logger = LoggerFactory.getLogger(TradeController::class.java)

    /**
     * Create a new trade
     *
     * @param request CreateTradeRequest with trade details
     * @return ResponseEntity with TradeResponse and 201 CREATED status
     * @throws DuplicateTradeReferenceException if trade reference already exists (handled by GlobalExceptionHandler)
     * @throws InvalidInstrumentTypeException if instrument type is invalid (handled by GlobalExceptionHandler)
     * @throws MethodArgumentNotValidException if validation fails (handled by GlobalExceptionHandler)
     */
    @PostMapping
    fun createTrade(@Valid @RequestBody request: CreateTradeRequest): ResponseEntity<TradeResponse> {
        logger.info("POST /api/trades - Creating trade with reference: ${request.tradeRef}")
        val tradeResponse = tradeService.createTrade(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(tradeResponse)
    }
}
