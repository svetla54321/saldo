package com.svetlecic.saldo.calendar.helper;

import static java.util.stream.Collectors.toMap;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HolidayCalendar {

    private static final Map<MonthDay, String> FIXED = Map.ofEntries(
        Map.entry(MonthDay.of(1, 1), "Nova godina"),
        Map.entry(MonthDay.of(1, 6), "Bogojavljenje"),
        Map.entry(MonthDay.of(5, 1), "Praznik rada"),
        Map.entry(MonthDay.of(5, 30), "Dan državnosti"),
        Map.entry(MonthDay.of(6, 22), "Dan antifašističke borbe"),
        Map.entry(MonthDay.of(8, 5), "Dan pobjede i domovinske zahvalnosti"),
        Map.entry(MonthDay.of(8, 15), "Velika Gospa"),
        Map.entry(MonthDay.of(11, 1), "Svi sveti"),
        Map.entry(MonthDay.of(11, 18), "Dan sjećanja na žrtve Domovinskog rata"),
        Map.entry(MonthDay.of(12, 25), "Božić"),
        Map.entry(MonthDay.of(12, 26), "Sveti Stjepan"));

    private static final Map<Integer, Map<LocalDate, String>> BY_YEAR = new ConcurrentHashMap<>();

    public static Map<LocalDate, String> holidaysOf(int year) {
        return BY_YEAR.computeIfAbsent(year, HolidayCalendar::build);
    }

    public static Optional<String> holidayOn(@NonNull LocalDate day) {
        return Optional.ofNullable(holidaysOf(day.getYear()).get(day));
    }

    public static LocalDate easterSunday(int year) {
        var a = year % 19;
        var b = year / 100;
        var c = year % 100;
        var d = b / 4;
        var e = b % 4;
        var f = (b + 8) / 25;
        var g = (b - f + 1) / 3;
        var h = (19 * a + b - d - g + 15) % 30;
        var i = c / 4;
        var k = c % 4;
        var l = (32 + 2 * e + 2 * i - h - k) % 7;
        var m = (a + 11 * h + 22 * l) / 451;
        var month = (h + l - 7 * m + 114) / 31;
        var day = (h + l - 7 * m + 114) % 31 + 1;
        return LocalDate.of(year, month, day);
    }

    private static Map<LocalDate, String> build(int year) {
        var easter = easterSunday(year);
        var movable = Stream.of(
            Map.entry(easter, "Uskrs"),
            Map.entry(easter.plusDays(1), "Uskrsni ponedjeljak"),
            Map.entry(easter.plusDays(60), "Tijelovo"));
        var fixed = FIXED.entrySet().stream().map(entry -> Map.entry(entry.getKey().atYear(year), entry.getValue()));
        TreeMap<LocalDate, String> holidays = Stream.concat(fixed, movable)
            .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first + ", " + second, TreeMap::new));
        return holidays;
    }
}
