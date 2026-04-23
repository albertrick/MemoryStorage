package com.example.memorystorage.Network;

public class Prompts {

    public static final String STICK_SCHEMA = "{\n" +
            "  \"formFactor\": \"SO_DIMM\",\n" +
            "  \"capacity\": \"GB_8\",\n" +
            "  \"generation\": \"DDR4\",\n" +
            "  \"speed\": \"MHZ_2666\",\n" +
            "  \"manufacturer\": \"Samsung\",\n" +
            "  \"serialNumber\": \"M471A1K43CB1-CTD\",\n" +
            "  \"extra_info\": \"Detected from sticker on the RAM module\"\n" +
            "}";

    public static final String PHOTOS_PROMPT = "Analyze these RAM stick images. " +
            "Return only a JSON object with these fields: " +
            "formFactor (DIMM, SO_DIMM), " +
            "capacity (use GB_4, GB_8 etc), " +
            "generation (DDR3, DDR4), " +
            "speed in MHz, " +
            "manufacturer and " +
            "serial number. " +
            "If unsure, leave null. "+
            "Return only the data and only in the following JSON schema: " + STICK_SCHEMA;
}
