package com.svetlecic.saldo.pricing.helper;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.stream.Collectors.toSet;

import com.svetlecic.saldo.pricing.client.MinistryFuel;
import com.svetlecic.saldo.pricing.client.MinistryFuelData;
import com.svetlecic.saldo.pricing.client.MinistryPrice;
import com.svetlecic.saldo.pricing.client.MinistryStation;
import com.svetlecic.saldo.pricing.validator.FuelPriceValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jspecify.annotations.Nullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MinistryPriceSelector {

    public static final Set<Long> DIESEL_KINDS = Set.of(7L, 8L);

    private static final BigDecimal MIN_PRICE = new BigDecimal(FuelPriceValidator.MIN_PRICE);
    private static final BigDecimal MAX_PRICE = new BigDecimal(FuelPriceValidator.MAX_PRICE);
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    public static Optional<BigDecimal> dieselPrice(@NonNull MinistryFuelData data, @NonNull String location) {
        var dieselFuelIds = streamOf(data.fuels())
            .filter(fuel -> nonNull(fuel.kindId()) && DIESEL_KINDS.contains(fuel.kindId()))
            .map(MinistryFuel::id)
            .collect(toSet());
        var stations = streamOf(data.stations())
            .flatMap(station -> cheapestPrice(station, dieselFuelIds).stream()
                .map(price -> new StationPrice(normalize(station.place()), price)))
            .toList();
        var place = normalize(location);
        var local = stations.stream().filter(station -> station.place().equals(place)).toList();
        return median((local.isEmpty() ? stations : local).stream().map(StationPrice::price).toList());
    }

    private static Optional<BigDecimal> cheapestPrice(MinistryStation station, Set<Long> fuelIds) {
        return streamOf(station.prices())
            .filter(price -> fuelIds.contains(price.fuelId()))
            .map(MinistryPrice::price)
            .filter(price -> nonNull(price) && price.compareTo(MIN_PRICE) >= 0 && price.compareTo(MAX_PRICE) <= 0)
            .min(Comparator.naturalOrder());
    }

    private static Optional<BigDecimal> median(List<BigDecimal> prices) {
        if (prices.isEmpty()) {
            return Optional.empty();
        }
        var sorted = prices.stream().sorted().toList();
        var middle = sorted.size() / 2;
        var median = sorted.size() % 2 == 1
            ? sorted.get(middle)
            : sorted.get(middle - 1).add(sorted.get(middle)).divide(TWO, 3, RoundingMode.HALF_UP);
        return Optional.of(median.setScale(3, RoundingMode.HALF_UP));
    }

    private static String normalize(@Nullable String place) {
        return isNull(place) ? "" : place.strip().toLowerCase(Locale.ROOT);
    }

    private static <T> Stream<T> streamOf(@Nullable List<T> items) {
        return isNull(items) ? Stream.empty() : items.stream().filter(Objects::nonNull);
    }

    private record StationPrice(String place, BigDecimal price) {

    }
}
