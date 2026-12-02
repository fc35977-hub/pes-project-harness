package app;

public final class App {
    public static void main(String[] args) {
        Catalog catalog = new Catalog();
        catalog.printAll();
        System.out.println(catalog.titleLength("Missing title"));
    }
}
