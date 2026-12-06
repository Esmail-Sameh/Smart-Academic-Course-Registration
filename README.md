# Smart Academic Course Registration & Credit Optimization System

Java desktop application that selects the best set of courses for a semester.
Given the maximum allowed credit hours **W** and a list of candidate courses, it uses
**0-1 Knapsack dynamic programming** to:

1. maximize the total registered credit hours (never exceeding W), and
2. on ties, maximize the number of registered courses.

Outputs: recommended courses, total credit hours used, utilization % (`sum ci / W x 100`),
number of selected courses, unused hours, and a warning if two selected courses share a lecture slot.

## Requirements
JDK 17 or newer. Maven is optional.

## Run
```
./run.sh            # Linux / macOS
run.bat             # Windows
```
or with Maven:
```
mvn test            # run the unit tests
mvn package
java -jar target/course-registration-optimizer-1.0.0.jar
```

## Project structure
```
src/main/java/com/university/registration
|-- Main.java                       entry point
|-- model/
|   |-- Course.java                 immutable course (record) + validation
|   `-- OptimizationResult.java     result + derived values (total, utilization %, unused)
|-- algorithm/
|   `-- KnapsackOptimizer.java      0-1 knapsack DP, O(n*W) time and memory
|-- service/
|   |-- RegistrationService.java    filters eligible courses, runs optimizer, builds result
|   `-- ConflictDetector.java       finds shared lecture slots
|-- util/
|   `-- SampleData.java             demo catalog
`-- ui/
    |-- Theme.java                  colors and fonts
    |-- MainFrame.java / MainPanel.java   window and screen wiring
    |-- ControlPanel.java           W input, add-course form, buttons
    |-- CourseTablePanel.java       editable course table
    |-- CourseTableModel.java       table model (validation, status column)
    |-- CourseTableRenderer.java    row highlighting
    |-- ResultsPanel.java           statistic cards + utilization bar
    `-- components/                 RoundPanel, RoundButton, StatCard, UtilizationBar, FormFactory
src/test/java/...                   JUnit 5 tests (algorithm vs brute force, service, validation)
```

## Algorithm
`dp[i][w]` = best result using the first `i` eligible courses with capacity `w`.
Each cell stores `hours * 1_000_000 + count`, so one comparison maximizes hours first and
the number of courses second. Selected courses are recovered by walking the table backwards.

```
dp[i][w] = max( dp[i-1][w],  dp[i-1][w-ci] + ci*BASE + 1 )   if ci <= w
```

## Notes
- A course whose prerequisites are not satisfied is never considered.
- The lecture slot is optional. The DP does not forbid conflicts; they are reported as a warning.
