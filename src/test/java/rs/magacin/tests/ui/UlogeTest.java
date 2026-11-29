package rs.magacin.tests.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import rs.magacin.tests.ui.pages.ArtikliPage;
import rs.magacin.tests.ui.pages.DashboardPage;
import rs.magacin.tests.ui.pages.KorisniciPage;
import rs.magacin.tests.util.TestData;

@DisplayName("Uloge korisnika")
class UlogeTest extends BaseUiTest {

    private static final String SAMO_ADMIN = "Pristup dozvoljen samo administratoru.";

    @Test
    @DisplayName("Admin vidi meni Korisnici i dugmad za upravljanje artiklima")
    void adminSeesAdminControls() {
        ArtikliPage page = loginAsAdmin();

        assertTrue(page.menuHasLink("Korisnici"));
        assertTrue(page.hasNewItemButton());
    }

    @Test
    @DisplayName("Magacioner ne vidi meni Korisnici ni dugmad za izmenu i brisanje")
    void magacionerDoesNotSeeAdminControls() {
        // artikal pravi admin, pa ga magacioner gleda
        String sifra = TestData.sifra();
        loginAsAdmin().clickNewItem().fill(sifra, "Za magacionera", "kom", 0).save();
        open("logout.php");

        ArtikliPage page = loginAsMagacioner();

        assertFalse(page.menuHasLink("Korisnici"));
        assertFalse(page.hasNewItemButton());
        ArtikliPage.ItemRow row = page.row(sifra);
        assertTrue(row.hasButton("Prijem"));
        assertTrue(row.hasButton("Izdavanje"));
        assertFalse(row.hasButton("Izmeni"));
        assertFalse(row.hasButton("Obrisi"));
    }

    @Test
    @DisplayName("Magacioner ne moze direktno da otvori formu za artikal")
    void magacionerBlockedFromItemForm() {
        loginAsMagacioner();

        open("artikal.php");

        assertEquals(SAMO_ADMIN, pageText());
    }

    @Test
    @DisplayName("Magacioner ne moze direktno da otvori upravljanje korisnicima")
    void magacionerBlockedFromUsers() {
        loginAsMagacioner();

        open("korisnici.php");

        assertEquals(SAMO_ADMIN, pageText());
    }

    @Test
    @DisplayName("Magacioner moze da evidentira prijem robe")
    void magacionerCanReceiveGoods() {
        String sifra = TestData.sifra();
        loginAsAdmin().clickNewItem().fill(sifra, "Prijem magacioner", "kom", 0).save();
        open("logout.php");

        ArtikliPage page = loginAsMagacioner().row(sifra).clickPrijem().enterKolicina("7").submit();

        assertEquals(7, page.row(sifra).stanje());
    }

    @Test
    @DisplayName("Admin dodaje novog magacionera koji zatim moze da se prijavi")
    void adminCreatesUserWhoCanLogIn() {
        String username = TestData.username();
        String password = "Lozinka123";
        loginAsAdmin();

        KorisniciPage korisnici = KorisniciPage.open(driver).addUser(username, password, "magacioner");
        assertEquals("Korisnik " + username + " je dodat.", korisnici.successMessage());
        assertTrue(korisnici.usernames().contains(username));

        DashboardPage dashboard = korisnici.logout().loginAs(username, password);
        assertEquals(username + " (magacioner)", dashboard.loggedInUser());
    }

    @Test
    @DisplayName("Server odbija lozinku kracu od 8 karaktera")
    void shortPasswordRejected() {
        String username = TestData.username();
        loginAsAdmin();

        KorisniciPage korisnici = KorisniciPage.open(driver)
                .disableBrowserValidation()
                .addUser(username, "kratka7", "magacioner");

        assertEquals("Lozinka mora imati bar 8 karaktera.", korisnici.errorMessage());
        assertFalse(korisnici.usernames().contains(username));
    }
}
