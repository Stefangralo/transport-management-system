package com.transportmanagement;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderApiTest extends ApiTest {

    private long supplier;
    private long warehouse;

    @BeforeEach
    void createPoints() throws Exception {
        supplier = point("SUP-1");
        warehouse = point("CW-1");
    }

    @Test
    void lifecycle() throws Exception {
        String path = "/api/orders/" + create("/api/orders", order("to-1", 1, supplier, warehouse));
        get(path)
                .andExpect(jsonPath("$.reference").value("TO-1"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.pickup.pointId").value(supplier))
                .andExpect(jsonPath("$.pickup.window.from").value("2030-03-01T07:00:00Z"))
                .andExpect(jsonPath("$.load.temperature").value("CHILLED"));
        put(path, version(0, order("TO-1", 2, supplier, warehouse))).andExpect(status().isOk())
                .andExpect(jsonPath("$.pickup.window.from").value("2030-03-02T07:00:00Z"));

        post(path + "/cancel", "").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.version").value(2));
        post(path + "/cancel", "").andExpect(status().isOk()).andExpect(jsonPath("$.version").value(2));
        put(path, version(2, order("TO-1", 3, supplier, warehouse))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ORDER_NOT_OPEN"));
    }

    @Test
    void rejectsWrongData() throws Exception {
        String order = order("TO-1", 1, supplier, warehouse);
        rejected(order("TO-1", 1, supplier, supplier), "SAME_POINT");
        rejected(order("TO-1", 1, supplier, 99), "UNKNOWN_POINT");
        rejected(order.replace("T16:00", "T07:30"), "DELIVERY_BEFORE_PICKUP");
        rejected(order.replace("T12:00", "T08:00"), "INVALID_WINDOW");
        rejected(order.replace("\"pallets\": 10", "\"pallets\": 0"), "INVALID_FIELDS");
        create("/api/orders", order);
        post("/api/orders", order).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_REFERENCE"));
    }

    @Test
    void inactivePointsTakeNoNewOrders() throws Exception {
        long closed = point("ST-9", false);
        post("/api/orders", order("TO-1", 1, supplier, closed)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INACTIVE_POINT"));

        String path = "/api/orders/" + create("/api/orders", order("TO-1", 1, supplier, warehouse));
        jdbc.update("update operational_point set active = false where id = ?", warehouse);
        put(path, version(0, order("TO-1", 2, supplier, warehouse))).andExpect(status().isOk());
        put(path, version(1, order("TO-1", 2, supplier, closed))).andExpect(status().isConflict());
    }

    @Test
    void listIsFilteredAndSortedByPickup() throws Exception {
        create("/api/orders", order("TO-1", 3, supplier, warehouse));
        create("/api/orders", order("TO-2", 1, warehouse, supplier));
        long last = create("/api/orders", order("TO-3", 2, supplier, warehouse));
        post("/api/orders/" + last + "/cancel", "");

        listed("", "TO-2", "TO-3", "TO-1");
        listed("?status=OPEN", "TO-2", "TO-1");
        listed("?pickupPointId=" + supplier, "TO-3", "TO-1");
        listed("?deliveryPointId=" + supplier, "TO-2");
        listed("?from=2030-03-02T07:00:00Z&to=2030-03-03T07:00:00Z", "TO-3");
        listed("?q=to-1", "TO-1");
    }

    private void listed(String filter, String... references) throws Exception {
        get("/api/orders" + filter).andExpect(jsonPath("$.items[*].reference").value(contains(references)));
    }

    private void rejected(String body, String code) throws Exception {
        post("/api/orders", body).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(code));
    }

    private static String order(String reference, int day, long pickup, long delivery) {
        return """
                {"reference": "%1$s", "load": {"pallets": 10, "weightKg": 6000, "temperature": "CHILLED"},
                 "pickup": {"pointId": %3$d, "window":
                    {"from": "2030-03-0%2$dT08:00:00+01:00", "to": "2030-03-0%2$dT12:00:00+01:00"}},
                 "delivery": {"pointId": %4$d, "window":
                    {"from": "2030-03-0%2$dT07:00:00+01:00", "to": "2030-03-0%2$dT16:00:00+01:00"}}}"""
                .formatted(reference, day, pickup, delivery);
    }
}
