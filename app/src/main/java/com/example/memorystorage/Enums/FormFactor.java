package com.example.memorystorage.Enums;

/**
 * Enum representing the physical form factor of a memory stick.
 * This defines whether the memory is intended for Desktop (DIMM) or Laptop (SO-DIMM) systems.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public enum FormFactor {
    DIMM("Desktop"),
    SO_DIMM("Laptop");

    private final String label;

    /**
     * Constructs a FormFactor with the specified display label.
     *
     * @param label The human-readable label for the form factor.
     */
    FormFactor(String label) {
        this.label = label;
    }

    /**
     * Gets the display label of the form factor.
     *
     * @return The label string (e.g., "Desktop" or "Laptop").
     */
    public String getLabel() {
        return label;
    }
}
