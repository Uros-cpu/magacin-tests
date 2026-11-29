package rs.magacin.tests.ui.pages;

import org.openqa.selenium.WebDriver;

/** index.php - kontrolna tabla */
public class DashboardPage extends BasePage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return currentUrl().contains("index.php") && heading().equals("Kontrolna tabla");
    }
}
