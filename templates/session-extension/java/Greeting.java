package projectlib;

public final class Greeting {
    private Greeting() {
    }

    public static String format(String label) {
        return "Java says: " + label;
    }
}
