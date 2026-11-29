package rs.magacin.tests.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Jedinstveni podaci za testove. Svaki test pravi svoje artikle i korisnike,
 * pa ne zavisi od podataka koji su vec u bazi niti od drugih testova.
 */
public final class TestData {

    private static final String RUN = Long.toString(System.currentTimeMillis(), 36).toUpperCase();
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestData() {
    }

    /** Sifra artikla po pravilu aplikacije: 2-20 karaktera, A-Z 0-9 i crtica. Npr. T-MI3K9Z2A-1 */
    public static String sifra() {
        return "T-" + RUN + "-" + COUNTER.incrementAndGet();
    }

    /** Korisnicko ime po pravilu aplikacije: 3-50 karaktera, slova, brojevi, _ i . */
    public static String username() {
        return "test_" + RUN.toLowerCase() + "_" + COUNTER.incrementAndGet();
    }
}
