package com.tweb.ideashop.enums;

public enum UserSubscription {
    FREE("Free"),
    PREMIUM("Premium"),
    ENTERPRISE("Enterprise"),
    CREATOR("Creator"),
    ADMIN("ADMIN");

    private final String value;

    // Constructor
    UserSubscription(String value) {
        this.value = value;
    }

    // Getter method
    public String getValue() {
        return value;
    }
}
