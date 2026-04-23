package com.example.memorystorage.Enums;

public enum FormFactor {
    DIMM("Desktop"),
    SO_DIMM("Laptop");

    private final String label;

    FormFactor(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
