package com.gp.trdapi.repository

import com.gp.trdapi.entity.Trade
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface TradeRepository : JpaRepository<Trade, Long> {
    fun findByTradeRef(tradeRef: String): Optional<Trade>
    fun existsByTradeRef(tradeRef: String): Boolean
}
