package com.transportmanagement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Goes through HTTP to a real PostgreSQL. Each test starts with empty tables. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void emptyTables() {
        jdbc.execute("truncate operational_point, revinfo restart identity cascade");
    }

    ResultActions get(String path) throws Exception {
        return mvc.perform(request(HttpMethod.GET, path));
    }

    ResultActions post(String path, String body) throws Exception {
        return mvc.perform(request(HttpMethod.POST, path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions put(String path, String body) throws Exception {
        return mvc.perform(request(HttpMethod.PUT, path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions importCsv(String path, String csv) throws Exception {
        return importCsv(path, csv.getBytes(StandardCharsets.UTF_8));
    }

    ResultActions importCsv(String path, byte[] csv) throws Exception {
        return mvc.perform(request(HttpMethod.POST, path).contentType("text/csv").content(csv));
    }

    /** Adds the version that an update needs. */
    static String version(long version, String body) {
        return body.replaceFirst("\\{", "{\"version\": " + version + ", ");
    }

    ResultActions delete(String path) throws Exception {
        return mvc.perform(request(HttpMethod.DELETE, path));
    }

    long create(String path, String body) throws Exception {
        String json = post(path, body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.parse(json).read("$.id", Long.class);
    }

    long point(String code) throws Exception {
        return point(code, true);
    }

    long point(String code, boolean active) throws Exception {
        return create("/api/points", """
                {"code": "%s", "name": "Point", "type": "STORE", "timezone": "Europe/Madrid", "active": %s,
                 "address": {"street": "Street 1", "postalCode": "28001", "city": "Madrid", "country": "ES"},
                 "coordinates": {"latitude": 40.4, "longitude": -3.7},
                 "openingHours": [], "access": {"loadingDock": true}}""".formatted(code, active));
    }

    static String vehicle(String plate, String type, int grossWeightKg, long base) {
        return """
                {"plate": "%s", "type": "%s", "grossWeightKg": %d, "payloadKg": 1000, "palletSpaces": 4,
                 "dimensions": {"lengthMm": 6000, "widthMm": 2000, "heightMm": 2700},
                 "temperatures": ["AMBIENT"], "tailLift": false, "basePointId": %d, "active": true}"""
                .formatted(plate, type, grossWeightKg, base);
    }

    /** @param vehicles ids separated by commas */
    static String driver(String code, String licence, String vehicles, long base) {
        return """
                {"code": "%s", "name": "Test driver", "basePointId": %d, "vehicleIds": [%s], "active": true,
                 "licences": [{"category": "%s", "expiresOn": "2030-12-31"}],
                 "shifts": [{"day": "MONDAY", "from": "22:00", "to": "06:00"},
                            {"day": "MONDAY", "from": "06:00", "to": "14:00"}]}"""
                .formatted(code, base, vehicles, licence);
    }
}
