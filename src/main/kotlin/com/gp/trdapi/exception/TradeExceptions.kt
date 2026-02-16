package com.gp.trdapi.exception

/**
 * Base exception for trade-related errors
 */
abstract class TradeException(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {
    abstract val errorCode: String
}

/**
 * Exception thrown when trade reference already exists
 */
class DuplicateTradeReferenceException(
    val tradeRef: String,
    message: String = "Trade reference '$tradeRef' already exists"
) : TradeException(message) {
    override val errorCode: String = "DUPLICATE_TRADE_REF"
}

/**
 * Exception thrown when instrument type is invalid
 */
class InvalidInstrumentTypeException(
    val instrumentType: String,
    message: String = "Invalid instrument type '$instrumentType'. Valid values are: EQUITY, FX"
) : TradeException(message) {
    override val errorCode: String = "INVALID_INSTRUMENT_TYPE"
}

/**
 * Exception thrown when trade is not found
 */
class TradeNotFoundException(
    val tradeId: Long,
    message: String = "Trade with ID $tradeId not found"
) : TradeException(message) {
    override val errorCode: String = "TRADE_NOT_FOUND"
}
