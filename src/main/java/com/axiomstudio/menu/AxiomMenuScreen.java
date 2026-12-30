package com.axiomstudio.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class AxiomMenuScreen extends Screen {
    private final MenuVideo video = new MenuVideo();

    public AxiomMenuScreen() {
        super(Text.literal("Axiomsafio 4"));
    }

    /** Alto de referencia, para que todo quepa en cualquier proporción. */
    private int unit() {
        return Math.min(height, width * 9 / 16);
    }

    private int columnX() {
        return Math.round(width * 0.262f);
    }

    private int y(float fraction) {
        return Math.round((height - unit()) / 2f + unit() * fraction);
    }

    @Override
    protected void init() {
        video.start();
        int h = Math.max(8, Math.round(unit() * 0.032f));
        addDrawableChild(new ImageButton("jugar", 537, 96, columnX(), y(0.555f), h, this::play));
        addDrawableChild(new ImageButton("opciones", 770, 96, columnX(), y(0.660f), h,
                () -> client.setScreen(new OptionsScreen(this, client.options))));
        addDrawableChild(new ImageButton("salir", 449, 96, columnX(), y(0.765f), h, () -> client.scheduleStop()));
    }

    private static final String SERVER = "axiomstufio.mcsh.gg";

    private void play() {
        ServerInfo info = new ServerInfo("Axiomsafio 4", SERVER, ServerInfo.ServerType.OTHER);
        ConnectScreen.connect(this, client, ServerAddress.parse(SERVER), info, false, null);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        video.render(context, width, height);
        RenderSystem.enableBlend();
        logo(context, "studio", 800, 109, 0.052f, y(0.068f));
        logo(context, "axiomsafio", 900, 376, 0.330f, y(0.140f));
    }

    private void logo(DrawContext context, String name, int texW, int texH, float size, int top) {
        int h = Math.round(unit() * size);
        int w = h * texW / texH;
        context.drawTexture(Identifier.of("axiommenu", "textures/gui/" + name + ".png"),
                columnX() - w / 2, top, w, h, 0, 0, texW, texH, texW, texH);
    }

    @Override
    public void removed() {
        video.stop();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
