package com.example.settlement.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.settlement.service.SettlementCompletionService;

@Service
public class SettlementCompletionScheduler {

    private final SettlementCompletionService completionService;

    public SettlementCompletionScheduler(SettlementCompletionService completionService) {
        this.completionService = completionService;
    }

    @Scheduled(fixedDelay = 10_000)
    public void checkSettlementCompletion() {
        completionService.markSettlementCompletedIfEligible();
    }
}
