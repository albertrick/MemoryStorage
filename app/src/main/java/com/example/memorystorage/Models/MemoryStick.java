package com.example.memorystorage.Models;

import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Enums.MemoryCapacity;
import com.example.memorystorage.Enums.MemoryGeneration;

public class MemoryStick {
    private String id;
    private MemoryCapacity capacity;
    private MemoryGeneration generation;
    private FormFactor formFactor;
    private int speedMHz;
    private String manufacturer, serialNumber, extra_inf;

    public MemoryStick() {}

    public MemoryStick(MemoryCapacity capacity, MemoryGeneration generation, FormFactor formFactor, int speedMHz, String manufacturer, String serialNumber, String extra_inf) {
        this.capacity = capacity;
        this.generation = generation;
        this.formFactor = formFactor;
        this.speedMHz = speedMHz;
        this.manufacturer = manufacturer;
        this.serialNumber = serialNumber;
        this.extra_inf = extra_inf;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getSpeedMHz() {
        return speedMHz;
    }

    public void setSpeedMHz(int speedMHz) {
        this.speedMHz = speedMHz;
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