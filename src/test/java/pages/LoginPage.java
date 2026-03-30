                                package pages;

import utils.LocatorReader;
import utils.ReportUtils;
import utils.VibiumDriver;

/**
 * Page Object for the OrangeHRM Login page.
 * URL: https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
 *
 * Locators are sourced from locators/locators.json → loginPage section.
 */
public class LoginPage extends BasePage {

    // Locators loaded from locators.json
    private final String usernameInput;
    private final String passwordInput;
    private final String loginButton;
    private final String errorAlert;
    private final String forgotPasswordLink;

    public LoginPage(VibiumDriver driver) {
        super(driver);
        this.usernameInput    = LocatorReader.get("loginPage", "usernameInput");
        this.passwordInput    = LocatorReader.get("loginPage", "passwordInput");
        this.loginButton      = LocatorReader.get("loginPage", "loginButton");
        this.errorAlert       = LocatorReader.get("loginPage", "errorAlert");
        this.forgotPasswordLink = LocatorReader.get("loginPage", "forgotPasswordLink");
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    /**
     * Navigates to the login page using the baseUrl from config.json.
     */
    public void open(String url) {
        ReportUtils.logInfo("Opening login page: " + url);
        navigateTo(url);
        // OrangeHRM is a Vue SPA — wait for the login form to finish rendering
        waitForElement(loginButton, 20000);
    }

    /**
     * Enters the username into the username field.
     */
    public void enterUsername(String username) {
        ReportUtils.logInfo("Entering username: " + username);
        fill(usernameInput, username);
    }

    /**
     * Enters the password into the password field.
     */
    public void enterPassword(String password) {
        ReportUtils.logInfo("Entering password");
        fill(passwordInput, password);
    }

    /**
     * Clicks the Login button.
     */
    public void clickLogin() {
        ReportUtils.logInfo("Clicking Login button");
        click(loginButton);
    }

    /**
     * Performs a full login flow: username → password → submit.
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /**
     * Clicks the Forgot Password link.
     */
    public void clickForgotPassword() {
        ReportUtils.logInfo("Clicking Forgot Password link");
        click(forgotPasswordLink);
    }

    // ── Assertions / Getters ──────────────────────────────────────────────────

    /**
     * Returns true if the login page is currently displayed
     * (login button is visible).
     */
    public boolean isLoginPageDisplayed() {
        return isVisible(loginButton);
    }

    /**
     * Returns true if the error alert banner is visible.
     */
    public boolean isErrorAlertDisplayed() {
        return isVisible(errorAlert);
    }

    /**
     * Returns the text of the error alert banner (e.g. "Invalid credentials").
     */
    public String getErrorAlertText() {
        waitForElement(errorAlert, 5000);
        return getText(errorAlert);
    }

    /**
     * Returns true if the username field is empty.
     */
    public boolean isUsernameFieldEmpty() {
        return driver.getValue(usernameInput).isEmpty();
    }

    /**
     * Returns true if the password field is empty.
     */
    public boolean isPasswordFieldEmpty() {
        return driver.getValue(passwordInput).isEmpty();
    }

    /**
     * Returns true if the login button is enabled.
     */
    public boolean isLoginButtonEnabled() {
        return isEnabled(loginButton);
    }
}
