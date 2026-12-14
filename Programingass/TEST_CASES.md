# ACCURACY VERIFICATION TEST CASE SPECIFICATION
## Fitness Membership & Attendance System

- **Target System**: Fitness Membership & Attendance System
- **Testing Standard**: IEEE 829 Software Test Documentation Standard
- **Execution Engine**: JUnit 5 (Automated) & Boundary Value Analysis (BVA)
- **Execution Status**: **100% Passed (18/18 Automated Accuracy Tests Passed)**

---

## 1. Mathematical & Business Formula Verification

| Feature / Metric | Mathematical Formula | Test Inputs | Expected Result | Verified Actual | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **Total Revenue (Daily)** | $\text{Revenue} = \text{Price} \times \text{Duration}$ | $\text{Price} = \$5.00, \text{Duration} = 1$ | $\$5.00$ | $\$5.00$ | **PASS** |
| **Total Revenue (Monthly)** | $\text{Revenue} = \text{Price} \times \text{Duration}$ | $\text{Price} = \$45.00, \text{Duration} = 1$ | $\$45.00$ | $\$45.00$ | **PASS** |
| **Total Revenue (3-Month)** | $\text{Revenue} = \text{Price} \times \text{Duration}$ | $\text{Price} = \$60.00, \text{Duration} = 3$ | $\$180.00$ | $\$180.00$ | **PASS** |
| **Total Revenue (Yearly)** | $\text{Revenue} = \text{Price} \times \text{Duration}$ | $\text{Price} = \$35.00/\text{mo}, \text{Duration} = 12$ | $\$420.00$ | $\$420.00$ | **PASS** |
| **Total Revenue (VIP Annual)**| $\text{Revenue} = \text{Price} \times \text{Duration}$ | $\text{Price} = \$65.00/\text{mo}, \text{Duration} = 12$ | $\$780.00$ | $\$780.00$ | **PASS** |
| **Total Revenue (Zero Price)**| $\text{Revenue} = \text{Price} \times \text{Duration}$ | $\text{Price} = \$0.00, \text{Duration} = 6$ | $\$0.00$ | $\$0.00$ | **PASS** |

---

## 2. Accuracy Test Traceability Matrix

### Group 1: Authentication & Role Authorization Accuracy

| Test ID | Test Scenario & Objective | Inputs & Test Data | Expected Mathematical / Logical Result | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **ACC_AUTH_01** | Verify Admin credential verification and role privilege resolution | `User: admin`<br>`Pass: admin123` | Authentication object is non-null, `role == "ADMIN"`, `isAdmin() == true` | Admin account verified with full access permissions | **PASS** |
| **ACC_AUTH_02** | Verify Staff credential verification and role privilege restriction | `User: staff1`<br>`Pass: staff123` | Authentication object is non-null, `role == "STAFF"`, `isAdmin() == false` | Staff verified, category management tabs locked | **PASS** |
| **ACC_AUTH_03** | Verify authentication failure and rejection on invalid credentials | `User: admin`<br>`Pass: invalid_pass`<br>and non-existent user | Returns `null`, system refuses session generation | Login rejected, error prompt displayed | **PASS** |

---

### Group 2: Membership Information Management Accuracy

| Test ID | Test Scenario & Objective | Inputs & Test Data | Expected Mathematical / Logical Result | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **ACC_MEM_01** | Verify data completeness and non-null constraints on Show All Members | Database query on `member` table | At least 8 records; for every record: `id > 0`, `code != null`, `price >= 0`, `duration >= 1`, `revenue == price * duration` | All 8 records validated with non-null constraints | **PASS** |
| **ACC_MEM_02** | Verify Member Details query accuracy and case-insensitivity | Query code `"MEM001"` and `"mem001"` | Both queries return identical ID (`1`), Full Name: `"Tran Van An"`, Total Revenue: `5.00` | Case-insensitive lookup succeeds identically | **PASS** |
| **ACC_MEM_03** | Verify CRUD state consistency across Database lifecycle | Create `ACC_TEST_001` with `Price: 45.0, Dur: 2`, update to `Price: 40.0, Dur: 6`, delete | Insert creates record (rev=$90.0), update changes record (rev=$240.0), delete purges record | Complete state transition verified | **PASS** |
| **ACC_MEM_04** | Verify Unique Constraint enforcement on `Member Code` | Insert duplicate `member_code = "MEM001"` | Database rejects duplicate insert, throws duplicate key error, returns `false` | Duplicate insertion blocked | **PASS** |
| **ACC_MEM_05** | Verify multi-field search accuracy across Code, Name, and Phone | Search `"MEM002"`, `"Pham Minh"`, and `"093456"` | Returns exact matching member records; non-existent search returns empty list | Exact substring matching confirmed | **PASS** |

---

### Group 3: Attendance Check-in Counter Accuracy

| Test ID | Test Scenario & Objective | Inputs & Test Data | Expected Mathematical / Logical Result | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **ACC_ATT_01** | Verify exact increment of Check-in counter on attendance | Target: `MEM001` with initial count $N$ | First check-in: $N + 1$. Second check-in: $N + 2$ | Counter increments strictly by $+1$ per attendance call | **PASS** |

---

### Group 4: Analytics & Filtering Accuracy (5 Core Specifications)

| Test ID | Test Scenario & Objective | Inputs & Test Data | Expected Mathematical / Logical Result | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **ACC_ANA_01** | Verify Filter by Package Type accuracy for all packages | `Daily`, `Monthly`, `Yearly`, `VIP`, `ALL` | 100% of returned records have matching package type; `ALL` returns total count | Filter accurately partitions records by package type | **PASS** |
| **ACC_ANA_02** | Verify Display members with status "Active" accuracy | Filter: `Active` | 100% of returned records have `active_status == "Active"` | All returned records are Active | **PASS** |
| **ACC_ANA_03** | Verify Display members with status "Expired" accuracy | Filter: `Expired` | 100% of returned records have `active_status == "Expired"` | All returned records are Expired | **PASS** |
| **ACC_ANA_04** | Verify strict ascending order of Total Revenue generated | Query sorted list by Total Revenue | For all elements $i$: $\text{Revenue}[i] \le \text{Revenue}[i+1]$; $\text{Min} = \$5.00 \le \text{Max} = \$780.00$ | Ascending revenue ordering verified with zero violations | **PASS** |
| **ACC_ANA_05** | Verify Boundary Condition for Package Price $> \$50$ | Member A: $\text{Price} = \$50.00$<br>Member B: $\text{Price} = \$50.01$ | Member with $\$50.00$ is **EXCLUDED**.<br>Member with $\$50.01$ is **INCLUDED**. | Boundary conditions verified strictly | **PASS** |

---

### Group 5: Category Management & Session Audit Accuracy

| Test ID | Test Scenario & Objective | Inputs & Test Data | Expected Mathematical / Logical Result | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **ACC_CAT_01** | Verify Package Type CRUD and field preservation | New package: `CrossFit Special`, `$55.0/mo`, 3 mo | Record created, retrieved, updated to `$60.0/mo`, deleted cleanly | Package type lifecycle verified | **PASS** |
| **ACC_CAT_02** | Verify Membership Tier CRUD and discount percent accuracy | New tier: `Titanium Tier`, `15.0%` discount | Record created with `15.0%`, updated to `18.5%`, deleted cleanly | Discount percentage verified | **PASS** |
| **ACC_SES_01** | Verify SessionManager state and audit creator identity | Log in Admin, switch to Staff, log out | Session tracks user identity, reports correct `isAdmin()`, resets to `"Anonymous"` on logout | Audit logging identity verified | **PASS** |

---

## 3. Automated Execution Output

```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.3\plugins\maven\lib\maven3\bin\mvn.cmd" test
```

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.fitness.FitnessSystemTest
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.450 s -- in com.fitness.FitnessSystemTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```
