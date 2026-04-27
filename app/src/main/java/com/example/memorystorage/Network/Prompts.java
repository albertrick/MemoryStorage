package com.example.memorystorage.Network;

/**
 * Utility class containing constant strings and JSON schemas for Gemini AI prompts.
 * This class defines the structure and instructions used to extract technical
 * specifications from RAM stick images.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class Prompts {

    /**
     * A JSON schema template representing a memory stick's technical specifications.
     * This is used as an example for the AI to ensure consistent output formatting.
     */
    public static final String STICK_SCHEMA = "{\n" +
            "  \"formFactor\": \"SO_DIMM\",\n" +
            "  \"capacity\": \"GB_8\",\n" +
            "  \"generation\": \"DDR4\",\n" +
            "  \"speed\": \"MHZ_2666\",\n" +
            "  \"manufacturer\": \"Samsung\",\n" +
            "  \"serialNumber\": \"M471A1K43CB1-CTD\",\n" +
            "  \"extra_info\": \"Detected from sticker on the RAM module\"\n" +
            "}";

    /**
     * The detailed instruction prompt sent to the Gemini AI model.
     * It specifies the required fields, allowed enum values, and the strict JSON-only output format.
     */
    public static final String PHOTOS_PROMPT = "Analyze these RAM stick images and extract technical specifications. " +
            "You MUST return ONLY a JSON object following the schema provided. " +
            "For the fields listed below, you MUST use ONLY the specific values provided in the brackets. " +
            "If you cannot find a value, use null.\n\n" +

            "1. formFactor: [DIMM, SO_DIMM]\n" +
            "2. capacity: [MB_256, MB_512, GB_1, GB_2, GB_4, GB_8, GB_16, GB_32, GB_64]\n" +
            "3. generation: [SDRAM, DDR, DDR2, DDR3, DDR3L, DDR4, DDR5]\n" +
            "4. speed: [MHZ_66, MHZ_100, MHZ_133, MHZ_200, MHZ_266, MHZ_333, MHZ_400, MHZ_533, MHZ_667, MHZ_800, MHZ_1066, MHZ_1333, MHZ_1600, MHZ_1866, MHZ_2133, MHZ_2400, MHZ_2666, MHZ_3000, MHZ_3200, MHZ_3600, MHZ_4800, MHZ_5200, MHZ_6000]\n" +
            "5. manufacturer: (string)\n" +
            "6. serialNumber: (string)\n\n" +

            "Strict Requirement: Return ONLY the JSON data. No markdown, no explanations. " +
            "Schema example: " + STICK_SCHEMA;
}
