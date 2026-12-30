package com.moigferdsrte.kaleidoscopehodgepodge.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeBinderItem;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moigferdsrte.kaleidoscopehodgepodge.item.HodgepodgeRecipeItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RecipeBinderItem.class)
public abstract class RecipeBinderItemMixin {
    @ModifyReturnValue(method = "canAdd", at = @At("RETURN"))
    private static boolean hodgepodge$allowRecipe(boolean original, ItemStack recipe) {
        return original || HodgepodgeRecipeItem.canBind(recipe);
    }

    @WrapOperation(method = "useOn", at = @At(value = "INVOKE",
            target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/item/RecipeItem;useRecipeOn(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult hodgepodge$useSelectedRecipe(UseOnContext context, ItemStack recipe,
                                                          Operation<InteractionResult> original) {
        if (recipe.getItem() instanceof HodgepodgeRecipeItem) {
            return HodgepodgeRecipeItem.useRecipeOn(context, recipe);
        }
        return original.call(context, recipe);
    }
}
