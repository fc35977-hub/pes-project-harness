package app;

/** Percorre os títulos muitas vezes. Junta as strings com StringBuilder. */
public final class ProfileScenario {
    static final int ROUNDS = 4000;

    public static String joinTitles(String[] titles) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < ROUNDS; i++) {
            for (String title : titles) {
                joined.append(title);
            }
        }
        return joined.toString();
    }

    public static void main(String[] args) {
        String[] titles = {"Intro", "Static analysis", "Refinements"};
        long start = System.nanoTime();
        int length = joinTitles(titles).length();
        long ms = (System.nanoTime() - start) / 1_000_000L;
        System.out.println("mode=builder length=" + length + " ms=" + ms);
    }
}
