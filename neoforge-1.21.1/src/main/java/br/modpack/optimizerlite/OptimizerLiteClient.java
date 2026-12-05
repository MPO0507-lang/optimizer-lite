package br.modpack.optimizerlite;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Entrada que so carrega no cliente. */
@Mod(value = OptimizerLite.MODID, dist = Dist.CLIENT)
public class OptimizerLiteClient {
    public OptimizerLiteClient() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ClientTuner.tick());
    }
}
