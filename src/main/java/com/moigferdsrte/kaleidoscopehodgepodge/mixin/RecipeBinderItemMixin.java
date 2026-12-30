package com.moigferdsrte.kaleidoscopehodgepodge.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeBinderItem;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.moigferdsrte.kaleidoscopehodgepodge.item.HodgepodgeRecipeItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBinderItem.class)
public abstract class RecipeBinderItemMixin {
    @ModifyReturnValue(method = "canAdd", at = @At("RETURN"))
    private static boolean hodgepodge$allowRecipe(boolean original, ItemStack recipe) {
        return original || HodgepodgeRecipeItem.canBind(recipe);
    }

    @Inject(method = "useOn", at = @At(value = "INVOKE",
            target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/item/RecipeItem;getRecipe"
                    + "(Lnet/minecraft/world/item/ItemStack;)"
                    + "Lcom/github/ysbbbbbb/kaleidoscopecookery/item/RecipeItem$RecipeRecord;"),
            cancellable = true)
    private void hodgepodge$useSelectedRecipe(
            UseOnContext context, CallbackInfoReturnable<InteractionResult> cir, @Local ItemStack recipe) {
        if (recipe.getItem() instanceof HodgepodgeRecipeItem) {
            cir.setReturnValue(HodgepodgeRecipeItem.useRecipeOn(context, recipe));
        }
    }
}
