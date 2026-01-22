package com.example.settlement.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
@Entity
@Table(name = "settlement_receipt", schema = "public")
public class SettlementReceipt {

    public Long getReceiptId() {
		return receiptId;
	}

	public void setReceiptId(Long receiptId) {
		this.receiptId = receiptId;
	}

	public Parent getParentId() {
		return parentId;
	}

	public void setParentId(Parent parentId) {
		this.parentId = parentId;
	}

	public String getDistributorId() {
		return distributorId;
	}

	public void setDistributorId(String distributorId) {
		this.distributorId = distributorId;
	}

	public Long getNseceId() {
		return nseceId;
	}

	public void setNseceId(Long nseceId) {
		this.nseceId = nseceId;
	}

	public String getFundHouseId() {
		return fundHouseId;
	}

	public void setFundHouseId(String fundHouseId) {
		this.fundHouseId = fundHouseId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Long getNettedId() {
		return nettedId;
	}

	public void setNettedId(Long nettedId) {
		this.nettedId = nettedId;
	}

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long receiptId;

    @Enumerated(EnumType.STRING)
    private Parent parentId; // who initiated cash flow

    private String distributorId;
    private Long nseceId;
    private String fundHouseId;

    private BigDecimal amount;
    private Long nettedId;

    public enum Parent {
        NSECE, FUND_HOUSE, DISTRIBUTOR
    }
}
