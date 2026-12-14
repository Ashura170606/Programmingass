package com.fitness.model;

import java.util.Objects;

/**
 * Model đại diện cho Loại gói tập (PackageType)
 * Ví dụ: Daily, Monthly, Yearly, VIP
 */
public class PackageType {
    private int id;
    private String typeName;
    private double defaultPrice;
    private int defaultDuration; // tính theo tháng
    private String description;

    public PackageType() {
    }

    public PackageType(int id, String typeName, double defaultPrice, int defaultDuration, String description) {
        this.id = id;
        this.typeName = typeName;
        this.defaultPrice = defaultPrice;
        this.defaultDuration = defaultDuration;
        this.description = description;
    }

    public PackageType(String typeName, double defaultPrice, int defaultDuration, String description) {
        this.typeName = typeName;
        this.defaultPrice = defaultPrice;
        this.defaultDuration = defaultDuration;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public double getDefaultPrice() {
        return defaultPrice;
    }

    public void setDefaultPrice(double defaultPrice) {
        this.defaultPrice = defaultPrice;
    }

    public int getDefaultDuration() {
        return defaultDuration;
    }

    public void setDefaultDuration(int defaultDuration) {
        this.defaultDuration = defaultDuration;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PackageType that = (PackageType) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return typeName != null ? typeName : "";
    }
}
