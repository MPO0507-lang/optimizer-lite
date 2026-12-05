package br.modpack.optimizerlite.config;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

/**
 * Complemento do Optimizer Lite: mostra as opcoes nos mods de configuracao do NeoForge.
 * Totalmente separado do mod principal. Se der qualquer problema, basta remover ESTE jar.
 */
@Mod("optimizerlite_config")
public class ConfigAddon {
    public ConfigAddon(IEventBus modEventBus, ModContainer container) {
        // COMMON (1.21.1) virou LOCAL no 26.3: procura por nome para servir nos dois.
        ModConfig.Type type;
        try { type = ModConfig.Type.valueOf("LOCAL"); }
        catch (IllegalArgumentException e) { type = ModConfig.Type.valueOf("COMMON"); }
        container.registerConfig(type, Spec.SPEC);

        // Tudo protegido: nenhum erro aqui pode derrubar o carregamento do jogo.
        modEventBus.addListener((ModConfigEvent.Loading e) -> {
            try { if ("optimizerlite_config".equals(e.getConfig().getModId())) Spec.pullFromJson(); }
            catch (Throwable t) { System.err.println("[OptimizerLite-Config] " + t); }
        });
        modEventBus.addListener((ModConfigEvent.Reloading e) -> {
            try { if ("optimizerlite_config".equals(e.getConfig().getModId())) Spec.pushToJson(); }
            catch (Throwable t) { System.err.println("[OptimizerLite-Config] " + t); }
        });
    }
}
