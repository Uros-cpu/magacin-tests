package rs.magacin.tests.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import rs.magacin.tests.config.Config;
import rs.magacin.tests.ui.pages.ArtikliPage;
import rs.magacin.tests.ui.pages.IstorijaPage;
import rs.magacin.tests.ui.pages.IstorijaPage.Movement;
import rs.magacin.tests.util.TestData;

@DisplayName("Istorija kretanja")
class IstorijaTest extends BaseUiTest {

    @Test
    @DisplayName("Istorija artikla prikazuje prijem i izdavanje, najnovije prvo")
    void historyShowsMovementsNewestFirst() {
        String sifra = TestData.sifra();
        ArtikliPage page = loginAsAdmin().clickNewItem().fill(sifra, "Artikal za istoriju", "kom", 0).save();
        page = page.row(sifra).clickPrijem().enterKolicina("10").enterNapomena("Otpremnica 77").submit();
        page = page.row(sifra).clickIzdavanje().enterKolicina("3").enterNapomena("Nalog 5").submit();

        IstorijaPage istorija = page.row(sifra).clickIstorija();
        List<Movement> movements = istorija.movements();

        assertEquals(2, movements.size(), "filter po artiklu prikazuje samo njegova kretanja");
        String admin = Config.get("admin.username");

        Movement izlaz = movements.get(0);
        assertTrue(izlaz.artikal().startsWith(sifra));
        assertEquals("izlaz", izlaz.tip());
        assertEquals("−3 kom", izlaz.kolicina()); // aplikacija koristi znak minus (U+2212)
        assertEquals(admin, izlaz.korisnik());
        assertEquals("Nalog 5", izlaz.napomena());

        Movement ulaz = movements.get(1);
        assertEquals("ulaz", ulaz.tip());
        assertEquals("+10 kom", ulaz.kolicina());
        assertEquals("Otpremnica 77", ulaz.napomena());
    }

    @Test
    @DisplayName("Odbijeno izdavanje se ne upisuje u istoriju")
    void rejectedIssueNotInHistory() {
        String sifra = TestData.sifra();
        ArtikliPage page = loginAsAdmin().clickNewItem().fill(sifra, "Bez kretanja", "kom", 0).save();
        page.row(sifra).clickIzdavanje().enterKolicina("1").submitExpectingError();

        List<Movement> movements = ArtikliPage.open(driver).row(sifra).clickIstorija().movements();

        assertTrue(movements.isEmpty(), "transakcija je ponistena, nema upisa");
    }
}
