package br.modpack.optimizerlite.fabric;

import br.modpack.optimizerlite.ClientTuner;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class OptimizerLiteFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTuner.tick());
    }
}
