package com.example.kickoff.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Pitch implements Payable, Manageable {
    private Integer id;
    private String name;
    private String surfaceType;
    private Integer capacity;
    private BigDecimal hourlyPrice;

    public Pitch() {
        this.hourlyPrice = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public Pitch(Integer id, String name, String surfaceType, Integer capacity, BigDecimal hourlyPrice) {
        this.id = id;
        this.name = name;
        this.surfaceType = surfaceType;
        this.capacity = capacity;
        setHourlyPrice(hourlyPrice);
    }

    @Override
    public BigDecimal calculateFee() {
        return hourlyPrice == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : hourlyPrice;
    }

    @Override
    public String getDisplaySummary() {
        return name + " (" + surfaceType + ", cap " + capacity + ", " + calculateFee() + " KGS/hr)";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public void setSurfaceType(String surfaceType) {
        this.surfaceType = surfaceType;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getHourlyPrice() {
        return hourlyPrice;
    }

    public void setHourlyPrice(BigDecimal hourlyPrice) {
        this.hourlyPrice = (hourlyPrice == null ? BigDecimal.ZERO : hourlyPrice).setScale(2, RoundingMode.HALF_UP);
    }

    // Equality is based strictly on persisted primary key id so unsaved pitches (id == null or <= 0) never collide.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pitch other = (Pitch) o;
        return id != null && id > 0 && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Pitch{id=" + id + ", name='" + name + "', surfaceType='" + surfaceType
                + "', capacity=" + capacity + ", hourlyPrice=" + hourlyPrice + "}";
    }
}
