package com.example.settlement.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.settlement.model.FundingHouseNettingResult;
import com.example.settlement.model.FundingHouseNettingResultId;

@Repository
public interface FundingHouseNettingResultRepository
        extends JpaRepository<FundingHouseNettingResult,FundingHouseNettingResultId>,
                SettlementInstructionRepository<FundingHouseNettingResult> {

    @Override
    @Transactional
    @Query(value = """
        SELECT * FROM netting.fund_house_netting_result
        WHERE status = 'CALCULATED'
        AND (lease_expiry IS NULL OR lease_expiry < NOW())
    
        LIMIT 1
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    FundingHouseNettingResult findNextForSettlement();
    @Query("""
    	    select count(f) > 0
    	    from FundingHouseNettingResult f
    	    where f.status in :statuses
    	      and (f.leaseExpiry is null or f.leaseExpiry < :now)
    	""")
    	boolean existsBlocking(
    	    @Param("statuses") List<String> statuses,
    	    @Param("now") LocalDateTime now
    	);
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
        UPDATE netting.fund_house_netting_result
        SET status = :status
        WHERE fund_house_id = :id
    """, nativeQuery = true)
    void updateStatus(
        @Param("id") String id,
        @Param("status") String status
    );
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
        UPDATE netting.fund_house_netting_result
        SET status = 'INITIATED',
            broker_node_id = :brokerNodeId,
            lease_id = :leaseId,
            lease_expiry = :leaseExpiry
        WHERE fund_house_id = :id
    """, nativeQuery = true)
    void updateInitiated(
        @Param("id") String id,
        @Param("brokerNodeId") String brokerNodeId,
        @Param("leaseId") String leaseId,
        @Param("leaseExpiry") LocalDateTime leaseExpiry
    );


}
