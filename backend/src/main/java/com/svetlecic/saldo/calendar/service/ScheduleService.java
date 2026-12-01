package com.svetlecic.saldo.calendar.service;

import com.svetlecic.saldo.calendar.domain.ScheduleRule;
import com.svetlecic.saldo.calendar.dto.ScheduleRuleRequest;
import com.svetlecic.saldo.calendar.dto.ScheduleRuleResponse;
import com.svetlecic.saldo.calendar.exception.ScheduleRuleConflictException;
import com.svetlecic.saldo.calendar.mapper.CalendarMapper;
import com.svetlecic.saldo.calendar.repository.ScheduleRuleRepository;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRuleRepository scheduleRuleRepository;
    private final CalendarMapper calendarMapper;

    @Transactional(readOnly = true)
    public List<ScheduleRuleResponse> getScheduleRules() {

        return calendarMapper.toScheduleRuleResponses(scheduleRuleRepository.findAllByOrderByValidFromAsc());
    }

    @Transactional
    public ScheduleRuleResponse addScheduleRule(@NonNull ScheduleRuleRequest request) {

        var current = scheduleRuleRepository.findFirstByOrderByValidFromDesc();
        if (current.isPresent() && current.get().getValidFrom().equals(request.validFrom())) {
            current.get().change(request.weekdays(), request.driver());
            log.info("Changed schedule starting {}", request.validFrom());
            return calendarMapper.toScheduleRuleResponse(current.get());
        }
        if (current.isPresent() && request.validFrom().isBefore(current.get().getValidFrom())) {
            throw new ScheduleRuleConflictException(request.validFrom(), current.get().getValidFrom());
        }
        current.ifPresent(rule -> rule.endOn(request.validFrom().minusDays(1)));
        var rule = scheduleRuleRepository.save(new ScheduleRule(request.validFrom(), request.weekdays(), request.driver()));
        log.info("Added schedule {} starting {}", rule.getId(), request.validFrom());
        return calendarMapper.toScheduleRuleResponse(rule);
    }
}
