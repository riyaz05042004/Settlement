package com.example.settlement.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import com.example.settlement.exception.SettlementErrorCode;
import com.example.settlement.service.ExceptionOutboxService;
import com.example.settlement.exception.InsufficientBalanceException;
import com.example.settlement.exception.InvalidSettlementStateException;
import com.example.settlement.exception.SettlementException;
import com.example.settlement.model.FundingHouseNettingResult;
import com.example.settlement.model.SettlementInstruction;
import com.example.settlement.repository.SettlementInstructionRepository;
import com.example.settlement.utils.LeaseUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j

public abstract class AbstractSettlementWorkerService<T extends SettlementInstruction> {

    protected final JpaRepository<T, ?> repo;
    protected final SettlementInstructionRepository<T> settlementRepo;
    protected final CashMovementService cashService;
    protected final ReceiptLedgerService receiptService;
    protected final LeaseUtil leaseUtil;


    @Autowired
    protected ExceptionOutboxService exceptionOutboxService;
    
    protected AbstractSettlementWorkerService(
            JpaRepository<T, ?> repo,
            SettlementInstructionRepository<T> settlementRepo,
            CashMovementService cashService,
            ReceiptLedgerService receiptService,
            LeaseUtil leaseUtil
    ) {
        this.repo = repo;
        this.settlementRepo = settlementRepo;
        this.cashService = cashService;
        this.receiptService = receiptService;
        this.leaseUtil = leaseUtil;
    }

    public void process(String brokerNodeId) {

        T instruction = claimForSettlement(brokerNodeId);
        if (instruction == null) return;

        try {
            System.out.println("[SETTLEMENT] Starting cash movement for: " + instruction.getId());
            cashService.moveCash(instruction);
            
            System.out.println("[SETTLEMENT] Starting receipt generation for: " + instruction.getId());
            receiptService.generateReceiptAndLedger(instruction);
            
            System.out.println("[SETTLEMENT] Marking as SETTLED: " + instruction.getId());
            markSettled(instruction.getId());
            
            System.out.println("[SETTLEMENT] Successfully completed: " + instruction.getId());

         } catch (InsufficientBalanceException e) {
            System.out.println("[SETTLEMENT] InsufficientBalanceException for: " + instruction.getId() + " - " + e.getMessage());
            log.error("InsufficientBalanceException for instruction: {}", instruction.getId(), e);
            exceptionOutboxService.save(e, instruction.getId());
            markFailed(instruction.getId());

        } catch (SettlementException e) {
            System.out.println("[SETTLEMENT] SettlementException for: " + instruction.getId() + " - " + e.getMessage());
            log.error("SettlementException for instruction: {}", instruction.getId(), e);
            exceptionOutboxService.save(e, instruction.getId());
            markFailed(instruction.getId());
            throw e;

        } catch (Exception e) {
            System.out.println("[SETTLEMENT] General Exception for: " + instruction.getId() + " - " + e.getMessage());
            log.error("General Exception for instruction: {}", instruction.getId(), e);
            exceptionOutboxService.save(
                new SettlementException(
                    com.example.settlement.exception.SettlementErrorCode.ST003,
                    e.getMessage()
                ),
                instruction.getId()
            );
            markFailed(instruction.getId());
            throw e;
        }
    }

    

//    @Transactional
//    protected T claimForSettlement(String brokerNodeId) {
//
//        T instruction = settlementRepo.findNextForSettlement();
//        if (instruction == null) return null;
//        if (instruction.getStatus() == FundingHouseNettingResult.Status.SETTLED ||
//            instruction.getStatus() == FundingHouseNettingResult.Status.FAILED) {
//            return null;
//        }
//
//        if (instruction.getStatus() != FundingHouseNettingResult.Status.NETTED) {
//            throw new InvalidSettlementStateException(
//                "Invalid state: " + instruction.getStatus()
//            );
//        }
//
//        instruction.setStatus(FundingHouseNettingResult.Status.INITIATED);
//        instruction.setBrokerNodeId(brokerNodeId);
//        instruction.setLeaseId(UUID.randomUUID().toString());
//        instruction.setLeaseExpiry(
//            LocalDateTime.now().plusSeconds(leaseUtil.getLeaseSeconds())
//        );
//
//        return repo.save(instruction);
//    }
    @Transactional
    protected T claimForSettlement(String brokerNodeId) {

        T instruction = settlementRepo.findNextForSettlement();
        if (instruction == null) {
            System.out.println("[SETTLEMENT] No records found with CALCULATED status");
            return null;
        }

        System.out.println("[SETTLEMENT] Found instruction: " + instruction.getId() + ", claiming for processing");
        
        settlementRepo.updateInitiated(
            instruction.getId(),
            brokerNodeId,
            UUID.randomUUID().toString(),
            LocalDateTime.now().plusSeconds(leaseUtil.getLeaseSeconds())
        );

        System.out.println("[SETTLEMENT] Updated status to INITIATED for: " + instruction.getId());
        return instruction;
    }


//    @Transactional
//    protected void markSettled(Long id) {
//        T instruction = repo.findById(id)
//            .orElseThrow(() -> new RuntimeException("Not found: " + id));
//        instruction.setStatus(FundingHouseNettingResult.Status.SETTLED);
//        repo.save(instruction);
//    }
//
//    @Transactional
//    protected void markFailed(Long id) {
//        T instruction = repo.findById(id)
//            .orElseThrow(() -> new RuntimeException("Not found: " + id));
//        instruction.setStatus(FundingHouseNettingResult.Status.FAILED);
//        repo.save(instruction);
//    }
    protected void markSettled(String id) {
        settlementRepo.updateStatus(id, "SETTLED");
    }

    protected void markFailed(String id) {
        settlementRepo.updateStatus(id, "FAILED");
    }

}