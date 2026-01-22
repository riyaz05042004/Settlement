package com.example.settlement.model;

import java.beans.Transient;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
	    name = "distributor_netting_result",
	    schema = "netting"
	)
@IdClass(DistributorNettingResultId.class)
public class DistributorNettedResult implements SettlementInstruction {

    /* ---------- Primary Key ---------- */
    @Id
    @Column(name = "distributor_id")
    private String distributorId;

    /* ---------- Netting Columns ---------- */
    @Id
    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    @Column(name = "net_amount")
    private BigDecimal amount;
     @Column(name = "total_debit")
    private BigDecimal totalDebit;
    @Column(name = "currency", length = 3)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    private String currency;
    @Column(name = "total_credit")
    private BigDecimal totalCredit;
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private FundingHouseNettingResult.Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FundingHouseNettingResult.Status status;
    @Column(name = "calculated_at")
    private Instant calculatedAt;
    /* ---------- Additional Columns ---------- */
    @Column(name = "nsece_id")
    private Long nseceId;

    @Column(name = "broker_node_id")
    private String brokerNodeId;

    @Column(name = "lease_id")
    private String leaseId;

    @Column(name = "lease_expiry")
    private LocalDateTime leaseExpiry;

    /* ---------- Interface implementations ---------- */

    /**
     * Settlement worker ID
     * Logical ID = distributorId
     */
    @Override
    @Transient
    public String getId() {
        return distributorId;
    }

    @Override
    public FundingHouseNettingResult.Type getType() {
        return type;
    }

    @Override
    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public Long getNseceId() {
        return nseceId;
    }

    @Override
    public String getParticipantId() {
        return distributorId;
    }

    @Override
    @Transient
    public ParticipantType getParticipantType() {
        return ParticipantType.DISTRIBUTOR;
    }

    @Override
    public FundingHouseNettingResult.Status getStatus() {
        return status;
    }

    /* ---------- Required setters ---------- */

    @Override
    public void setStatus(FundingHouseNettingResult.Status status) {
        this.status = status;
    }

    @Override
    public void setBrokerNodeId(String brokerNodeId) {
        this.brokerNodeId = brokerNodeId;
    }

    @Override
    public void setLeaseId(String leaseId) {
        this.leaseId = leaseId;
    }

    @Override
    public void setLeaseExpiry(LocalDateTime leaseExpiry) {
        this.leaseExpiry = leaseExpiry;
    }

    /* ---------- Other setters ---------- */

    public void setDistributorId(String distributorId) {
        this.distributorId = distributorId;
    }

    public void setSettlementDate(LocalDate settlementDate) {
        this.settlementDate = settlementDate;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setNseceId(Long nseceId) {
        this.nseceId = nseceId;
    }
}
