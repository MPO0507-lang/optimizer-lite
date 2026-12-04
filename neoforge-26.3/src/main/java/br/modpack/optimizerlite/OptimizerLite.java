package br.modpack.optimizerlite;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/** Entrada comum (cliente + servidor dedicado). Nao toca em classes so de cliente. */
@Mod(OptimizerLite.MODID)
public class OptimizerLite {
    public static final String MODID = "optimizerlite";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OptimizerLite(IEventBus modEventBus, ModContainer container) {
        // Em 26.3 o tipo COMMON foi renomeado para LOCAL; procura por nome para funcionar nas duas versoes.
        ModConfig.Type localType;
        try { localType = ModConfig.Type.valueOf("LOCAL"); }
        catch (IllegalArgumentException e) { localType = ModConfig.Type.valueOf("COMMON"); }
        container.registerConfig(localType, Cfg.COMMON_SPEC);
        LOGGER.info("Optimizer Lite {} carregado (sem mixins; seguro com chunk loaders).", "2.0.0");
    }
}
