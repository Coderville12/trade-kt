package com.gp.trdapi.enum

/**
 * Enum representing the lifecycle status of a trade.
 *
 * - NEW: Trade has been created but not yet processed
 * - VALIDATED: Trade has been validated and passed checks
 * - SETTLED: Trade has been settled and completed
 * - FAILED: Trade has failed and could not be processed
 */
enum class TradeStatus {
    NEW,
    VALIDATED,
    SETTLED,
    FAILED
}
