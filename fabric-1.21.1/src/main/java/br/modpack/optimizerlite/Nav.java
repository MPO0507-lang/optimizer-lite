package br.modpack.optimizerlite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Abre uma tela. No 1.21.1 e Minecraft#setScreen. */
final class Nav {
    private Nav() {}
    static void open(Screen s) { Minecraft.getInstance().setScreen(s); }
}
