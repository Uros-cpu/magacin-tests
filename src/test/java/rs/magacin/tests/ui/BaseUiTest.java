package rs.magacin.tests.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import rs.magacin.tests.config.Config;
import rs.magacin.tests.ui.pages.ArtikliPage;
import rs.magacin.tests.ui.pages.LoginPage;

/**
 * Zajednicka osnova za Selenium testove.
 *
 * Jedan Chrome po test klasi (PER_CLASS) umesto po testu: pokretanje Chrome-a je
 * najsporiji deo, a na racunaru sa 4 GB RAM-a to pravi veliku razliku.
 * Testovi ostaju nezavisni jer se pre svakog testa korisnik odjavljuje.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseUiTest {

    protected WebDriver driver;

    /**
     * Kada UI test padne, sacuva snimak ekrana u target/screenshots.
     * U GitHub Actions se ti snimci postavljaju kao artefakt, pa se vidi sta je test video.
     */
    @RegisterExtension
    final TestWatcher screenshotOnFailure = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            if (driver == null) {
                return;
            }
            try {
                Path dir = Paths.get("target", "screenshots");
                Files.createDirectories(dir);
                String name = context.getRequiredTestClass().getSimpleName() + "_"
                        + context.getRequiredTestMethod().getName() + ".png";
                byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Files.write(dir.resolve(name), png);
            } catch (Exception e) {
                System.err.println("Snimak ekrana nije sacuvan: " + e.getMessage());
            }
        }
    };

    @BeforeAll
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1366,900",
                "--disable-extensions",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--lang=sr",
                "--disable-features=PasswordLeakDetection,PasswordManagerOnboarding");

        // Iskljucuje Chrome-ov menadzer lozinki: prozori "Sacuvaj lozinku" i
        // "Promenite lozinku" blokiraju klikove posle prve prijave
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @BeforeEach
    void logOut() {
        // logout.php brise sesiju i vraca na login.php - svaki test krece "od nule"
        open("logout.php");
    }

    @AfterAll
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void open(String path) {
        driver.get(Config.baseUrl() + "/" + path);
    }

    /** Sav tekst trenutne stranice (npr. za stranice bez HTML-a, kao 403 odgovor). */
    protected String pageText() {
        return driver.findElement(By.tagName("body")).getText().trim();
    }

    protected LoginPage loginPage() {
        open("login.php");
        return new LoginPage(driver);
    }

    /** Prijava kao test admin; vraca listu artikala. */
    protected ArtikliPage loginAsAdmin() {
        loginPage().loginAs(Config.get("admin.username"), Config.get("admin.password"));
        return ArtikliPage.open(driver);
    }

    /** Prijava kao test magacioner; vraca listu artikala. */
    protected ArtikliPage loginAsMagacioner() {
        loginPage().loginAs(Config.get("magacioner.username"), Config.get("magacioner.password"));
        return ArtikliPage.open(driver);
    }
}
