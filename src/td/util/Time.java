package td.util;

public final class Time {
    private Time() {
    }

    public static double nowSeconds() {
        return System.nanoTime() / 1_000_000_000.0;
    }
}
