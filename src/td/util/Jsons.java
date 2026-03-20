package td.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public final class Jsons {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Jsons() {
    }

    public static String toJson(Object value) {
        return GSON.toJson(value);
    }

    public static <T> T fromJson(String json, Class<T> type) {
        return GSON.fromJson(json, type);
    }
}
