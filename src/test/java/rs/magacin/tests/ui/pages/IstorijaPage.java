package rs.magacin.tests.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** istorija.php - istorija kretanja, najnovija prva */
public class IstorijaPage extends BasePage {

    public IstorijaPage(WebDriver driver) {
        super(driver);
    }

    /** Jedan red istorije, kolone: Vreme, Artikal, Tip, Kolicina, Korisnik, Napomena. */
    public record Movement(String artikal, String tip, String kolicina, String korisnik, String napomena) {
    }

    public List<Movement> movements() {
        return driver.findElements(By.cssSelector("table tbody tr")).stream()
                .map(r -> r.findElements(By.tagName("td")))
                .map(c -> new Movement(text(c, 1), text(c, 2), text(c, 3), text(c, 4), text(c, 5)))
                .toList();
    }

    private static String text(List<WebElement> cells, int i) {
        return cells.get(i).getText().trim();
    }
}
