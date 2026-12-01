package com.svetlecic.saldo.settlement.mapper;

import com.svetlecic.saldo.calendar.mapper.CalendarMapper;
import com.svetlecic.saldo.settlement.domain.OpenPeriod;
import com.svetlecic.saldo.settlement.domain.Settlement;
import com.svetlecic.saldo.settlement.dto.SettlementPreviewResponse;
import com.svetlecic.saldo.settlement.dto.SettlementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = CalendarMapper.class)
public interface SettlementMapper {

    @Mapping(target = "id", source = "settlement.id")
    @Mapping(target = "cutoffDate", source = "settlement.cutoffDate")
    @Mapping(target = "amountDue", source = "settlement.amountDue")
    @Mapping(target = "amountPaid", source = "settlement.amountPaid")
    @Mapping(target = "paidOn", source = "settlement.paidOn")
    @Mapping(target = "payer", source = "settlement.payer")
    @Mapping(target = "carryOver", source = "settlement.carryOver")
    @Mapping(target = "note", source = "settlement.note")
    @Mapping(target = "tripCount", source = "tripCount")
    SettlementResponse toSettlementResponse(Settlement settlement, long tripCount);

    @Mapping(target = "openFrom", source = "from")
    @Mapping(target = "cutoffDate", source = "to")
    @Mapping(target = "amountDue", source = "balance")
    @Mapping(target = "payer", expression = "java(period.payer())")
    SettlementPreviewResponse toSettlementPreviewResponse(OpenPeriod period);
}
