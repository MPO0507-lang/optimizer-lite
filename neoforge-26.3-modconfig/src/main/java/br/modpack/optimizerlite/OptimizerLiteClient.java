package br.modpack.optimizerlite;

import net.minecraft.client.gui.components.Button;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Entrada que so carrega no cliente. */
@Mod(value = OptimizerLite.MODID, dist = Dist.CLIENT)
public class OptimizerLiteClient {
    public OptimizerLiteClient(ModContainer container) {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ClientTuner.tick());

        // Botao "OL" no menu inicial e na tela de pause
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post e) -> {
            Button b = ModButton.create(e.getScreen());
            if (b != null) e.addListener(b);
        });

        // Botao "Config" na lista de mods do NeoForge (Mods > Optimizer Lite > Config)
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> new OptimizerLiteScreen(parent));
        System.out.println("[OptimizerLite] cliente iniciado: botao OL + tela de config registrados");
    }
}
