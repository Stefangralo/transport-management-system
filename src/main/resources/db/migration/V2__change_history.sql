-- Hibernate Envers: one row per change. revtype is 0 for insert, 1 for update and 2 for delete.
create sequence revinfo_seq increment by 50;
create table revinfo (
    rev       integer primary key,
    revtstmp  bigint
);

create table operational_point_aud (
    id                   bigint not null,
    rev                  integer not null references revinfo (rev),
    revtype              smallint,
    code                 varchar(40),
    name                 varchar(200),
    type                 varchar(30),
    street               varchar(200),
    postal_code          varchar(20),
    city                 varchar(120),
    country              varchar(2),
    latitude             double precision,
    longitude            double precision,
    timezone             varchar(60),
    loading_dock         boolean,
    max_length_mm        integer,
    max_height_mm        integer,
    max_gross_weight_kg  integer,
    active               boolean,
    created_at           timestamptz,
    updated_at           timestamptz,
    primary key (rev, id)
);
create index on operational_point_aud (id);

create table vehicle_aud (
    id               bigint not null,
    rev              integer not null references revinfo (rev),
    revtype          smallint,
    plate            varchar(12),
    type             varchar(20),
    gross_weight_kg  integer,
    payload_kg       integer,
    pallet_spaces    integer,
    length_mm        integer,
    width_mm         integer,
    height_mm        integer,
    tail_lift        boolean,
    base_point_id    bigint,
    active           boolean,
    created_at       timestamptz,
    updated_at       timestamptz,
    primary key (rev, id)
);
create index on vehicle_aud (id);

create table vehicle_downtime_aud (
    id          bigint not null,
    rev         integer not null references revinfo (rev),
    revtype     smallint,
    vehicle_id  bigint,
    reason      varchar(20),
    starts_at   timestamptz,
    ends_at     timestamptz,
    created_at  timestamptz,
    updated_at  timestamptz,
    primary key (rev, id)
);
create index on vehicle_downtime_aud (id);

create table driver_aud (
    id             bigint not null,
    rev            integer not null references revinfo (rev),
    revtype        smallint,
    code           varchar(40),
    name           varchar(200),
    base_point_id  bigint,
    active         boolean,
    created_at     timestamptz,
    updated_at     timestamptz,
    primary key (rev, id)
);
create index on driver_aud (id);

create table driver_absence_aud (
    id          bigint not null,
    rev         integer not null references revinfo (rev),
    revtype     smallint,
    driver_id   bigint,
    reason      varchar(20),
    starts_on   date,
    ends_on     date,
    created_at  timestamptz,
    updated_at  timestamptz,
    primary key (rev, id)
);
create index on driver_absence_aud (id);

create table transport_order_aud (
    id                  bigint not null,
    rev                 integer not null references revinfo (rev),
    revtype             smallint,
    reference           varchar(40),
    pickup_point_id     bigint,
    pickup_starts_at    timestamptz,
    pickup_ends_at      timestamptz,
    delivery_point_id   bigint,
    delivery_starts_at  timestamptz,
    delivery_ends_at    timestamptz,
    pallets             integer,
    weight_kg           integer,
    temperature         varchar(20),
    notes               varchar(1000),
    status              varchar(20),
    created_at          timestamptz,
    updated_at          timestamptz,
    primary key (rev, id)
);
create index on transport_order_aud (id);

-- Lists inside a record: a row for each element that was added (0) or removed (2). A changed element is both.
-- Envers needs setordinal to tell rows apart; it has no meaning.

create table operational_point_hours_aud (
    rev         integer not null references revinfo (rev),
    revtype     smallint not null,
    setordinal  integer not null,
    point_id    bigint not null,
    weekday     varchar(10),
    starts_at   time,
    ends_at     time,
    primary key (rev, revtype, setordinal, point_id)
);
create index on operational_point_hours_aud (point_id);

create table driver_licence_aud (
    rev         integer not null references revinfo (rev),
    revtype     smallint not null,
    setordinal  integer not null,
    driver_id   bigint not null,
    category    varchar(5),
    expires_on  date,
    primary key (rev, revtype, setordinal, driver_id)
);
create index on driver_licence_aud (driver_id);

create table driver_shift_aud (
    rev         integer not null references revinfo (rev),
    revtype     smallint not null,
    setordinal  integer not null,
    driver_id   bigint not null,
    weekday     varchar(10),
    starts_at   time,
    ends_at     time,
    primary key (rev, revtype, setordinal, driver_id)
);
create index on driver_shift_aud (driver_id);

create table vehicle_temperature_aud (
    rev          integer not null references revinfo (rev),
    revtype      smallint,
    vehicle_id   bigint not null,
    temperature  varchar(20) not null,
    primary key (rev, vehicle_id, temperature)
);
create index on vehicle_temperature_aud (vehicle_id);

create table driver_vehicle_aud (
    rev         integer not null references revinfo (rev),
    revtype     smallint,
    driver_id   bigint not null,
    vehicle_id  bigint not null,
    primary key (rev, driver_id, vehicle_id)
);
create index on driver_vehicle_aud (driver_id);
