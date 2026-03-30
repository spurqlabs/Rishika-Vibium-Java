@login
Feature: OrangeHRM Login
  As an OrangeHRM user
  I want to log in to the application
  So that I can access the HR management dashboard

  @smoke @positive
  Scenario: Successful login with valid credentials
    Given the user is on the OrangeHRM login page
    When the user enters valid username and password
    And the user clicks the Login button
    Then the user should be redirected to the dashboard
    And the dashboard title should be correct
