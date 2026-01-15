Feature: Royal Brothers Bike Booking

  Scenario: Validate bike availability using location filter
    Given user navigates to Royal Brothers website
    When user selects city "Bangalore"
    And user selects pickup and drop date and time
    And user clicks on search button
    Then pickup and drop date and time should be displayed correctly
    When user applies location filter "Indiranagar"
    Then all displayed bikes should belong to selected location
    And user prints bike model and available location
