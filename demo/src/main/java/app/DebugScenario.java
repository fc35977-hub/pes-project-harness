package app;

/** Cenário determinístico para o debugger. Intro tem 5 letras; o método devolve 6. */
public final class DebugScenario {
    public static int reportedLength(String query) {
        String title = new Catalog().findTitle(query);
        if (title == null) {
            return -1;
        }
        return title.length() + 1;
    }

    public static void main(String[] args) {
        int length = reportedLength("Intro");
        if (length != "Intro".length()) {
            throw new IllegalStateException("expected 5 but was " + length);
        }
    }
}
