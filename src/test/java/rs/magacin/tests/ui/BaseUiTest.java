package rs.magacin.tests.ui;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import rs.magacin.tests.config.Config;

/** Zajednicka osnova za sve Selenium testove: pokretanje i gasenje Chrome-a. */
public abstract class BaseUiTest {

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        // Opcije koje smanjuju potrosnju memorije i rade i na GitHub Actions
        options.addArguments(
                "--window-size=1366,900",
                "--disable-extensions",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--lang=sr");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Otvara stranicu aplikacije, npr. open("login.php"). */
    protected void open(String path) {
        driver.get(Config.baseUrl() + "/" + path);
    }
}
