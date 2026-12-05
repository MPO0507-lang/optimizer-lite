package br.modpack.optimizerlite.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Opcoes visiveis nos mods de configuracao. O arquivo real do mod principal e config/optimizerlite.json. */
final class Spec {
    private Spec() {}

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static final ModConfigSpec.IntValue MONSTER = B
            .comment("Maximo de monstros (nao persistentes) na area antes de bloquear NOVOS spawns naturais. 0 = desligado.")
            .defineInRange("spawnLimiter.monsterCap", 24, 0, 1000);
    static final ModConfigSpec.IntValue CREATURE = B
            .comment("Mesma ideia para animais passivos. 0 = desligado.")
            .defineInRange("spawnLimiter.creatureCap", 20, 0, 1000);
    static final ModConfigSpec.IntValue RADIUS = B
            .comment("Raio (blocos) da area contada ao redor do ponto de spawn.")
            .defineInRange("spawnLimiter.checkRadius", 32, 8, 128);
    static final ModConfigSpec.ConfigValue<String> BLOCKED = B
            .comment("IDs de entidades que NUNCA nascem naturalmente, separados por virgula. Ex.: minecraft:bat,minecraft:phantom")
            .define("spawnLimiter.blockedEntities", "");
    static final ModConfigSpec.BooleanValue ITEM_MERGE = B
            .comment("Junta itens soltos identicos proximos. Nunca apaga itens.")
            .define("itemMerge.enabled", true);
    static final ModConfigSpec.DoubleValue ITEM_RADIUS = B
            .comment("Raio (blocos) para juntar itens. O vanilla usa 0.5.")
            .defineInRange("itemMerge.radius", 1.5, 0.5, 8.0);
    static final ModConfigSpec.ConfigValue<String> PROFILE = B
            .comment("Perfil de video do cliente: OFF, BALANCED ou PERFORMANCE.")
            .define("client.profile", "BALANCED");
    static final ModConfigSpec.BooleanValue OBS_AUTO = B
            .comment("Limita o FPS enquanto o OBS estiver aberto.")
            .define("client.obsAutoCap", true);
    static final ModConfigSpec.IntValue OBS_FPS = B
            .comment("Limite de FPS aplicado enquanto o OBS estiver aberto.")
            .defineInRange("client.obsFpsCap", 120, 30, 260);
    static final ModConfigSpec.IntValue FPS_ALWAYS = B
            .comment("Limite de FPS SEMPRE aplicado. 0 = desligado.")
            .defineInRange("client.fpsCapAlways", 0, 0, 260);

    static final ModConfigSpec SPEC = B.build();

    /** Ao carregar: o JSON do mod principal manda (traz para as opcoes o que ja estiver salvo la). */
    static void pullFromJson() {
        JsonObject j = JsonBridge.read();
        if (j == null) return;
        try {
            if (j.has("spawnMonsterCap")) { int x = j.get("spawnMonsterCap").getAsInt(); if (MONSTER.get() != x) MONSTER.set(x); }
            if (j.has("spawnCreatureCap")) { int x = j.get("spawnCreatureCap").getAsInt(); if (CREATURE.get() != x) CREATURE.set(x); }
            if (j.has("spawnCheckRadius")) { int x = j.get("spawnCheckRadius").getAsInt(); if (RADIUS.get() != x) RADIUS.set(x); }
            if (j.has("itemMerge")) { boolean x = j.get("itemMerge").getAsBoolean(); if (ITEM_MERGE.get() != x) ITEM_MERGE.set(x); }
            if (j.has("itemMergeRadius")) { double x = j.get("itemMergeRadius").getAsDouble(); if (ITEM_RADIUS.get() != x) ITEM_RADIUS.set(x); }
            if (j.has("clientProfile")) { String x = j.get("clientProfile").getAsString(); if (!PROFILE.get().equals(x)) PROFILE.set(x); }
            if (j.has("clientObsAutoCap")) { boolean x = j.get("clientObsAutoCap").getAsBoolean(); if (OBS_AUTO.get() != x) OBS_AUTO.set(x); }
            if (j.has("clientObsFpsCap")) { int x = j.get("clientObsFpsCap").getAsInt(); if (OBS_FPS.get() != x) OBS_FPS.set(x); }
            if (j.has("clientFpsCapAlways")) { int x = j.get("clientFpsCapAlways").getAsInt(); if (FPS_ALWAYS.get() != x) FPS_ALWAYS.set(x); }
            if (j.has("blockedEntities") && j.get("blockedEntities").isJsonArray()) {
                StringBuilder sb = new StringBuilder();
                for (var e : j.getAsJsonArray("blockedEntities")) { if (sb.length() > 0) sb.append(','); sb.append(e.getAsString()); }
                if (!BLOCKED.get().equals(sb.toString())) BLOCKED.set(sb.toString());
            }
        } catch (Throwable t) {
            System.err.println("[OptimizerLite-Config] pull falhou (ignorado): " + t);
        }
    }

    /** Ao editar nos mods de config / no .toml: grava no JSON que o mod principal le (recarrega em ~5 s). */
    static void pushToJson() {
        try {
            JsonObject j = JsonBridge.read();
            if (j == null) j = new JsonObject();
            j.addProperty("spawnMonsterCap", MONSTER.get());
            j.addProperty("spawnCreatureCap", CREATURE.get());
            j.addProperty("spawnCheckRadius", RADIUS.get());
            j.addProperty("itemMerge", ITEM_MERGE.get());
            j.addProperty("itemMergeRadius", ITEM_RADIUS.get());
            j.addProperty("clientProfile", PROFILE.get());
            j.addProperty("clientObsAutoCap", OBS_AUTO.get());
            j.addProperty("clientObsFpsCap", OBS_FPS.get());
            j.addProperty("clientFpsCapAlways", FPS_ALWAYS.get());
            JsonArray arr = new JsonArray();
            for (String part : BLOCKED.get().split(",")) { String p = part.trim(); if (!p.isEmpty()) arr.add(p); }
            j.add("blockedEntities", arr);
            JsonBridge.write(j);
        } catch (Throwable t) {
            System.err.println("[OptimizerLite-Config] push falhou (ignorado): " + t);
        }
    }
}
