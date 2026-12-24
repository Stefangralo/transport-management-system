-- TEST DATA: every company, person, plate and address is made up. Only the cities are real, and the
-- coordinates are just somewhere near them.
insert into operational_point (code, name, type, street, postal_code, city, country, latitude, longitude, timezone,
                               loading_dock, max_length_mm, max_height_mm, max_gross_weight_kg,
                               active, created_at, updated_at) values
    ('SUP-VINEYARD', 'Test Vineyard',                     'SUPPLIER',           'Test Street 1',  '00000', 'Logroño',   'ES', 42.4650, -2.4500, 'Europe/Madrid', true,  null,  null, null,  true, now(), now()),
    ('SUP-DAIRY',    'Test Dairy',                        'SUPPLIER',           'Test Street 2',  '00000', 'Huesca',    'ES', 42.1360, -0.4090, 'Europe/Madrid', true,  null,  null, null,  true, now(), now()),
    ('SUP-SPRING',   'Test Spring Water',                 'SUPPLIER',           'Test Street 3',  '00000', 'Guarda',    'PT', 40.5370, -7.2680, 'Europe/Lisbon', true,  null,  4200, null,  true, now(), now()),
    ('CW-ZAZ',       'Test Central Warehouse Zaragoza',   'CENTRAL_WAREHOUSE',  'Test Street 4',  '00000', 'Zaragoza',  'ES', 41.6500, -0.8800, 'Europe/Madrid', true,  null,  null, null,  true, now(), now()),
    ('RW-MAD',       'Test Regional Warehouse Madrid',    'REGIONAL_WAREHOUSE', 'Test Street 5',  '00000', 'Madrid',    'ES', 40.4200, -3.7000, 'Europe/Madrid', true,  null,  null, null,  true, now(), now()),
    ('RW-BCN',       'Test Regional Warehouse Barcelona', 'REGIONAL_WAREHOUSE', 'Test Street 6',  '00000', 'Barcelona', 'ES', 41.3850,  2.1700, 'Europe/Madrid', true,  null,  null, null,  true, now(), now()),
    ('ST-MAD-01',    'Test Store Madrid',                 'STORE',              'Test Street 7',  '00000', 'Madrid',    'ES', 40.4300, -3.6900, 'Europe/Madrid', false, 8000,  3500, 12000, true, now(), now()),
    ('ST-BCN-01',    'Test Store Barcelona',              'STORE',              'Test Street 8',  '00000', 'Barcelona', 'ES', 41.3900,  2.1600, 'Europe/Madrid', false, 10000, 4000, 18000, true, now(), now()),
    ('ST-ZAZ-01',    'Test Store Zaragoza',               'STORE',              'Test Street 9',  '00000', 'Zaragoza',  'ES', 41.6600, -0.8900, 'Europe/Madrid', true,  null,  4000, null,  true, now(), now()),
    ('DP-ZAZ',       'Test Depot Zaragoza',               'DEPOT',              'Test Street 10', '00000', 'Zaragoza',  'ES', 41.6700, -0.9000, 'Europe/Madrid', false, null,  null, null,  true, now(), now())
on conflict do nothing;

insert into operational_point_hours (point_id, weekday, starts_at, ends_at)
select p.id, d.weekday, h.starts_at::time, h.ends_at::time
from (values
    ('SUP-VINEYARD', 5, '07:00', '15:00'),
    ('SUP-DAIRY',    6, '04:00', '12:00'),
    ('SUP-SPRING',   5, '08:00', '17:00'),
    ('CW-ZAZ',       6, '05:00', '22:00'),
    ('RW-MAD',       6, '05:00', '14:00'),
    ('RW-MAD',       5, '22:00', '02:00'),
    ('RW-BCN',       6, '05:00', '14:00'),
    ('ST-MAD-01',    6, '06:30', '10:00'),
    ('ST-BCN-01',    6, '06:00', '10:30'),
    ('ST-ZAZ-01',    6, '07:00', '13:00'),
    ('ST-ZAZ-01',    5, '16:00', '19:00'),
    ('DP-ZAZ',       7, '00:00', '00:00')
) as h (code, days, starts_at, ends_at)
join operational_point p on p.code = h.code
join (values (1, 'MONDAY'), (2, 'TUESDAY'), (3, 'WEDNESDAY'), (4, 'THURSDAY'), (5, 'FRIDAY'), (6, 'SATURDAY'),
             (7, 'SUNDAY')) as d (position, weekday) on d.position <= h.days
on conflict do nothing;

insert into vehicle (plate, type, gross_weight_kg, payload_kg, pallet_spaces, length_mm, width_mm, height_mm,
                     tail_lift, base_point_id, active, created_at, updated_at)
select v.plate, v.type, v.gross, v.payload, v.pallets, v.length, v.width, v.height, v.tail_lift, p.id,
       true, now(), now()
from (values
    ('TEST0001', 'ARTICULATED', 40000, 24000, 33, 16500, 2550, 4000, false, 'DP-ZAZ'),
    ('TEST0002', 'ARTICULATED', 40000, 22500, 33, 16500, 2600, 4000, false, 'DP-ZAZ'),
    ('TEST0003', 'RIGID',       18000,  9000, 18,  9900, 2550, 3800, true,  'DP-ZAZ'),
    ('TEST0004', 'RIGID',       12000,  5500, 14,  7900, 2550, 3400, true,  'RW-MAD'),
    ('TEST0005', 'RIGID',        7500,  2800, 12,  7500, 2550, 3300, true,  'RW-BCN'),
    ('TEST0006', 'RIGID',        3500,  1100,  4,  6000, 2050, 2700, false, 'RW-MAD')
) as v (plate, type, gross, payload, pallets, length, width, height, tail_lift, base)
join operational_point p on p.code = v.base
on conflict do nothing;

insert into vehicle_temperature (vehicle_id, temperature)
select v.id, t.temperature
from (values
    ('TEST0001', 'AMBIENT'), ('TEST0002', 'AMBIENT'), ('TEST0002', 'CHILLED'), ('TEST0002', 'FROZEN'),
    ('TEST0003', 'AMBIENT'), ('TEST0003', 'CHILLED'), ('TEST0004', 'AMBIENT'), ('TEST0004', 'CHILLED'),
    ('TEST0005', 'AMBIENT'), ('TEST0006', 'AMBIENT')
) as t (plate, temperature)
join vehicle v on v.plate = t.plate
on conflict do nothing;

insert into driver (code, name, base_point_id, active, created_at, updated_at)
select d.code, d.name, p.id, true, now(), now()
from (values
    ('DR-001', 'Test Driver 1', 'DP-ZAZ'),
    ('DR-002', 'Test Driver 2', 'DP-ZAZ'),
    ('DR-003', 'Test Driver 3', 'DP-ZAZ'),
    ('DR-004', 'Test Driver 4', 'RW-MAD'),
    ('DR-005', 'Test Driver 5', 'RW-BCN')
) as d (code, name, base)
join operational_point p on p.code = d.base
on conflict do nothing;

insert into driver_licence (driver_id, category, expires_on)
select d.id, l.category, l.expires_on::date
from (values
    ('DR-001', 'CE', '2030-05-31'), ('DR-002', 'CE', '2029-02-28'), ('DR-003', 'C', '2031-10-15'),
    ('DR-004', 'C', '2028-09-30'), ('DR-005', 'B', '2033-01-20'), ('DR-005', 'C1', '2029-01-20')
) as l (code, category, expires_on)
join driver d on d.code = l.code
on conflict do nothing;

insert into driver_vehicle (driver_id, vehicle_id)
select d.id, v.id
from (values
    ('DR-001', 'TEST0001'), ('DR-001', 'TEST0002'), ('DR-002', 'TEST0002'), ('DR-002', 'TEST0003'),
    ('DR-003', 'TEST0003'), ('DR-004', 'TEST0004'), ('DR-004', 'TEST0006'), ('DR-005', 'TEST0005')
) as a (code, plate)
join driver d on d.code = a.code
join vehicle v on v.plate = a.plate
on conflict do nothing;

insert into driver_shift (driver_id, weekday, starts_at, ends_at)
select d.id, w.weekday, s.starts_at::time, s.ends_at::time
from (values
    ('DR-001', 1, 5, '05:00', '14:00'),
    ('DR-002', 1, 4, '20:00', '05:00'),
    ('DR-003', 2, 6, '06:00', '14:30'),
    ('DR-004', 1, 6, '05:00', '12:00'),
    ('DR-005', 1, 5, '05:00', '13:00')
) as s (code, first_day, last_day, starts_at, ends_at)
join driver d on d.code = s.code
join (values (1, 'MONDAY'), (2, 'TUESDAY'), (3, 'WEDNESDAY'), (4, 'THURSDAY'), (5, 'FRIDAY'), (6, 'SATURDAY'),
             (7, 'SUNDAY')) as w (position, weekday) on w.position between s.first_day and s.last_day
on conflict do nothing;

-- The dates count from the day the data is loaded.
insert into driver_absence (driver_id, reason, starts_on, ends_on, created_at, updated_at)
select id, 'HOLIDAY', current_date + 7, current_date + 13, now(), now() from driver where code = 'DR-003';

insert into vehicle_downtime (vehicle_id, reason, starts_at, ends_at, created_at, updated_at)
select id, 'INSPECTION', (current_date + 2 + time '08:00') at time zone 'Europe/Madrid',
       (current_date + 2 + time '13:00') at time zone 'Europe/Madrid', now(), now()
from vehicle where plate = 'TEST0001';

insert into transport_order (reference, pickup_point_id, pickup_starts_at, pickup_ends_at,
                             delivery_point_id, delivery_starts_at, delivery_ends_at,
                             pallets, weight_kg, temperature, notes, status, created_at, updated_at)
select o.reference,
       a.id, (current_date + o.pickup_day + o.pickup_from::time) at time zone a.timezone,
       (current_date + o.pickup_day + o.pickup_to::time) at time zone a.timezone,
       b.id, (current_date + o.delivery_day + o.delivery_from::time) at time zone b.timezone,
       (current_date + o.delivery_day + o.delivery_to::time) at time zone b.timezone,
       o.pallets, o.weight, o.temperature, o.notes, 'OPEN', now(), now()
from (values
    ('TO-0001', 'SUP-VINEYARD', 1, '07:00', '12:00', 'CW-ZAZ',    1, '09:00', '20:00', 20, 16000, 'AMBIENT', null),
    ('TO-0002', 'SUP-DAIRY',    1, '04:00', '08:00', 'CW-ZAZ',    1, '06:00', '12:00', 14,  8400, 'CHILLED', null),
    ('TO-0003', 'SUP-SPRING',   1, '09:00', '16:00', 'RW-MAD',    2, '05:00', '12:00', 30, 23500, 'AMBIENT', 'Do not stack'),
    ('TO-0004', 'CW-ZAZ',       1, '05:00', '09:00', 'RW-BCN',    1, '09:00', '14:00', 12,  7000, 'AMBIENT', null),
    ('TO-0005', 'CW-ZAZ',       1, '05:00', '08:00', 'ST-ZAZ-01', 1, '07:00', '13:00',  5,  2600, 'CHILLED', null),
    ('TO-0006', 'RW-MAD',       2, '05:00', '08:00', 'ST-MAD-01', 2, '06:30', '10:00',  6,  3100, 'CHILLED', 'Call before arriving'),
    ('TO-0007', 'RW-BCN',       2, '05:00', '08:00', 'ST-BCN-01', 2, '06:00', '10:30',  4,  2100, 'AMBIENT', null),
    ('TO-0008', 'CW-ZAZ',       2, '12:00', '18:00', 'RW-MAD',    2, '22:00', '23:59', 18, 11000, 'FROZEN',  null)
) as o (reference, pickup, pickup_day, pickup_from, pickup_to, delivery, delivery_day, delivery_from, delivery_to,
        pallets, weight, temperature, notes)
join operational_point a on a.code = o.pickup
join operational_point b on b.code = o.delivery
on conflict do nothing;
