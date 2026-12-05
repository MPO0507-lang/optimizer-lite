package br.modpack.optimizerlite;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** Cria o botao quadrado "OL" (20x20, estilo padrao do Minecraft) no menu inicial e na tela de pause. */
public final class ModButton {
    private ModButton() {}

    /** Retorna o botao para esta tela, ou null se a tela nao for o menu inicial/pause. */
    public static Button create(Screen screen) {
        if (!(screen instanceof TitleScreen) && !(screen instanceof PauseScreen)) return null;
        System.out.println("[OptimizerLite] botao OL criado para " + screen.getClass().getSimpleName());
        boolean pt = "pt".equals(Locale.getDefault().getLanguage());
        return Button.builder(Component.literal("OL").withStyle(ChatFormatting.GOLD),
                        btn -> Minecraft.getInstance().setScreen(new OptimizerLiteScreen(screen)))
                .bounds(6, 6, 20, 20)
                .tooltip(Tooltip.create(Component.literal(pt ? "Optimizer Lite - Configuracoes" : "Optimizer Lite - Settings")))
                .build();
    }
}
