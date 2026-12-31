package com.moigferdsrte.kaleidoscopehodgepodge.mixin.client;

import com.github.ysbbbbbb.kaleidoscopecookery.client.event.gui.overlay.RecipeBinderOverlay;
import com.github.ysbbbbbb.kaleidoscopecookery.client.tooltip.ClientRecipeBinderTooltip;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moigferdsrte.kaleidoscopehodgepodge.item.HodgepodgeRecipeItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@SuppressWarnings("all")
@Mixin({RecipeBinderOverlay.class, ClientRecipeBinderTooltip.class})
public abstract class RecipeBinderPreviewMixin {
    @WrapOperation(
            method = {"collectEntries", "<init>"},
            at = @At(value = "INVOKE",
                    target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/item/RecipeItem;"
                            + "getRecipe(Lnet/minecraft/world/item/ItemStack;)"
                            + "Lcom/github/ysbbbbbb/kaleidoscopecookery/item/RecipeItem$RecipeRecord;")
    )
    private static RecipeItem.@Nullable RecipeRecord kaleidoscopeHodgepodge$previewRecipe(
            ItemStack stack, Operation<RecipeItem.RecipeRecord> original) {
        return stack.getItem() instanceof HodgepodgeRecipeItem
                ? HodgepodgeRecipeItem.binderPreview(stack)
                : original.call(stack);
    }
}
