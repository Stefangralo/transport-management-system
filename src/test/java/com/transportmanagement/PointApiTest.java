package com.transportmanagement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class PointApiTest extends ApiTest {

    private static final String WAREHOUSE = """
            {"code": "cw-1", "name": "Central", "type": "CENTRAL_WAREHOUSE", "timezone": "Europe/Madrid",
             "address": {"street": "Street 1", "postalCode": "50001", "city": "Zaragoza", "country": "es"},
             "coordinates": {"latitude": 41.65, "longitude": -0.88},
             "openingHours": [{"day": "TUESDAY", "from": "22:00", "to": "06:00"},
                              {"day": "MONDAY", "from": "06:00", "to": "14:00"}],
             "access": {"loadingDock": true, "maxHeightMm": 4000}, "active": true}""";

    @Test
    void lifecycle() throws Exception {
        String path = "/api/points/" + create("/api/points", WAREHOUSE);
        get(path)
                .andExpect(jsonPath("$.code").value("CW-1"))
                .andExpect(jsonPath("$.address.country").value("ES"))
                .andExpect(jsonPath("$.coordinates.longitude").value(-0.88))
                .andExpect(jsonPath("$.openingHours[*].day").value(contains("MONDAY", "TUESDAY")))
                .andExpect(jsonPath("$.openingHours[*].from").value(contains("06:00", "22:00")))
                .andExpect(jsonPath("$.access.maxHeightMm").value(4000))
                .andExpect(jsonPath("$.access.maxLengthMm").doesNotExist());

        put(path, version(0, WAREHOUSE.replace("22:00", "23:00"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.openingHours[1].from").value("23:00"));
        delete(path).andExpect(status().isNoContent());
        get(path).andExpect(status().isNotFound());
    }

    @Test
    void hoursAreStoredAsTheyAreWritten() throws Exception {
        create("/api/points", WAREHOUSE);
        assertThat(jdbc.queryForList(
                "select weekday || ' ' || starts_at || ' ' || ends_at from operational_point_hours order by 1",
                String.class)).containsExactly("MONDAY 06:00:00 14:00:00", "TUESDAY 22:00:00 06:00:00");
    }

    @Test
    void listIsFilteredAndPaged() throws Exception {
        create("/api/points", WAREHOUSE);
        point("ST-2");
        point("ST-1");

        get("/api/points?type=STORE").andExpect(jsonPath("$.items[*].code").value(contains("ST-1", "ST-2")));
        get("/api/points?q=zarag").andExpect(jsonPath("$.items[*].code").value(contains("CW-1")));
        get("/api/points?q=_").andExpect(jsonPath("$.total").value(0));
        get("/api/points?active=false").andExpect(jsonPath("$.total").value(0));
        get("/api/points?size=2&page=1")
                .andExpect(jsonPath("$.items[*].code").value(contains("ST-2")))
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void rejectsWrongData() throws Exception {
        create("/api/points", WAREHOUSE);
        post("/api/points", WAREHOUSE).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_CODE"));
        rejected("Europe/Madrid", "+02:00", "UNKNOWN_TIMEZONE");
        rejected("\"es\"", "\"xx\"", "UNKNOWN_COUNTRY");
        rejected("41.65", "91", "INVALID_FIELDS");
        rejected("\"06:00\", \"to\": \"14:00\"", "\"24:00\", \"to\": \"14:00\"", "INVALID_FIELDS");
        rejected("\"TUESDAY\", \"from\": \"22:00\"", "\"MONDAY\", \"from\": \"13:00\"", "OVERLAPPING_HOURS");
        rejected("4000", "0", "INVALID_FIELDS");
        rejected("[{", "[null, {", "INVALID_REQUEST");
    }

    @Test
    void aPointInUseCannotBeDeleted() throws Exception {
        long base = point("DP-1");
        create("/api/vehicles", vehicle("TEST0001", "RIGID", 3500, base));
        delete("/api/points/" + base).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DATA_CONFLICT"));
    }

    @Test
    void everyErrorHasACode() throws Exception {
        get("/api/points?page=2147483647")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_FIELDS"));
        get("/api/points?size=0")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[*].field").value(contains("size")));
        get("/api/points?type=MOON")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        get("/api/points/abc")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        post("/api/points", "{broken")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        get("/api/nothing").andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        delete("/api/points")
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    private void rejected(String text, String replacement, String code) throws Exception {
        String body = WAREHOUSE.replace("cw-1", "cw-2").replace(text, replacement);
        post("/api/points", body).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(code));
    }
}
