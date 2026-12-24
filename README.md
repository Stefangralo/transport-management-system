# Transport Management System

Backend of a transport management system (TMS) for a haulage company: its vehicles and drivers, the places they go to, and the transport orders they have to serve.

Orders are only recorded for now. Trips, routes, distances and which vehicle and driver take each order are not modelled yet.

## API

The contract is [`api/openapi.yaml`](api/openapi.yaml). The build generates the controller interfaces and the DTOs from it, so changes to the API start there.

| Resource | Path | Notes |
|---|---|---|
| Operational points | `/api/points` | Suppliers, warehouses, stores and depots: address, coordinates, time zone, weekly opening hours and access limits |
| Vehicles | `/api/vehicles` | Plate, weights, pallet spaces, measurements, temperatures, tail lift and base |
| Downtimes | `/api/vehicles/{id}/downtimes` | When a vehicle cannot be used |
| Drivers | `/api/drivers` | Licences, weekly shifts, base and the vehicles they may drive |
| Absences | `/api/drivers/{id}/absences` | Days that a driver does not work |
| Orders | `/api/orders` | Pickup and delivery, each with its time window, and the load |

Resources have list, get, `POST`, `PUT` (replaces everything) and `DELETE`. Orders are not deleted: `POST /api/orders/{id}/cancel`. The main lists take `q` (text), `page`, `size` and their own filters, such as `?vehicleId=` for the drivers who may drive a vehicle.

- Records have a `version`. A `PUT` must send the one it read; if someone changed the record in between, the answer is 409 `STALE_VERSION`.
- Codes, references and plates are stored in upper case; plates also lose spaces and hyphens.
- Something that others refer to, such as the base of a vehicle, cannot be deleted. Make it inactive instead.
- Errors are `application/problem+json` with a stable `code`, such as `DUPLICATE_CODE`.
- There is no authentication.

### Rules worth knowing

- **Licences.** The licence a vehicle needs comes from its type and weight: B up to 3,500 kg, C1 up to 7,500 kg, C for any rigid vehicle and CE for articulated ones. Each one includes the ones before it. A driver can only be given vehicles that their licences cover, and a vehicle cannot change in a way that leaves its drivers without the right one. Expiry dates are stored but not checked.
- **Timetables.** Opening hours and shifts repeat every week in local time: the one of the point, or of the driver's base. A slot whose end is not after its start finishes on the next day, so `22:00` to `06:00` is a night and `00:00` to `00:00` a whole day. Slots cannot overlap.
- **Absences and downtimes.** The ones of the same driver or vehicle cannot overlap. Absences are whole days, both ends included.
- **Orders.** They can only change while they are open, and inactive points take no new ones. Nothing checks yet that a window fits the opening hours, or that some vehicle can carry the load.

### CSV import

`POST /api/points/import`, `/api/vehicles/import`, `/api/drivers/import` and `/api/orders/import` create or update many records at once. If a row is wrong nothing is saved, and the answer lists every error with its line. `?dryRun=true` only checks the file. The contract lists the columns.

```bash
curl -H 'Content-Type: text/csv' --data-binary @orders.csv 'localhost:8080/api/orders/import?dryRun=true'
```

### Change history

Hibernate Envers keeps every version of each record in the `*_aud` tables, with the date in `revinfo`. It is not in the API, and rows loaded with SQL, like the sample data, have no history until they change.

## Running it

Requires Java 21, Maven and PostgreSQL.

```bash
sudo -u postgres psql -c "create role tms login password 'tms'"
sudo -u postgres createdb -O tms tms

mvn spring-boot:run                                      # empty
mvn spring-boot:run -Dspring-boot.run.profiles=demo      # with made-up test data

curl 'localhost:8080/api/orders?status=OPEN'
```

`DB_URL`, `DB_USER`, `DB_PASSWORD` and `PORT` override the defaults.

## Tests

The API tests run against PostgreSQL and **empty its tables**, so they use their own database. `TEST_DB_URL` overrides it.

```bash
sudo -u postgres createdb -O tms tms_test
mvn test
```

## Architecture

Hexagonal, with one module per package (`point`, `fleet`, `order`) and common pieces in `shared`:

```
domain                        business objects and rules, plain Java
application                   use cases
  port/driving                what the module offers
  port/driven                 what it needs from outside
adapter/driving/web           REST controllers
adapter/driven/persistence    JPA
mapping                       conversions that both adapters share
```

`fleet` and `order` use `point` through its driving ports, and nothing depends on them. MapStruct converts between DTOs, domain objects and entities. `ArchitectureTest` fails if a dependency points outwards or two modules depend on each other. Flyway owns the schema (`src/main/resources/db/migration`); Hibernate only validates it.

## License

[MIT](LICENSE)
