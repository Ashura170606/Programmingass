# Fitness Membership & Attendance System

Professional Gym Membership Management & Attendance System developed using **MVC + DAO Pattern**, **Maven**, **Java Swing (FlatLaf Look and Feel)**, and **MySQL Database**.

---

## 1. Project Directory Layout (Maven Standard)

```text
Programingass/
├── pom.xml                                        # Maven Project Object Model (MySQL Connector, FlatLaf, JUnit 5)
├── README.md                                      # Documentation & Guide
├── TEST_CASES.md                                  # Test Specification Matrix Document
├── run.bat                                        # One-click Windows startup batch script
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── database.sql                       # DDL schema script and seed demo data
    │   │   └── db.properties                      # MySQL JDBC connection parameters
    │   │
    │   └── java/
    │       └── com/fitness/
    │           ├── Main.java                      # Application entry point (Look & Feel + DB initialization)
    │           │
    │           ├── model/                         # [Data Layer - Entities]
    │           │   ├── Staff.java                 # Staff model (ID, username, password, role, fullName)
    │           │   ├── Member.java                # Member profile (11 attributes + computed Total Revenue)
    │           │   ├── PackageType.java           # Package types (Daily, Monthly, Yearly, VIP)
    │           │   └── MembershipTier.java        # Membership tiers (Standard, Premium, Elite)
    │           │
    │           ├── dao/                           # [Data Access Layer - DAO Pattern]
    │           │   ├── StaffDAO.java              # Authentication and staff queries
    │           │   ├── MemberDAO.java             # Member CRUD, check-in, revenue sort, filters
    │           │   ├── PackageTypeDAO.java        # Package type CRUD
    │           │   └── MembershipTierDAO.java     # Membership tier CRUD
    │           │
    │           ├── view/                          # [Presentation Layer - Java Swing]
    │           │   ├── login/
    │           │   │   └── LoginFrame.java        # Staff authentication window
    │           │   ├── main/
    │           │   │   └── MainFrame.java         # Root window with CardLayout navigation
    │           │   ├── member/
    │           │   │   ├── MemberPanel.java       # Member table view and management toolbar
    │           │   │   └── MemberFormDialog.java  # Member Add/Edit/View dialog with validation
    │           │   ├── category/
    │           │   │   ├── PackageTypePanel.java  # Package types management view
    │           │   │   └── MembershipTierPanel.java # Membership tiers management view
    │           │   ├── analytics/
    │           │   │   └── AnalyticsPanel.java    # Attendance and analytics dashboard
    │           │   └── components/
    │           │       └── ComboBoxItemRenderer.java # Custom list cell renderer
    │           │
    │           ├── controller/                    # [Controller Layer - MVC Controllers]
    │           │   ├── LoginController.java       # Login events and authentication flow
    │           │   ├── MainController.java        # View routing and card switching
    │           │   ├── MemberController.java      # Member CRUD, search, check-in handlers
    │           │   ├── PackageTypeController.java # Package type handlers
    │           │   ├── MembershipTierController.java # Membership tier handlers
    │           │   └── AnalyticsController.java   # 5 core analytics and filtering operations
    │           │
    │           └── util/                          # [Utilities]
    │               ├── DatabaseHelper.java        # Singleton connection pool & auto-init
    │               └── SessionManager.java        # Singleton active session & audit logger
    │
    └── test/
        └── java/
            └── com/fitness/
                └── FitnessSystemTest.java         # JUnit 5 automated test suite (15 test cases)
```

---

## 2. Implemented Features & Requirements

### Section 1: Membership Information Management
- **Show all members**: Clean table format with status highlighting (Green = Active, Red = Expired, Orange = Frozen).
- **Add a new member**: Full validation, auto-detection of default prices and durations, duplicate Member Code rejection.
- **Update/Modify member by Code**: Modify profile while preserving Member Code integrity.
- **Delete member by Code**: Safe deletion with confirmation prompt.
- **View member details by Code**: Read-only dialog view; double-clicking a table row opens details immediately.
- **Attendance Check-in**: Fast one-click check-in counter increment with status alerts.

### Section 2: Attendance & Membership Analytics Functions
1. **Display members based on selected Package Type**: Filter by Daily, Monthly, Yearly, VIP, or All.
2. **Display members with status "Active"**: Shows only active members.
3. **Display members with status "Expired" (Need renewal)**: Shows expired members requiring follow-up.
4. **Display members sorted by Total Revenue generated in ascending order**: `Total Revenue = Price * Duration` in ascending order.
5. **Display members with a Package Price greater than $50**: Filters high-tier package memberships.
6. **KPI Dashboard Cards**: Synchronized live metrics for Total Filtered Members, Active Count, Expired Count, and Total Revenue.

---

## 3. Demo User Accounts

| Username | Password | Role | Access Level |
| :--- | :--- | :--- | :--- |
| **`admin`** | **`admin123`** | **ADMIN** | Full administrative access (Members, Analytics, Packages, Tiers) |
| **`staff1`** | **`staff123`** | **STAFF** | Front desk access (Members, Check-in, Analytics; category tabs locked) |

---

## 4. How to Run the Application

### Option 1: One-Click Startup Script (Windows)
Double-click [run.bat](file:///c:/Users/Youngboysitinh/Documents/Programingass/run.bat).

### Option 2: IntelliJ IDEA / Eclipse
1. Open the project root directory in IntelliJ IDEA.
2. Right-click [Main.java](file:///c:/Users/Youngboysitinh/Documents/Programingass/src/main/java/com/fitness/Main.java) and select **Run 'Main.main()'**.

### Option 3: Maven CLI
```bash
mvn exec:java
```

### Run Automated Tests
```bash
mvn test
```
All 15 automated test cases pass with 0 failures and 0 errors.
