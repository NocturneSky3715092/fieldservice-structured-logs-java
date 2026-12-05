package com.example.fieldservice.service;

import java.io.IOException;
import java.util.UUID;
import com.example.fieldservice.domain.WorkOrder;
import com.example.fieldservice.infrai.InfraiClient;

public final class FieldServiceLogService {
    private final InfraiClient client;

    public FieldServiceLogService(InfraiClient client) { this.client = client; }

    public String ship(WorkOrder order) throws IOException, InterruptedException {
        String key = "field-service-" + UUID.nameUUIDFromBytes(order.id().getBytes());
        String entry = "{\"event\":\"field_service_job\",\"work_order_id\":\""
                + escape(order.id()) + "\",\"dispatch_status\":\"" + escape(order.dispatchStatus())
                + "\",\"photo_reference\":\"" + escape(order.photoReference())
                + "\",\"technician_follow_up\":\"" + escape(order.technicianFollowUp()) + "\"}";
        String payload = "{\"entries\":[" + entry + "],\"idempotency_key\":\"" + key + "\"}";
        return client.post("/v1/logs/ingest", payload, key);
    }

    public String search(String workOrderId) throws IOException, InterruptedException {
        return client.get("/v1/logs/search?q=" + encode(workOrderId));
    }

    public String auditIdentity() throws IOException, InterruptedException {
        return client.get("/v1/account/whoami");
    }

    private static String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
    private static String encode(String value) { return value.replace(" ", "%20"); }
}
