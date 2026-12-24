package com.transportmanagement;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FleetApiTest extends ApiTest {

    private long base;

    @BeforeEach
    void createBase() throws Exception {
        base = point("DP-1");
    }

    @Test
    void vehicleLifecycle() throws Exception {
        String path = "/api/vehicles/" + create("/api/vehicles", vehicle("test 0001", "RIGID", 3500, base));
        get(path)
                .andExpect(jsonPath("$.plate").value("TEST0001"))
                .andExpect(jsonPath("$.requiredLicence").value("B"));
        post("/api/vehicles", vehicle("TEST-0001", "RIGID", 3500, base)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_PLATE"));
        put(path, version(0, vehicle("TEST0002", "RIGID", 7500, base).replace("[\"AMBIENT\"]",
                "[\"FROZEN\", \"CHILLED\", \"FROZEN\"]"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.plate").value("TEST0002"))
                .andExpect(jsonPath("$.requiredLicence").value("C1"))
                .andExpect(jsonPath("$.temperatures").value(contains("CHILLED", "FROZEN")));
        delete(path).andExpect(status().isNoContent());
        get(path).andExpect(status().isNotFound());
    }

    @Test
    void vehicleRules() throws Exception {
        String vehicle = vehicle("TEST0001", "RIGID", 3500, base);
        rejected("/api/vehicles", vehicle.replace("1000", "3500"), "INVALID_PAYLOAD");
        rejected("/api/vehicles", vehicle.replace("[\"AMBIENT\"]", "[]"), "INVALID_FIELDS");
        rejected("/api/vehicles", vehicle("?", "RIGID", 3500, base), "INVALID_PLATE");
        rejected("/api/vehicles", vehicle("TEST0001", "RIGID", 3500, 99), "UNKNOWN_POINT");
    }

    @Test
    void vehiclesAreFiltered() throws Exception {
        create("/api/vehicles", vehicle("TEST2222", "RIGID", 3500, base));
        create("/api/vehicles", vehicle("TEST1111", "ARTICULATED", 40000, point("DP-2")));
        get("/api/vehicles").andExpect(jsonPath("$.items[*].plate").value(contains("TEST1111", "TEST2222")));
        get("/api/vehicles?q=t22").andExpect(jsonPath("$.items[*].plate").value(contains("TEST2222")));
        get("/api/vehicles?type=ARTICULATED").andExpect(jsonPath("$.items[*].plate").value(contains("TEST1111")));
        get("/api/vehicles?basePointId=" + base).andExpect(jsonPath("$.items[*].plate").value(contains("TEST2222")));
    }

    @Test
    void driverLifecycle() throws Exception {
        long van = create("/api/vehicles", vehicle("TEST1111", "RIGID", 3500, base));
        long lorry = create("/api/vehicles", vehicle("TEST2222", "RIGID", 18000, base));
        String path = "/api/drivers/" + create("/api/drivers", driver("dr-1", "CE", lorry + "," + van, base));
        create("/api/drivers", driver("DR-2", "B", "" + van, base));

        get(path)
                .andExpect(jsonPath("$.code").value("DR-1"))
                .andExpect(jsonPath("$.vehicleIds").value(contains((int) van, (int) lorry)))
                .andExpect(jsonPath("$.licences[0].expiresOn").value("2030-12-31"))
                .andExpect(jsonPath("$.shifts[*].from").value(contains("06:00", "22:00")));
        get("/api/drivers?vehicleId=" + van).andExpect(jsonPath("$.items[*].code").value(contains("DR-1", "DR-2")));
        get("/api/drivers?vehicleId=" + lorry).andExpect(jsonPath("$.items[*].code").value(contains("DR-1")));

        put(path, version(0, driver("DR-1", "C", "" + lorry, base))).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.licences[*].category").value(contains("C")));
        delete("/api/vehicles/" + lorry).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
        delete(path).andExpect(status().isNoContent());
        delete("/api/vehicles/" + lorry).andExpect(status().isNoContent());
    }

    @Test
    void driversNeedTheLicenceOfTheirVehicles() throws Exception {
        long van = create("/api/vehicles", vehicle("TEST1111", "RIGID", 3500, base));
        long lorry = create("/api/vehicles", vehicle("TEST2222", "ARTICULATED", 40000, base));
        post("/api/drivers", driver("DR-1", "C", "" + lorry, base)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MISSING_LICENCE"));
        rejected("/api/drivers", driver("DR-1", "C", "99", base), "UNKNOWN_VEHICLE");
        rejected("/api/drivers", driver("DR-1", "C", "null", base), "INVALID_REQUEST");

        create("/api/drivers", driver("DR-1", "B", "" + van, base));
        put("/api/vehicles/" + van, version(0, vehicle("TEST1111", "RIGID", 7500, base)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("MISSING_LICENCE"));
    }

    @Test
    void absencesCannotOverlap() throws Exception {
        String driver = "/api/drivers/" + create("/api/drivers", driver("DR-1", "B", "", base));
        String path = driver + "/absences";
        create(path, absence("2030-08-10", "2030-08-20"));
        long first = create(path, absence("2030-08-01", "2030-08-09"));

        post(path, absence("2030-08-20", "2030-08-25")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("OVERLAPPING_ABSENCE"));
        rejected(path, absence("2030-08-30", "2030-08-29"), "INVALID_DATES");
        put(path + "/" + first, version(0, absence("2030-08-01", "2030-08-10"))).andExpect(status().isConflict());
        put(path + "/" + first, version(0, absence("2030-08-02", "2030-08-09"))).andExpect(status().isOk());
        get(path).andExpect(jsonPath("$[*].from").value(contains("2030-08-02", "2030-08-10")));

        long other = create("/api/drivers", driver("DR-2", "B", "", base));
        get("/api/drivers/" + other + "/absences").andExpect(jsonPath("$").isEmpty());
        delete("/api/drivers/" + other + "/absences/" + first).andExpect(status().isNotFound());
        delete(driver).andExpect(status().isNoContent());
        get(path).andExpect(status().isNotFound());
    }

    @Test
    void downtimesCannotOverlap() throws Exception {
        String vehicle = "/api/vehicles/" + create("/api/vehicles", vehicle("TEST1111", "RIGID", 3500, base));
        String path = vehicle + "/downtimes";
        long first = create(path, downtime("2030-08-01T08:00:00+02:00", "2030-08-01T12:00:00+02:00"));
        create(path, downtime("2030-08-01T10:00:00Z", "2030-08-01T11:00:00Z"));

        post(path, downtime("2030-08-01T09:59:00Z", "2030-08-01T10:00:00Z")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("OVERLAPPING_DOWNTIME"));
        rejected(path, downtime("2030-08-02T10:00:00Z", "2030-08-02T10:00:00Z"), "INVALID_WINDOW");
        get(path).andExpect(jsonPath("$[*].window.from")
                .value(contains("2030-08-01T06:00:00Z", "2030-08-01T10:00:00Z")));
        delete(path + "/" + first).andExpect(status().isNoContent());
        delete(vehicle).andExpect(status().isNoContent());
    }

    private void rejected(String path, String body, String code) throws Exception {
        post(path, body).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(code));
    }

    private static String absence(String from, String to) {
        return """
                {"reason": "HOLIDAY", "from": "%s", "to": "%s"}""".formatted(from, to);
    }

    private static String downtime(String from, String to) {
        return """
                {"reason": "MAINTENANCE", "window": {"from": "%s", "to": "%s"}}""".formatted(from, to);
    }
}
