package com.transportmanagement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VersionAndHistoryTest extends ApiTest {

    private static final int ROUNDS = 20;

    private long base;

    @BeforeEach
    void createBase() throws Exception {
        base = point("DP-1");
    }

    @Test
    void anUpdateNeedsTheCurrentVersion() throws Exception {
        String path = "/api/drivers/" + create("/api/drivers", driver("DR-1", "B", "", base));
        put(path, driver("DR-1", "C", "", base)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VERSION_REQUIRED"));
        put(path, version(0, driver("DR-1", "C", "", base))).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));
        put(path, version(0, driver("DR-1", "CE", "", base))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STALE_VERSION"));
        put(path, version(1, driver("DR-1", "C", "", base))).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void onlyOneOfTwoSimultaneousUpdatesWins() throws Exception {
        String path = "/api/drivers/" + create("/api/drivers", driver("DR-1", "B", "", base));
        for (int round = 0; round < ROUNDS; round++) {
            String licence = round % 2 == 0 ? "C" : "B";
            int version = round;
            Callable<Integer> update = () -> put(path, version(version, driver("DR-1", licence, "", base)))
                    .andReturn().getResponse().getStatus();
            assertThat(together(update, update)).containsExactlyInAnyOrder(200, 409);
        }
    }

    @Test
    void simultaneousAbsencesDoNotOverlap() throws Exception {
        String path = "/api/drivers/" + create("/api/drivers", driver("DR-1", "B", "", base)) + "/absences";
        for (int round = 0; round < ROUNDS; round++) {
            String absence = """
                    {"reason": "OTHER", "from": "%1$d-05-01", "to": "%1$d-05-02"}""".formatted(2030 + round);
            Callable<Integer> add = () -> post(path, absence).andReturn().getResponse().getStatus();
            assertThat(together(add, add)).containsExactlyInAnyOrder(201, 409);
        }
    }

    @Test
    void aVehicleCannotOutgrowALicenceGivenAtTheSameTime() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            String plate = "TEST11%02d".formatted(round);
            String code = "DR-" + round;
            long id = create("/api/vehicles", vehicle(plate, "RIGID", 3500, base));
            Callable<Integer> grow = () -> put("/api/vehicles/" + id,
                    version(0, vehicle(plate, "RIGID", 18000, base))).andReturn().getResponse().getStatus();
            Callable<Integer> give = () -> post("/api/drivers", driver(code, "B", "" + id, base))
                    .andReturn().getResponse().getStatus();
            assertThat(together(grow, give)).isIn(List.of(200, 409), List.of(409, 201));
        }
    }

    @Test
    void everyChangeLeavesATrace() throws Exception {
        long vehicle = create("/api/vehicles", vehicle("TEST1111", "RIGID", 3500, base));
        String path = "/api/drivers/" + create("/api/drivers", driver("DR-1", "B", "" + vehicle, base));
        put(path, version(0, driver("DR-1", "C", "", base))).andExpect(status().isOk());
        create(path + "/absences", """
                {"reason": "HOLIDAY", "from": "2030-08-01", "to": "2030-08-15"}""");
        delete(path).andExpect(status().isNoContent());

        assertThat(trace("driver_aud", "code")).containsExactly("0 DR-1", "1 DR-1", "2 DR-1");
        assertThat(trace("driver_licence_aud", "category")).containsExactly("0 B", "0 C", "2 B", "2 C");
        assertThat(trace("driver_vehicle_aud", "vehicle_id")).containsExactly("0 " + vehicle, "2 " + vehicle);
        assertThat(trace("driver_absence_aud", "reason")).containsExactly("0 HOLIDAY", "2 HOLIDAY");
    }

    private List<String> trace(String table, String column) {
        return jdbc.queryForList("select revtype || ' ' || %2$s from %1$s order by rev, revtype, %2$s"
                .formatted(table, column), String.class);
    }

    @SafeVarargs
    private static <T> List<T> together(Callable<T>... calls) throws InterruptedException {
        try (ExecutorService pool = Executors.newFixedThreadPool(calls.length)) {
            return pool.invokeAll(List.of(calls)).stream().map(Future::resultNow).toList();
        }
    }
}
