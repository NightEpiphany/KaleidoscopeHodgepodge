package com.moigferdsrte.kaleidoscopehodgepodge;

import com.moigferdsrte.kaleidoscopehodgepodge.client.model.IngredientDisplayItemModel;
import com.moigferdsrte.kaleidoscopehodgepodge.client.model.HasIngredientModelProperty;
import com.moigferdsrte.kaleidoscopehodgepodge.client.model.LunchboxItemModel;
import com.moigferdsrte.kaleidoscopehodgepodge.client.model.WrappingBagItemModel;
import com.moigferdsrte.kaleidoscopehodgepodge.client.interaction.PackingBagRotationClientHandler;
import com.moigferdsrte.kaleidoscopehodgepodge.client.render.CustomFeastSpecialRenderer;
import com.moigferdsrte.kaleidoscopehodgepodge.client.render.FeastPlacementOutline;
import com.moigferdsrte.kaleidoscopehodgepodge.client.render.HodgepodgeFeastBlockEntityRenderer;
import com.moigferdsrte.kaleidoscopehodgepodge.client.render.HodgepodgeRecipeBlockEntityRenderer;
import com.moigferdsrte.kaleidoscopehodgepodge.client.render.TeaTrayBlockEntityRenderer;
import com.moigferdsrte.kaleidoscopehodgepodge.client.screen.LunchBoxScreen;
import com.moigferdsrte.kaleidoscopehodgepodge.client.tooltip.ClientIngredientTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.client.tooltip.ClientLunchBoxTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.client.tooltip.ClientFeastIngredientsTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.client.tooltip.ClientHodgepodgeRecipeTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHBlockEntities;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHMenus;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.LunchBoxMenu;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.tooltip.IngredientTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.tooltip.LunchBoxTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.tooltip.FeastIngredientsTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.tooltip.HodgepodgeRecipeTooltip;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;

@Environment(EnvType.CLIENT)
public final class KaleidoscopeHodgepodgeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, KaleidoscopeHodgepodge.id("ingredient_display"),
                IngredientDisplayItemModel.Unbaked.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
                KaleidoscopeHodgepodge.id("has_ingredient_model"), HasIngredientModelProperty.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, KaleidoscopeHodgepodge.id("wrapping_bag_gui"),
                WrappingBagItemModel.Unbaked.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, KaleidoscopeHodgepodge.id("lunchbox"),
                LunchboxItemModel.Unbaked.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                KaleidoscopeHodgepodge.id("custom_feast"), CustomFeastSpecialRenderer.Unbaked.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                KaleidoscopeHodgepodge.id("custom_feast_asymmetry"), CustomFeastSpecialRenderer.Unbaked.MAP_CODEC_ASYMMETRY);
        registerRenderer(KHBlockEntities.FEAST, HodgepodgeFeastBlockEntityRenderer::new);
        registerRenderer(KHBlockEntities.RECIPE, HodgepodgeRecipeBlockEntityRenderer::new);
        registerRenderer(KHBlockEntities.TEA_TRAY, TeaTrayBlockEntityRenderer::new);
        TeaTrayBlockEntityRenderer.registerOptionalCupModels();
        MenuScreens.ScreenConstructor<LunchBoxMenu, LunchBoxScreen> lunchBoxScreen = LunchBoxScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                Objects.requireNonNull(BuiltInRegistries.MENU.getKey(KHMenus.LUNCH_BOX)), lunchBoxScreen);
        FeastPlacementOutline.register();
        PackingBagRotationClientHandler.register();
        ClientTooltipComponentCallback.EVENT.register(component -> switch (component) {
            case IngredientTooltip tooltip -> new ClientIngredientTooltip(tooltip);
            case LunchBoxTooltip tooltip -> new ClientLunchBoxTooltip(tooltip);
            case FeastIngredientsTooltip tooltip -> new ClientFeastIngredientsTooltip(tooltip);
            case HodgepodgeRecipeTooltip tooltip -> new ClientHodgepodgeRecipeTooltip(tooltip);
            default -> null;
        });
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(
            BlockEntityType<T> type, BlockEntityRendererProvider<T, S> provider) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }
}
