package com.example.settlement.service;

import com.example.settlement.exception.InsufficientBalanceException;
import com.example.settlement.exception.SettlementException;
import com.example.settlement.model.SEExceptionOutbox;
import com.example.settlement.repository.SEExceptionOutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class ExceptionOutboxService {

 private final ObjectMapper objectMapper = new ObjectMapper();
    private final SEExceptionOutboxRepository repository;

    public ExceptionOutboxService(SEExceptionOutboxRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void save(SettlementException ex, String id) {

        try {
            System.out.println("OUTBOX: Saving exception for ID: " + id + ", Error: " + ex.getErrorCode().name());
            log.info("Saving exception to outbox for instruction_id: {}, error_code: {}", id, ex.getErrorCode().name());
            
            String payload = objectMapper.writeValueAsString(
                Map.of(
                    "instruction_id", id,
                    "error_code", ex.getErrorCode().name(),
                    "severity", ex.getErrorCode().getSeverity(),
                    "description", ex.getMessage()
                )
            );

            SEExceptionOutbox entity = SEExceptionOutbox.builder()
                    .id(UUID.randomUUID())
                    .payload(payload)
                    .status("PENDING")
                    .build();

            SEExceptionOutbox saved = repository.save(entity);
            System.out.println("OUTBOX: Successfully saved with UUID: " + saved.getId());
            log.info("Successfully saved exception to outbox with id: {}", saved.getId());

        } catch (Exception e) {
            System.out.println("OUTBOX ERROR: Failed to save - " + e.getMessage());
            log.error("Failed to persist exception outbox for instruction_id: {}", id, e);
            throw new RuntimeException("Failed to save exception", e);
        }
    }

    public void save(InsufficientBalanceException ex, String id) {
        System.out.println("OUTBOX: Converting InsufficientBalanceException for ID: " + id);
        SettlementException settlementEx = new SettlementException(
            com.example.settlement.exception.SettlementErrorCode.ST001,
            ex.getMessage()
        );
        save(settlementEx, id);
    }
}
