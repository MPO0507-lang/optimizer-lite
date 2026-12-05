package br.modpack.optimizerlite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Abre uma tela. No 26.2+ a tela e aberta por Minecraft#gui (Gui#setScreen). */
final class Nav {
    private Nav() {}
    static void open(Screen s) { Minecraft.getInstance().gui.setScreen(s); }
}
