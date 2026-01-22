package com.example.settlement.repository;

import com.example.settlement.model.SettlementDateControl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface SettlementDateControlRepository
        extends JpaRepository<SettlementDateControl, LocalDate> {

	 Optional<SettlementDateControl> findBySettlementDate(LocalDate settlementDate);
}
