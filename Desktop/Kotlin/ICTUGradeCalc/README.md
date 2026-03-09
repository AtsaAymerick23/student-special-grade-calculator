# ICTU Student Grade Calculator

**Kotlin · JDK 17 · Jetpack Compose for Desktop · Apache POI**

A fully functional desktop application for computing and managing ICTU student grades,
featuring a rich UI built on Compose for Desktop with full ICTU brand identity.

---

## OOP Class Hierarchy

```
Calculator (abstract)           ← base class
 ├── GradeCalculator            ← inherits Calculator
 │     assignGrades()           ← uses template method from base
 │     calculateGrade()
 │     summarise()
 │     getBoundaries()
 └── StatisticsCalculator       ← sibling subclass
       mean(), median()
       standardDeviation()
       percentile()

Services
 ├── ExcelService               ← Apache POI I/O
 └── GoogleSheetsService        ← OkHttp + URL transform → ExcelService.parseCsv()

AppViewModel (MVVM)             ← owns all Compose state
 ├── uses GradeCalculator
 ├── uses StatisticsCalculator
 ├── uses ExcelService
 └── uses GoogleSheetsService

UI Screens
 ├── SplashScreen
 ├── HomeScreen
 ├── ProcessingScreen
 └── ResultsScreen
```

---

## Grading Scale (ICTU)

| Grade | Min  | Max    |
|-------|------|--------|
| A     | 80.0 | 100.0  |
| B+    | 70.0 | 79.99  |
| B     | 60.0 | 69.99  |
| C+    | 55.0 | 59.99  |
| C     | 50.0 | 54.99  |
| D+    | 45.0 | 49.99  |
| D     | 40.0 | 44.99  |
| F     | 0.0  | 39.99  |

---

## Input Format

Excel columns must appear **in this exact order**:

| A             | B        | C          | D            |
|---------------|----------|------------|--------------|
| Student Name  | CA Score | Test Score | Total Score* |

> *If **Total Score** is absent or blank, it is computed as `CA + Test Score` automatically.

---

## Prerequisites

- **JDK 17** or newer (Temurin / OpenJDK / Oracle)
  → https://adoptium.net/
- Internet access on **first build** (Gradle downloads ~180 MB dependencies)

---

## Build & Run

### Linux / macOS
```bash
chmod +x gradlew
./gradlew run
```

### Windows
```cmd
gradlew.bat run
```

### Build distributable package
```bash
# Produces .deb (Linux), .msi (Windows), or .dmg (macOS)
./gradlew packageDistributionForCurrentOS
```
Output: `build/compose/binaries/`

---

## Generate Sample Data

```bash
pip install openpyxl        # once
python3 generate_sample.py  # creates sample_grades.xlsx
```

---

## Project Layout

```
ICTUGradeCalculator/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew  /  gradlew.bat
├── generate_sample.py
└── src/main/
    ├── kotlin/com/ictu/gradecalc/
    │   ├── Main.kt                          # Entry point
    │   ├── calculator/
    │   │   └── Calculator.kt                # Abstract + GradeCalculator + StatisticsCalculator
    │   ├── model/
    │   │   └── Models.kt                    # StudentRecord, GradeBoundary, DataResult, …
    │   ├── service/
    │   │   ├── ExcelService.kt              # Apache POI read / write
    │   │   └── GoogleSheetsService.kt       # OkHttp + CSV transform
    │   ├── util/
    │   │   └── AppViewModel.kt              # MVVM state + orchestration
    │   └── ui/
    │       ├── theme/Theme.kt               # Colours, typography, M3 scheme
    │       ├── components/Components.kt     # Reusable widgets
    │       └── screens/
    │           ├── SplashScreen.kt
    │           ├── HomeScreen.kt
    │           ├── ProcessingScreen.kt
    │           └── ResultsScreen.kt
    └── resources/images/logo.png
```

---

## Brand Colours

| Token     | Hex       | Usage                         |
|-----------|-----------|-------------------------------|
| Navy      | `#0B1F4B` | Headers, primary buttons      |
| Gold      | `#C9A227` | Borders, badges, accents      |
| Orange    | `#E67E22` | Secondary buttons, warnings   |
| Cream     | `#F5F1E6` | App background                |
| White     | `#FFFFFF` | Cards, tables                 |
| Error Red | `#D64545` | Validation errors             |
| Success   | `#2E8B57` | Success states                |

Grade badge colours: **A**=Gold · **B/B+**=Navy · **C/C+**=Orange · **D/D+**=Brown · **F**=Red

---

## Google Sheets Setup

1. Open your Google Sheet
2. **Share → Anyone with the link → Viewer**
3. Copy the URL and paste into the app

---

© 2024 ICTU — Institute of Computing & Technology University
