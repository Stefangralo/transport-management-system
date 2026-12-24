create table operational_point (
    id                   bigint generated always as identity primary key,
    version              bigint           not null default 0,
    code                 varchar(40)      not null unique,
    name                 varchar(200)     not null,
    type                 varchar(30)      not null
        check (type in ('SUPPLIER', 'CENTRAL_WAREHOUSE', 'REGIONAL_WAREHOUSE', 'STORE', 'DEPOT')),
    street               varchar(200)     not null,
    postal_code          varchar(20)      not null,
    city                 varchar(120)     not null,
    country              varchar(2)       not null,
    latitude             double precision not null check (latitude between -90 and 90),
    longitude            double precision not null check (longitude between -180 and 180),
    timezone             varchar(60)      not null,
    loading_dock         boolean          not null,
    max_length_mm        integer check (max_length_mm > 0),
    max_height_mm        integer check (max_height_mm > 0),
    max_gross_weight_kg  integer check (max_gross_weight_kg > 0),
    active               boolean          not null,
    created_at           timestamptz      not null,
    updated_at           timestamptz      not null
);

-- Local time of the point. When ends_at is not after starts_at, the slot ends on the next day.
create table operational_point_hours (
    point_id   bigint      not null references operational_point (id),
    weekday    varchar(10) not null,
    starts_at  time        not null,
    ends_at    time        not null,
    primary key (point_id, weekday, starts_at)
);

create table vehicle (
    id               bigint generated always as identity primary key,
    version          bigint      not null default 0,
    plate            varchar(12) not null unique,
    type             varchar(20) not null check (type in ('RIGID', 'ARTICULATED')),
    gross_weight_kg  integer     not null,
    payload_kg       integer     not null check (payload_kg > 0 and payload_kg < gross_weight_kg),
    pallet_spaces    integer     not null check (pallet_spaces > 0),
    length_mm        integer     not null check (length_mm > 0),
    width_mm         integer     not null check (width_mm > 0),
    height_mm        integer     not null check (height_mm > 0),
    tail_lift        boolean     not null,
    base_point_id    bigint      not null references operational_point (id),
    active           boolean     not null,
    created_at       timestamptz not null,
    updated_at       timestamptz not null
);
create index on vehicle (base_point_id);

create table vehicle_temperature (
    vehicle_id   bigint      not null references vehicle (id),
    temperature  varchar(20) not null check (temperature in ('AMBIENT', 'CHILLED', 'FROZEN')),
    primary key (vehicle_id, temperature)
);

create table vehicle_downtime (
    id          bigint generated always as identity primary key,
    version     bigint      not null default 0,
    vehicle_id  bigint      not null references vehicle (id),
    reason      varchar(20) not null check (reason in ('MAINTENANCE', 'BREAKDOWN', 'INSPECTION', 'OTHER')),
    starts_at   timestamptz not null,
    ends_at     timestamptz not null check (ends_at > starts_at),
    created_at  timestamptz not null,
    updated_at  timestamptz not null
);
create index on vehicle_downtime (vehicle_id, starts_at);

create table driver (
    id             bigint generated always as identity primary key,
    version        bigint       not null default 0,
    code           varchar(40)  not null unique,
    name           varchar(200) not null,
    base_point_id  bigint       not null references operational_point (id),
    active         boolean      not null,
    created_at     timestamptz  not null,
    updated_at     timestamptz  not null
);
create index on driver (base_point_id);

create table driver_licence (
    driver_id   bigint     not null references driver (id),
    category    varchar(5) not null check (category in ('B', 'C1', 'C', 'CE')),
    expires_on  date       not null,
    primary key (driver_id, category)
);

-- Which vehicles each driver may drive.
create table driver_vehicle (
    driver_id   bigint not null references driver (id),
    vehicle_id  bigint not null references vehicle (id),
    primary key (driver_id, vehicle_id)
);
create index on driver_vehicle (vehicle_id);

-- Local time of the driver's base, with the same rule as operational_point_hours.
create table driver_shift (
    driver_id  bigint      not null references driver (id),
    weekday    varchar(10) not null,
    starts_at  time        not null,
    ends_at    time        not null,
    primary key (driver_id, weekday, starts_at)
);

-- Both days are included.
create table driver_absence (
    id          bigint generated always as identity primary key,
    version     bigint      not null default 0,
    driver_id   bigint      not null references driver (id),
    reason      varchar(20) not null check (reason in ('HOLIDAY', 'SICK_LEAVE', 'TRAINING', 'OTHER')),
    starts_on   date        not null,
    ends_on     date        not null check (ends_on >= starts_on),
    created_at  timestamptz not null,
    updated_at  timestamptz not null
);
create index on driver_absence (driver_id, starts_on);

create table transport_order (
    id                  bigint generated always as identity primary key,
    version             bigint      not null default 0,
    reference           varchar(40) not null unique,
    pickup_point_id     bigint      not null references operational_point (id),
    pickup_starts_at    timestamptz not null,
    pickup_ends_at      timestamptz not null check (pickup_ends_at > pickup_starts_at),
    delivery_point_id   bigint      not null references operational_point (id),
    delivery_starts_at  timestamptz not null,
    delivery_ends_at    timestamptz not null check (delivery_ends_at > delivery_starts_at),
    pallets             integer     not null check (pallets > 0),
    weight_kg           integer     not null check (weight_kg > 0),
    temperature         varchar(20) not null check (temperature in ('AMBIENT', 'CHILLED', 'FROZEN')),
    notes               varchar(1000),
    status              varchar(20) not null check (status in ('OPEN', 'CANCELLED')),
    created_at          timestamptz not null,
    updated_at          timestamptz not null,
    check (delivery_point_id <> pickup_point_id),
    check (delivery_ends_at > pickup_starts_at)
);
create index on transport_order (pickup_starts_at, reference);
create index on transport_order (pickup_point_id);
create index on transport_order (delivery_point_id);
