package br.modpack.optimizerlite;

import java.util.HashSet;
import java.util.Set;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Variante "modconfig": usa o sistema de config do NeoForge (aparece em Configured, MezzConfig etc.).
 * So tipos simples (boolean/int/double/String) e leituras protegidas: se a config ainda nao carregou,
 * devolve o padrao em vez de lancar excecao. Arquivo: config/optimizerlite-common.toml (ou -local no 26.3).
 */
public final class Cfg {
    private Cfg() {}

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    private static final ModConfigSpec.IntValue MONSTER = B
            .comment("Maximo de monstros (nao persistentes) na area antes de bloquear NOVOS spawns naturais. 0 = desligado.")
            .defineInRange("spawnLimiter.monsterCap", 24, 0, 1000);
    private static final ModConfigSpec.IntValue CREATURE = B
            .comment("Mesma ideia para animais passivos. 0 = desligado.")
            .defineInRange("spawnLimiter.creatureCap", 20, 0, 1000);
    private static final ModConfigSpec.IntValue RADIUS = B
            .comment("Raio (blocos) da area contada ao redor do ponto de spawn.")
            .defineInRange("spawnLimiter.checkRadius", 32, 8, 128);
    private static final ModConfigSpec.ConfigValue<String> BLOCKED = B
            .comment("IDs de entidades que NUNCA nascem naturalmente, separados por virgula. Ex.: minecraft:bat,minecraft:phantom")
            .define("spawnLimiter.blockedEntities", "");
    private static final ModConfigSpec.BooleanValue ITEM_MERGE = B
            .comment("Junta itens soltos identicos proximos. Nunca apaga itens.")
            .define("itemMerge.enabled", true);
    private static final ModConfigSpec.DoubleValue ITEM_RADIUS = B
            .comment("Raio (blocos) para juntar itens. O vanilla usa 0.5.")
            .defineInRange("itemMerge.radius", 1.5, 0.5, 8.0);
    private static final ModConfigSpec.ConfigValue<String> PROFILE = B
            .comment("Perfil de video do cliente: OFF, BALANCED ou PERFORMANCE.")
            .define("client.profile", "BALANCED");
    private static final ModConfigSpec.BooleanValue OBS_AUTO = B
            .comment("Limita o FPS enquanto o OBS estiver aberto.")
            .define("client.obsAutoCap", true);
    private static final ModConfigSpec.IntValue OBS_FPS = B
            .comment("Limite de FPS aplicado enquanto o OBS estiver aberto.")
            .defineInRange("client.obsFpsCap", 120, 30, 260);
    private static final ModConfigSpec.IntValue FPS_ALWAYS = B
            .comment("Limite de FPS SEMPRE aplicado. 0 = desligado.")
            .defineInRange("client.fpsCapAlways", 0, 0, 260);

    public static final ModConfigSpec SPEC = B.build();

    private static String lastBlockedRaw = null;
    private static Set<String> blocked = new HashSet<>();

    public static void load() { }   // o NeoForge carrega o arquivo sozinho
    public static void poll() { }   // o NeoForge recarrega sozinho quando o arquivo muda

    private static int i(ModConfigSpec.IntValue v, int def) { try { return v.get(); } catch (Throwable t) { return def; } }
    private static boolean b(ModConfigSpec.BooleanValue v, boolean def) { try { return v.get(); } catch (Throwable t) { return def; } }

    public static int monsterCap() { return i(MONSTER, 24); }
    public static int creatureCap() { return i(CREATURE, 20); }
    public static int checkRadius() { return i(RADIUS, 32); }
    public static boolean isBlocked(String id) {
        try {
            String raw = BLOCKED.get();
            if (!raw.equals(lastBlockedRaw)) {
                Set<String> s = new HashSet<>();
                for (String part : raw.split(",")) { String p = part.trim(); if (!p.isEmpty()) s.add(p); }
                blocked = s;
                lastBlockedRaw = raw;
            }
            return blocked.contains(id);
        } catch (Throwable t) { return false; }
    }
    public static boolean itemMerge() { return b(ITEM_MERGE, true); }
    public static double itemMergeRadius() { try { return ITEM_RADIUS.get(); } catch (Throwable t) { return 1.5; } }
    public static String profile() { try { return PROFILE.get().toUpperCase(); } catch (Throwable t) { return "BALANCED"; } }
    public static boolean obsAutoCap() { return b(OBS_AUTO, true); }
    public static int obsFpsCap() { return i(OBS_FPS, 120); }
    public static int fpsCapAlways() { return i(FPS_ALWAYS, 0); }

    // ---- usados pela tela de configuracao no jogo
    public static void setMonsterCap(int v) { try { MONSTER.set(v); } catch (Throwable ignored) { } }
    public static void setCreatureCap(int v) { try { CREATURE.set(v); } catch (Throwable ignored) { } }
    public static void setItemMerge(boolean v) { try { ITEM_MERGE.set(v); } catch (Throwable ignored) { } }
    public static void setItemMergeRadius(double v) { try { ITEM_RADIUS.set(v); } catch (Throwable ignored) { } }
    public static void setProfile(String v) { try { PROFILE.set(v); } catch (Throwable ignored) { } }
    public static void setObsAutoCap(boolean v) { try { OBS_AUTO.set(v); } catch (Throwable ignored) { } }
    public static void setObsFpsCap(int v) { try { OBS_FPS.set(v); } catch (Throwable ignored) { } }
    public static void setFpsCapAlways(int v) { try { FPS_ALWAYS.set(v); } catch (Throwable ignored) { } }

    public static void resetDefaults() {
        try {
            MONSTER.set(MONSTER.getDefault()); CREATURE.set(CREATURE.getDefault()); RADIUS.set(RADIUS.getDefault());
            ITEM_MERGE.set(ITEM_MERGE.getDefault()); ITEM_RADIUS.set(ITEM_RADIUS.getDefault());
            PROFILE.set(PROFILE.getDefault()); OBS_AUTO.set(OBS_AUTO.getDefault());
            OBS_FPS.set(OBS_FPS.getDefault()); FPS_ALWAYS.set(FPS_ALWAYS.getDefault());
        } catch (Throwable ignored) { }
    }

    public static void save() { try { ITEM_MERGE.save(); } catch (Throwable ignored) { } }
}
