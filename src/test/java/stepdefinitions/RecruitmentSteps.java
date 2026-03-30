package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.DashboardPage;
import pages.LoginPage;
import pages.RecruitmentPage;
import utils.ReportUtils;
import utils.ScenarioContext;
import utils.VibiumDriver;

import static org.assertj.core.api.Assertions.assertThat;

public class RecruitmentSteps {

    private final VibiumDriver driver;
    private final RecruitmentPage recruitmentPage;
    private final DashboardPage dashboardPage;
    private final LoginPage loginPage;
    private final ScenarioContext scenarioContext;

    public RecruitmentSteps(VibiumDriver driver, ScenarioContext scenarioContext) {
        this.driver          = driver;
        this.recruitmentPage = new RecruitmentPage(driver);
        this.dashboardPage   = new DashboardPage(driver);
        this.loginPage       = new LoginPage(driver);
        this.scenarioContext = scenarioContext;
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    @When("the user navigates to the Recruitment module")
    public void theUserNavigatesToRecruitmentModule() {
        ReportUtils.logInfo("Navigating to Recruitment module");
        recruitmentPage.navigateToRecruitmentModule();
    }

    @And("the user clicks the Add Candidate button")
    public void theUserClicksAddCandidateButton() {
        ReportUtils.logInfo("Opening Add Candidate form");
        recruitmentPage.clickAddCandidateButton();
    }

    // ── Form Fill Steps ───────────────────────────────────────────────────────

    @And("the user fills the candidate first name")
    public void theUserFillsFirstName() {
        recruitmentPage.fillFirstName(scenarioContext.get("candidate", "firstName"));
    }

    @And("the user fills the candidate middle name")
    public void theUserFillsMiddleName() {
        recruitmentPage.fillMiddleName(scenarioContext.get("candidate", "middleName"));
    }

    @And("the user fills the candidate last name")
    public void theUserFillsLastName() {
        recruitmentPage.fillLastName(scenarioContext.get("candidate", "lastName"));
    }

    @And("the user selects the vacancy")
    public void theUserSelectsVacancy() {
        recruitmentPage.selectVacancy(scenarioContext.get("candidate", "vacancy"));
    }

    @And("the user enters the candidate email")
    public void theUserEntersCandidateEmail() {
        recruitmentPage.fillEmail(scenarioContext.get("candidate", "email"));
    }

    @And("the user enters the candidate contact number")
    public void theUserEntersCandidateContact() {
        recruitmentPage.fillContactNumber(scenarioContext.get("candidate", "contactNumber"));
    }

    @And("the user enters the candidate keywords")
    public void theUserEntersCandidateKeywords() {
        recruitmentPage.fillKeywords(scenarioContext.get("candidate", "keywords"));
    }

    @And("the user enters the candidate notes")
    public void theUserEntersCandidateNotes() {
        recruitmentPage.fillNotes(scenarioContext.get("candidate", "notes"));
    }

    @And("the user checks the consent to keep data checkbox")
    public void theUserChecksConsentCheckbox() {
        recruitmentPage.checkConsentToKeepData();
    }

    @And("the user saves the candidate")
    public void theUserSavesTheCandidate() {
        ReportUtils.logInfo("Saving candidate form");
        recruitmentPage.saveCandidate();
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    @Then("the candidate should be saved successfully")
    public void theCandidateShouldBeSavedSuccessfully() {
        assertThat(recruitmentPage.isCandidateSaved())
                .as("Candidate profile page should be displayed after save")
                .isTrue();
        ReportUtils.logPass("Candidate saved — redirected to Application Stage page");
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @When("the user logs out of the application")
    public void theUserLogsOutOfTheApplication() {
        ReportUtils.logInfo("Logging out of the application");
        dashboardPage.logout();
    }

    @Then("the user should be on the OrangeHRM login page")
    public void theUserShouldBeOnLoginPage() {
        driver.waitForUrl("/auth/login");
        assertThat(loginPage.isLoginPageDisplayed())
                .as("Login page should be displayed after logout")
                .isTrue();
        recruitmentPage.takeScreenshot("after_logout");
        ReportUtils.logPass("Successfully logged out — Login page displayed");
    }
}
