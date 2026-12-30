package com.axiomstudio.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Botón hecho con tu imagen; crece un poco al pasar el ratón. */
public class ImageButton extends PressableWidget {
    private final Identifier texture;
    private final int texW, texH;
    private final Runnable action;

    public ImageButton(String name, int texW, int texH, int centerX, int centerY, int height, Runnable action) {
        super(centerX - height * texW / texH / 2, centerY - height / 2,
                height * texW / texH, height, Text.literal(name.toUpperCase()));
        this.texture = Identifier.of("axiommenu", "textures/gui/" + name + ".png");
        this.texW = texW;
        this.texH = texH;
        this.action = action;
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        float grow = isSelected() ? 1.18f : 1f;
        context.getMatrices().push();
        context.getMatrices().translate(getX() + width / 2f, getY() + height / 2f, 0);
        context.getMatrices().scale(grow, grow, 1);
        RenderSystem.enableBlend();
        context.drawTexture(texture, -width / 2, -height / 2, width, height, 0, 0, texW, texH, texW, texH);
        context.getMatrices().pop();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
