package br.modpack.optimizerlite.fabric;

import br.modpack.optimizerlite.ClientTuner;
import br.modpack.optimizerlite.ModButton;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;

public class OptimizerLiteFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("[OptimizerLite] cliente iniciado: botao OL registrado");
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTuner.tick());
        // Botao "OL" no menu inicial e na tela de pause
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            Button b = ModButton.create(screen);
            if (b != null) Screens.getButtons(screen).add(b);
        });
    }
}
