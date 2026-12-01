package com.svetlecic.saldo.pricing.repository;

import com.svetlecic.saldo.pricing.domain.VehicleConsumption;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleConsumptionRepository extends JpaRepository<VehicleConsumption, Long> {

    List<VehicleConsumption> findAllByOrderByValidFromAsc();

    Optional<VehicleConsumption> findByVehicleIdAndValidFrom(Long vehicleId, LocalDate validFrom);
}
