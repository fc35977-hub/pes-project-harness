package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CatalogTest {
    @Test
    void missingTitleHasLengthZero() {
        assertEquals(0, new Catalog().titleLength("Missing title"));
    }
}
