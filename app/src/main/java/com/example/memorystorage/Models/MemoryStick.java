package com.example.memorystorage.Models;

import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Enums.MemoryCapacity;
import com.example.memorystorage.Enums.MemoryGeneration;
import com.example.memorystorage.Enums.MemorySpeed;

import java.io.Serializable;

public class MemoryStick implements Serializable {
    private String keyID;
    private FormFactor formFactor;
    private MemoryCapacity capacity;
    private MemoryGeneration generation;
    private MemorySpeed speed; // שינוי מ-int ל-MemorySpeed
    private String manufacturer, serialNumber, extra_inf;

    public MemoryStick() {}

    public MemoryStick(FormFactor formFactor, MemoryCapacity capacity, MemoryGeneration generation, MemorySpeed speed, String manufacturer, String serialNumber, String extra_inf) {
        this.formFactor = formFactor;
        this.capacity = capacity;
        this.generation = generation;
        this.speed = speed;
        this.manufacturer = manufacturer;
        this.serialNumber = serialNumber;
        this.extra_inf = extra_inf;
    }

    public String getKeyId() {
        return keyID;
    }

    public void setKeyId(String keyID) {
        this.keyID = keyID;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public MemoryCapacity getCapacity() {
        return capacity;
    }

    public void setCapacity(MemoryCapacity capacity) {
        this.capacity = capacity;
    }

    public MemoryGeneration getGeneration() {
        return generation;
    }

    public void setGeneration(MemoryGeneration generation) {
        this.generation = generation;
    }

    public FormFactor getFormFactor() {
        return formFactor;
    }

    public void setFormFactor(FormFactor formFactor) {
        this.formFactor = formFactor;
    }

    public MemorySpeed getSpeed() {
        return speed;
    }

    public void setSpeed(MemorySpeed speed) {
        this.speed = speed;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getExtra_inf() {
        return extra_inf;
    }

    public void setExtra_inf(String extra_inf) {
        this.extra_inf = extra_inf;
    }
}