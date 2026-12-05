package com.example.fieldservice.domain;

public record WorkOrder(String id, String dispatchStatus, String photoReference, String technicianFollowUp) {
    public WorkOrder {
        if (id == null || id.isBlank() || dispatchStatus == null || dispatchStatus.isBlank()
                || photoReference == null || photoReference.isBlank()
                || technicianFollowUp == null || technicianFollowUp.isBlank()) {
            throw new IllegalArgumentException("A work order needs id, dispatch status, photo reference, and follow-up");
        }
    }
}
