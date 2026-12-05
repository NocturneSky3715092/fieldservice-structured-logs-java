package com.example.fieldservice;

import com.example.fieldservice.config.ServiceConfig;
import com.example.fieldservice.domain.WorkOrder;
import com.example.fieldservice.infrai.InfraiClient;
import com.example.fieldservice.service.FieldServiceLogService;

public final class FieldServiceApplication {
    public static void main(String[] args) throws Exception {
        String id = args.length == 0 ? "WO-1042" : args[0];
        FieldServiceLogService service = new FieldServiceLogService(new InfraiClient(ServiceConfig.fromEnvironment()));
        WorkOrder order = new WorkOrder(id, "dispatched", "photo://" + id + "/arrival", "Replace the valve and call the resident");
        service.ship(order);
        String results = service.search(order.id());
        String identity = service.auditIdentity();
        System.out.println("work order " + order.id() + " searchable; result=" + results);
        System.out.println("audit credential=" + identity);
    }
}
