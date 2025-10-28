package com.tweb.ideashop.enums;

public enum EmailTemplate {
    ACTIVATEACCOUNT("245f4ac2-f5d1-4c98-bff6-eb4c50d9784e");

    private final String value;

    // Constructor
    EmailTemplate(String value) {
        this.value = value;
    }

    // Getter method
    public String getValue() {
        return value;
    }
}
