package com.example.fieldservice;

import com.example.fieldservice.domain.WorkOrder;

public final class FieldServiceLogServiceTest {
    public static void main(String[] args) {
        WorkOrder order = new WorkOrder("WO-1042", "dispatched", "photo://arrival", "Replace the valve");
        if (!"dispatched".equals(order.dispatchStatus()) || !order.photoReference().startsWith("photo://")
                || !order.technicianFollowUp().contains("valve")) {
            throw new AssertionError("the searchable job record must retain all audit fields");
        }
        System.out.println("business decision verified: one job event carries status, photo, and follow-up");
    }
}
