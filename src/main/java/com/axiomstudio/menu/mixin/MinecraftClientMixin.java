package com.axiomstudio.menu.mixin;

import com.axiomstudio.menu.AxiomMenuScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Cambia el menú principal de Minecraft por el de Axiom. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow public ClientWorld world;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen axiommenu$replaceTitle(Screen screen) {
        if (screen instanceof TitleScreen
                || screen instanceof MultiplayerScreen
                || screen instanceof SelectWorldScreen
                || (screen == null && this.world == null)) {
            return new AxiomMenuScreen();
        }
        return screen;
    }
}
