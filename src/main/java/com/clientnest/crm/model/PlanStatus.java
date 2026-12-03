package com.clientnest.crm.model;

/** Implementation status (实施情况) of a work plan. */
public enum PlanStatus {
    NOT_STARTED("Not started"), IN_PROGRESS("In progress"), DONE("Done");

    private final String label;

    PlanStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
