package br.modpack.optimizerlite;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** COMMON: config/optimizerlite-common.toml (servidor/mundo) | CLIENT: config/optimizerlite-client.toml */
public final class Cfg {
    private Cfg() {}

    private static final ModConfigSpec.Builder S = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue MONSTER = S
            .comment("Maximo de monstros (nao persistentes) na area antes de bloquear NOVOS spawns naturais ali. 0 = desligado.")
            .defineInRange("spawnLimiter.monsterCap", 24, 0, 1000);
    private static final ModConfigSpec.IntValue CREATURE = S
            .comment("Mesma ideia para animais passivos. 0 = desligado.")
            .defineInRange("spawnLimiter.creatureCap", 20, 0, 1000);
    private static final ModConfigSpec.IntValue RADIUS = S
            .comment("Raio (blocos) da area contada ao redor do ponto de spawn.")
            .defineInRange("spawnLimiter.checkRadius", 32, 8, 128);
    private static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED = S
            .comment("IDs de entidades que NUNCA nascem naturalmente. Ex.: [\"minecraft:bat\"]. Spawners/ovos/comandos nao sao afetados.")
            .defineListAllowEmpty("spawnLimiter.blockedEntities", List.of(), () -> "minecraft:bat", o -> o instanceof String);
    private static final ModConfigSpec.BooleanValue ITEM_MERGE = S
            .comment("Junta itens soltos identicos proximos (menos entidades). Nunca apaga itens: soma as quantidades.")
            .define("itemMerge.enabled", true);
    private static final ModConfigSpec.DoubleValue ITEM_RADIUS = S
            .comment("Raio (blocos) para juntar itens. O vanilla usa 0.5.")
            .defineInRange("itemMerge.radius", 1.5, 0.5, 8.0);
    public static final ModConfigSpec COMMON_SPEC = S.build();

    private static final ModConfigSpec.Builder K = new ModConfigSpec.Builder();
    private static final ModConfigSpec.ConfigValue<String> PROFILE = K
            .comment("OFF = nao mexe | BALANCED = so reduz opcoes de video que estejam altas demais (padrao)",
                     "PERFORMANCE = limita tambem distancia de entidades, sombras e distancia de renderizacao (12).")
            .defineInList("client.profile", "BALANCED", List.of("OFF", "BALANCED", "PERFORMANCE"));
    private static final ModConfigSpec.BooleanValue OBS_AUTO = K
            .comment("Se o OBS estiver aberto, limita o FPS (deixa folga de GPU para a captura).",
                     "So checa se existe um processo chamado OBS; nada e lido, salvo ou enviado.")
            .define("client.obsAutoCap", true);
    private static final ModConfigSpec.IntValue OBS_FPS = K
            .comment("Limite de FPS aplicado enquanto o OBS estiver aberto.")
            .defineInRange("client.obsFpsCap", 120, 30, 260);
    private static final ModConfigSpec.IntValue FPS_ALWAYS = K
            .comment("Limite de FPS SEMPRE aplicado. 0 = desligado.")
            .defineInRange("client.fpsCapAlways", 0, 0, 260);
    public static final ModConfigSpec CLIENT_SPEC = K.build();

    public static int monsterCap() { return MONSTER.get(); }
    public static int creatureCap() { return CREATURE.get(); }
    public static int checkRadius() { return RADIUS.get(); }
    public static boolean isBlocked(String id) { return BLOCKED.get().contains(id); }
    public static boolean itemMerge() { return ITEM_MERGE.get(); }
    public static double itemMergeRadius() { return ITEM_RADIUS.get(); }
    public static String profile() { return PROFILE.get(); }
    public static boolean obsAutoCap() { return OBS_AUTO.get(); }
    public static int obsFpsCap() { return OBS_FPS.get(); }
    public static int fpsCapAlways() { return FPS_ALWAYS.get(); }
}
