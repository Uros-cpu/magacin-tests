package rs.magacin.tests.ui.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import rs.magacin.tests.config.Config;

/** Zajednicko za sve stranice: cekanja, navigacioni meni i poruke posle akcija. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected static void go(WebDriver driver, String path) {
        driver.get(Config.baseUrl() + "/" + path);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Klik koji salje formu ili otvara novu stranicu: ceka da stara stranica nestane,
     * da test ne bi citao elemente sa prethodne stranice.
     */
    protected void clickAndWaitForNewPage(WebElement element) {
        WebElement oldHtml = driver.findElement(By.tagName("html"));
        scrollToCenter(element);
        element.click();
        waitUntilGone(oldHtml);
    }

    /**
     * Dovodi element na sredinu ekrana pre klika. Kada u tabeli ima mnogo artikala,
     * red moze biti na ivici ekrana i klik "pogodi" drugi element
     * (ElementClickInterceptedException).
     */
    protected void scrollToCenter(WebElement element) {
        // Bootstrap 5 ukljucuje "scroll-behavior: smooth", pa se stranica pomera animirano
        // i klik se desi pre nego sto element stigne na mesto. Zato iskljucujemo animaciju.
        ((JavascriptExecutor) driver).executeScript(
                "document.documentElement.style.scrollBehavior = 'auto';"
                        + "arguments[0].scrollIntoView({block: 'center', inline: 'center', behavior: 'instant'});",
                element);
    }

    /**
     * Ceka da element stare stranice nestane (nova stranica je ucitana).
     * Umesto ExpectedConditions.stalenessOf: dok se stranica menja, chromedriver ponekad
     * vrati "unhandled inspector error" umesto StaleElementReferenceException,
     * pa tada samo pokusavamo ponovo.
     */
    protected void waitUntilGone(WebElement oldElement) {
        wait.until(d -> {
            try {
                oldElement.isEnabled();
                return false;
            } catch (StaleElementReferenceException e) {
                return true;
            } catch (WebDriverException e) {
                return false;
            }
        });
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    public String heading() {
        return visible(By.tagName("h1")).getText();
    }

    /** Tekst poruke posle akcije (zelena, zuta ili crvena traka). */
    public String alertText(String type) {
        return visible(By.cssSelector("main .alert-" + type)).getText();
    }

    public String successMessage() {
        return alertText("success");
    }

    public String errorMessage() {
        return alertText("danger");
    }

    public String warningMessage() {
        return alertText("warning");
    }

    /** Tekst u meniju, npr. "test_admin (admin)". */
    public String loggedInUser() {
        return visible(By.className("navbar-text")).getText();
    }

    /** Da li meni sadrzi link sa datim tekstom (npr. "Korisnici"). */
    public boolean menuHasLink(String text) {
        List<WebElement> links = driver.findElements(By.cssSelector("#meni a.nav-link"));
        return links.stream().anyMatch(a -> a.getText().trim().equals(text));
    }

    public LoginPage logout() {
        clickAndWaitForNewPage(driver.findElement(By.linkText("Odjava")));
        return new LoginPage(driver);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String bodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }
}
