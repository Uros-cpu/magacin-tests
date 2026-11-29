package rs.magacin.tests.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** kretanje.php - prijem (ulaz) ili izdavanje (izlaz) robe */
public class KretanjePage extends BasePage {

    private static final By KOLICINA = By.name("kolicina");

    public KretanjePage(WebDriver driver) {
        super(driver);
    }

    public KretanjePage enterKolicina(String kolicina) {
        type(KOLICINA, kolicina);
        return this;
    }

    public KretanjePage enterNapomena(String napomena) {
        type(By.name("napomena"), napomena);
        return this;
    }

    /**
     * Uklanja HTML ogranicenja (min, required) sa polja kolicina, da bismo proverili
     * validaciju na SERVERU - browser validacija se lako zaobilazi.
     */
    public KretanjePage disableBrowserValidation() {
        WebElement field = visible(KOLICINA);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].removeAttribute('min'); arguments[0].removeAttribute('required');"
                        + "arguments[0].type='text';", field);
        return this;
    }

    /** Uspesno evidentiranje - aplikacija vraca na listu artikala sa porukom. */
    public ArtikliPage submit() {
        clickSubmit();
        return new ArtikliPage(driver);
    }

    /** Evidentiranje koje treba da bude odbijeno - ostajemo na formi sa greskom. */
    public KretanjePage submitExpectingError() {
        clickSubmit();
        return this;
    }

    private void clickSubmit() {
        clickAndWaitForNewPage(driver.findElement(By.cssSelector("form button")));
    }
}
