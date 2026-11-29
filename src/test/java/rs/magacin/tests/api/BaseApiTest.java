package rs.magacin.tests.api;

import static io.restassured.RestAssured.given;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import rs.magacin.tests.config.Config;

/**
 * Osnova za testove REST API-ja (/magacin/api/...).
 * Ne pokrece se browser - testovi su brzi i trose malo memorije.
 */
public abstract class BaseApiTest {

    @BeforeAll
    static void configureRestAssured() {
        // npr. http://localhost/magacin -> baseURI http://localhost, basePath /magacin/api
        URI base = URI.create(Config.baseUrl());
        RestAssured.baseURI = base.getScheme() + "://" + base.getHost();
        RestAssured.port = base.getPort() == -1 ? 80 : base.getPort();
        RestAssured.basePath = base.getPath() + "/api";
        // Kada test padne, u konzoli se vide zahtev i odgovor
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** Zahtev prijavljenog admina (HTTP Basic, salje se odmah - "preemptive"). */
    protected static RequestSpecification asAdmin() {
        return as(Config.get("admin.username"), Config.get("admin.password"));
    }

    protected static RequestSpecification asMagacioner() {
        return as(Config.get("magacioner.username"), Config.get("magacioner.password"));
    }

    protected static RequestSpecification as(String username, String password) {
        return given().auth().preemptive().basic(username, password).contentType(ContentType.JSON);
    }

    /** Zahtev bez prijave. */
    protected static RequestSpecification anonymous() {
        return given().contentType(ContentType.JSON);
    }

    /** JSON telo odgovora, bez obzira na Content-Type koji je server poslao. */
    protected static JsonPath json(Response response) {
        return JsonPath.from(response.asString());
    }

    // ---------- Pomocne metode za pripremu podataka ----------

    protected static Map<String, Object> artikal(String sifra, String naziv, int minStanje) {
        Map<String, Object> body = new HashMap<>();
        body.put("sifra", sifra);
        body.put("naziv", naziv);
        body.put("jedinica_mere", "kom");
        body.put("min_stanje", minStanje);
        return body;
    }

    /** Pravi artikal preko API-ja (kao admin) i vraca njegov id. */
    protected static int createArtikal(String sifra, int minStanje) {
        Response r = asAdmin().body(artikal(sifra, "API test artikal", minStanje)).post("/artikli");
        if (r.statusCode() != 201) {
            throw new IllegalStateException("Priprema podataka nije uspela: " + r.statusCode() + " " + r.asString());
        }
        return json(r).getInt("id");
    }

    protected static Map<String, Object> kretanje(int artikalId, String tip, Object kolicina, String napomena) {
        Map<String, Object> body = new HashMap<>();
        body.put("artikal_id", artikalId);
        body.put("tip", tip);
        body.put("kolicina", kolicina);
        body.put("napomena", napomena);
        return body;
    }

    protected static Response postKretanje(int artikalId, String tip, Object kolicina) {
        return asAdmin().body(kretanje(artikalId, tip, kolicina, null)).post("/kretanja");
    }

    /** Trenutno stanje artikla procitano preko API-ja. */
    protected static int stanje(int artikalId) {
        return json(asAdmin().get("/artikli/" + artikalId)).getInt("stanje");
    }
}
