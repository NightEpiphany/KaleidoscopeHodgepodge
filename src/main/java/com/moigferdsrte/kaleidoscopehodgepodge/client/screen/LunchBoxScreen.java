package com.moigferdsrte.kaleidoscopehodgepodge.client.screen;

import com.moigferdsrte.kaleidoscopehodgepodge.KaleidoscopeHodgepodge;
import com.moigferdsrte.kaleidoscopehodgepodge.core.PackingBagMode;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.LunchBoxMenu;
import com.moigferdsrte.kaleidoscopehodgepodge.network.SelectLunchBoxIngredientPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class LunchBoxScreen extends AbstractContainerScreen<LunchBoxMenu> {
    private static final Identifier TEXTURE = KaleidoscopeHodgepodge.id(
            "textures/gui/container/lunch_box.png");
    private Button modeButton;

    public LunchBoxScreen(LunchBoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) - 5;
        modeButton = addRenderableWidget(Button.builder(Component.literal(menu.mode() == PackingBagMode.PLACEMENT ? "P" : "S"), _ -> {
            if (minecraft.gameMode != null) {
                menu.setClientMode(menu.mode().next());
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            }
        }).bounds(leftPos + 133, topPos + 61, 18, 18).build());
        updateModeButton();
    }

    @Override
    protected void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum,
                               @NonNull ContainerInput containerInput) {
        Slot slot = slotWidget == null ? null : slotWidget.slot();
        if (slot != null && slot.index < LunchBoxMenu.BOX_SLOT_COUNT
                && menu.getCarried().isEmpty() && containerInput != ContainerInput.QUICK_CRAFT) {
            int selected = menu.hasProjectedItem(slot.index) ? slot.index : -1;
            menu.setClientSelectedSlot(selected);
            if (minecraft.player != null && minecraft.getConnection() != null
                    && ClientPlayNetworking.canSend(SelectLunchBoxIngredientPayload.TYPE)) {
                ClientPlayNetworking.send(new SelectLunchBoxIngredientPayload(
                        menu.containerId, selected, menu.hand()));
            }
            return;
        }
        super.slotClicked(slotWidget, slotId, buttonNum, containerInput);
    }

    @Override
    public void extractBackground(final @NonNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos,
                0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    @Override
    public void extractContents(@NonNull GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        int selected = menu.selectedSlot();
        if (selected >= 0) {
            Slot slot = menu.getSlot(selected);
            graphics.outline(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18, 0xFFFFFFFF);
        }
        graphics.item(menu.previewStack(), leftPos + 134, topPos + 35);
        updateModeButton();
    }

    private void updateModeButton() {
        if (modeButton != null) {
            PackingBagMode mode = menu.mode();
            modeButton.setMessage(Component.literal(menu.mode() == PackingBagMode.PLACEMENT ? "P" : "S"));
            modeButton.setTooltip(Tooltip.create(
                    Component.translatable("tooltip.kaleidoscope_hodgepodge.bag_mode",
                            Component.translatable(mode.translationKey()))));
        }
    }
}
