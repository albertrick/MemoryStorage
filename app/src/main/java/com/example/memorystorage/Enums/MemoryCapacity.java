package com.example.memorystorage.Enums;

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

    MemoryCapacity(int sizeInMB, String displayLabel) {
        this.sizeInMB = sizeInMB;
        this.displayLabel = displayLabel;
    }

    public int getSizeInMB() { return sizeInMB; }

    @Override
    public String toString() { return displayLabel; }
}
