package com.example.settlement.model;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DistributorNettingResultId implements Serializable {

    private String distributorId;
    private LocalDate settlementDate;
}
