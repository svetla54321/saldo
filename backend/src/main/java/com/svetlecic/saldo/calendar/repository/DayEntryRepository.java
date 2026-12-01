package com.svetlecic.saldo.calendar.repository;

import com.svetlecic.saldo.calendar.domain.DayEntry;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DayEntryRepository extends JpaRepository<DayEntry, Long> {

    List<DayEntry> findAllByDayBetween(LocalDate from, LocalDate to);

    Optional<DayEntry> findByDay(LocalDate day);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from DayEntry e where e.day = :day")
    int deleteByDay(@Param("day") LocalDate day);
}
