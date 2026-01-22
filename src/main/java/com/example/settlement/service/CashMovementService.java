package com.example.settlement.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.settlement.model.CashAccount;
import com.example.settlement.model.FundingHouseNettingResult;
import com.example.settlement.model.SettlementInstruction;
import com.example.settlement.repository.CashAccountRepository;

@Service
public class CashMovementService {

    private final CashAccountRepository accountRepo;

    public CashMovementService(CashAccountRepository accountRepo) {
        this.accountRepo = accountRepo;
    }

    @Transactional
    public void moveCash(SettlementInstruction instruction) {

        System.out.println("[CASH] Looking for NSE account with ID: " + instruction.getNseceId());
        CashAccount nse =
            accountRepo.findByOwnerTypeAndOwnerId(
                CashAccount.OwnerType.NSECE,
                String.valueOf(instruction.getNseceId())
            );

        System.out.println("[CASH] Looking for participant account with type: " + instruction.getParticipantType() + ", ID: " + instruction.getParticipantId());
        CashAccount participant =
            accountRepo.findByOwnerTypeAndOwnerId(
                CashAccount.OwnerType.valueOf(
                    instruction.getParticipantType().name()
                ),
                instruction.getParticipantId()
            );

        if (nse == null) {
            System.out.println("[CASH] ERROR: NSE account not found for ID: " + instruction.getNseceId());
            throw new RuntimeException("NSE account not found: " + instruction.getNseceId());
        }
        
        if (participant == null) {
            System.out.println("[CASH] ERROR: Participant account not found for ID: " + instruction.getParticipantId());
            throw new RuntimeException("Participant account not found: " + instruction.getParticipantId());
        }

        BigDecimal amt = instruction.getAmount();
        System.out.println("[CASH] Moving amount: " + amt + ", Type: " + instruction.getType());

        if (instruction.getType() ==  FundingHouseNettingResult.Type.PAY_IN) {
            System.out.println("[CASH] PAY_IN: Debiting participant, crediting NSE");
            participant.debit(amt);
            nse.credit(amt);
        } else {
            System.out.println("[CASH] PAY_OUT: Debiting NSE, crediting participant");
            nse.debit(amt);
            participant.credit(amt);
        }

        System.out.println("[CASH] Saving accounts");
        accountRepo.save(participant);
        accountRepo.save(nse);
        System.out.println("[CASH] Cash movement completed successfully");
    }
}