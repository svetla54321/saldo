create table app_settings (
    id                     bigint generated always as identity primary key,
    version                bigint        not null,
    created_at             timestamptz   not null,
    updated_at             timestamptz   not null,
    tracking_start         date          not null,
    opening_balance        numeric(10,2) not null,
    my_share               numeric(5,4)  not null,
    fuel_auto_apply        boolean       not null,
    last_fuel_check_at     timestamptz,
    last_fuel_check_failed boolean       not null,
    constraint ck_app_settings_my_share check (my_share between 0 and 1)
);

create table vehicle (
    id           bigint generated always as identity primary key,
    version      bigint      not null,
    created_at   timestamptz not null,
    updated_at   timestamptz not null,
    owner        text        not null,
    name         text        not null,
    fuel_type    text        not null,
    toll_profile text        not null,
    constraint uq_vehicle_owner unique (owner),
    constraint ck_vehicle_owner check (owner in ('ME', 'COLLEAGUE')),
    constraint ck_vehicle_fuel_type check (fuel_type in ('DIESEL', 'PETROL')),
    constraint ck_vehicle_toll_profile check (toll_profile in ('STANDARD', 'PREPAID'))
);

create table vehicle_consumption (
    id               bigint generated always as identity primary key,
    version          bigint       not null,
    created_at       timestamptz  not null,
    updated_at       timestamptz  not null,
    vehicle_id       bigint       not null,
    valid_from       date         not null,
    liters_per_100km numeric(4,2) not null,
    constraint fk_vehicle_consumption_vehicle foreign key (vehicle_id) references vehicle (id) on delete cascade,
    constraint uq_vehicle_consumption_vehicle_valid_from unique (vehicle_id, valid_from)
);

create table route_distance (
    id            bigint generated always as identity primary key,
    version       bigint       not null,
    created_at    timestamptz  not null,
    updated_at    timestamptz  not null,
    valid_from    date         not null,
    round_trip_km numeric(5,1) not null,
    constraint uq_route_distance_valid_from unique (valid_from)
);

create table toll_tariff (
    id                bigint generated always as identity primary key,
    version           bigint       not null,
    created_at        timestamptz  not null,
    updated_at        timestamptz  not null,
    profile           text         not null,
    valid_from        date         not null,
    base_one_way      numeric(6,2) not null,
    discount          numeric(6,4) not null,
    seasonal_discount numeric(6,4),
    constraint uq_toll_tariff_profile_valid_from unique (profile, valid_from),
    constraint ck_toll_tariff_profile check (profile in ('STANDARD', 'PREPAID'))
);

create table fuel_price (
    id         bigint generated always as identity primary key,
    version    bigint       not null,
    created_at timestamptz  not null,
    updated_at timestamptz  not null,
    fuel_type  text         not null,
    valid_from date         not null,
    price      numeric(5,3) not null,
    source     text         not null,
    status     text         not null,
    fetched_at timestamptz,
    constraint ck_fuel_price_fuel_type check (fuel_type in ('DIESEL', 'PETROL')),
    constraint ck_fuel_price_source check (source in ('MANUAL', 'MINISTRY')),
    constraint ck_fuel_price_status check (status in ('ACTIVE', 'PROPOSED', 'REJECTED'))
);

create unique index uq_fuel_price_active on fuel_price (fuel_type, valid_from) where status = 'ACTIVE';

create table schedule_rule (
    id         bigint generated always as identity primary key,
    version    bigint      not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    valid_from date        not null,
    valid_to   date,
    weekdays   text        not null,
    driver     text        not null,
    constraint uq_schedule_rule_valid_from unique (valid_from),
    constraint ck_schedule_rule_driver check (driver in ('ME', 'COLLEAGUE')),
    constraint ck_schedule_rule_dates check (valid_to is null or valid_to >= valid_from)
);

create table absence (
    id         bigint generated always as identity primary key,
    version    bigint      not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    person     text        not null,
    type       text        not null,
    start_date date        not null,
    end_date   date        not null,
    note       text,
    constraint ck_absence_person check (person in ('ME', 'COLLEAGUE')),
    constraint ck_absence_type check (type in ('VACATION', 'SICK_LEAVE', 'REMOTE', 'OTHER')),
    constraint ck_absence_dates check (end_date >= start_date)
);

create table day_entry (
    id          bigint generated always as identity primary key,
    version     bigint      not null,
    created_at  timestamptz not null,
    updated_at  timestamptz not null,
    day         date        not null,
    status      text        not null,
    driver      text,
    direction   text,
    km          numeric(5,1),
    toll_payer  text,
    fuel_amount numeric(8,2),
    toll_amount numeric(8,2),
    note        text,
    constraint uq_day_entry_day unique (day),
    constraint ck_day_entry_status check (status in ('DRIVEN', 'SKIPPED')),
    constraint ck_day_entry_driven check (status = 'SKIPPED' or (driver is not null and direction is not null))
);

create table settlement (
    id          bigint generated always as identity primary key,
    version     bigint        not null,
    created_at  timestamptz   not null,
    updated_at  timestamptz   not null,
    cutoff_date date          not null,
    amount_due  numeric(10,2) not null,
    amount_paid numeric(10,2) not null,
    paid_on     date          not null,
    payer       text          not null,
    carry_over  numeric(10,2) not null,
    note        text,
    constraint uq_settlement_cutoff_date unique (cutoff_date),
    constraint ck_settlement_payer check (payer in ('ME', 'COLLEAGUE')),
    constraint ck_settlement_amount_paid check (amount_paid > 0)
);

create table settlement_line (
    id            bigint generated always as identity primary key,
    version       bigint        not null,
    created_at    timestamptz   not null,
    updated_at    timestamptz   not null,
    settlement_id bigint        not null,
    day           date          not null,
    driver        text          not null,
    direction     text          not null,
    km            numeric(5,1)  not null,
    liters        numeric(12,6) not null,
    fuel_price    numeric(5,3)  not null,
    fuel          numeric(12,6) not null,
    toll_per_pass numeric(6,2)  not null,
    passes        integer       not null,
    toll          numeric(8,2)  not null,
    total         numeric(12,6) not null,
    my_share      numeric(12,6) not null,
    paid_by_me    numeric(12,6) not null,
    my_net        numeric(12,6) not null,
    constraint fk_settlement_line_settlement foreign key (settlement_id) references settlement (id) on delete cascade,
    constraint uq_settlement_line_day unique (day)
);

create index ix_settlement_line_settlement_id on settlement_line (settlement_id);
