package rs.magacin.tests.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import rs.magacin.tests.ui.pages.ArtikalFormPage;
import rs.magacin.tests.ui.pages.ArtikliPage;
import rs.magacin.tests.util.TestData;

@DisplayName("Artikli (admin)")
class ArtikliTest extends BaseUiTest {

    @Test
    @DisplayName("Novi artikal se dodaje i pojavljuje u listi sa stanjem 0")
    void createItem() {
        String sifra = TestData.sifra();

        ArtikliPage page = loginAsAdmin().clickNewItem()
                .fill(sifra, "Test kutija", "kom", 5)
                .save();

        assertEquals("Artikal " + sifra + " je dodat.", page.successMessage());
        ArtikliPage.ItemRow row = page.row(sifra);
        assertEquals("Test kutija", row.naziv());
        assertEquals(0, row.stanje());
        assertEquals(5, row.minimum());
    }

    @Test
    @DisplayName("Sifra se automatski pretvara u velika slova")
    void codeIsUppercased() {
        String sifra = TestData.sifra();

        ArtikliPage page = loginAsAdmin().clickNewItem()
                .fill(sifra.toLowerCase(), "Mala slova", "kom", 0)
                .save();

        assertTrue(page.contains(sifra));
    }

    @Test
    @DisplayName("Duplikat sifre je odbijen")
    void duplicateCodeRejected() {
        String sifra = TestData.sifra();
        loginAsAdmin().clickNewItem().fill(sifra, "Prvi", "kom", 0).save();

        ArtikalFormPage form = ArtikalFormPage.openNew(driver)
                .fill(sifra, "Drugi", "kom", 0)
                .saveExpectingError();

        assertEquals("Artikal sa tom sifrom vec postoji.", form.errorMessage());
    }

    @Test
    @DisplayName("Sifra sa nedozvoljenim znakovima je odbijena na serveru")
    void invalidCodeRejected() {
        loginAsAdmin();

        ArtikalFormPage form = ArtikalFormPage.openNew(driver)
                .fill("AB CD", "Razmak u sifri", "kom", 0)
                .saveExpectingError();

        assertEquals("Sifra: 2-20 karaktera, samo slova, brojevi i crtica.", form.errorMessage());
    }

    @Test
    @DisplayName("Pretraga po sifri pronalazi artikal")
    void searchByCode() {
        String sifra = TestData.sifra();
        loginAsAdmin().clickNewItem().fill(sifra, "Artikal za pretragu", "kom", 0).save();

        ArtikliPage page = ArtikliPage.open(driver).search(sifra);

        assertEquals(java.util.List.of(sifra), page.visibleCodes());
    }

    @Test
    @DisplayName("Izmena naziva artikla")
    void editItem() {
        String sifra = TestData.sifra();
        ArtikliPage page = loginAsAdmin().clickNewItem().fill(sifra, "Stari naziv", "kom", 0).save();

        page = page.row(sifra).clickIzmeni().setNaziv("Novi naziv").save();

        assertEquals("Artikal " + sifra + " je izmenjen.", page.successMessage());
        assertEquals("Novi naziv", page.row(sifra).naziv());
    }

    @Test
    @DisplayName("Artikal bez istorije kretanja moze da se obrise")
    void deleteItemWithoutHistory() {
        String sifra = TestData.sifra();
        ArtikliPage page = loginAsAdmin().clickNewItem().fill(sifra, "Za brisanje", "kom", 0).save();

        page = page.row(sifra).clickObrisiAndConfirm();

        assertEquals("Artikal je obrisan.", page.successMessage());
        assertFalse(page.contains(sifra));
    }

    @Test
    @DisplayName("Artikal sa istorijom kretanja ne moze da se obrise")
    void deleteItemWithHistoryRejected() {
        String sifra = TestData.sifra();
        ArtikliPage page = loginAsAdmin().clickNewItem().fill(sifra, "Ima istoriju", "kom", 0).save();
        page = page.row(sifra).clickPrijem().enterKolicina("3").submit();

        page = page.row(sifra).clickObrisiAndConfirm();

        assertEquals("Artikal ima istoriju kretanja i ne moze se obrisati.", page.warningMessage());
        assertTrue(page.contains(sifra));
    }

    @Test
    @DisplayName("Artikal na minimumu je oznacen crveno, a posle prijema vise nije")
    void lowStockHighlight() {
        String sifra = TestData.sifra();
        ArtikliPage page = loginAsAdmin().clickNewItem().fill(sifra, "Nisko stanje", "kom", 5).save();
        assertTrue(page.row(sifra).isHighlightedAsLow(), "stanje 0 <= minimum 5");

        page = page.row(sifra).clickPrijem().enterKolicina("10").submit();

        assertFalse(page.row(sifra).isHighlightedAsLow(), "stanje 10 > minimum 5");
    }
}
