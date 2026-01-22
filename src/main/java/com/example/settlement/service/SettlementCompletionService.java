package com.example.settlement.service;

import com.example.settlement.model.SettlementDateControl;
import com.example.settlement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SettlementCompletionService {

    private static final List<String> BLOCKING_STATUSES =
            List.of("NETTED", "INITIATED");

    private final DistributorNettedResultRepository distributorRepo;
    private final FundingHouseNettingResultRepository fundingRepo;
    private final SettlementDateControlRepository controlRepo;

    public SettlementCompletionService(
            DistributorNettedResultRepository distributorRepo,
            FundingHouseNettingResultRepository fundingRepo,
            SettlementDateControlRepository controlRepo
    ) {
        this.distributorRepo = distributorRepo;
        this.fundingRepo = fundingRepo;
        this.controlRepo = controlRepo;
    }

    @Transactional
    public void markSettlementCompletedIfEligible() {

        LocalDateTime now = LocalDateTime.now();

        boolean hasPendingDistributor =
                distributorRepo.existsBlocking(BLOCKING_STATUSES, now);

        boolean hasPendingFundingHouse =
                fundingRepo.existsBlocking(BLOCKING_STATUSES, now);

        // If ANY pending rows exist → settlement not complete
        if (hasPendingDistributor || hasPendingFundingHouse) {
            return;
        }

        LocalDate settlementDate = LocalDate.now();

        SettlementDateControl control =
                controlRepo.findBySettlementDate(settlementDate)
                        .orElseGet(() ->
                                new SettlementDateControl(settlementDate, "COMPLETED")
                        );

        control.setStatus("COMPLETED");
        controlRepo.save(control);
    }
}
