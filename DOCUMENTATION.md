# Royal Brothers Playwright Automation - Technical Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Test Flow](#test-flow)
4. [Key Steps](#key-steps)
5. [Validation Mechanism](#validation-mechanism)
6. [How It Works](#how-it-works)

---

## Project Overview

This automation framework tests the Royal Brothers bike rental website using Java, Playwright, and Cucumber BDD framework.

**Technology Stack:**
- Java 21
- Playwright for Java
- Cucumber (BDD)
- Maven
- JUnit 4

**What It Tests:**
- City selection (Bangalore)
- Date selection (Today/Tomorrow)
- Location filter application (Indiranagar)
- Validation that all bikes belong to selected location
- Bike details extraction and printing

---

## Architecture

```
TestRunner.java (JUnit)
    ↓
royalbrothers.feature (BDD Scenarios)
    ↓
RoyalBrothersSteps.java (Step Implementations)
    ↓
Playwright Browser Control
    ↓
Royal Brothers Website
```

---

## Test Flow

```
1. Setup Browser (1366x768 viewport)
2. Navigate to https://www.royalbrothers.com/
3. Select City: Bangalore
4. Select Dates: Today (pickup) / Tomorrow (drop)
5. Click Search
6. Validate Date Filter Visibility
7. Apply Location Filter: Indiranagar
8. Validate All Bikes Belong to Indiranagar
9. Print Bike Details
10. Teardown Browser
```

---

## Key Steps

### Step 1: Browser Setup
- Creates Playwright instance
- Launches Chromium browser (non-headless)
- Sets viewport to 1366x768 (optimal for filter visibility)
- Sets default timeout to 30 seconds

### Step 2: Navigate to Website
- Navigates to Royal Brothers website
- Waits for DOM content to load
- Handles popups if present

### Step 3: Select City
- Clicks "Select pickup location" dropdown
- Enters city name in search (e.g., "Bangalore")
- Selects city from dropdown results

### Step 4: Select Dates
- Clicks pickup date input → Selects "Today"
- Clicks drop date input → Selects "Tomorrow"

### Step 5: Search
- Clicks search button
- Waits for results page to load

### Step 6: Validate Date Filter
- Finds filter section on results page
- Asserts filter is visible

### Step 7: Apply Location Filter
- Finds location search input in filter sidebar
- Enters location name (e.g., "Indiranagar")
- Checks checkbox for the location
- Waits for filter to apply

### Step 8: Validate Bike Locations (CORE VALIDATION)
- Finds all bike cards on page
- For each bike:
  - Extracts location information (tries multiple selectors)
  - Checks if location text contains "Indiranagar" (case-insensitive)
  - Asserts location match
- Final assertion: All bikes must belong to selected location

### Step 9: Print Bike Details
- Extracts bike model and location for each bike
- Prints formatted output to console

---

## Validation Mechanism

### How It Validates All Bikes Belong to Indiranagar

**Process:**

1. **Find All Bike Cards**
   ```java
   List<Locator> bikes = page.locator("div[class*='card'], [class*='bike']...").all();
   ```

2. **Extract Location from Each Bike**
   - Tries direct selectors: `text=Available`, `[class*='location']`
   - If not found, extracts all text from bike card
   - Example: "Honda Activa - Available at Indiranagar"

3. **Check Location Match**
   ```java
   boolean containsLocation = locationText.toLowerCase()
       .contains(selectedLocation.toLowerCase());
   ```
   - Case-insensitive: "Indiranagar", "INDIRANAGAR", "indiranagar" all match
   - "Available at Indiranagar" → PASS
   - "Available at Koramangala" → FAIL

4. **Assert for Each Bike**
   - If location doesn't contain "Indiranagar" → Test fails immediately
   - Error message shows which bike failed and what location was found

5. **Final Validation**
   ```java
   Assert.assertTrue(
       "Validation failed! Only X out of Y bikes belong to location: Indiranagar",
       validatedCount > 0 && failedCount == 0
   );
   ```

**Example:**
```
Bike 1: "Available at Indiranagar" → PASS
Bike 2: "Available at Indiranagar" → PASS
Bike 3: "Available at Koramangala" → FAIL
  Error: "Location mismatch for Bike 3. Expected: 'Indiranagar', Found: 'Koramangala'"
```

**Why This Works:**
- After applying filter, website should show ONLY bikes from Indiranagar
- Code validates each displayed bike's location text
- Ensures filter is working correctly
- Maintains data integrity

---

## How It Works

### Execution Flow

```
mvn test
    ↓
JUnit TestRunner executes
    ↓
Cucumber reads feature file
    ↓
Maps steps to methods in RoyalBrothersSteps.java
    ↓
@Before: Setup browser
    ↓
Execute steps sequentially
    ↓
@After: Teardown browser
    ↓
Generate test report
```

### Key Components

**1. Feature File (`royalbrothers.feature`)**
- BDD scenario definition
- Human-readable test steps

**2. Step Definitions (`RoyalBrothersSteps.java`)**
- Implements BDD steps
- Contains all automation logic
- Uses Playwright for browser interaction

**3. Test Runner (`TestRunner.java`)**
- Executes Cucumber tests
- Configures test execution

### Selector Strategy

- Multiple fallback selectors for robustness
- Text-based selectors (most reliable)
- Class-based selectors (fallback)

### Wait Strategy

- Explicit waits: `waitFor()` on elements
- Load state waits: `waitForLoadState()`
- Timeout waits: For animations

---

## Important Points

1. **No Try-Catch Blocks** (per requirements)
   - Uses Playwright's built-in error handling
   - Relies on assertions for validation

2. **Clear Assertions**
   - Descriptive error messages
   - Shows expected vs actual values

3. **Robust Validation**
   - Multiple validation layers
   - Case-insensitive location matching
   - Validates every bike individually

4. **Dynamic Location**
   - Works with any location (not just Indiranagar)
   - Change location in feature file: `When user applies location filter "YourLocation"`

5. **Viewport Size**
   - 1366x768 ensures filter section is visible
   - Can be changed in `setup()` method

---

## Troubleshooting

**Browser Not Opening:**
- Run `install-browsers.bat` to install Playwright browsers

**Test Stops After Step 2:**
- Check if city dropdown opens
- Verify website structure hasn't changed
- Increase wait timeouts

**Validation Fails:**
- Check location text format in browser
- Verify filter checkbox is checked
- Increase wait time after filter application

---

## Summary

This framework provides complete test coverage for Royal Brothers bike rental website with:
- Robust validation ensuring all bikes belong to selected location
- Clear step-by-step logging
- Maintainable code structure
- Easy execution (Maven or Docker)

The validation mechanism ensures data integrity by checking that every displayed bike matches the applied location filter.

---

**Last Updated:** 2025-01-15  
**Version:** 1.0
