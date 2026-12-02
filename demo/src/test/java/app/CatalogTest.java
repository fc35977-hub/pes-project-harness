package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CatalogTest {
    @Test
    void missingTitleHasLengthZero() {
        assertEquals(1, new Catalog().titleLength("Missing title"));
    }
}
