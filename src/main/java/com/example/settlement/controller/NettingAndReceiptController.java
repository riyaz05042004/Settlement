package com.example.settlement.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.settlement.model.DistributorNettedResult;
import com.example.settlement.model.FundingHouseNettingResult;
import com.example.settlement.model.SettlementReceipt;
import com.example.settlement.repository.DistributorNettedResultRepository;
import com.example.settlement.repository.FundingHouseNettingResultRepository;
import com.example.settlement.repository.SettlementReceiptRepository;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * Simple controller exposing selected fields from three tables for front-end use.
 */
@RestController
@RequestMapping("/api")
public class NettingAndReceiptController {

    private final DistributorNettedResultRepository distributorRepo;
    private final FundingHouseNettingResultRepository fundHouseRepo;
    private final SettlementReceiptRepository receiptRepo;

    @Autowired
    public NettingAndReceiptController(DistributorNettedResultRepository distributorRepo,
            FundingHouseNettingResultRepository fundHouseRepo, SettlementReceiptRepository receiptRepo) {
        this.distributorRepo = distributorRepo;
        this.fundHouseRepo = fundHouseRepo;
        this.receiptRepo = receiptRepo;
    }

    @GetMapping("/distributor-netting-results")
    public List<DistributorDTO> getDistributorNettingResults() {
        return distributorRepo.findAll().stream().map(DistributorDTO::fromEntity).collect(Collectors.toList());
    }

    @GetMapping("/fund-house-netting-results")
    public List<FundingHouseDTO> getFundingHouseNettingResults() {
        return fundHouseRepo.findAll().stream().map(FundingHouseDTO::fromEntity).collect(Collectors.toList());
    }

    @GetMapping("/settlement-receipts")
    public List<ReceiptDTO> getSettlementReceipts() {
        return receiptRepo.findAll().stream().map(ReceiptDTO::fromEntity).collect(Collectors.toList());
    }

    /* ---------- DTO classes (expose only requested fields) ---------- */
    public static class DistributorDTO {
        public FundingHouseNettingResult.Type type;
        public java.math.BigDecimal amount;
        public Long nseceId;
        public Long distributorId;

        static DistributorDTO fromEntity(DistributorNettedResult e) {
            DistributorDTO d = new DistributorDTO();
            d.type = e.getType();
            d.amount = e.getAmount();
            d.nseceId = e.getNseceId();
            d.distributorId = Long.valueOf(e.getParticipantId());
            return d;
        }
    }

    public static class FundingHouseDTO {
        public FundingHouseNettingResult.Type type;
        public java.math.BigDecimal amount;
        public java.time.LocalDate settlementDate;
        public FundingHouseNettingResult.Status status;
        public Long nseceId;
        public Long fundHouseId;

        static FundingHouseDTO fromEntity(FundingHouseNettingResult e) {
            FundingHouseDTO d = new FundingHouseDTO();
            d.type = e.getType();
            d.amount = e.getAmount();
            d.settlementDate = e.getSettlementDate();
            d.status = e.getStatus();
            d.nseceId = e.getNseceId();
            d.fundHouseId = Long.valueOf(e.getParticipantId());
            return d;
        }
    }

    public static class ReceiptDTO {
        public Long receiptId;
        public SettlementReceipt.Parent parentId;
        public Long distributorId;
        public Long nseceId;
        public Long fundHouseId;
        public java.math.BigDecimal amount;

        static ReceiptDTO fromEntity(SettlementReceipt e) {
            ReceiptDTO d = new ReceiptDTO();
            d.receiptId = e.getReceiptId();
            d.parentId = e.getParentId();
            d.distributorId = Long.valueOf(e.getDistributorId());
            d.nseceId = e.getNseceId();
            d.fundHouseId = Long.valueOf(e.getFundHouseId());
            d.amount = e.getAmount();
            return d;
        }
    }
}
