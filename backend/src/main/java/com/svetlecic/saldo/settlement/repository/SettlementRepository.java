package com.svetlecic.saldo.settlement.repository;

import com.svetlecic.saldo.settlement.domain.Settlement;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    Optional<Settlement> findFirstByOrderByCutoffDateDesc();

    List<Settlement> findAllByOrderByCutoffDateDesc();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Settlement s where s.id = :id")
    int deleteByIdReturningCount(@Param("id") long id);
}
