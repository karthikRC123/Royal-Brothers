# Royal Brothers Playwright Automation

Automated testing framework for Royal Brothers bike rental website using Java, Playwright, and Cucumber.

> **📖 Documentation:** For detailed technical documentation on how the project works and validation mechanism, refer to [DOCUMENTATION.md](DOCUMENTATION.md)

## Features

-  Navigate to Royal Brothers website
-  Select city dynamically
-  Select pickup and drop dates (Today/Tomorrow)
-  Search for available bikes
-  Apply location filter dynamically
-  Validate all bikes belong to selected location
-  Print bike model and location details

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- Chrome/Chromium browser (for local execution)

## Local Setup

### 1. Clone the repository
```bash
git clone https://github.com/karthikRC123/Royal-Brothers.git
cd Royal-Brothers
```

### 2. Install Playwright browsers
```bash
# Windows
install-browsers.bat

# Or manually
mvn compile exec:java -Dexec.mainClass="com.microsoft.playwright.CLI" -Dexec.args="install chromium"
```

### 3. Run tests
```bash
mvn clean test
```

## Docker Setup

### Using Docker Compose (Recommended)

```bash
# Build and run tests
docker-compose up --build

# Run tests in detached mode
docker-compose up -d

# View logs
docker-compose logs -f

# Stop containers
docker-compose down
```

### Using Docker directly

```bash
# Build image
docker build -t royalbrothers-playwright .

# Run tests
docker run --rm --shm-size=2gb royalbrothers-playwright
```

## Project Structure

```
royalbrothers-playwright/
├── src/
│   ├── main/java/com/karthik/automation/
│   │   └── App.java
│   └── test/
│       ├── java/
│       │   ├── runner/
│       │   │   └── TestRunner.java
│       │   └── steps/
│       │       └── RoyalBrothersSteps.java
│       └── resources/features/
│           └── royalbrothers.feature
├── pom.xml
├── Dockerfile
├── docker-compose.yml
└── README.md
```

## Test Scenarios

The test validates:
1. Navigation to Royal Brothers website
2. City selection (Bangalore)
3. Date and time selection (Today/Tomorrow)
4. Search functionality
5. Date filter visibility validation
6. Location filter application (Indiranagar)
7. Validation that all bikes belong to selected location
8. Printing bike details

## Configuration

### Change Test Location

Edit `src/test/resources/features/royalbrothers.feature`:
```gherkin
When user applies location filter "YourLocation"
```

### Change Browser Viewport

Edit `src/test/java/steps/RoyalBrothersSteps.java`:
```java
.setViewportSize(1366, 768) // Change width and height
```

## Troubleshooting

### Browser not opening
- Ensure Playwright browsers are installed: `install-browsers.bat`
- Check Java version: `java -version` (should be 21+)

### Tests failing
- Check internet connection
- Verify website is accessible: https://www.royalbrothers.com/
- Check browser console for errors

### Docker issues
- Ensure Docker is running
- Increase shared memory: `--shm-size=2gb`
- Check Docker logs: `docker-compose logs`

## Technologies Used

- **Java 21** - Programming language
- **Playwright** - Browser automation
- **Cucumber** - BDD framework
- **Maven** - Build tool
- **JUnit 4** - Test runner
- **Docker** - Containerization

## Author

Karthik RC

## License

This project is for educational purposes.
