package com.glisco.conjuring.client.ui;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.util.ConjurerScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ConjurerScreen extends AbstractContainerScreen<ConjurerScreenHandler> {

    private static final Identifier TEXTURE = Conjuring.id("textures/gui/conjurer.png");

    public ConjurerScreen(ConjurerScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 176, 192);
        this.inventoryLabelY = 10000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }
}
