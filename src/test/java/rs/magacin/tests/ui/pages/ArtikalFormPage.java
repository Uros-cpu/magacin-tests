package rs.magacin.tests.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** artikal.php - forma za novi artikal i izmenu postojeceg */
public class ArtikalFormPage extends BasePage {

    public ArtikalFormPage(WebDriver driver) {
        super(driver);
    }

    public static ArtikalFormPage openNew(WebDriver driver) {
        go(driver, "artikal.php");
        return new ArtikalFormPage(driver);
    }

    public ArtikalFormPage fill(String sifra, String naziv, String jedinicaMere, int minStanje) {
        type(By.name("sifra"), sifra);
        type(By.name("naziv"), naziv);
        type(By.name("jedinica_mere"), jedinicaMere);
        type(By.name("min_stanje"), String.valueOf(minStanje));
        return this;
    }

    public ArtikalFormPage setNaziv(String naziv) {
        type(By.name("naziv"), naziv);
        return this;
    }

    /** Cuvanje koje treba da uspe - aplikacija vraca na listu artikala. */
    public ArtikliPage save() {
        clickSave();
        return new ArtikliPage(driver);
    }

    /** Cuvanje koje treba da padne na validaciji - ostajemo na formi. */
    public ArtikalFormPage saveExpectingError() {
        clickSave();
        return this;
    }

    private void clickSave() {
        clickAndWaitForNewPage(driver.findElement(By.xpath("//button[normalize-space()='Sacuvaj']")));
    }
}
