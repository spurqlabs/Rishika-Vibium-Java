package pages;

import utils.LocatorReader;
import utils.ReportUtils;
import utils.VibiumDriver;

/**
 * Page Object for the OrangeHRM Dashboard page.
 * Reached after successful login.
 */
public class DashboardPage extends BasePage {

    private final String dashboardTitle;
    private final String userDropdown;
    private final String logoutMenuItem;

    public DashboardPage(VibiumDriver driver) {
        super(driver);
        this.dashboardTitle  = LocatorReader.get("dashboardPage", "dashboardTitle");
        this.userDropdown    = LocatorReader.get("dashboardPage", "userDropdown");
        this.logoutMenuItem  = LocatorReader.get("dashboardPage", "logoutMenuItem");
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Returns true if the Dashboard heading is visible — confirms successful login.
     */
    public boolean isDashboardDisplayed() {
        waitForElement(dashboardTitle, 20000);
        return isVisible(dashboardTitle);
    }

    /**
     * Returns the heading text of the Dashboard page.
     */
    public String getDashboardHeading() {
        waitForElement(dashboardTitle);
        return getText(dashboardTitle);
    }

    /**
     * Returns the current URL to verify redirect after login.
     */
    public String getUrl() {
        return getCurrentUrl();
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public void logout() {
        ReportUtils.logInfo("Logging out");
        click(userDropdown);
        waitForElement(logoutMenuItem);
        click(logoutMenuItem);
    }
}
