package com.svetlecic.saldo.calendar.repository;

import com.svetlecic.saldo.calendar.domain.Absence;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    List<Absence> findAllByOrderByStartDateDesc();

    List<Absence> findAllByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate to, LocalDate from);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Absence a where a.id = :id")
    int deleteByIdReturningCount(@Param("id") long id);
}
