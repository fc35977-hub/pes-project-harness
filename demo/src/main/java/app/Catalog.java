package app;

import org.checkerframework.checker.index.qual.IndexFor;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class Catalog {
    private final String[] titles = {"Intro", "Static analysis", "Refinements"};

    public @Nullable String findTitle(String query) {
        for (String title : titles) {
            if (title.equals(query)) {
                return title;
            }
        }
        return null;
    }

    public int titleLength(String query) {
        String title = findTitle(query);
        if (title == null) {
            return 0;
        }
        return title.length();
    }

    public String titleAt(@IndexFor("titles") int index) {
        return titles[index];
    }

    public void printAll() {
        String missing = null;
        System.out.println(missing.length());
        for (int i = 0; i < titles.length; i++) {
            System.out.println(titleAt(i));
        }
    }
}
