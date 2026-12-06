<div align="center">

# Smart Academic Course Registration & Credit Optimization System

**A Java desktop application that picks the best course load for a semester using 0-1 Knapsack dynamic programming.**

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![UI](https://img.shields.io/badge/UI-Swing-4F46E5)
![Algorithm](https://img.shields.io/badge/Algorithm-DP%20Knapsack-10B981)
![Build](https://img.shields.io/badge/Build-Maven%20%7C%20javac-blue)

![Optimized result](docs/screenshots/02-optimized-w18.png)

</div>

---

## Table of contents
1. [Overview](#1-overview)
2. [Features](#2-features)
3. [Screenshots](#3-screenshots)
4. [How the algorithm works](#4-how-the-algorithm-works)
5. [Architecture](#5-architecture)
6. [Project structure](#6-project-structure)
7. [Getting started](#7-getting-started)
8. [User guide](#8-user-guide)
9. [Worked example](#9-worked-example)
10. [Testing](#10-testing)
11. [Design decisions & limitations](#11-design-decisions--limitations)
12. [Future work](#12-future-work)

---

## 1. Overview

In credit-hour universities a student may register up to a maximum number of credit hours **W**
per semester from a catalog of **n** courses. Choosing courses by hand often leaves allowed hours
unused or produces a sub-optimal load.

This system takes **W** and the list of candidate courses and automatically finds the optimal subset:

| Priority | Objective |
|---|---|
| Primary | **Maximize** total registered credit hours, without exceeding W |
| Secondary (tie-break) | **Maximize** the number of registered courses |

**Inputs**

- the maximum allowed credit hours **W**
- a table of candidate courses: code, title, credit hours `ci`, prerequisite status, optional lecture slot

**Outputs**

- the recommended list of courses
- total utilized credit hours
- credit utilization percentage `sum(ci) / W x 100`
- number of selected courses (plus unused hours and a schedule-conflict warning)

## 2. Features

- Optimal solution via dynamic programming (verified against brute force, see [Testing](#10-testing))
- Deterministic tie-breaking: more courses win when total hours are equal
- Courses with unmet prerequisites are excluded automatically and shown grayed out
- Editable table: change any cell directly (invalid edits are rejected and the old value is kept)
- Add / remove courses, load a ready-made sample catalog
- Result dashboard: hours used, utilization %, course count, unused hours, progress bar
- Optional lecture slot with a **schedule-conflict warning** (case-insensitive)
- Clean layered code: model / algorithm / service / UI, no external dependencies

## 3. Screenshots

### 3.1 Start-up with the sample catalog
Ten sample courses are loaded. `CS410` is grayed out because its prerequisites are not satisfied.

![Start-up](docs/screenshots/01-startup.png)

### 3.2 Optimal load for W = 18
Six courses fill all 18 hours (100% utilization). Selected rows are highlighted in green.

![W = 18](docs/screenshots/02-optimized-w18.png)

### 3.3 A smaller limit (W = 12)
Changing W re-solves the problem. Four courses give exactly 12 hours.

![W = 12](docs/screenshots/03-optimized-w12.png)

### 3.4 Schedule-conflict warning
Two selected courses share the same slot, so a warning appears under the utilization bar.
The optimizer itself does not forbid conflicts (see [limitations](#11-design-decisions--limitations)).

![Conflict](docs/screenshots/04-slot-conflict.png)

### 3.5 Adding a new course
Fill the form on the left and press **Add course**. Code and title are required, credit hours must be
a positive whole number, and course codes must be unique.

![Add course](docs/screenshots/05-add-course-form.png)

## 4. How the algorithm works

Each eligible course is an item whose **weight and value are both its credit hours**.
The capacity is **W**. This is the classic 0-1 Knapsack problem.

Let `dp[i][w]` be the best result using the first `i` courses with capacity `w`:

```
dp[0][w] = 0
dp[i][w] = dp[i-1][w]                                     if ci > w
dp[i][w] = max( dp[i-1][w],  dp[i-1][w - ci] + ci )       if ci <= w
```

**Tie-break trick.** Instead of storing only hours, each cell stores one number:

```
value = hours * 1_000_000 + courseCount
```

Taking a course adds `ci * 1_000_000 + 1`. A single `max` comparison therefore maximizes hours first
and, only when hours are equal, the number of courses. No second pass is needed.

**Reconstruction.** Starting from `dp[n][W]`, walk back: if `dp[i][w] != dp[i-1][w]` then course `i`
was taken, so subtract its credits from `w`.

| | Value |
|---|---|
| Time | O(n x W) |
| Memory | O(n x W) |
| Exactness | Optimal (not a heuristic) |

## 5. Architecture

```mermaid
flowchart LR
    UI["ui<br/>MainPanel, ControlPanel,<br/>CourseTablePanel, ResultsPanel"] --> SVC["service<br/>RegistrationService,<br/>ConflictDetector"]
    SVC --> ALG["algorithm<br/>KnapsackOptimizer"]
    SVC --> MOD["model<br/>Course, OptimizationResult"]
    ALG --> MOD
    UI --> MOD
```

- **model** has no dependencies. `Course` and `OptimizationResult` are immutable records.
- **algorithm** knows nothing about the UI or the eligibility rules; it only solves the knapsack.
- **service** applies business rules (eligibility filter, validation of W, conflict detection).
- **ui** only displays data and forwards user actions. `MainPanel` implements `ControlPanel.Actions`.

Flow of one optimization:

```mermaid
sequenceDiagram
    actor User
    participant UI as MainPanel
    participant S as RegistrationService
    participant K as KnapsackOptimizer
    User->>UI: press "Optimize registration"
    UI->>S: optimize(courses, W)
    S->>S: keep only eligible courses
    S->>K: optimize(eligible, W)
    K-->>S: selected courses
    S->>S: detect slot conflicts
    S-->>UI: OptimizationResult
    UI-->>User: highlighted rows + statistics
```

## 6. Project structure

```
course-registration-optimizer/
|-- pom.xml                         Maven build (Java 17, JUnit 5)
|-- run.sh / run.bat                build and run without Maven
|-- docs/screenshots/               images used in this README
`-- src/
    |-- main/java/com/university/registration/
    |   |-- Main.java                       entry point
    |   |-- model/
    |   |   |-- Course.java                 immutable course + validation
    |   |   `-- OptimizationResult.java     result and derived values
    |   |-- algorithm/
    |   |   `-- KnapsackOptimizer.java      0-1 knapsack DP
    |   |-- service/
    |   |   |-- RegistrationService.java    business logic
    |   |   `-- ConflictDetector.java       shared-slot detection
    |   |-- util/
    |   |   `-- SampleData.java             demo catalog
    |   `-- ui/
    |       |-- Theme.java                  colors and fonts
    |       |-- MainFrame.java              window
    |       |-- MainPanel.java              screen wiring
    |       |-- ControlPanel.java           W input, add form, buttons
    |       |-- CourseTablePanel.java       table card
    |       |-- CourseTableModel.java       table model + validation
    |       |-- CourseTableRenderer.java    row highlighting
    |       |-- ResultsPanel.java           statistics + progress bar
    |       `-- components/                 RoundPanel, RoundButton, StatCard,
    |                                       UtilizationBar, FormFactory
    `-- test/java/com/university/registration/
        |-- KnapsackOptimizerTest.java
        `-- RegistrationServiceTest.java
```

## 7. Getting started

**Requirements:** JDK 17 or newer. Maven is optional.

### Option A - scripts (no Maven)
```bash
./run.sh        # Linux / macOS
run.bat         # Windows
```

### Option B - Maven
```bash
mvn test        # run unit tests
mvn package     # build the jar
java -jar target/course-registration-optimizer-1.0.0.jar
```

### Option C - IDE
Open the folder in IntelliJ IDEA, Eclipse or VS Code as a Maven project and run
`com.university.registration.Main`.

## 8. User guide

1. **Set W** in *Max credit hours*.
2. **Review the catalog.** Use *Load sample data* or add your own courses.
   - Double-click a cell to edit it. Untick *Prereq. met* for courses the student cannot take.
   - Select rows and press *Remove selected* to delete them.
3. **Press *Optimize registration*.**
4. **Read the result:**
   - green rows and the *Selected* status mark the recommended courses
   - the cards show hours used, utilization, course count and unused hours
   - an orange message appears if two selected courses share a lecture slot

Any change to the table clears the previous result so stale recommendations are never shown.

## 9. Worked example

Three courses and **W = 6**: `A = 3`, `B = 2`, `C = 4` credit hours.

| i (course) | w=0 | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|---|
| 0 (none) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 1 (A, 3h) | 0 | 0 | 0 | 3 | 3 | 3 | 3 |
| 2 (B, 2h) | 0 | 0 | 2 | 3 | 3 | 5 | 5 |
| 3 (C, 4h) | 0 | 0 | 2 | 3 | 4 | 5 | **6** |

`dp[3][6] = 6`, which differs from `dp[2][6] = 5`, so **C** is taken and `w` becomes 2.
`dp[2][2] = 2` differs from `dp[1][2] = 0`, so **B** is taken and `w` becomes 0.
Result: **B + C = 6 hours (100%)**, better than A + B = 5.

Results on the built-in sample catalog (9 eligible courses):

| W | Selected courses | Hours | Courses | Utilization |
|---|---|---|---|---|
| 18 | CS101, CS201, CS301, CS320, MA201, MA301 | 18 | 6 | 100% |
| 12 | CS101, CS201, CS301, MA201 | 12 | 4 | 100% |
| 10 | CS101, CS201, MA301, EN102 | 10 | 4 | 100% |

## 10. Testing

JUnit 5 tests live in `src/test/java` and run with `mvn test`:

| Test | What it checks |
|---|---|
| exact fill | the sample catalog reaches 18 of 18 hours |
| tie-break | for 7 hours the 3-course solution beats the 2-course ones |
| nothing fits / empty catalog | returns an empty selection |
| invalid W | negative or zero limits are rejected |
| **brute force comparison** | 200 random catalogs: DP result equals exhaustive search in hours and course count |
| eligibility | courses with unmet prerequisites are never selected |
| conflicts | shared slots are detected, ignoring case; empty slots are ignored |
| validation | empty code or title and non-positive credits are rejected |

## 11. Design decisions & limitations

- **Records for model classes** make courses immutable, so edits create new objects and results can never be
  changed by accident.
- **One encoded number per DP cell** keeps the tie-break simple and fast. It assumes fewer than 1,000,000 courses.
- **Prerequisites are a yes/no flag.** The program does not model the prerequisite graph itself.
- **Schedule conflicts are reported, not prevented.** Forbidding conflicts turns the problem into a
  knapsack with conflict constraints (NP-hard in general); the plain DP stays exact and fast.
- **Credit hours are whole numbers**, as in most university systems.
- Memory is O(n x W); that is tiny for real catalogs (tens of courses, W of about 18-21).

## 12. Future work

- Prevent schedule conflicts inside the optimizer (backtracking or branch and bound)
- Import / export the catalog from CSV or Excel
- Per-course priority weights (value different from credit hours)
- Export the recommended schedule to PDF
- Arabic / RTL interface and a dark theme
