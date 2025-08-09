package tests;

import java.util.Locale;
import java.util.UUID;

public class TestData {
    public static String uniqEmail() {
        return "auto_" + UUID.randomUUID().toString().replace("-", "").substring(0,10) + "@example.com";
    }
    public static String password() { return "P@ssw0rd" + UUID.randomUUID().toString().substring(0,4); }
    public static String name() { return "Vahe_" + UUID.randomUUID().toString().substring(0,5).toUpperCase(Locale.ROOT); }
}
