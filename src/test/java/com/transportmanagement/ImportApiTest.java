package com.transportmanagement;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class ImportApiTest extends ApiTest {

    private static final String POINTS = "code,name,type,street,postalCode,city,country,latitude,longitude,timezone,"
            + "openingHours,loadingDock,maxLengthMm,maxHeightMm,maxGrossWeightKg,active\n";
    private static final String POINT_ROWS = """
            DP-1,Depot,DEPOT,Street 1,50001,Zaragoza,ES,41.65,-0.88,Europe/Madrid,,false,,,,true
            ST-1,Store,STORE,Street 2,28001,Madrid,ES,40.4,-3.7,Europe/Madrid,SAT-MON 22:00-06:00|WED 08:00-10:00,\
            true,8000,,,true
            """;
    private static final String VEHICLES = "plate,type,grossWeightKg,payloadKg,palletSpaces,lengthMm,widthMm,"
            + "heightMm,temperatures,tailLift,base,active\n";
    private static final String VEHICLE_ROWS = """
            TEST 1111,RIGID,3500,1000,4,6000,2000,2700,AMBIENT|CHILLED,false,dp-1,true
            TEST 2222,ARTICULATED,40000,24000,33,16500,2550,4000,AMBIENT,false,DP-1,true
            """;
    private static final String DRIVERS = "code,name,base,licences,vehicles,shifts,active\n";
    private static final String ORDERS = "reference,pickup,pickupFrom,pickupTo,delivery,deliveryFrom,deliveryTo,"
            + "pallets,weightKg,temperature,notes\n";

    @Test
    void importsPoints() throws Exception {
        report(points(POINT_ROWS), true, 2, 0, 0);
        report(points(POINT_ROWS), true, 0, 0, 2);
        report(points(POINT_ROWS.replace("8000", "9000")), true, 0, 1, 1);
        get("/api/points?q=ST-1")
                .andExpect(jsonPath("$.items[0].version").value(1))
                .andExpect(jsonPath("$.items[0].openingHours[*].day")
                        .value(contains("MONDAY", "WEDNESDAY", "SATURDAY", "SUNDAY")));
    }

    @Test
    void savesNothingIfARowIsWrong() throws Exception {
        report(points(POINT_ROWS + """
                dp-1,Again,DEPOT,Street 1,50001,Zaragoza,ES,41.65,-0.88,Europe/Madrid,,false,,,,true

                ST-2,Store,SHOP,,28001,Madrid,ES,north,-3.7,Europe/Madrid,MON 8-10,true,,,,true
                ST-3,Store
                ST-4,Store,STORE,Street 1,28001,Madrid,XX,40.4,-3.7,Europe/Madrid,,true,,,,true
                """), false, 2, 0, 0)
                .andExpect(jsonPath("$.errors[?(@.line == 4)].code").value(contains("DUPLICATE_ROW")))
                .andExpect(jsonPath("$.errors[?(@.line == 6)].field")
                        .value(containsInAnyOrder("type", "street", "latitude", "openingHours")))
                .andExpect(jsonPath("$.errors[?(@.line == 7)].code").value(contains("WRONG_CELL_COUNT")))
                .andExpect(jsonPath("$.errors[?(@.line == 8)].code").value(contains("UNKNOWN_COUNTRY")));
        get("/api/points").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void dryRunOnlyChecks() throws Exception {
        report(importCsv("/api/points/import?dryRun=true", POINTS + POINT_ROWS), false, 2, 0, 0)
                .andExpect(jsonPath("$.errors").value(hasSize(0)));
        get("/api/points").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void acceptsSpreadsheetExports() throws Exception {
        report(importCsv("/api/points/import", "\uFEFF" + (POINTS + POINT_ROWS).replace(",", ";")
                .replace("Store", "Almacén").replace("\n", "\r\n")), true, 2, 0, 0);
        get("/api/points?q=almacén").andExpect(jsonPath("$.items[*].code").value(contains("ST-1")));
    }

    @Test
    void rejectsFilesItCannotRead() throws Exception {
        for (String csv : new String[] {"\n", "code,name\nST-1,Store\n", DRIVERS + "\"DR-1,Test driver\n"}) {
            importCsv("/api/drivers/import", csv)
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_CSV"));
        }
        importCsv("/api/points/import", (POINTS + POINT_ROWS.replace("Store", "Café"))
                .getBytes(StandardCharsets.ISO_8859_1))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_CSV"));
    }

    @Test
    void importsTheFleet() throws Exception {
        points(POINT_ROWS);
        report(vehicles(VEHICLE_ROWS), true, 2, 0, 0);
        report(vehicles(VEHICLE_ROWS), true, 0, 0, 2);
        String drivers = """
                DR-1,Test One,DP-1,B:2030-12-31|CE:2028-06-30,TEST-1111|TEST2222,MON-FRI 06:00-14:00,true
                DR-2,Test Two,DP-1,B:2030-12-31,TEST1111,,true
                """;
        report(drivers(drivers), true, 2, 0, 0);
        report(drivers(drivers), true, 0, 0, 2);
        get("/api/drivers?q=DR-1")
                .andExpect(jsonPath("$.items[0].vehicleIds").value(hasSize(2)))
                .andExpect(jsonPath("$.items[0].shifts").value(hasSize(5)));

        report(drivers("""
                DR-3,Test Three,NOWHERE,B:2030-12-31,TEST9999,,true
                DR-4,Test Four,,B,,,true
                DR-5,Test Five,DP-1,C:2030-12-31,TEST2222,,true
                """), false, 0, 0, 0)
                .andExpect(jsonPath("$.errors[?(@.line == 2)].field").value(contains("base", "vehicles")))
                .andExpect(jsonPath("$.errors[?(@.line == 3)].field").value(contains("base", "licences")))
                .andExpect(jsonPath("$.errors[?(@.line == 4)].code").value(contains("MISSING_LICENCE")));
        report(vehicles(VEHICLE_ROWS.replace("3500", "7500")), false, 0, 0, 1)
                .andExpect(jsonPath("$.errors[*].code").value(contains("MISSING_LICENCE")));
    }

    @Test
    void importsOrders() throws Exception {
        points(POINT_ROWS);
        String order = "TO-1,DP-1,2030-03-01T08:00:00+01:00,2030-03-01T12:00:00+01:00,"
                + "ST-1,2030-03-01T09:00:00+01:00,2030-03-01T16:00:00+01:00,10,6000,FROZEN,\n";
        report(orders(order), true, 1, 0, 0);
        report(orders(order.replace("08:00:00+01:00", "07:00:00Z")), true, 0, 0, 1);
        report(orders(order.replace("FROZEN,", "FROZEN,Fragile")), true, 0, 1, 0);

        report(orders(order.replace("TO-1", "TO-2").replace("DP-1", "").replace("2030-03-01T12:00:00+01:00", "noon")
                + order.replace("TO-1", "TO-3").replace("DP-1", "ST-1")), false, 0, 0, 0)
                .andExpect(jsonPath("$.errors[*].line").value(contains(2, 2, 3)))
                .andExpect(jsonPath("$.errors[0].field").value("pickup"))
                .andExpect(jsonPath("$.errors[1].field").value("pickupTo"))
                .andExpect(jsonPath("$.errors[2].code").value("SAME_POINT"));

        post("/api/orders/1/cancel", "").andExpect(status().isOk());
        report(orders(order), false, 0, 0, 0)
                .andExpect(jsonPath("$.errors[*].code").value(contains("ORDER_NOT_OPEN")));
    }

    private ResultActions points(String rows) throws Exception {
        return importCsv("/api/points/import", POINTS + rows);
    }

    private ResultActions vehicles(String rows) throws Exception {
        return importCsv("/api/vehicles/import", VEHICLES + rows);
    }

    private ResultActions drivers(String rows) throws Exception {
        return importCsv("/api/drivers/import", DRIVERS + rows);
    }

    private ResultActions orders(String rows) throws Exception {
        return importCsv("/api/orders/import", ORDERS + rows);
    }

    private static ResultActions report(
            ResultActions result, boolean applied, int created, int updated, int unchanged) throws Exception {
        return result.andExpect(status().isOk())
                .andExpect(jsonPath("$.applied").value(applied))
                .andExpect(jsonPath("$.created").value(created))
                .andExpect(jsonPath("$.updated").value(updated))
                .andExpect(jsonPath("$.unchanged").value(unchanged));
    }
}
