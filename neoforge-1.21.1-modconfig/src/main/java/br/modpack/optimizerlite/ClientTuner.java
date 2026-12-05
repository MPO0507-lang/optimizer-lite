package br.modpack.optimizerlite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/**
 * Ajustes so de cliente, SEM mixins e independentes do renderizador (OpenGL ou Vulkan).
 * So reduz valores que estejam ACIMA do limite escolhido; nunca aumenta nada.
 * Obs.: o jogo salva essas opcoes em options.txt como qualquer outra mudanca de video.
 */
public final class ClientTuner {
    private static volatile boolean obsRunning = false;
    private static boolean detectorStarted = false;
    private static int counter = 0;

    private ClientTuner() {}

    public static void tick() {
        Cfg.poll();
        if (++counter < 10) return;       // checa meio segundo sim, meio nao: 2x por segundo
        counter = 0;

        if (Cfg.obsAutoCap() && !detectorStarted) startDetector();

        Options o = Minecraft.getInstance().options;
        String p = Cfg.profile();
        boolean perf = "PERFORMANCE".equals(p);
        boolean bal = "BALANCED".equals(p);

        if (perf || bal) {
            double ent = perf ? 0.75 : 1.0;
            if (o.entityDistanceScaling().get() > ent) o.entityDistanceScaling().set(ent);
            int blend = perf ? 1 : 3;
            if (o.biomeBlendRadius().get() > blend) o.biomeBlendRadius().set(blend);
        }
        if (perf) {
            if (o.entityShadows().get()) o.entityShadows().set(false);
            if (o.renderDistance().get() > 12) o.renderDistance().set(12);
        }

        int cap = Cfg.fpsCapAlways();
        if (Cfg.obsAutoCap() && obsRunning) {
            int obs = Cfg.obsFpsCap();
            cap = cap > 0 ? Math.min(cap, obs) : obs;
        }
        if (cap > 0 && o.framerateLimit().get() > cap) o.framerateLimit().set(cap);
    }

    // ---- deteccao do OBS: so verifica se existe um processo com nome de OBS (nada e lido/guardado/enviado)
    private static void startDetector() {
        detectorStarted = true;
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    obsRunning = ProcessHandle.allProcesses()
                            .anyMatch(ph -> ph.info().command().map(ClientTuner::isObs).orElse(false));
                    Thread.sleep(15_000);
                } catch (InterruptedException e) {
                    return;
                } catch (Throwable e) {
                    obsRunning = false;
                    try { Thread.sleep(60_000); } catch (InterruptedException ie) { return; }
                }
            }
        }, "OptimizerLite-OBS-Detector");
        t.setDaemon(true);
        t.start();
    }

    private static boolean isObs(String command) {
        int i = Math.max(command.lastIndexOf('/'), command.lastIndexOf('\\'));
        String name = command.substring(i + 1).toLowerCase();
        if (name.endsWith(".exe")) name = name.substring(0, name.length() - 4);
        return name.equals("obs64") || name.equals("obs32") || name.equals("obs")
                || name.equals("obs-studio") || name.contains("streamlabs");
    }
}
