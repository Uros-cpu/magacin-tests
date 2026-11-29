package rs.magacin.tests.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

/** korisnici.php - samo za admina */
public class KorisniciPage extends BasePage {

    public KorisniciPage(WebDriver driver) {
        super(driver);
    }

    public static KorisniciPage open(WebDriver driver) {
        go(driver, "korisnici.php");
        return new KorisniciPage(driver);
    }

    /** Uklanja HTML minlength sa lozinke, da bismo proverili validaciju na serveru. */
    public KorisniciPage disableBrowserValidation() {
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelector('[name=lozinka]').removeAttribute('minlength');");
        return this;
    }

    public KorisniciPage addUser(String username, String password, String uloga) {
        type(By.name("username"), username);
        type(By.name("lozinka"), password);
        new Select(driver.findElement(By.name("uloga"))).selectByValue(uloga);
        clickAndWaitForNewPage(driver.findElement(By.xpath("//button[normalize-space()='Dodaj']")));
        return new KorisniciPage(driver);
    }

    public List<String> usernames() {
        return driver.findElements(By.cssSelector("table tbody tr td:first-child")).stream()
                .map(td -> td.getText().trim())
                .toList();
    }
}
