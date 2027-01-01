package com.glisco.conjuring.client.ui;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.util.SoulfireForgeScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class SoulfireForgeScreen extends AbstractContainerScreen<SoulfireForgeScreenHandler> {

    private static final Identifier TEXTURE = Conjuring.id("textures/gui/soulfire_forge.png");

    public SoulfireForgeScreen(SoulfireForgeScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        int progress = this.menu.getProgress();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + 90, this.topPos + 57 - progress, 176.0F, 32.0F - progress, 32, 32, 256, 256);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.titleLabelY = 5;
    }

    public int getRootX() {
        return this.leftPos;
    }

    public int getRootY() {
        return this.topPos;
    }
}
