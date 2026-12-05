# OceanFleet — Commercial Vessel Performance Registry

A clean, modular Java console application built to register, store, query, and benchmark the operational cruising speeds of commercial maritime fleets.

---

## Project Overview

Maritime fleet operators, port logistics coordinators, and shipping dispatchers need a fast, reliable way to log commercial vessels, inspect individual vessel metrics by registration ID, and immediately spot top-performing ships across a fleet.

**OceanFleet** provides an interactive command-line vessel performance registry that handles the complete maritime tracking workflow:

1. **Structured Fleet Ingestion:** Accepts any number of vessel records in colon-delimited format (`vesselId:vesselName:averageSpeed:vesselType`) and stores them in insertion order.
2. **Exact-Match ID Lookup:** Performs deterministic, case-sensitive linear search to retrieve a specific vessel's profile or display a clear not-found notice (`Vessel Id <id> not found.`).
3. **Peak Velocity Benchmarking:** Scans the entire registered fleet using `Double.compare` precision to identify the maximum average cruising speed (in knots) and returns **every vessel tied for that peak speed**, preserving registration order.
4. **Encapsulated State Integrity:** Protects the internal fleet collection via defensive copying on both `getVesselList()` and `setVesselList(List<Vessel>)`, preventing external callers from mutating internal storage.

---

## Key Features & Design Concepts

- **Encapsulated Domain Entity (`Vessel`):** Clean Java POJO modeling `vesselId`, `vesselName`, `averageSpeed`, and `vesselType` with both no-argument and fully-parameterized constructors plus full getter/setter accessors.
- **Defensive Copying & Collection Safety (`VesselUtil`):** Returns fresh `ArrayList` copies from `getVesselList()` and defensively copies incoming lists in `setVesselList(...)` (converting `null` inputs safely into an empty list), eliminating shared-reference corruption bugs.
- **Null-Safe Case-Sensitive Linear Search (`getVesselById`):** Safeguards against `null` query IDs, `null` list entries, and vessels with `null` identifiers while enforcing exact case-sensitive ID matching (`"V001"` ≠ `"v001"`).
- **Two-Pass Peak Benchmarking Algorithm (`getHighPerformanceVessels`):** Runs in $O(n)$ linear time to find the peak velocity and collect all vessels matching it via `Double.compare(...) == 0`, gracefully handling empty fleets, single-vessel fleets, ties, zero speeds, and subtle floating-point differences.
- **Layered Separation of Concerns (`model` / `util` / `ui`):** Isolates data representation, business logic/collection management, and console I/O into distinct packages for maintainability and independent unit testing.
- **GitFlow Iterative Development (`UC1`–`UC6`):** Delivered incrementally across 6 milestone feature branches (`UC1` through `UC6`), each verified with JUnit 5 tests before integration into `develop`.

---

## Tech Stack

| Layer | Technology |
|:---|:---|
| **Language** | Java SE 17 |
| **Build System** | Apache Maven (`maven-compiler-plugin`, `maven-surefire-plugin`) |
| **Testing Framework** | JUnit 5 (Jupiter API & Parameterized Tests `5.10.2`) |
| **Data Structures** | `java.util.ArrayList` (Indexed Linear Traversal & Defensive Copies) |
| **Version Control** | Git & GitHub (GitFlow: `main`, `develop`, `feature/UC1`–`feature/UC6`) |

---

## Detailed System Architecture

### Component & Data Flow Diagram

```mermaid
flowchart TD
    UI["UserInterface (com.oceanfleet.ui)"] -->|"1. Parses 'ID:Name:Speed:Type' lines"| MODEL["Vessel (com.oceanfleet.model)"]
    UI -->|"2. Registers vessels via addVesselPerformance()"| UTIL["VesselUtil (com.oceanfleet.util)"]
    UTIL -->|"Maintains encapsulated fleet"| LIST["Private ArrayList of Vessel"]
    UTIL -->|"getVesselList() / setVesselList()"| COPY["Defensive Copy Boundary"]
    UI -->|"3. Queries speed via getVesselById(queryId)"| UTIL
    UTIL -->|"Found Vessel"| FMT1["Formatted Output: ID | Name | Type | Speed knots"]
    UTIL -.->|"Not Found (null)"| FMT2["Formatted Output: Vessel Id <id> not found."]
    UI -->|"4. Benchmarks fleet via getHighPerformanceVessels()"| UTIL
    UTIL -->|"All vessels matching peak speed"| FMT3["Formatted Output: High performance vessels are ..."]
```

### Runtime Execution Sequence

```mermaid
sequenceDiagram
    actor Operator
    participant UI as UserInterface
    participant Vessel as Vessel
    participant Util as VesselUtil

    Operator->>UI: Enter vessel count (N)
    loop N times
        Operator->>UI: Enter "vesselId:vesselName:averageSpeed:vesselType"
        UI->>Vessel: new Vessel(id, name, speed, type)
        UI->>Util: addVesselPerformance(vessel)
    end
    Operator->>UI: Enter Vessel Id to check speed
    UI->>Util: getVesselById(queryId)
    alt Vessel Found
        Util-->>UI: Matched Vessel object
        UI-->>Operator: Print "<id> | <name> | <type> | <speed> knots"
    else Vessel Not Found
        Util-->>UI: null
        UI-->>Operator: Print "Vessel Id <queryId> not found."
    end
    UI->>Util: getHighPerformanceVessels()
    Util->>Util: Pass 1: Find peakSpeed across fleet
    Util->>Util: Pass 2: Collect all vessels where Double.compare(speed, peakSpeed) == 0
    Util-->>UI: List of top-performing Vessels
    UI-->>Operator: Print "High performance vessels are" + formatted records
```

### Package & Class Responsibility Table

| Package | Class | Role & Responsibility |
|:---|:---|:---|
| `com.oceanfleet.model` | `Vessel` | Domain entity encapsulating `vesselId` (`String`), `vesselName` (`String`), `averageSpeed` (`double`), and `vesselType` (`String`) with no-arg and 4-arg constructors and standard getters/setters. |
| `com.oceanfleet.util` | `VesselUtil` | Fleet repository and analytics service; manages internal `List<Vessel>` with defensive copying (`getVesselList`, `setVesselList`), vessel registration (`addVesselPerformance`), case-sensitive linear lookup (`getVesselById`), and peak-speed filtering (`getHighPerformanceVessels`). |
| `com.oceanfleet.ui` | `UserInterface` | Interactive console entry point (`main` / `run`); orchestrates vessel ingestion (`recordVessels`), ID query (`lookupVesselById`), benchmark reporting (`showTopPerformers`), and uniform pipe-delimited formatting (`printVesselRecord`). |

---

## Development Milestones (`UC1`–`UC6`)

The system was developed iteratively using GitFlow across 6 feature branches merged into `develop`:

| Milestone | Feature Branch | Scope & Deliverable |
|:---|:---|:---|
| **UC1** | `feature/UC1-create-vessel-model` | Created the core `Vessel` domain entity POJO with full encapsulation and constructors. |
| **UC2** | `feature/UC2-store-vessel-records` | Introduced `VesselUtil` with `ArrayList`-backed fleet storage and `addVesselPerformance(...)`. |
| **UC3** | `feature/UC3-search-vessel-by-id` | Implemented null-safe, case-sensitive linear lookup via `getVesselById(String)`. |
| **UC4** | `feature/UC4-high-performance-vessels` | Added $O(n)$ peak velocity detection and multi-vessel tie filtering (`getHighPerformanceVessels`). |
| **UC5** | `feature/UC5-console-user-interface` | Built `UserInterface` for interactive colon-delimited ingestion, lookup, and formatted output. |
| **UC6** | `feature/UC6-oops-refactoring` | Hardened OOP encapsulation by introducing defensive copying in `getVesselList()` and `setVesselList(...)`. |

---

## Complete Directory Structure

```text
OceanFleet/
├── pom.xml
├── .gitignore
└── src/
    ├── main/
    │   └── java/
    │       └── com/oceanfleet/
    │           ├── model/
    │           │   └── Vessel.java
    │           ├── ui/
    │           │   └── UserInterface.java
    │           └── util/
    │               └── VesselUtil.java
    └── test/
        └── java/
            └── com/oceanfleet/
                ├── model/
                │   └── VesselTest.java
                ├── ui/
                │   └── UserInterfaceTest.java
                └── util/
                    ├── VesselUtilHighPerformanceTest.java
                    └── VesselUtilTest.java
```

---

## Test Suite Inventory & Verification Coverage

The test suite mirrors every production package under `src/test/java/com/oceanfleet/`, comprising **4 test classes** and **54 JUnit 5 test executions** (0 failures, 0 errors, 0 skipped).

### Test Folders & Packages

- `src/test/java/com/oceanfleet/model` — Entity constructor, accessor, speed precision, and edge-string tests
- `src/test/java/com/oceanfleet/util` — Fleet storage, defensive copying, null handling, linear search, and high-performance benchmarking tests
- `src/test/java/com/oceanfleet/ui` — Full console stdin/stdout end-to-end workflow tests

### Complete File-by-File Test Suite Inventory

| Test Package | Test Class File | Test Count | Verified Scenarios |
|:---|:---|:---:|:---|
| `com.oceanfleet.model` | `VesselTest.java` | **17** | No-arg constructor defaults (`null` strings, `0.0` speed); 4-arg constructor; full getters/setters; selective updates preserving unchanged fields; 7 parameterized decimal/zero/edge speeds (`0.0`, `0.001`, `19.875`, `32.456789`, etc.); 4 edge-string scenarios (empty, whitespace, symbols/hyphens); resetting fields to `null`; instance independence. |
| `com.oceanfleet.util` | `VesselUtilTest.java` | **19** | Empty initial state; adding single & multiple vessels in exact insertion order; `setVesselList(null)` safe reset; bidirectional defensive copying (mutating passed-in list via `add`/`set`/`clear` or mutating returned snapshot never corrupts internal fleet); first/middle/last ID lookup; 8 parameterized non-matching/case-mismatched/padded/blank ID queries; `null` query; empty fleet query; skipping `null` list entries and `null` vessel IDs without NPE; duplicate ID returns first match. |
| `com.oceanfleet.util` | `VesselUtilHighPerformanceTest.java` | **10** | Single peak speed at start, middle, and last positions; multi-way speed ties preserving insertion order; single-vessel fleet; empty fleet returning non-null empty list; all vessels with equal speeds; all-zero speeds; fine-grained floating-point precision (`25.5000001` vs `25.5000000`); original `Vessel` reference preservation and returned list isolation. |
| `com.oceanfleet.ui` | `UserInterfaceTest.java` | **8** | Full console runs verifying all interactive prompts and pipe-formatted output (`ID | Name | Type | Speed knots`) for found IDs, missing IDs (`Vessel Id ... not found.`), case-sensitive lookup mismatch, tied top performers (excluding slower ships), single-vessel fleet, empty (`0`-vessel) fleet edge case, trimmed whitespace around count/query ID, and zero/high-precision decimal speeds with multi-word names. |
| **Total** | **4 Test Classes** | **54** | **100% Pass Rate (0 Failures, 0 Errors, 0 Skipped)** |

---

## Sample Input / Output

### Example 1 — Vessel Found & Tied High-Performance Vessels

**Console Session:**
```text
Enter the number of vessels to be added
3
Enter vessel details
V001:Sea King:25.5:Cargo
Enter vessel details
V002:Ocean Star:18.0:Tanker
Enter vessel details
V003:Wave Rider:25.5:Cruise
Enter the Vessel Id to check speed
V002
V002 | Ocean Star | Tanker | 18.0 knots
High performance vessels are
V001 | Sea King | Cargo | 25.5 knots
V003 | Wave Rider | Cruise | 25.5 knots
```

### Example 2 — Vessel ID Not Found

**Console Session:**
```text
Enter the number of vessels to be added
2
Enter vessel details
V001:Sea King:25.5:Cargo
Enter vessel details
V002:Ocean Star:18.0:Tanker
Enter the Vessel Id to check speed
V009
Vessel Id V009 not found.
High performance vessels are
V001 | Sea King | Cargo | 25.5 knots
```

---

## Setup Instructions

### Prerequisites
- **Java Development Kit (JDK):** Java 17 or higher (`java -version`)
- **Apache Maven:** Maven 3.9+ (`mvn -version`)

### Clone & Build

```bash
git clone https://github.com/AshishSrivastava01/OceanFleet.git
cd OceanFleet
mvn clean compile
```

---

## Execution Steps

Compile and run the interactive console interface:

```bash
mvn compile
java -cp target/classes com.oceanfleet.ui.UserInterface
```

Enter the number of vessels, supply each record as `ID:Name:Speed:Type`, and enter a Vessel ID to inspect its speed and benchmark the fleet.

---

## How to Clone, Set Up & Run (For Other Users)

Anyone cloning this repository onto a new machine (reviewers, teammates, or contributors) can get up and running in a few minutes:

### 1. Check Prerequisites
- **Git** (`git --version`)
- **JDK 17+** (`java -version`)
- **Apache Maven 3.9+** (`mvn -v`)
- *(No database or external services required!)*

### 2. Clone the Repository
```bash
# Option A: HTTPS (recommended for quick cloning)
git clone https://github.com/ashishsrivastava1712/OceanFleet.git
cd OceanFleet

# Option B: SSH (if you have GitHub SSH keys configured)
git clone git@github.com:ashishsrivastava1712/OceanFleet.git
cd OceanFleet
```
*(If you plan to submit changes via Pull Request, click **Fork** on GitHub first and clone your forked repository URL instead.)*

### 3. Switch to the Code Branch (`develop`)
> **Important:** The default `main` branch contains only the project documentation (`README.md`). All application source code and automated tests live on the **`develop`** branch.

```bash
git fetch --all
git checkout develop
```

### 4. Configure Your Local Machine
No database, `.env`, or external service setup is required — this is a self-contained Java 17 Maven console application.

### 5. Run Tests & Start the Application
```bash
# 1. Compile and run all 54 JUnit 5 unit tests
mvn clean test

# 2. Run the interactive console application
java -cp target/classes com.oceanfleet.ui.UserInterface
```
**IDE Setup (IntelliJ IDEA / Eclipse / VS Code):** Import as a Maven project (`pom.xml`), select JDK 17+, and run `com.oceanfleet.ui.UserInterface`.

**Verify:** Follow the console prompts to add vessels (`V001:Sea King:25.5:Cargo`) and query a Vessel ID.

### 6. Common First-Time Setup Tips
- **Don't see `src/` after cloning?** Run `git checkout develop` — you are still on the documentation-only `main` branch.
- **Port conflict (`8080` or `5173` already in use)?** Stop the process occupying the port or override the port locally before starting.
- **Permission error on `./mvnw` (macOS/Linux)?** Run `chmod +x mvnw` once before executing `./mvnw`.

---

## How to Start the Application

Follow these step-by-step instructions to start the **OceanFleet** interactive console application:

### Step 1: Clone & Switch to the Code Branch (`develop`)
```bash
git clone https://github.com/ashishsrivastava1712/OceanFleet.git
cd OceanFleet
git checkout develop
```

### Step 2: Compile the Project
Ensure **JDK 17+** and **Apache Maven 3.9+** are installed, then compile:
```bash
mvn clean compile
```

### Step 3: Launch the Application
**Option A — Run via `java` CLI:**
```bash
java -cp target/classes com.oceanfleet.ui.UserInterface
```

**Option B — Run via Maven Exec Plugin:**
```bash
mvn exec:java -Dexec.mainClass="com.oceanfleet.ui.UserInterface"
```

**Option C — From IntelliJ IDEA / Eclipse:**
Open `src/main/java/com/oceanfleet/ui/UserInterface.java` and run the `main()` method.

### Step 4: Interact with the Console Prompts
Enter the number of vessels, colon-separated vessel entries (`id:name:speed:type`), and the Vessel ID to look up:
```text
Enter the number of vessels to be added
2
Enter vessel details
V001:Sea King:25.5:Cargo
V002:Ocean Star:30.0:Tanker
Enter the Vessel Id to check speed
V001
```

---

## Testing Instructions

Run the complete JUnit 5 test suite (54 tests across 4 classes):

```bash
mvn test
```

Run an individual test class:

```bash
mvn test -Dtest=VesselUtilTest
mvn test -Dtest=VesselUtilHighPerformanceTest
mvn test -Dtest=UserInterfaceTest
```

---

## Author

**Ashish Srivastava**
