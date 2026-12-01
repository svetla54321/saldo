package com.svetlecic.saldo.pricing.repository;

import com.svetlecic.saldo.pricing.domain.Vehicle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findAllByOrderByIdAsc();
}
