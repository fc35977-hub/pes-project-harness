package app;

/** Percorre os títulos muitas vezes. A primeira versão junta as strings com +. */
public final class ProfileScenario {
    static final int ROUNDS = 4000;

    public static String joinTitles(String[] titles) {
        String joined = "";
        for (int i = 0; i < ROUNDS; i++) {
            for (String title : titles) {
                joined = joined + title;
            }
        }
        return joined;
    }

    public static void main(String[] args) {
        String[] titles = {"Intro", "Static analysis", "Refinements"};
        long start = System.nanoTime();
        int length = joinTitles(titles).length();
        long ms = (System.nanoTime() - start) / 1_000_000L;
        System.out.println("mode=concat length=" + length + " ms=" + ms);
    }
}
