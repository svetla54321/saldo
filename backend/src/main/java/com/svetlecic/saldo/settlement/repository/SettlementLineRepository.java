package com.svetlecic.saldo.settlement.repository;

import com.svetlecic.saldo.settlement.domain.SettlementLine;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SettlementLineRepository extends JpaRepository<SettlementLine, Long> {

    List<SettlementLine> findAllByDayBetween(LocalDate from, LocalDate to);

    @Query("""
        select new com.svetlecic.saldo.settlement.repository.SettlementLineCount(l.settlementId, count(l))
        from SettlementLine l
        group by l.settlementId
        """)
    List<SettlementLineCount> countBySettlement();
}
