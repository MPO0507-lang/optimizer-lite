package br.modpack.optimizerlite;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Tela de configuracao do Optimizer Lite. Usa so widgets padrao do Minecraft (visual nativo). */
public class OptimizerLiteScreen extends Screen {
    private static final boolean PT = "pt".equals(Locale.getDefault().getLanguage());
    private static final int[] MONSTER_CAPS = {0, 12, 18, 24, 32, 48};
    private static final int[] ANIMAL_CAPS = {0, 10, 15, 20, 30, 40};
    private static final double[] RADII = {1.0, 1.5, 2.0, 3.0};
    private static final int[] OBS_FPS = {60, 90, 120, 144, 165};
    private static final int[] FIXED_FPS = {0, 60, 90, 120, 144, 240};

    private final Screen parent;
    private final List<Runnable> refreshers = new ArrayList<>();

    public OptimizerLiteScreen(Screen parent) {
        super(Component.literal("Optimizer Lite"));
        this.parent = parent;
    }

    private static String t(String pt, String en) { return PT ? pt : en; }

    @Override
    protected void init() {
        this.refreshers.clear();
        int cx = this.width / 2;
        int colW = Math.min(150, (this.width - 20) / 2 - 3);
        int gap = 6;
        int left = cx - colW - gap / 2;
        int right = cx + gap / 2;
        int totalH = 18 + 12 + 44 + 6 + 12 + 44 + 6 + 24 + 6 + 20;
        int y = Math.max(4, (this.height - totalH) / 2);

        this.addRenderableWidget(new StringWidget(cx - 100, y, 200, 12,
                Component.literal("Optimizer Lite").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), this.font).alignCenter());
        y += 18;

        // ---------------- Servidor / Mundo
        header(cx, y, t("Servidor / Mundo", "Server / World"), ChatFormatting.AQUA);
        y += 12;
        option(left, y, colW, t("Juntar itens", "Merge items"),
                t("Junta itens soltos identicos e proximos em uma entidade so. Nunca apaga itens.",
                  "Combines nearby identical dropped items into one entity. Never deletes items."),
                () -> onOff(Cfg.itemMerge()),
                () -> Cfg.setItemMerge(!Cfg.itemMerge()));
        option(right, y, colW, t("Raio de juncao", "Merge radius"),
                t("Distancia maxima para juntar itens. O jogo normal usa 0,5 bloco.",
                  "Maximum distance to merge items. Vanilla uses 0.5 blocks."),
                () -> value(trim(Cfg.itemMergeRadius()) + t(" blocos", " blocks")),
                () -> Cfg.setItemMergeRadius(nextDouble(RADII, Cfg.itemMergeRadius())));
        y += 22;
        option(left, y, colW, t("Limite de monstros", "Monster cap"),
                t("Se ja houver esse numero de monstros na area, novos spawns NATURAIS ali sao ignorados. Nao afeta spawners.",
                  "If this many monsters are already in the area, new NATURAL spawns there are skipped. Spawners are not affected."),
                () -> capValue(Cfg.monsterCap()),
                () -> Cfg.setMonsterCap(nextInt(MONSTER_CAPS, Cfg.monsterCap())));
        option(right, y, colW, t("Limite de animais", "Animal cap"),
                t("Mesma ideia para animais passivos (vacas, ovelhas...).",
                  "Same idea for passive animals (cows, sheep...)."),
                () -> capValue(Cfg.creatureCap()),
                () -> Cfg.setCreatureCap(nextInt(ANIMAL_CAPS, Cfg.creatureCap())));
        y += 22 + 6;

        // ---------------- Cliente
        header(cx, y, t("Cliente / Video", "Client / Video"), ChatFormatting.GREEN);
        y += 12;
        option(left, y, colW, t("Perfil de video", "Video profile"),
                t("Desligado: nao mexe. Equilibrado: so reduz opcoes altas demais. Desempenho: tambem desliga sombras e limita a distancia de renderizacao a 12.",
                  "Off: no changes. Balanced: only lowers settings that are too high. Performance: also disables shadows and caps render distance at 12."),
                () -> profileValue(Cfg.profile()),
                () -> Cfg.setProfile(nextProfile(Cfg.profile())));
        option(right, y, colW, t("FPS com OBS", "FPS while OBS"),
                t("Quando o OBS estiver aberto, limita o FPS para deixar folga de GPU para a gravacao.",
                  "While OBS is running, caps FPS to leave GPU headroom for recording."),
                () -> onOff(Cfg.obsAutoCap()),
                () -> Cfg.setObsAutoCap(!Cfg.obsAutoCap()));
        y += 22;
        option(left, y, colW, t("Limite com OBS", "OBS FPS cap"),
                t("FPS maximo enquanto o OBS estiver aberto.", "Maximum FPS while OBS is running."),
                () -> value(Cfg.obsFpsCap() + " FPS"),
                () -> Cfg.setObsFpsCap(nextInt(OBS_FPS, Cfg.obsFpsCap())));
        option(right, y, colW, t("Limite fixo", "Fixed FPS cap"),
                t("FPS maximo SEMPRE aplicado (0 = desligado).", "Maximum FPS ALWAYS applied (off = disabled)."),
                () -> Cfg.fpsCapAlways() <= 0 ? offText() : value(Cfg.fpsCapAlways() + " FPS"),
                () -> Cfg.setFpsCapAlways(nextInt(FIXED_FPS, Cfg.fpsCapAlways())));
        y += 22 + 6;

        // ---------------- notas
        this.addRenderableWidget(new StringWidget(cx - 150, y, 300, 10,
                Component.literal(t("Opcoes de servidor valem para o mundo local (singleplayer/LAN).",
                        "Server options apply to your local world (singleplayer/LAN).")).withStyle(ChatFormatting.GRAY), this.font).alignCenter());
        y += 11;
        this.addRenderableWidget(new StringWidget(cx - 150, y, 300, 10,
                Component.literal(t("Em servidor dedicado, edite config/optimizerlite.json no servidor.",
                        "On a dedicated server, edit config/optimizerlite.json on the server.")).withStyle(ChatFormatting.GRAY), this.font).alignCenter());
        y += 13;

        // ---------------- rodape
        this.addRenderableWidget(Button.builder(Component.literal(t("Restaurar padroes", "Reset defaults")), btn -> {
            Cfg.resetDefaults();
            Cfg.save();
            this.refreshers.forEach(Runnable::run);
        }).bounds(left, y, colW, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(t("Concluido", "Done")), btn -> this.onClose())
                .bounds(right, y, colW, 20).build());
    }

    @Override
    public void onClose() {
        Cfg.save();
        this.minecraft.setScreen(this.parent);
    }

    // ------------------------------------------------------------ helpers
    private void header(int cx, int y, String text, ChatFormatting color) {
        this.addRenderableWidget(new StringWidget(cx - 100, y, 200, 10,
                Component.literal(text).withStyle(color, ChatFormatting.BOLD), this.font).alignCenter());
    }

    private void option(int x, int y, int w, String name, String tip, Supplier<Component> value, Runnable onClick) {
        Button b = Button.builder(label(name, value.get()), btn -> {
            onClick.run();
            Cfg.save();
            btn.setMessage(label(name, value.get()));
        }).bounds(x, y, w, 20).tooltip(Tooltip.create(Component.literal(tip))).build();
        this.addRenderableWidget(b);
        this.refreshers.add(() -> b.setMessage(label(name, value.get())));
    }

    private static Component label(String name, Component value) {
        return Component.literal(name + ": ").append(value);
    }

    private static Component value(String s) { return Component.literal(s).withStyle(ChatFormatting.YELLOW); }

    private static Component offText() { return Component.literal(t("Desligado", "Off")).withStyle(ChatFormatting.RED); }

    private static Component onOff(boolean v) {
        return v ? Component.literal(t("Ligado", "On")).withStyle(ChatFormatting.GREEN) : offText();
    }

    private static Component capValue(int v) { return v <= 0 ? offText() : value(Integer.toString(v)); }

    private static Component profileValue(String p) {
        if ("PERFORMANCE".equals(p)) return Component.literal(t("Desempenho", "Performance")).withStyle(ChatFormatting.GOLD);
        if ("BALANCED".equals(p)) return Component.literal(t("Equilibrado", "Balanced")).withStyle(ChatFormatting.GREEN);
        return offText();
    }

    private static String trim(double d) {
        return d == Math.rint(d) ? Integer.toString((int) d) : Double.toString(d);
    }

    private static int nextInt(int[] vals, int cur) {
        for (int i = 0; i < vals.length; i++) if (vals[i] == cur) return vals[(i + 1) % vals.length];
        return vals[0];
    }

    private static double nextDouble(double[] vals, double cur) {
        for (int i = 0; i < vals.length; i++) if (Math.abs(vals[i] - cur) < 1e-6) return vals[(i + 1) % vals.length];
        return vals[0];
    }

    private static String nextProfile(String cur) {
        if ("OFF".equals(cur)) return "BALANCED";
        if ("BALANCED".equals(cur)) return "PERFORMANCE";
        return "OFF";
    }
}
