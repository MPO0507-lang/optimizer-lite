package br.modpack.optimizerlite;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/** Entrada comum (cliente + servidor dedicado). Config em arquivo proprio: nao usa o sistema de config do NeoForge. */
@Mod(OptimizerLite.MODID)
public class OptimizerLite {
    public static final String MODID = "optimizerlite";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OptimizerLite(IEventBus modEventBus, ModContainer container) {
        Cfg.load();
        LOGGER.info("Optimizer Lite {} carregado (sem mixins; seguro com chunk loaders).", "2.0.0");
    }
}
