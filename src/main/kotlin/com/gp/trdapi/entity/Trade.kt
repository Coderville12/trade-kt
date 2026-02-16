package com.gp.trdapi.entity

import com.gp.trdapi.enum.InstrumentType
import com.gp.trdapi.enum.TradeStatus
import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "trades", uniqueConstraints = [UniqueConstraint(columnNames = ["trade_ref"])])
class Trade(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "trade_ref", nullable = false, unique = true)
    @NotBlank(message = "Trade reference cannot be blank")
    val tradeRef: String,

    @Column(name = "instrument_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Instrument type is required")
    val instrumentType: InstrumentType,

    @Column(name = "quantity", nullable = false)
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    val quantity: BigDecimal,

    @Column(name = "price", nullable = false)
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than zero")
    val price: BigDecimal,

    @Column(name = "trade_amount", nullable = false, precision = 19, scale = 2)
    @NotNull(message = "Trade amount is required")
    @Positive(message = "Trade amount must be greater than zero")
    val tradeAmount: BigDecimal,

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    val status: TradeStatus = TradeStatus.NEW,

    @Column(name = "created_at", nullable = false, updatable = false)
    @NotNull(message = "Created at is required")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Version
    @Column(name = "version")
    val version: Long = 0
) {
    @PrePersist
    fun prePersist() {
        // Timestamp is handled by the constructor parameter
        // This hook can be used for additional pre-persistence logic
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Trade) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0

    override fun toString(): String = "Trade(id=$id, tradeRef='$tradeRef', instrumentType=$instrumentType, status=$status, createdAt=$createdAt)"
}
