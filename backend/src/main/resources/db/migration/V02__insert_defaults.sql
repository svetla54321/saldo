insert into app_settings (version, created_at, updated_at, tracking_start, opening_balance, my_share, fuel_auto_apply,
                          last_fuel_check_failed)
values (0, now(), now(), date '2026-10-13', 0, 0.5, false, false);

insert into vehicle (version, created_at, updated_at, owner, name, fuel_type, toll_profile)
values (0, now(), now(), 'COLLEAGUE', 'Škoda Octavia 2.0 TDI', 'DIESEL', 'PREPAID'),
       (0, now(), now(), 'ME', 'Audi A4 2.0 TDI', 'DIESEL', 'STANDARD');

insert into vehicle_consumption (version, created_at, updated_at, vehicle_id, valid_from, liters_per_100km)
select 0, now(), now(), id, date '2026-10-13', case owner when 'COLLEAGUE' then 3.8 else 5.0 end
from vehicle;

insert into route_distance (version, created_at, updated_at, valid_from, round_trip_km)
values (0, now(), now(), date '2026-10-13', 75.0);

insert into toll_tariff (version, created_at, updated_at, profile, valid_from, base_one_way, discount, seasonal_discount)
values (0, now(), now(), 'STANDARD', date '2026-01-01', 1.70, 0.2174, null),
       (0, now(), now(), 'PREPAID', date '2026-01-01', 1.70, 0.2174, 0.3348);

insert into fuel_price (version, created_at, updated_at, fuel_type, valid_from, price, source, status)
values (0, now(), now(), 'DIESEL', date '2026-10-06', 1.84, 'MANUAL', 'ACTIVE');

insert into schedule_rule (version, created_at, updated_at, valid_from, weekdays, driver)
values (0, now(), now(), date '2026-10-13', 'MONDAY,TUESDAY,THURSDAY', 'COLLEAGUE');
