@recruitment
Feature: OrangeHRM Recruitment - Add Candidate
  As an HR Manager
  I want to add a new candidate through the Recruitment module
  So that I can manage job applications in the system

  @smoke @positive
  Scenario: Add a new candidate and logout
    Given the user is on the OrangeHRM login page
    When the user enters valid username and password
    And the user clicks the Login button
    Then the user should be redirected to the dashboard
    When the user navigates to the Recruitment module
    And the user clicks the Add Candidate button
    And the user fills the candidate first name
    And the user fills the candidate middle name
    And the user fills the candidate last name
    And the user selects the vacancy
    And the user enters the candidate email
    And the user enters the candidate contact number
    And the user enters the candidate keywords
    And the user enters the candidate notes
    And the user checks the consent to keep data checkbox
    And the user saves the candidate
    Then the candidate should be saved successfully
    When the user logs out of the application
    Then the user should be on the OrangeHRM login page
