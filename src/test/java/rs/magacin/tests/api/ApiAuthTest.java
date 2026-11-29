package rs.magacin.tests.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.restassured.response.Response;
import rs.magacin.tests.config.Config;

@DisplayName("API - prijava (HTTP Basic)")
class ApiAuthTest extends BaseApiTest {

    @Test
    @DisplayName("Zahtev bez prijave vraca 401 i trazi Basic prijavu")
    void noCredentials() {
        Response r = anonymous().get("/artikli");

        assertEquals(401, r.statusCode());
        assertEquals("Potrebna je prijava.", json(r).getString("greska"));
        String challenge = r.header("WWW-Authenticate");
        assertNotNull(challenge, "server treba da posalje WWW-Authenticate zaglavlje");
        assertTrue(challenge.startsWith("Basic"));
    }

    @Test
    @DisplayName("Pogresna lozinka vraca 401")
    void wrongPassword() {
        Response r = as(Config.get("admin.username"), "pogresna").get("/artikli");

        assertEquals(401, r.statusCode());
    }

    @Test
    @DisplayName("Nepostojeci korisnik vraca 401")
    void unknownUser() {
        Response r = as("ne_postoji_123", "nesto123").get("/artikli");

        assertEquals(401, r.statusCode());
    }

    @Test
    @DisplayName("Admin i magacioner mogu da citaju artikle")
    void bothRolesCanRead() {
        assertEquals(200, asAdmin().get("/artikli").statusCode());
        assertEquals(200, asMagacioner().get("/artikli").statusCode());
    }

    @Test
    @DisplayName("Nepostojeca ruta vraca 404 u JSON formatu")
    void unknownRoute() {
        Response r = asAdmin().get("/ne-postoji");

        assertEquals(404, r.statusCode());
        assertEquals("Ruta ne postoji.", json(r).getString("greska"));
    }
}
