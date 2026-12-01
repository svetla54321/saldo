package com.svetlecic.saldo.calendar.repository;

import com.svetlecic.saldo.calendar.domain.ScheduleRule;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRuleRepository extends JpaRepository<ScheduleRule, Long> {

    List<ScheduleRule> findAllByOrderByValidFromAsc();

    Optional<ScheduleRule> findFirstByOrderByValidFromDesc();
}
