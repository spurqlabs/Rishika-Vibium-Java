package pages;

import utils.ConfigReader;
import utils.LocatorReader;
import utils.ReportUtils;
import utils.VibiumDriver;

/**
 * Page Object for the OrangeHRM Recruitment module.
 * Covers: navigation to Recruitment, Add Candidate form, and post-save verification.
 *
 * Locators sourced from locators/locators.json → recruitmentPage section.
 */
public class RecruitmentPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private final String firstNameInput;
    private final String middleNameInput;
    private final String lastNameInput;
    private final String vacancyDropdown;
    private final String vacancyDropdownOpen;
    private final String emailInput;
    private final String keywordsInput;
    private final String notesTextarea;
    private final String consentCheckboxLabel;
    private final String saveButton;

    public RecruitmentPage(VibiumDriver driver) {
        super(driver);
        this.firstNameInput       = LocatorReader.get("recruitmentPage", "firstNameInput");
        this.middleNameInput      = LocatorReader.get("recruitmentPage", "middleNameInput");
        this.lastNameInput        = LocatorReader.get("recruitmentPage", "lastNameInput");
        this.vacancyDropdown      = LocatorReader.get("recruitmentPage", "vacancyDropdown");
        this.vacancyDropdownOpen  = LocatorReader.get("recruitmentPage", "vacancyDropdownOpen");
        this.emailInput           = LocatorReader.get("recruitmentPage", "emailInput");
        this.keywordsInput        = LocatorReader.get("recruitmentPage", "keywordsInput");
        this.notesTextarea        = LocatorReader.get("recruitmentPage", "notesTextarea");
        this.consentCheckboxLabel = LocatorReader.get("recruitmentPage", "consentCheckboxLabel");
        this.saveButton           = LocatorReader.get("recruitmentPage", "saveButton");
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     * Navigates to the Recruitment module by clicking the sidebar menu item.
     */
    public void navigateToRecruitmentModule() {
        ReportUtils.logInfo("Clicking Recruitment sidebar menu item");
        click(LocatorReader.get("recruitmentPage", "recruitmentMenuLink"));
        driver.waitForLoad();
        waitForElement(".oxd-topbar-header-breadcrumb", 15000);
        ReportUtils.logPass("Recruitment module loaded");
    }

    /**
     * Navigates directly to the Add Candidate form page (more reliable than button click).
     */
    public void clickAddCandidateButton() {
        String siteBase = ConfigReader.get("baseUrl").replace("/auth/login", "");
        String addUrl = siteBase + "/recruitment/addCandidate";
        ReportUtils.logInfo("Navigating to Add Candidate page: " + addUrl);
        navigateTo(addUrl);
        waitForElement(firstNameInput, 15000);
        ReportUtils.logPass("Add Candidate form loaded");
    }

    // ── Form Fill Actions ─────────────────────────────────────────────────────

    public void fillFirstName(String firstName) {
        ReportUtils.logInfo("Filling First Name: " + firstName);
        fill(firstNameInput, firstName);
    }

    public void fillMiddleName(String middleName) {
        ReportUtils.logInfo("Filling Middle Name: " + middleName);
        fill(middleNameInput, middleName);
    }

    public void fillLastName(String lastName) {
        ReportUtils.logInfo("Filling Last Name: " + lastName);
        fill(lastNameInput, lastName);
    }

    /**
     * Selects a vacancy from the dropdown by matching option text.
     */
    public void selectVacancy(String vacancyName) {
        ReportUtils.logInfo("Selecting vacancy: " + vacancyName);
        click(vacancyDropdown);
        waitForElement(vacancyDropdownOpen, 5000);
        // Click the matching option via JS to avoid selector ambiguity
        evaluate(
            "Array.from(document.querySelectorAll('.oxd-select-option span'))" +
            ".find(el => el.textContent.trim() === '" + vacancyName + "').click()"
        );
        ReportUtils.logPass("Vacancy selected: " + vacancyName);
    }

    public void fillEmail(String email) {
        ReportUtils.logInfo("Filling Email: " + email);
        fill(emailInput, email);
    }

    /**
     * Fills the Contact Number field.
     * Uses JS native setter to trigger Vue reactivity on the second "Type here" input.
     */
    public void fillContactNumber(String contact) {
        ReportUtils.logInfo("Filling Contact Number: " + contact);
        evaluate(
            "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
            "var inp = document.querySelectorAll('input[placeholder=\"Type here\"]')[1];" +
            "setter.call(inp, '" + contact + "');" +
            "inp.dispatchEvent(new Event('input', {bubbles: true}));"
        );
    }

    public void fillKeywords(String keywords) {
        ReportUtils.logInfo("Filling Keywords: " + keywords);
        fill(keywordsInput, keywords);
    }

    /**
     * Types notes into the textarea (fill is not supported by all textarea implementations).
     */
    public void fillNotes(String notes) {
        ReportUtils.logInfo("Filling Notes");
        type(notesTextarea, notes);
    }

    /**
     * Checks the "Consent to keep data" checkbox via label click (checkbox is obscured).
     */
    public void checkConsentToKeepData() {
        ReportUtils.logInfo("Checking Consent to keep data");
        evaluate("document.querySelector('" + consentCheckboxLabel + "').click()");
        ReportUtils.logPass("Consent checkbox checked");
    }

    /**
     * Clicks the Save button to submit the Add Candidate form.
     */
    public void saveCandidate() {
        ReportUtils.logInfo("Clicking Save button");
        takeScreenshot("before_save_candidate");
        click(saveButton);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns true when the page navigates away from the Add Candidate form after a successful save.
     * OrangeHRM redirects to the candidate profile page; we verify by checking the URL no longer
     * contains "addCandidate".
     */
    public boolean isCandidateSaved() {
        driver.waitForLoad();
        long deadline = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < deadline) {
            String url = driver.getCurrentUrl();
            if (!url.contains("addCandidate")) {
                ReportUtils.logInfo("Navigated to: " + url);
                takeScreenshot("candidate_saved_successfully");
                ReportUtils.logPass("Candidate saved successfully. URL: " + url);
                return true;
            }
            try { Thread.sleep(500); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        ReportUtils.logFail("Still on Add Candidate form after save — possible validation error");
        return false;
    }
}
