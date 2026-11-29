package rs.magacin.tests.ui.pages;

import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** artikli.php - lista artikala, pretraga i dugmad za akcije u svakom redu */
public class ArtikliPage extends BasePage {

    private static final By ROWS = By.cssSelector("table tbody tr");

    public ArtikliPage(WebDriver driver) {
        super(driver);
    }

    public static ArtikliPage open(WebDriver driver) {
        go(driver, "artikli.php");
        return new ArtikliPage(driver);
    }

    public boolean hasNewItemButton() {
        return !driver.findElements(By.linkText("+ Novi artikal")).isEmpty();
    }

    public ArtikalFormPage clickNewItem() {
        clickAndWaitForNewPage(driver.findElement(By.linkText("+ Novi artikal")));
        return new ArtikalFormPage(driver);
    }

    public ArtikliPage search(String text) {
        type(By.name("q"), text);
        clickAndWaitForNewPage(driver.findElement(By.xpath("//button[normalize-space()='Trazi']")));
        return this;
    }

    /** Sifre svih artikala koji su trenutno u tabeli. */
    public List<String> visibleCodes() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")))
                .filter(cells -> cells.size() >= 5)
                .map(cells -> cells.get(0).getText())
                .toList();
    }

    public boolean contains(String sifra) {
        return findRow(sifra).isPresent();
    }

    public ItemRow row(String sifra) {
        return new ItemRow(findRow(sifra)
                .orElseThrow(() -> new AssertionError("Artikal " + sifra + " nije u tabeli")));
    }

    private Optional<WebElement> findRow(String sifra) {
        return driver.findElements(ROWS).stream()
                .filter(r -> {
                    List<WebElement> cells = r.findElements(By.tagName("td"));
                    return cells.size() >= 5 && cells.get(0).getText().equals(sifra);
                })
                .findFirst();
    }

    /** Jedan red tabele artikala. */
    public class ItemRow {

        private final WebElement row;

        ItemRow(WebElement row) {
            this.row = row;
        }

        private WebElement cell(int index) {
            return row.findElements(By.tagName("td")).get(index);
        }

        public String naziv() {
            return cell(1).getText();
        }

        /** Stanje kao broj; celija izgleda npr. "10 kom". */
        public int stanje() {
            return Integer.parseInt(cell(2).getText().split(" ")[0]);
        }

        public int minimum() {
            return Integer.parseInt(cell(3).getText());
        }

        /** Red je crven kada je stanje na minimumu ili ispod. */
        public boolean isHighlightedAsLow() {
            return row.getDomAttribute("class").contains("table-danger");
        }

        public boolean hasButton(String text) {
            return !row.findElements(By.xpath(".//*[self::a or self::button][normalize-space()='" + text + "']"))
                    .isEmpty();
        }

        public KretanjePage clickPrijem() {
            clickAndWaitForNewPage(row.findElement(By.linkText("Prijem")));
            return new KretanjePage(driver);
        }

        public KretanjePage clickIzdavanje() {
            clickAndWaitForNewPage(row.findElement(By.linkText("Izdavanje")));
            return new KretanjePage(driver);
        }

        public IstorijaPage clickIstorija() {
            clickAndWaitForNewPage(row.findElement(By.linkText("Istorija")));
            return new IstorijaPage(driver);
        }

        public ArtikalFormPage clickIzmeni() {
            clickAndWaitForNewPage(row.findElement(By.linkText("Izmeni")));
            return new ArtikalFormPage(driver);
        }

        /** Klik na "Obrisi" i potvrda u browserovom dijalogu (confirm). */
        public ArtikliPage clickObrisiAndConfirm() {
            WebElement oldHtml = driver.findElement(By.tagName("html"));
            WebElement button = row.findElement(By.xpath(".//button[normalize-space()='Obrisi']"));
            scrollToCenter(button);
            button.click();
            wait.until(ExpectedConditions.alertIsPresent()).accept();
            waitUntilGone(oldHtml);
            return new ArtikliPage(driver);
        }
    }
}
