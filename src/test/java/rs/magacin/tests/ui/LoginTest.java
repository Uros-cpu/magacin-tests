package rs.magacin.tests.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import rs.magacin.tests.config.Config;
import rs.magacin.tests.ui.pages.DashboardPage;
import rs.magacin.tests.ui.pages.LoginPage;

@DisplayName("Prijava i odjava")
class LoginTest extends BaseUiTest {

    @Test
    @DisplayName("Admin se prijavljuje i vidi kontrolnu tablu")
    void adminLogsIn() {
        DashboardPage dashboard = loginPage().loginAs(Config.get("admin.username"), Config.get("admin.password"));

        assertTrue(dashboard.isDisplayed());
        assertEquals(Config.get("admin.username") + " (admin)", dashboard.loggedInUser());
    }

    @Test
    @DisplayName("Magacioner se prijavljuje i vidi svoju ulogu")
    void magacionerLogsIn() {
        DashboardPage dashboard = loginPage()
                .loginAs(Config.get("magacioner.username"), Config.get("magacioner.password"));

        assertTrue(dashboard.isDisplayed());
        assertEquals(Config.get("magacioner.username") + " (magacioner)", dashboard.loggedInUser());
    }

    @Test
    @DisplayName("Pogresna lozinka prikazuje gresku i ne prijavljuje korisnika")
    void wrongPassword() {
        LoginPage page = loginPage().loginExpectingError(Config.get("admin.username"), "pogresna-lozinka");

        assertEquals("Pogresno korisnicko ime ili lozinka.", page.errorMessage());
        assertTrue(page.isDisplayed());
    }

    @Test
    @DisplayName("Nepostojeci korisnik dobija istu poruku kao za pogresnu lozinku")
    void unknownUser() {
        LoginPage page = loginPage().loginExpectingError("ne_postoji_123", "nekalozinka");

        // Ista poruka - aplikacija ne otkriva da li korisnicko ime postoji
        assertEquals("Pogresno korisnicko ime ili lozinka.", page.errorMessage());
    }

    @Test
    @DisplayName("Posle odjave korisnik je na stranici za prijavu")
    void logout() {
        LoginPage page = loginPage()
                .loginAs(Config.get("admin.username"), Config.get("admin.password"))
                .logout();

        assertTrue(page.isDisplayed());
    }

    @Test
    @DisplayName("Zasticena stranica bez prijave preusmerava na prijavu")
    void protectedPageRedirectsToLogin() {
        open("artikli.php");

        assertTrue(new LoginPage(driver).isDisplayed());
    }
}
