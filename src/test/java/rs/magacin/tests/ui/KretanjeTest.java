package rs.magacin.tests.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import rs.magacin.tests.ui.pages.ArtikliPage;
import rs.magacin.tests.ui.pages.KretanjePage;
import rs.magacin.tests.util.TestData;

@DisplayName("Prijem i izdavanje robe")
class KretanjeTest extends BaseUiTest {

    private String sifra;
    private ArtikliPage page;

    /** Svaki test dobija svoj novi artikal sa stanjem 0. */
    @BeforeEach
    void createItem() {
        sifra = TestData.sifra();
        page = loginAsAdmin().clickNewItem().fill(sifra, "Artikal za kretanje", "kom", 0).save();
    }

    @Test
    @DisplayName("Prijem povecava stanje")
    void receiptIncreasesStock() {
        page = page.row(sifra).clickPrijem().enterKolicina("10").enterNapomena("Otpremnica 1").submit();

        assertEquals("Prijem evidentirano. Novo stanje: 10.", page.successMessage());
        assertEquals(10, page.row(sifra).stanje());
    }

    @Test
    @DisplayName("Izdavanje smanjuje stanje")
    void issueDecreasesStock() {
        page = page.row(sifra).clickPrijem().enterKolicina("10").submit();

        page = page.row(sifra).clickIzdavanje().enterKolicina("4").submit();

        assertEquals("Izdavanje evidentirano. Novo stanje: 6.", page.successMessage());
        assertEquals(6, page.row(sifra).stanje());
    }

    @Test
    @DisplayName("Izdavanje celog stanja dovodi stanje na tacno 0")
    void issueWholeStock() {
        page = page.row(sifra).clickPrijem().enterKolicina("5").submit();

        page = page.row(sifra).clickIzdavanje().enterKolicina("5").submit();

        assertEquals(0, page.row(sifra).stanje());
    }

    @Test
    @DisplayName("Izdavanje vise nego sto ima na stanju je odbijeno - stanje ne ide u minus")
    void issueMoreThanStockRejected() {
        page = page.row(sifra).clickPrijem().enterKolicina("5").submit();

        KretanjePage form = page.row(sifra).clickIzdavanje().enterKolicina("6").submitExpectingError();

        assertEquals("Nema dovoljno robe na stanju (trenutno: 5).", form.errorMessage());
        assertEquals(5, ArtikliPage.open(driver).row(sifra).stanje(), "stanje mora ostati nepromenjeno");
    }

    @Test
    @DisplayName("Izdavanje sa praznog stanja je odbijeno")
    void issueFromEmptyStockRejected() {
        KretanjePage form = page.row(sifra).clickIzdavanje().enterKolicina("1").submitExpectingError();

        assertEquals("Nema dovoljno robe na stanju (trenutno: 0).", form.errorMessage());
    }

    @Test
    @DisplayName("Server odbija kolicinu 0 i kada se zaobidje validacija u browseru")
    void zeroQuantityRejectedByServer() {
        KretanjePage form = page.row(sifra).clickPrijem()
                .disableBrowserValidation()
                .enterKolicina("0")
                .submitExpectingError();

        assertEquals("Kolicina mora biti ceo broj veci od nule.", form.errorMessage());
        assertEquals(0, ArtikliPage.open(driver).row(sifra).stanje());
    }

    @Test
    @DisplayName("Server odbija negativnu i decimalnu kolicinu")
    void negativeAndDecimalQuantityRejected() {
        KretanjePage form = page.row(sifra).clickPrijem()
                .disableBrowserValidation()
                .enterKolicina("-3")
                .submitExpectingError();
        assertEquals("Kolicina mora biti ceo broj veci od nule.", form.errorMessage());

        form = form.disableBrowserValidation().enterKolicina("2.5").submitExpectingError();
        assertEquals("Kolicina mora biti ceo broj veci od nule.", form.errorMessage());
    }
}
