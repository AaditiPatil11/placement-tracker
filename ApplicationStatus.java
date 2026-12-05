package com.placement.tracker.model;

public enum ApplicationStatus {
    WISHLIST("Wishlist"), APPLIED("Applied"), SHORTLISTED("Shortlisted"),
    INTERVIEW("Interview"), OFFERED("Offered"), REJECTED("Rejected"), WITHDRAWN("Withdrawn");

    private final String label;
    ApplicationStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
