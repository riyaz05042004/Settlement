package com.example.settlement.model;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class FundingHouseNettingResultId implements Serializable {

    private String fundHouseId;
    private LocalDate settlementDate;
}

