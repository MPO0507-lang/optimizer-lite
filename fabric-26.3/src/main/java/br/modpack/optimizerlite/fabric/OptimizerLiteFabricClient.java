package br.modpack.optimizerlite.fabric;

import br.modpack.optimizerlite.ClientTuner;
import br.modpack.optimizerlite.ModButton;
import java.lang.reflect.Method;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;

public class OptimizerLiteFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("[OptimizerLite] cliente iniciado: botao OL registrado");
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTuner.tick());
        // Botao "OL" no menu inicial e na tela de pause
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            Button b = ModButton.create(screen);
            if (b != null) addWidget(screen, b);
        });
    }

    /** O Fabric API 26.x nao tem mais Screens.getButtons: chama addRenderableWidget da propria tela (sem remapeamento no 26.x). */
    private static void addWidget(Screen screen, Button b) {
        try {
            for (Method m : Screen.class.getDeclaredMethods()) {
                if (m.getName().equals("addRenderableWidget") && m.getParameterCount() == 1) {
                    m.setAccessible(true);
                    m.invoke(screen, b);
                    return;
                }
            }
            System.err.println("[OptimizerLite] addRenderableWidget nao encontrado; botao OL nao adicionado.");
        } catch (Throwable t) {
            System.err.println("[OptimizerLite] nao consegui adicionar o botao OL: " + t);
        }
    }
}
