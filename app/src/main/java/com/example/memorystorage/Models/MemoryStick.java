package com.example.memorystorage.Models;

import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Enums.MemoryCapacity;
import com.example.memorystorage.Enums.MemoryGeneration;
import com.example.memorystorage.Enums.MemorySpeed;

import java.io.Serializable;

/**
 * Model class representing a Memory Stick (RAM module) in the inventory.
 * This class stores technical specifications such as form factor, capacity,
 * generation, and speed, along with manufacturer and identification details.
 * It implements {@link Serializable} to allow passing between components.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class MemoryStick implements Serializable {
    private String keyID;
    private FormFactor formFactor;
    private MemoryCapacity capacity;
    private MemoryGeneration generation;
    private MemorySpeed speed;
    private String manufacturer, serialNumber, extra_inf;

    /**
     * Default constructor for Firebase Firestore deserialization.
     */
    public MemoryStick() {}

    /**
     * Constructs a new MemoryStick with all technical details.
     *
     * @param formFactor   The physical design of the module (e.g., DIMM, SO-DIMM).
     * @param capacity     The storage capacity (e.g., 4GB, 8GB).
     * @param generation   The memory technology (e.g., DDR3, DDR4).
     * @param speed        The operating frequency (e.g., 1600MHz).
     * @param manufacturer The company that produced the module.
     * @param serialNumber The unique serial identifier of the stick.
     * @param extra_inf    Additional information or AI detection notes.
     */
    public MemoryStick(FormFactor formFactor, MemoryCapacity capacity, MemoryGeneration generation, MemorySpeed speed, String manufacturer, String serialNumber, String extra_inf) {
        this.formFactor = formFactor;
        this.capacity = capacity;
        this.generation = generation;
        this.speed = speed;
        this.manufacturer = manufacturer;
        this.serialNumber = serialNumber;
        this.extra_inf = extra_inf;
    }

    /**
     * Gets the unique document ID from Firestore.
     * @return The unique key ID string.
     */
    public String getKeyId() {
        return keyID;
    }

    /**
     * Sets the unique document ID from Firestore.
     * @param keyID The unique key ID string.
     */
    public void setKeyId(String keyID) {
        this.keyID = keyID;
    }

    /**
     * Gets the manufacturer name.
     * @return The manufacturer string.
     */
    public String getManufacturer() {
        return manufacturer;
    }

    /**
     * Sets the manufacturer name.
     * @param manufacturer The manufacturer string.
     */
    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    /**
     * Gets the memory capacity.
     * @return The {@link MemoryCapacity} enum value.
     */
    public MemoryCapacity getCapacity() {
        return capacity;
    }

    /**
     * Sets the memory capacity.
     * @param capacity The {@link MemoryCapacity} enum value.
     */
    public void setCapacity(MemoryCapacity capacity) {
        this.capacity = capacity;
    }

    /**
     * Gets the memory generation.
     * @return The {@link MemoryGeneration} enum value.
     */
    public MemoryGeneration getGeneration() {
        return generation;
    }

    /**
     * Sets the memory generation.
     * @param generation The {@link MemoryGeneration} enum value.
     */
    public void setGeneration(MemoryGeneration generation) {
        this.generation = generation;
    }

    /**
     * Gets the physical form factor.
     * @return The {@link FormFactor} enum value.
     */
    public FormFactor getFormFactor() {
        return formFactor;
    }

    /**
     * Sets the physical form factor.
     * @param formFactor The {@link FormFactor} enum value.
     */
    public void setFormFactor(FormFactor formFactor) {
        this.formFactor = formFactor;
    }

    /**
     * Gets the memory speed/frequency.
     * @return The {@link MemorySpeed} enum value.
     */
    public MemorySpeed getSpeed() {
        return speed;
    }

    /**
     * Sets the memory speed/frequency.
     * @param speed The {@link MemorySpeed} enum value.
     */
    public void setSpeed(MemorySpeed speed) {
        this.speed = speed;
    }

    /**
     * Gets the serial number of the memory stick.
     * @return The serial number string.
     */
    public String getSerialNumber() {
        return serialNumber;
    }

    /**
     * Sets the serial number of the memory stick.
     * @param serialNumber The serial number string.
     */
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    /**
     * Gets additional information or notes about the memory stick.
     * @return The extra information string.
     */
    public String getExtra_inf() {
        return extra_inf;
    }

    /**
     * Sets additional information or notes about the memory stick.
     * @param extra_inf The extra information string.
     */
    public void setExtra_inf(String extra_inf) {
        this.extra_inf = extra_inf;
    }
}
