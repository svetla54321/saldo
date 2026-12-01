package com.svetlecic.saldo.pricing.repository;

import com.svetlecic.saldo.pricing.domain.FuelPrice;
import com.svetlecic.saldo.pricing.domain.FuelPriceStatus;
import com.svetlecic.saldo.pricing.domain.FuelType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuelPriceRepository extends JpaRepository<FuelPrice, Long> {

    List<FuelPrice> findAllByStatusOrderByValidFromAsc(FuelPriceStatus status);

    List<FuelPrice> findAllByStatusInOrderByValidFromDescIdDesc(Collection<FuelPriceStatus> statuses);

    List<FuelPrice> findAllByFuelTypeAndStatus(FuelType fuelType, FuelPriceStatus status);

    Optional<FuelPrice> findByFuelTypeAndValidFromAndStatus(FuelType fuelType, LocalDate validFrom,
        FuelPriceStatus status);

    Optional<FuelPrice> findFirstByFuelTypeAndStatusAndValidFromLessThanEqualOrderByValidFromDesc(FuelType fuelType,
        FuelPriceStatus status, LocalDate day);

    Optional<FuelPrice> findFirstByFuelTypeAndStatusOrderByIdDesc(FuelType fuelType, FuelPriceStatus status);

    long countByFuelTypeAndStatus(FuelType fuelType, FuelPriceStatus status);
}
