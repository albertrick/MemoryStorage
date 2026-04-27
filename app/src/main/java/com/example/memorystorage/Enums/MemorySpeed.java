package com.example.memorystorage.Enums;

/**
 * Enum representing common clock speeds for RAM memories.
 * This provides standardized values for memory speeds in MHz.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public enum MemorySpeed {
    MHZ_66("66 MHz"),
    MHZ_100("100 MHz"),
    MHZ_133("133 MHz"),
    MHZ_200("200 MHz"),
    MHZ_266("266 MHz"),
    MHZ_333("333 MHz"),
    MHZ_400("400 MHz"),
    MHZ_533("533 MHz"),
    MHZ_667("667 MHz"),
    MHZ_800("800 MHz"),
    MHZ_1066("1066 MHz"),
    MHZ_1333("1333 MHz"),
    MHZ_1600("1600 MHz"),
    MHZ_1866("1866 MHz"),
    MHZ_2133("2133 MHz"),
    MHZ_2400("2400 MHz"),
    MHZ_2666("2666 MHz"),
    MHZ_3000("3000 MHz"),
    MHZ_3200("3200 MHz"),
    MHZ_3600("3600 MHz"),
    MHZ_4800("4800 MHz"),
    MHZ_5200("5200 MHz"),
    MHZ_6000("6000 MHz");

    private final String label;

    /**
     * Constructs a MemorySpeed with the specified display label.
     *
     * @param label The human-readable label for the memory speed (e.g., "3200 MHz").
     */
    MemorySpeed(String label) {
        this.label = label;
    }

    /**
     * Returns the display label of the memory speed.
     *
     * @return The formatted label.
     */
    @Override
    public String toString() {
        return label;
    }
}
