package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ReportUtils;
import utils.ScenarioContext;
import utils.VibiumDriver;

import static org.assertj.core.api.Assertions.assertThat;


public class LoginSteps {

    private final VibiumDriver driver;
    private final LoginPage loginPage;
    private final DashboardPage dashboardPage;
    private final ScenarioContext scenarioContext;

    public LoginSteps(VibiumDriver driver, ScenarioContext scenarioContext) {
        this.driver          = driver;
        this.loginPage       = new LoginPage(driver);
        this.dashboardPage   = new DashboardPage(driver);
        this.scenarioContext = scenarioContext;
    }

    @Given("the user is on the OrangeHRM login page")
    public void theUserIsOnTheLoginPage() {
        String url = ConfigReader.get("baseUrl");
        ReportUtils.logInfo("Navigating to: " + url);
        loginPage.open(url);

        assertThat(loginPage.isLoginPageDisplayed())
                .as("Login button should be visible on the login page")
                .isTrue();

        ReportUtils.logPass("Login page loaded successfully");
    }

    @When("the user enters valid username and password")
    public void theUserEntersValidCredentials() {
        String username = scenarioContext.get("credentials", "username");
        String password = scenarioContext.get("credentials", "password");
        ReportUtils.logInfo("Entering credentials — username: " + username);
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
    }

    @And("the user clicks the Login button")
    public void theUserClicksTheLoginButton() {
        ReportUtils.logInfo("Clicking Login button");
        loginPage.takeScreenshot("before_login_click");
        loginPage.clickLogin();
    }

    @Then("the user should be redirected to the dashboard")
    public void theUserShouldBeRedirectedToDashboard() {
        driver.waitForUrl("dashboard");
        String currentUrl = dashboardPage.getUrl();

        assertThat(currentUrl)
                .as("URL should contain 'dashboard' after successful login")
                .contains("dashboard");

        assertThat(dashboardPage.isDashboardDisplayed())
                .as("Dashboard heading should be visible after login")
                .isTrue();

        loginPage.takeScreenshot("after_successful_login");
        ReportUtils.logPass("Successfully redirected to Dashboard. URL: " + currentUrl);
    }

    @Then("the dashboard title should be correct")
    public void theDashboardTitleShouldBeCorrect() {
        String expectedTitle = scenarioContext.get("expectedMessages", "dashboardTitle");
        String actualTitle = dashboardPage.getDashboardHeading();
        assertThat(actualTitle)
                .as("Dashboard heading should match")
                .containsIgnoringCase(expectedTitle);

        ReportUtils.logPass("Dashboard title verified: " + actualTitle);
    }
}
