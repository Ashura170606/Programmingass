package com.fitness.model;

import java.util.Objects;

/**
 * Model đại diện cho Hạng thẻ hội viên (MembershipTier)
 * Ví dụ: Standard, Premium, Elite
 */
public class MembershipTier {
    private int id;
    private String tierName;
    private double discountPercent; // Ví dụ: 0%, 10%, 20%
    private String benefits;

    public MembershipTier() {
    }

    public MembershipTier(int id, String tierName, double discountPercent, String benefits) {
        this.id = id;
        this.tierName = tierName;
        this.discountPercent = discountPercent;
        this.benefits = benefits;
    }

    public MembershipTier(String tierName, double discountPercent, String benefits) {
        this.tierName = tierName;
        this.discountPercent = discountPercent;
        this.benefits = benefits;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTierName() {
        return tierName;
    }

    public void setTierName(String tierName) {
        this.tierName = tierName;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MembershipTier that = (MembershipTier) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return tierName != null ? tierName : "";
    }
}
