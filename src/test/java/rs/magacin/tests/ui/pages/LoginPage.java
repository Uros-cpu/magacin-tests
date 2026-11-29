package rs.magacin.tests.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** login.php */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("lozinka");
    private static final By SUBMIT = By.cssSelector("form button");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Uspesna prijava - posle nje aplikacija otvara kontrolnu tablu. */
    public DashboardPage loginAs(String username, String password) {
        submit(username, password);
        return new DashboardPage(driver);
    }

    /** Neuspesna prijava - ostajemo na login stranici. */
    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        clickAndWaitForNewPage(driver.findElement(SUBMIT));
    }

    public boolean isDisplayed() {
        return currentUrl().contains("login.php") && heading().equals("Prijava");
    }
}
