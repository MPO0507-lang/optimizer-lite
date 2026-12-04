package br.modpack.optimizerlite;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/** Config unica em config/optimizerlite.json (chaves "client*" so valem no cliente). */
public final class Cfg {
    private Cfg() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Data {
        String _ajuda = "spawnLimiterXxx: 0 desliga. clientProfile: OFF | BALANCED | PERFORMANCE. "
                + "obsAutoCap limita o FPS so enquanto o OBS estiver aberto. blockedEntities ex.: [\"minecraft:bat\"].";
        int spawnMonsterCap = 24;
        int spawnCreatureCap = 20;
        int spawnCheckRadius = 32;
        List<String> blockedEntities = new ArrayList<>();
        boolean itemMerge = true;
        double itemMergeRadius = 1.5;
        String clientProfile = "BALANCED";
        boolean clientObsAutoCap = true;
        int clientObsFpsCap = 120;
        int clientFpsCapAlways = 0;
    }

    private static Data d = new Data();
    private static Set<String> blocked = new HashSet<>();

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("optimizerlite.json");
        try {
            if (Files.exists(file)) {
                Data read = GSON.fromJson(Files.readString(file), Data.class);
                if (read != null) d = read;
            }
            if (d.blockedEntities == null) d.blockedEntities = new ArrayList<>();
            Files.writeString(file, GSON.toJson(d));   // regrava para completar chaves novas
        } catch (Exception e) {
            System.err.println("[OptimizerLite] Nao consegui ler/gravar a config; usando padroes: " + e);
        }
        blocked = new HashSet<>(d.blockedEntities);
    }

    public static int monsterCap() { return d.spawnMonsterCap; }
    public static int creatureCap() { return d.spawnCreatureCap; }
    public static int checkRadius() { return Math.max(8, d.spawnCheckRadius); }
    public static boolean isBlocked(String id) { return blocked.contains(id); }
    public static boolean itemMerge() { return d.itemMerge; }
    public static double itemMergeRadius() { return Math.max(0.5, d.itemMergeRadius); }
    public static String profile() { return d.clientProfile == null ? "BALANCED" : d.clientProfile.toUpperCase(); }
    public static boolean obsAutoCap() { return d.clientObsAutoCap; }
    public static int obsFpsCap() { return Math.max(30, d.clientObsFpsCap); }
    public static int fpsCapAlways() { return d.clientFpsCapAlways; }
}
