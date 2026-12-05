package br.modpack.optimizerlite;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/** Variante "modconfig": registra a config no sistema do NeoForge (visivel nos mods de configuracao). */
@Mod(OptimizerLite.MODID)
public class OptimizerLite {
    public static final String MODID = "optimizerlite";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OptimizerLite(IEventBus modEventBus, ModContainer container) {
        // Tipo "COMMON" (1.21.1) foi renomeado para "LOCAL" no 26.3: procura por nome para servir nos dois.
        ModConfig.Type type;
        try { type = ModConfig.Type.valueOf("LOCAL"); }
        catch (IllegalArgumentException e) { type = ModConfig.Type.valueOf("COMMON"); }
        container.registerConfig(type, Cfg.SPEC);
        LOGGER.info("Optimizer Lite {} (modconfig) carregado.", "2.1.0");
    }
}
