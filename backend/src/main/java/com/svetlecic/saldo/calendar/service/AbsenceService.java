package com.svetlecic.saldo.calendar.service;

import com.svetlecic.saldo.calendar.domain.Absence;
import com.svetlecic.saldo.calendar.dto.AbsenceRequest;
import com.svetlecic.saldo.calendar.dto.AbsenceResponse;
import com.svetlecic.saldo.calendar.exception.AbsenceNotFoundException;
import com.svetlecic.saldo.calendar.mapper.CalendarMapper;
import com.svetlecic.saldo.calendar.repository.AbsenceRepository;
import com.svetlecic.saldo.calendar.validator.AbsenceValidator;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AbsenceService {

    private final AbsenceRepository absenceRepository;
    private final CalendarMapper calendarMapper;
    private final AbsenceValidator absenceValidator;

    @Transactional(readOnly = true)
    public List<AbsenceResponse> getAbsences() {

        return calendarMapper.toAbsenceResponses(absenceRepository.findAllByOrderByStartDateDesc());
    }

    @Transactional
    public AbsenceResponse create(@NonNull AbsenceRequest request) {

        absenceValidator.validate(request);
        var absence = absenceRepository.save(new Absence(request.person(), request.type(), request.startDate(),
            request.endDate(), request.note()));
        log.info("Added absence {} from {} to {}", absence.getId(), request.startDate(), request.endDate());
        return calendarMapper.toAbsenceResponse(absence);
    }

    @Transactional
    public void delete(long id) {

        if (absenceRepository.deleteByIdReturningCount(id) == 0) {
            throw new AbsenceNotFoundException(id);
        }
        log.info("Deleted absence {}", id);
    }
}
