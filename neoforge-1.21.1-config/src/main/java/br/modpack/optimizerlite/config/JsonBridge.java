package br.modpack.optimizerlite.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;

/** Le/grava config/optimizerlite.json, o arquivo do mod principal. */
final class JsonBridge {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Path.of("config", "optimizerlite.json");

    private JsonBridge() {}

    static JsonObject read() {
        try {
            if (Files.exists(FILE)) return JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
        } catch (Throwable ignored) { }
        return null;
    }

    static void write(JsonObject o) {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(o));
        } catch (Throwable t) {
            System.err.println("[OptimizerLite-Config] nao consegui gravar o JSON: " + t);
        }
    }
}
