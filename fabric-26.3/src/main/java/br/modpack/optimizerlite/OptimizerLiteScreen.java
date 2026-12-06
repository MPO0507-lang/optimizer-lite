package br.modpack.optimizerlite;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Tela de configuracao do Optimizer Lite. Usa so widgets padrao do Minecraft (visual nativo).
 * Todos os textos vem de assets/optimizerlite/lang/*.json: o idioma segue o idioma escolhido no jogo
 * (sem traducao, o Minecraft usa o ingles).
 */
public class OptimizerLiteScreen extends Screen {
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

    private static MutableComponent tr(String key, Object... args) {
        return Component.translatable("optimizerlite." + key, args);
    }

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

        label(cx, y, Component.literal("Optimizer Lite").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        y += 18;

        // ---------------- Servidor / Mundo
        label(cx, y, tr("screen.section.server").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        y += 12;
        option(left, y, colW, tr("opt.merge.name"), tr("opt.merge.tip"),
                () -> onOff(Cfg.itemMerge()),
                () -> Cfg.setItemMerge(!Cfg.itemMerge()));
        option(right, y, colW, tr("opt.radius.name"), tr("opt.radius.tip"),
                () -> tr("unit.blocks", trim(Cfg.itemMergeRadius())).withStyle(ChatFormatting.YELLOW),
                () -> Cfg.setItemMergeRadius(nextDouble(RADII, Cfg.itemMergeRadius())));
        y += 22;
        option(left, y, colW, tr("opt.monsters.name"), tr("opt.monsters.tip"),
                () -> capValue(Cfg.monsterCap()),
                () -> Cfg.setMonsterCap(nextInt(MONSTER_CAPS, Cfg.monsterCap())));
        option(right, y, colW, tr("opt.animals.name"), tr("opt.animals.tip"),
                () -> capValue(Cfg.creatureCap()),
                () -> Cfg.setCreatureCap(nextInt(ANIMAL_CAPS, Cfg.creatureCap())));
        y += 22 + 6;

        // ---------------- Cliente
        label(cx, y, tr("screen.section.client").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        y += 12;
        option(left, y, colW, tr("opt.profile.name"), tr("opt.profile.tip"),
                () -> profileValue(Cfg.profile()),
                () -> Cfg.setProfile(nextProfile(Cfg.profile())));
        option(right, y, colW, tr("opt.obs.name"), tr("opt.obs.tip"),
                () -> onOff(Cfg.obsAutoCap()),
                () -> Cfg.setObsAutoCap(!Cfg.obsAutoCap()));
        y += 22;
        option(left, y, colW, tr("opt.obsfps.name"), tr("opt.obsfps.tip"),
                () -> value(Cfg.obsFpsCap() + " FPS"),
                () -> Cfg.setObsFpsCap(nextInt(OBS_FPS, Cfg.obsFpsCap())));
        option(right, y, colW, tr("opt.fixedfps.name"), tr("opt.fixedfps.tip"),
                () -> Cfg.fpsCapAlways() <= 0 ? offText() : value(Cfg.fpsCapAlways() + " FPS"),
                () -> Cfg.setFpsCapAlways(nextInt(FIXED_FPS, Cfg.fpsCapAlways())));
        y += 22 + 6;

        // ---------------- notas
        label(cx, y, tr("note.server").withStyle(ChatFormatting.GRAY));
        y += 11;
        label(cx, y, tr("note.dedicated").withStyle(ChatFormatting.GRAY));
        y += 13;

        // ---------------- rodape
        this.addRenderableWidget(Button.builder(tr("button.reset"), btn -> {
            Cfg.resetDefaults();
            Cfg.save();
            this.refreshers.forEach(Runnable::run);
        }).bounds(left, y, colW, 20).build());
        this.addRenderableWidget(Button.builder(tr("button.done"), btn -> this.onClose())
                .bounds(right, y, colW, 20).build());
    }

    @Override
    public void onClose() {
        Cfg.save();
        Nav.open(this.parent);
    }

    // ------------------------------------------------------------ helpers
    /** Texto centralizado: no 26.x o StringWidget perdeu o metodo de alinhamento, entao medimos a largura. */
    private void label(int cx, int y, Component c) {
        int w = this.font.width(c);
        this.addRenderableWidget(new StringWidget(cx - w / 2, y, w, 10, c, this.font));
    }

    private void option(int x, int y, int w, Component name, Component tip, Supplier<Component> value, Runnable onClick) {
        Button b = Button.builder(label(name, value.get()), btn -> {
            onClick.run();
            Cfg.save();
            btn.setMessage(label(name, value.get()));
        }).bounds(x, y, w, 20).tooltip(Tooltip.create(tip)).build();
        this.addRenderableWidget(b);
        this.refreshers.add(() -> b.setMessage(label(name, value.get())));
    }

    private static Component label(Component name, Component value) {
        return Component.literal("").append(name).append(Component.literal(": ")).append(value);
    }

    private static Component value(String s) { return Component.literal(s).withStyle(ChatFormatting.YELLOW); }

    private static Component offText() { return tr("value.off").withStyle(ChatFormatting.RED); }

    private static Component onOff(boolean v) {
        return v ? tr("value.on").withStyle(ChatFormatting.GREEN) : offText();
    }

    private static Component capValue(int v) { return v <= 0 ? offText() : value(Integer.toString(v)); }

    private static Component profileValue(String p) {
        if ("PERFORMANCE".equals(p)) return tr("profile.performance").withStyle(ChatFormatting.GOLD);
        if ("BALANCED".equals(p)) return tr("profile.balanced").withStyle(ChatFormatting.GREEN);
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
