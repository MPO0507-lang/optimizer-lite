package br.modpack.optimizerlite.fabric;

import br.modpack.optimizerlite.Cfg;
import br.modpack.optimizerlite.ItemMerger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.item.ItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Roda no cliente e no servidor dedicado. */
public class OptimizerLiteFabric implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("OptimizerLite");

    @Override
    public void onInitialize() {
        Cfg.load();
        // Itens soltos novos entram na fila; a juncao acontece alguns ticks depois (sem apagar itens).
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof ItemEntity item && Cfg.itemMerge()) ItemMerger.enqueue(item);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> ItemMerger.tick());
        LOGGER.info("Optimizer Lite {} carregado (spawn limiter via mixin com protecao contra falha).", "2.2.0");
    }
}
