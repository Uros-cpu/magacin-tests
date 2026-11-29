package rs.magacin.tests.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import rs.magacin.tests.util.TestData;

@DisplayName("API - artikli")
class ApiArtikliTest extends BaseApiTest {

    @Test
    @DisplayName("POST /artikli - admin pravi artikal (201), sifra se pretvara u velika slova")
    void createItem() {
        String sifra = TestData.sifra();

        Response r = asAdmin().body(artikal(sifra.toLowerCase(), "Kutija API", 5)).post("/artikli");

        assertEquals(201, r.statusCode());
        JsonPath body = json(r);
        assertTrue(body.getInt("id") > 0);
        assertEquals(sifra, body.getString("sifra"));
        assertEquals("Kutija API", body.getString("naziv"));
        assertEquals("kom", body.getString("jedinica_mere"));
        assertEquals(5, body.getInt("min_stanje"));
        assertEquals(0, body.getInt("stanje"), "novi artikal uvek krece od stanja 0");
    }

    @Test
    @DisplayName("POST /artikli - magacioner nema pravo (403)")
    void magacionerCannotCreate() {
        Response r = asMagacioner().body(artikal(TestData.sifra(), "Zabranjeno", 0)).post("/artikli");

        assertEquals(403, r.statusCode());
        assertEquals("Samo administrator moze da dodaje artikle.", json(r).getString("greska"));
    }

    @Test
    @DisplayName("POST /artikli - duplikat sifre (409)")
    void duplicateCode() {
        String sifra = TestData.sifra();
        createArtikal(sifra, 0);

        Response r = asAdmin().body(artikal(sifra, "Duplikat", 0)).post("/artikli");

        assertEquals(409, r.statusCode());
        assertEquals("Artikal sa tom sifrom vec postoji.", json(r).getString("greska"));
    }

    @Test
    @DisplayName("POST /artikli - neispravna sifra (422)")
    void invalidCode() {
        Response r = asAdmin().body(artikal("AB CD", "Razmak", 0)).post("/artikli");

        assertEquals(422, r.statusCode());
    }

    @Test
    @DisplayName("POST /artikli - prazan naziv (422)")
    void emptyName() {
        Response r = asAdmin().body(artikal(TestData.sifra(), "", 0)).post("/artikli");

        assertEquals(422, r.statusCode());
    }

    @Test
    @DisplayName("POST /artikli - negativno minimalno stanje (422)")
    void negativeMinimum() {
        Response r = asAdmin().body(artikal(TestData.sifra(), "Negativan minimum", -1)).post("/artikli");

        assertEquals(422, r.statusCode());
    }

    @Test
    @DisplayName("GET /artikli/{id} - vraca artikal")
    void getById() {
        String sifra = TestData.sifra();
        int id = createArtikal(sifra, 3);

        Response r = asMagacioner().get("/artikli/" + id);

        assertEquals(200, r.statusCode());
        assertEquals(sifra, json(r).getString("sifra"));
        assertEquals(3, json(r).getInt("min_stanje"));
    }

    @Test
    @DisplayName("GET /artikli/{id} - nepostojeci artikal (404)")
    void getByIdNotFound() {
        Response r = asAdmin().get("/artikli/999999999");

        assertEquals(404, r.statusCode());
        assertEquals("Artikal ne postoji.", json(r).getString("greska"));
    }

    @Test
    @DisplayName("GET /artikli?q= - pretraga po sifri")
    void search() {
        String sifra = TestData.sifra();
        createArtikal(sifra, 0);

        Response r = asAdmin().queryParam("q", sifra).get("/artikli");

        assertEquals(200, r.statusCode());
        assertEquals(List.of(sifra), json(r).getList("sifra", String.class));
    }

    @Test
    @DisplayName("GET /artikli/ispod-minimuma - artikal je na listi dok se ne dopuni")
    void belowMinimum() {
        String sifra = TestData.sifra();
        int id = createArtikal(sifra, 5);

        assertTrue(codesBelowMinimum().contains(sifra), "stanje 0 <= minimum 5");

        postKretanje(id, "ulaz", 10);

        assertFalse(codesBelowMinimum().contains(sifra), "stanje 10 > minimum 5");
    }

    @Test
    @DisplayName("GET /artikli/ispod-minimuma - polje 'nedostaje' je razlika minimuma i stanja")
    void belowMinimumMissingAmount() {
        String sifra = TestData.sifra();
        int id = createArtikal(sifra, 8);
        postKretanje(id, "ulaz", 3);

        List<Map<String, Object>> items = json(asAdmin().get("/artikli/ispod-minimuma")).getList("$");
        Map<String, Object> item = items.stream()
                .filter(a -> sifra.equals(a.get("sifra")))
                .findFirst()
                .orElseThrow();

        assertEquals("5", String.valueOf(item.get("nedostaje")));
    }

    private List<String> codesBelowMinimum() {
        Response r = asAdmin().get("/artikli/ispod-minimuma");
        assertEquals(200, r.statusCode());
        return json(r).getList("sifra", String.class);
    }
}
