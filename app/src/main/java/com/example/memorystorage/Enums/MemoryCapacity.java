package com.example.memorystorage.Enums;

/**
 * Enum representing the storage capacity of a memory stick.
 * This provides standardized values for memory sizes in both MB and GB.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public enum MemoryCapacity {
    MB_256(256, "256 MB"),
    MB_512(512, "512 MB"),
    GB_1(1024, "1 GB"),
    GB_2(2048, "2 GB"),
    GB_4(4096, "4 GB"),
    GB_8(8192, "8 GB"),
    GB_16(16384, "16 GB"),
    GB_32(32768, "32 GB"),
    GB_64(65536, "64 GB");

    private final int sizeInMB;
    private final String displayLabel;

    /**
     * Constructs a MemoryCapacity with size in MB and a display label.
     *
     * @param sizeInMB      The integer size in megabytes.
     * @param displayLabel  The human-readable label for the capacity.
     */
    MemoryCapacity(int sizeInMB, String displayLabel) {
        this.sizeInMB = sizeInMB;
        this.displayLabel = displayLabel;
    }

    /**
     * Gets the size of the memory in megabytes.
     *
     * @return The size in MB.
     */
    public int getSizeInMB() { return sizeInMB; }

    /**
     * Returns the display label of the memory capacity.
     *
     * @return The formatted label (e.g., "8 GB").
     */
    @Override
    public String toString() { return displayLabel; }
}
