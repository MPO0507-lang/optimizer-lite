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

/**
 * Config em arquivo simples config/optimizerlite.json (nao usa o sistema de config do NeoForge).
 * Recarrega sozinha em ate ~5 s quando o arquivo e salvo (da para editar com o jogo aberto).
 * Chaves "client*" so valem no cliente.
 */
public final class Cfg {
    private Cfg() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Data {
        String _ajuda = "Valores 0 desligam o recurso. clientProfile: OFF | BALANCED | PERFORMANCE. "
                + "clientObsAutoCap limita o FPS so enquanto o OBS estiver aberto. "
                + "blockedEntities ex.: [\"minecraft:bat\"]. O arquivo recarrega sozinho ao salvar.";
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

    private static volatile Data d = new Data();
    private static volatile Set<String> blocked = new HashSet<>();
    private static Path file;
    private static long lastModified = 0;
    private static long lastCheck = 0;

    public static synchronized void load() {
        try {
            Path dir = FabricLoader.getInstance().getConfigDir();
            Files.createDirectories(dir);
            file = dir.resolve("optimizerlite.json");
            readFile();
            writeFile();   // completa chaves novas
        } catch (Throwable e) {
            System.err.println("[OptimizerLite] Nao consegui ler/gravar a config; usando padroes: " + e);
        }
        blocked = new HashSet<>(d.blockedEntities);
    }

    /** Chamar com frequencia (barato): so olha o arquivo a cada 5 s. */
    public static void poll() {
        long now = System.currentTimeMillis();
        if (now - lastCheck < 5000 || file == null) return;
        lastCheck = now;
        try {
            if (Files.exists(file) && Files.getLastModifiedTime(file).toMillis() != lastModified) {
                synchronized (Cfg.class) {
                    readFile();
                    blocked = new HashSet<>(d.blockedEntities);
                }
            }
        } catch (Throwable ignored) {
            // arquivo salvo pela metade / JSON invalido: mantem os valores atuais
        }
    }

    private static void readFile() throws Exception {
        if (Files.exists(file)) {
            Data read = GSON.fromJson(Files.readString(file), Data.class);
            if (read != null) d = read;
            if (d.blockedEntities == null) d.blockedEntities = new ArrayList<>();
            lastModified = Files.getLastModifiedTime(file).toMillis();
        }
    }

    private static void writeFile() throws Exception {
        Files.writeString(file, GSON.toJson(d));
        lastModified = Files.getLastModifiedTime(file).toMillis();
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

    // ---- usados pela tela de configuracao no jogo
    public static void setMonsterCap(int v) { d.spawnMonsterCap = v; }
    public static void setCreatureCap(int v) { d.spawnCreatureCap = v; }
    public static void setItemMerge(boolean v) { d.itemMerge = v; }
    public static void setItemMergeRadius(double v) { d.itemMergeRadius = v; }
    public static void setProfile(String v) { d.clientProfile = v; }
    public static void setObsAutoCap(boolean v) { d.clientObsAutoCap = v; }
    public static void setObsFpsCap(int v) { d.clientObsFpsCap = v; }
    public static void setFpsCapAlways(int v) { d.clientFpsCapAlways = v; }

    public static void resetDefaults() {
        Data n = new Data();
        n.blockedEntities = d.blockedEntities;   // a lista de bloqueados so se edita no arquivo
        d = n;
    }

    public static synchronized void save() {
        try {
            if (file != null) writeFile();
        } catch (Throwable e) {
            System.err.println("[OptimizerLite] Nao consegui salvar a config: " + e);
        }
    }
}
