package rs.magacin.tests.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import rs.magacin.tests.config.Config;

/**
 * Prvi, provera okruzenja: da li Chrome, XAMPP i test korisnici rade.
 * U sledecem koraku ovo prepisujemo u Page Object stil.
 */
class LoginSmokeTest extends BaseUiTest {

    @Test
    @DisplayName("Admin se uspesno prijavljuje i vidi kontrolnu tablu")
    void adminCanLogIn() {
        open("login.php");
        driver.findElement(By.name("username")).sendKeys(Config.get("admin.username"));
        driver.findElement(By.name("lozinka")).sendKeys(Config.get("admin.password"));
        driver.findElement(By.cssSelector("form button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("index.php"));

        assertEquals("Kontrolna tabla", driver.findElement(By.tagName("h1")).getText());
        assertTrue(driver.findElement(By.className("navbar-text")).getText().contains("(admin)"));
    }

    @Test
    @DisplayName("Pogresna lozinka prikazuje poruku o gresci")
    void wrongPasswordShowsError() {
        open("login.php");
        driver.findElement(By.name("username")).sendKeys(Config.get("admin.username"));
        driver.findElement(By.name("lozinka")).sendKeys("pogresna-lozinka");
        driver.findElement(By.cssSelector("form button")).click();

        String error = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-danger")))
                .getText();
        assertEquals("Pogresno korisnicko ime ili lozinka.", error);
        assertTrue(driver.getCurrentUrl().contains("login.php"));
    }
}
