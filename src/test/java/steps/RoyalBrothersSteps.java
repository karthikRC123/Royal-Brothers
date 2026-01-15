package steps;

import java.util.List;

import org.junit.Assert;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.LoadState;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class RoyalBrothersSteps {

    Playwright playwright;
    Browser browser;
    BrowserContext context;
    Page page;

    String selectedLocation;

    @Before
    public void setup() {
        System.out.println("Setting up browser...");
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
        );
        context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1366, 768)
        );
        page = context.newPage();
        page.setDefaultTimeout(30000);
        System.out.println("Browser setup complete!");
    }

    @Given("user navigates to Royal Brothers website")
    public void navigateToWebsite() {
        System.out.println("\n STEP 1: Navigating to Royal Brothers website...");
        page.navigate("https://www.royalbrothers.com/");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        System.out.println(" Page loaded successfully! URL: " + page.url());
        page.waitForTimeout(3000);
        
        // Close any popups - only if visible and enabled (skip if not)
        Locator closeBtn = page.locator("button:has-text('Close'):not([disabled]), [aria-label='Close']:not([disabled])").first();
        if (closeBtn.count() > 0 && closeBtn.isVisible(new Locator.IsVisibleOptions().setTimeout(1000))) {
            closeBtn.click();
            System.out.println(" Closed popup if present");
            page.waitForTimeout(1000);
        }
    }

    @When("user selects city {string}")
    public void selectCity(String city) {
        System.out.println("\n STEP 2: Selecting city - " + city);
        page.evaluate("window.scrollTo(0, 0)");
        page.waitForTimeout(500);

        // Find and click city dropdown
        Locator cityDropdown = page.locator("text=Select pickup location").first();
        cityDropdown.waitFor();
        cityDropdown.click();
        System.out.println(" Clicked city dropdown");
        page.waitForTimeout(1000);

        // Enter city name in search
        Locator searchInput = page.locator("input[placeholder*='Search']").first();
        searchInput.waitFor();
        searchInput.fill(city);
        System.out.println(" Entered city name: " + city);
        page.waitForTimeout(1500);

        // Select city from dropdown
        Locator cityOption = page.locator("//li[contains(text(),'" + city + "')]").first();
        cityOption.waitFor(new Locator.WaitForOptions().setTimeout(5000));
        cityOption.click();
        System.out.println(" Selected city: " + city);
        page.waitForTimeout(2000); // Wait for city selection to complete
    }

    @And("user selects pickup and drop date and time")
    public void selectDateAndTime() {
        System.out.println("\n STEP 3: Selecting pickup and drop dates");
        page.evaluate("window.scrollTo(0, 400)");
        page.waitForTimeout(500);

        // Pickup date
        Locator pickupDate = page.locator("input[placeholder*='Pickup']").first();
        pickupDate.waitFor();
        pickupDate.click();
        System.out.println(" Opened pickup date picker");
        page.waitForTimeout(1000);

        Locator todayBtn = page.locator("button:has-text('Today')").first();
        todayBtn.waitFor();
        todayBtn.click();
        System.out.println(" Selected Today for pickup");
        page.waitForTimeout(1000);

        // Drop date
        Locator dropDate = page.locator("input[placeholder*='Drop']").first();
        dropDate.waitFor();
        dropDate.click();
        System.out.println(" Opened drop date picker");
        page.waitForTimeout(1000);

        Locator tomorrowBtn = page.locator("button:has-text('Tomorrow')").first();
        tomorrowBtn.waitFor();
        tomorrowBtn.click();
        System.out.println(" Selected Tomorrow for drop");
        page.waitForTimeout(1000);
    }

    @And("user clicks on search button")
    public void clickSearchButton() {
        System.out.println("\n STEP 4: Clicking search button");
        Locator searchBtn = page.locator("button:has-text('Search')").first();
        searchBtn.waitFor();
        searchBtn.click();
        System.out.println(" Search button clicked");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        page.waitForTimeout(3000);
        System.out.println(" Results page loaded");
    }

    @Then("pickup and drop date and time should be displayed correctly")
    public void validateDateAndTimeFilter() {
        System.out.println("\n STEP 5: Validating date filter is visible");
        page.evaluate("window.scrollTo(0, 0)");
        page.waitForTimeout(1000);

        Locator filterSection = page.locator("text=Filter, div:has-text('Pickup')").first();
        filterSection.waitFor();
        
        Assert.assertTrue(" Date filter not visible", filterSection.isVisible());
        System.out.println(" VALIDATION PASSED: Date filter is visible on results page");
    }

    @When("user applies location filter {string}")
    public void applyLocationFilter(String location) {
        System.out.println("\n STEP 6: Applying location filter - " + location);
        selectedLocation = location;

        page.evaluate("window.scrollTo(0, 0)");
        page.waitForTimeout(1000);

        // Find location search input in filter
        Locator locationInput = page.locator("input[placeholder*='Search Location'], input[placeholder*='location']").first();
        locationInput.waitFor();
        locationInput.fill(location);
        System.out.println(" Entered location in filter: " + location);
        page.waitForTimeout(1500);

        // Find and check the checkbox
        Locator checkbox = page.locator("//label[contains(.,'" + location + "')]//input[@type='checkbox']").first();
        checkbox.waitFor();
        checkbox.check();
        System.out.println(" Selected location checkbox: " + location);
        page.waitForTimeout(2000);
    }

    @Then("all displayed bikes should belong to selected location")
    public void validateBikeLocation() {
        System.out.println("\n STEP 7: Validating all bikes belong to location - " + selectedLocation);
        page.evaluate("window.scrollTo(0, 600)");
        page.waitForTimeout(3000); // Wait for filter to apply and bikes to load

        // Try multiple selectors to find bike cards
        List<Locator> bikes = page.locator(
                "div[class*='card'], " +
                "[class*='bike'], " +
                "[class*='Bike'], " +
                "div[class*='item'], " +
                "[data-testid*='bike'], " +
                "article, " +
                ".product-card"
        ).all();
        
        Assert.assertTrue(" No bikes found on the page", !bikes.isEmpty());
        System.out.println(" Found " + bikes.size() + " bike card(s) on the page");

        int validatedCount = 0;
        int failedCount = 0;
        
        for (int i = 0; i < bikes.size(); i++) {
            Locator bike = bikes.get(i);
            bike.scrollIntoViewIfNeeded();
            page.waitForTimeout(500);
            
            // Try multiple selectors to find location information
            String locationText = null;
            
            // Try different selectors for location
            String[] locationSelectors = {
                "text=Available",
                "text=available",
                "[class*='location']",
                "[class*='Location']",
                "[class*='address']",
                "span:has-text('Available')",
                "div:has-text('Available')"
            };
            
            for (String selector : locationSelectors) {
                Locator tempLocator = bike.locator(selector).first();
                if (tempLocator.count() > 0 && tempLocator.isVisible(new Locator.IsVisibleOptions().setTimeout(1000))) {
                    locationText = tempLocator.innerText();
                    break;
                }
            }
            
            // If still not found, try to get all text from the bike card
            if (locationText == null || locationText.isEmpty()) {
                String allText = bike.innerText();
                System.out.println("  Bike " + (i + 1) + " - All text: " + allText.substring(0, Math.min(100, allText.length())));
                
                // Check if selected location appears anywhere in the bike card text
                if (allText.toLowerCase().contains(selectedLocation.toLowerCase())) {
                    System.out.println("   Bike " + (i + 1) + " contains location: " + selectedLocation);
                    validatedCount++;
                    continue;
                }
            }
            
            if (locationText != null && !locationText.isEmpty()) {
                System.out.println("  Bike " + (i + 1) + " - Location text: " + locationText);
                
                // Check if location text contains the selected location (case insensitive)
                boolean containsLocation = locationText.toLowerCase().contains(selectedLocation.toLowerCase());
                
                Assert.assertTrue(
                        " Location mismatch for Bike " + (i + 1) + ". Expected location: '" + selectedLocation + 
                        "', Found in text: '" + locationText + "'",
                        containsLocation
                );
                
                if (containsLocation) {
                    validatedCount++;
                    System.out.println("   Bike " + (i + 1) + " validated - belongs to: " + selectedLocation);
                } else {
                    failedCount++;
                    System.out.println("   Bike " + (i + 1) + " FAILED - does not belong to: " + selectedLocation);
                }
            } else {
                System.out.println("  ⚠️  Bike " + (i + 1) + " - Could not find location information");
            }
        }
        
        System.out.println("\n VALIDATION SUMMARY:");
        System.out.println("   Total bikes found: " + bikes.size());
        System.out.println("   Validated successfully: " + validatedCount);
        System.out.println("   Failed validation: " + failedCount);
        Assert.assertTrue(
                " Validation failed! Only " + validatedCount + " out of " + bikes.size() + 
                " bikes belong to location: " + selectedLocation,
                validatedCount > 0 && failedCount == 0
        );
        System.out.println(" VALIDATION PASSED: All " + validatedCount + " bike(s) belong to location: " + selectedLocation);
    }

    @And("user prints bike model and available location")
    public void printBikeDetails() {
        System.out.println("\n STEP 8: Printing bike model and location details");
        page.evaluate("window.scrollTo(0, 600)");
        page.waitForTimeout(2000);

        List<Locator> bikes = page.locator(
                "div[class*='card'], " +
                "[class*='bike'], " +
                "[class*='Bike'], " +
                "div[class*='item']"
        ).all();

        System.out.println("\n========== BIKE DETAILS ==========");
        System.out.println("Total bikes found: " + bikes.size());
        System.out.println("===================================\n");

        for (int i = 0; i < bikes.size(); i++) {
            Locator bike = bikes.get(i);
            bike.scrollIntoViewIfNeeded();
            page.waitForTimeout(500);

            String model = "N/A";
            String location = "N/A";

            // Try multiple selectors for bike model
            String[] modelSelectors = {"h3", "h2", "h4", "[class*='title']", "[class*='model']", "[class*='name']"};
            for (String selector : modelSelectors) {
                Locator modelEl = bike.locator(selector).first();
                if (modelEl.count() > 0 && modelEl.isVisible(new Locator.IsVisibleOptions().setTimeout(1000))) {
                    model = modelEl.innerText();
                    break;
                }
            }

            // Try multiple selectors for location
            String[] locationSelectors = {
                "text=Available",
                "text=available",
                "[class*='location']",
                "[class*='Location']",
                "[class*='address']"
            };
            for (String selector : locationSelectors) {
                Locator locEl = bike.locator(selector).first();
                if (locEl.count() > 0 && locEl.isVisible(new Locator.IsVisibleOptions().setTimeout(1000))) {
                    location = locEl.innerText();
                    break;
                }
            }
            
            // If location not found, try to extract from all text
            if (location.equals("N/A")) {
                String allText = bike.innerText();
                if (allText.toLowerCase().contains("available")) {
                    // Extract location from text
                    String[] lines = allText.split("\n");
                    for (String line : lines) {
                        if (line.toLowerCase().contains("available") || line.toLowerCase().contains(selectedLocation.toLowerCase())) {
                            location = line.trim();
                            break;
                        }
                    }
                }
            }

            System.out.println("Bike " + (i + 1) + ":");
            System.out.println("  Model: " + model);
            System.out.println("  Available at: " + location);
            System.out.println();
        }
        System.out.println("===================================\n");
    }

    @After
    public void tearDown() {
        if (page != null) {
            page.close();
        }
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
