package com.fitness.model;

import java.util.Date;

/**
 * Model đại diện cho Hội viên phòng gym (Member)
 * Bao gồm đầy đủ các trường thông tin theo yêu cầu đề bài:
 * ID, Member Code, Full Name, Package Type, Gender, Membership Tier,
 * Phone Number, Price, Duration (Months), Active Status, Check-in Count,
 * và Total Revenue = Price * Duration.
 */
public class Member {
    private int id;
    private String memberCode;
    private String fullName;
    private PackageType packageType;
    private int packageTypeId;
    private String gender; // "Male", "Female", "Other"
    private MembershipTier membershipTier;
    private int membershipTierId;
    private String phoneNumber;
    private double price;
    private int duration; // in months
    private String activeStatus; // "Active", "Expired", "Frozen"
    private int checkInCount;
    private String createdBy;
    private Date createdAt;

    public Member() {
        this.activeStatus = "Active";
        this.checkInCount = 0;
        this.gender = "Male";
        this.duration = 1;
    }

    public Member(int id, String memberCode, String fullName, PackageType packageType,
                  String gender, MembershipTier membershipTier, String phoneNumber,
                  double price, int duration, String activeStatus, int checkInCount,
                  String createdBy) {
        this.id = id;
        this.memberCode = memberCode;
        this.fullName = fullName;
        this.packageType = packageType;
        if (packageType != null) {
            this.packageTypeId = packageType.getId();
        }
        this.gender = gender;
        this.membershipTier = membershipTier;
        if (membershipTier != null) {
            this.membershipTierId = membershipTier.getId();
        }
        this.phoneNumber = phoneNumber;
        this.price = price;
        this.duration = duration;
        this.activeStatus = activeStatus;
        this.checkInCount = checkInCount;
        this.createdBy = createdBy;
    }

    public Member(String memberCode, String fullName, PackageType packageType,
                  String gender, MembershipTier membershipTier, String phoneNumber,
                  double price, int duration, String activeStatus, int checkInCount,
                  String createdBy) {
        this(0, memberCode, fullName, packageType, gender, membershipTier,
             phoneNumber, price, duration, activeStatus, checkInCount, createdBy);
    }

    // ==========================================
    // Computed Property: Total Revenue = Price * Duration
    // ==========================================
    public double getTotalRevenue() {
        return this.price * this.duration;
    }

    // ==========================================
    // Getters and Setters
    // ==========================================
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMemberCode() {
        return memberCode;
    }

    public void setMemberCode(String memberCode) {
        this.memberCode = memberCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public PackageType getPackageType() {
        return packageType;
    }

    public void setPackageType(PackageType packageType) {
        this.packageType = packageType;
        if (packageType != null) {
            this.packageTypeId = packageType.getId();
        }
    }

    public int getPackageTypeId() {
        if (packageType != null) {
            return packageType.getId();
        }
        return packageTypeId;
    }

    public void setPackageTypeId(int packageTypeId) {
        this.packageTypeId = packageTypeId;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public MembershipTier getMembershipTier() {
        return membershipTier;
    }

    public void setMembershipTier(MembershipTier membershipTier) {
        this.membershipTier = membershipTier;
        if (membershipTier != null) {
            this.membershipTierId = membershipTier.getId();
        }
    }

    public int getMembershipTierId() {
        if (membershipTier != null) {
            return membershipTier.getId();
        }
        return membershipTierId;
    }

    public void setMembershipTierId(int membershipTierId) {
        this.membershipTierId = membershipTierId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getActiveStatus() {
        return activeStatus;
    }

    public void setActiveStatus(String activeStatus) {
        this.activeStatus = activeStatus;
    }

    public int getCheckInCount() {
        return checkInCount;
    }

    public void setCheckInCount(int checkInCount) {
        this.checkInCount = checkInCount;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // Helper getters for table display
    public String getPackageTypeName() {
        return packageType != null ? packageType.getTypeName() : "N/A";
    }

    public String getMembershipTierName() {
        return membershipTier != null ? membershipTier.getTierName() : "N/A";
    }

    @Override
    public String toString() {
        return "Member{" +
                "id=" + id +
                ", memberCode='" + memberCode + '\'' +
                ", fullName='" + fullName + '\'' +
                ", packageType=" + getPackageTypeName() +
                ", gender='" + gender + '\'' +
                ", tier=" + getMembershipTierName() +
                ", phone='" + phoneNumber + '\'' +
                ", price=" + price +
                ", duration=" + duration +
                ", status='" + activeStatus + '\'' +
                ", checkIns=" + checkInCount +
                ", totalRevenue=" + getTotalRevenue() +
                '}';
    }
}
