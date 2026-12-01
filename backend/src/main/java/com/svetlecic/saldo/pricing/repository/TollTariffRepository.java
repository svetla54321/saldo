package com.svetlecic.saldo.pricing.repository;

import com.svetlecic.saldo.pricing.domain.TollTariff;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TollTariffRepository extends JpaRepository<TollTariff, Long> {

    List<TollTariff> findAllByOrderByValidFromAsc();
}
