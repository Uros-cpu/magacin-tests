package rs.magacin.tests.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import rs.magacin.tests.config.Config;
import rs.magacin.tests.util.TestData;

@DisplayName("API - prijem i izdavanje")
class ApiKretanjaTest extends BaseApiTest {

    private int id;

    /** Svaki test dobija svoj artikal sa stanjem 0. */
    @BeforeEach
    void createItem() {
        id = createArtikal(TestData.sifra(), 0);
    }

    @Test
    @DisplayName("Prijem vraca 201 i novo stanje")
    void receipt() {
        Response r = asAdmin().body(kretanje(id, "ulaz", 100, "Otpremnica 123")).post("/kretanja");

        assertEquals(201, r.statusCode());
        assertEquals(id, json(r).getInt("artikal_id"));
        assertEquals(100, json(r).getInt("novo_stanje"));
        assertEquals(100, stanje(id));
    }

    @Test
    @DisplayName("Izdavanje smanjuje stanje")
    void issue() {
        postKretanje(id, "ulaz", 10);

        Response r = postKretanje(id, "izlaz", 4);

        assertEquals(201, r.statusCode());
        assertEquals(6, json(r).getInt("novo_stanje"));
    }

    @Test
    @DisplayName("Magacioner moze da evidentira kretanje")
    void magacionerCanRecord() {
        Response r = asMagacioner().body(kretanje(id, "ulaz", 2, null)).post("/kretanja");

        assertEquals(201, r.statusCode());
    }

    @Test
    @DisplayName("Izdavanje vise nego sto ima (422) - stanje ostaje isto")
    void issueMoreThanStock() {
        postKretanje(id, "ulaz", 5);

        Response r = postKretanje(id, "izlaz", 6);

        assertEquals(422, r.statusCode());
        assertEquals("Nema dovoljno robe na stanju (trenutno: 5).", json(r).getString("greska"));
        assertEquals(5, stanje(id));
    }

    @Test
    @DisplayName("Kolicina 0, negativna ili tekst (422)")
    void invalidQuantity() {
        for (Object kolicina : new Object[] { 0, -5, "abc" }) {
            Response r = postKretanje(id, "ulaz", kolicina);
            assertEquals(422, r.statusCode(), "kolicina = " + kolicina);
            assertEquals("Kolicina mora biti veca od nule.", json(r).getString("greska"));
        }
        assertEquals(0, stanje(id));
    }

    @Test
    @DisplayName("Nepoznat tip kretanja (422)")
    void invalidType() {
        Response r = postKretanje(id, "povrat", 1);

        assertEquals(422, r.statusCode());
        assertEquals("Tip mora biti \"ulaz\" ili \"izlaz\".", json(r).getString("greska"));
    }

    @Test
    @DisplayName("Kretanje za nepostojeci artikal (422)")
    void unknownItem() {
        Response r = postKretanje(999999999, "ulaz", 1);

        assertEquals(422, r.statusCode());
        assertEquals("Artikal ne postoji.", json(r).getString("greska"));
    }

    @Test
    @DisplayName("Kretanje bez prijave (401)")
    void noCredentials() {
        Response r = anonymous().body(kretanje(id, "ulaz", 1, null)).post("/kretanja");

        assertEquals(401, r.statusCode());
        assertEquals(0, stanje(id));
    }

    @Test
    @DisplayName("GET /kretanja?artikal_id= - istorija artikla, najnovije prvo")
    void history() {
        postKretanje(id, "ulaz", 10);
        asMagacioner().body(kretanje(id, "izlaz", 3, "Nalog 5")).post("/kretanja");

        Response r = asAdmin().queryParam("artikal_id", id).get("/kretanja");

        assertEquals(200, r.statusCode());
        JsonPath body = json(r);
        assertEquals(2, body.getList("$").size());
        assertEquals("izlaz", body.getString("[0].tip"));
        assertEquals(3, body.getInt("[0].kolicina"));
        assertEquals("Nalog 5", body.getString("[0].napomena"));
        assertEquals(Config.get("magacioner.username"), body.getString("[0].username"));
        assertEquals("ulaz", body.getString("[1].tip"));
        assertEquals(Config.get("admin.username"), body.getString("[1].username"));
    }

    @Test
    @DisplayName("GET /kretanja?limit= - ogranicava broj rezultata")
    void historyLimit() {
        postKretanje(id, "ulaz", 1);
        postKretanje(id, "ulaz", 1);
        postKretanje(id, "ulaz", 1);

        Response r = asAdmin().queryParam("artikal_id", id).queryParam("limit", 2).get("/kretanja");

        assertEquals(2, json(r).getList("$").size());
    }

    /**
     * Najvazniji test: aplikacija tvrdi da dva istovremena izdavanja ne mogu da odu u minus
     * (transakcija + SELECT ... FOR UPDATE). Saljemo 8 izdavanja po 3 komada ISTOVREMENO
     * na stanje 10: tacno 3 smeju da prodju, ostala moraju biti odbijena, a stanje mora biti 1.
     */
    @Test
    @DisplayName("Istovremena izdavanja ne mogu da odvedu stanje u minus")
    void concurrentIssuesNeverGoNegative() throws Exception {
        postKretanje(id, "ulaz", 10);
        int requests = 8;
        ExecutorService pool = Executors.newFixedThreadPool(requests);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < requests; i++) {
            Callable<Integer> task = () -> {
                start.await(); // svi zahtevi krecu u istom trenutku
                return postKretanje(id, "izlaz", 3).statusCode();
            };
            results.add(pool.submit(task));
        }
        start.countDown();

        int ok = 0;
        int rejected = 0;
        for (Future<Integer> f : results) {
            int status = f.get();
            if (status == 201) {
                ok++;
            } else if (status == 422) {
                rejected++;
            }
        }
        pool.shutdown();

        assertEquals(3, ok, "samo 3 izdavanja po 3 komada staju u stanje 10");
        assertEquals(requests - 3, rejected);
        assertEquals(1, stanje(id));
        assertTrue(stanje(id) >= 0);
    }
}
