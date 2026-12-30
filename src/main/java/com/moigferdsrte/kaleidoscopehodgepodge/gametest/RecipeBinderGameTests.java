package com.moigferdsrte.kaleidoscopehodgepodge.gametest;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.KitchenShelfBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeBinderItem;
import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import com.moigferdsrte.kaleidoscopehodgepodge.blockentity.HodgepodgeFeastBlockEntity;
import com.moigferdsrte.kaleidoscopehodgepodge.core.CustomFeastData;
import com.moigferdsrte.kaleidoscopehodgepodge.core.FeastCodec;
import com.moigferdsrte.kaleidoscopehodgepodge.core.HodgepodgeRecipeData;
import com.moigferdsrte.kaleidoscopehodgepodge.core.PlacedIngredient;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHBlocks;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHDataComponents;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHItems;
import com.moigferdsrte.kaleidoscopehodgepodge.init.PackingIngredients;
import com.moigferdsrte.kaleidoscopehodgepodge.item.HodgepodgeRecipeItem;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.connection.ConnectionType;

import java.util.List;
import java.util.Optional;

@GameTestHolder("kaleidoscope_hodgepodge")
@PrefixGameTestTemplate(false)
public final class RecipeBinderGameTests {
    private static ItemStack recipe(Player player, String name) {
        var berry = new PlacedIngredient(PackingIngredients.RED_BERRY.getId(), 8, 2, 8, 2, 2, 2, 1);
        var feast = new CustomFeastData(CustomFeastData.ContainerKind.DISH, Direction.NORTH, List.of(berry));
        String code = FeastCodec.encode(KHItems.PORCELAIN_PLATE.getId().toString(), feast);
        ItemStack recipe = new ItemStack(KHItems.HODGEPODGE_RECIPE.get());
        recipe.set(KHDataComponents.HODGEPODGE_RECIPE.get(),
                new HodgepodgeRecipeData(code, player.getGameProfile(), Optional.of(Component.literal(name))));
        return recipe;
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public void binderStoresAndRestoresMixedRecipes(GameTestHelper helper) {
        Player player = GameTestPlayers.create(helper, GameType.SURVIVAL);
        ItemStack binder = new ItemStack(ModItems.RECIPE_BINDER.get());
        ItemStack normal = new ItemStack(ModItems.RECIPE_ITEM.get());
        RecipeItem.setRecipe(normal, RecipeItem.RecipeRecord.pot(Items.BREAD, Items.WHEAT));
        Slot slot = new Slot(player.getInventory(), 1, 0, 0);
        slot.set(normal);
        binder.getItem().overrideStackedOnOther(binder, slot, ClickAction.SECONDARY, player);
        helper.assertTrue(!slot.hasItem(), "Original recipe was not inserted");
        ItemStack recipe = recipe(player, "Berry plate");
        var data = HodgepodgeRecipeItem.get(recipe);
        slot.set(binder);
        binder.getItem().overrideOtherStackedOnMe(binder, recipe, slot, ClickAction.SECONDARY, player, SlotAccess.NULL);
        helper.assertTrue(recipe.isEmpty(), "Hodgepodge recipe was not inserted");
        RecipeBinderItem.setSelectedIndex(binder, 1);
        var registries = helper.getLevel().registryAccess();
        ItemStack restored = ItemStack.parse(registries, binder.save(registries)).orElseThrow();
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries, ConnectionType.NEOFORGE);
        try {
            ItemStack.STREAM_CODEC.encode(buffer, restored);
            restored = ItemStack.STREAM_CODEC.decode(buffer);
        } finally {
            buffer.release();
        }
        ItemStack selected = RecipeBinderItem.getSelectedRecipeStack(restored);
        helper.assertValueEqual(HodgepodgeRecipeItem.get(selected), data, "selected recipe after reload and sync");
        var preview = HodgepodgeRecipeItem.binderPreview(selected);
        helper.assertTrue(preview != null && !RecipeItem.hasRecipe(selected), "Missing or persisted binder preview");
        var output = preview.output();
        helper.assertTrue(output.is(KHItems.PORCELAIN_PLATE.get()), "Wrong binder preview container");
        helper.assertValueEqual(output.getHoverName().getString(), "Berry plate", "preview name");
        helper.assertValueEqual(output.get(KHDataComponents.CUSTOM_FEAST.get()).ingredients().getFirst().rotation(),
                1, "preview rotation");

        Slot target = new Slot(player.getInventory(), 2, 0, 0);
        restored.getItem().overrideStackedOnOther(restored, target, ClickAction.SECONDARY, player);
        helper.assertTrue(RecipeItem.getRecipe(target.getItem()).output().is(Items.BREAD), "Original recipe changed");
        helper.assertValueEqual(RecipeBinderItem.getSelectedIndex(restored), 1, "selection after removing earlier slot");
        target.set(ItemStack.EMPTY);
        restored.getItem().overrideStackedOnOther(restored, target, ClickAction.SECONDARY, player);
        helper.assertValueEqual(HodgepodgeRecipeItem.get(target.getItem()), data, "extracted recipe");
        helper.assertTrue(!RecipeBinderItem.hasRecipes(restored) && RecipeBinderItem.getSelectedIndex(restored) == -1,
                "Empty binder retained contents or selection");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public void binderStillUsesCookeryRecipesOnShelves(GameTestHelper helper) {
        Player player = GameTestPlayers.create(helper, GameType.SURVIVAL);
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.getLevel().setBlockAndUpdate(pos, ModBlocks.KITCHEN_SHELF.get().defaultBlockState());
        var shelf = (KitchenShelfBlockEntity) helper.getLevel().getBlockEntity(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        helper.assertTrue(shelf.interact(player, false), "Could not fill shelf");

        ItemStack binder = new ItemStack(ModItems.RECIPE_BINDER.get());
        ItemStack normal = new ItemStack(ModItems.RECIPE_ITEM.get());
        RecipeItem.setRecipe(normal, RecipeItem.RecipeRecord.pot(Items.BREAD, Items.WHEAT));
        var items = RecipeBinderItem.getRecipes(binder);
        items.setStackInSlot(0, recipe(player, "Berry plate"));
        items.setStackInSlot(1, normal);
        RecipeBinderItem.setRecipes(binder, items);
        player.setItemInHand(InteractionHand.MAIN_HAND, binder);
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        RecipeBinderItem.setSelectedIndex(binder, 0);
        helper.assertValueEqual(binder.getItem().useOn(context), InteractionResult.PASS, "custom recipe on shelf");
        RecipeBinderItem.setSelectedIndex(binder, 1);
        helper.assertTrue(binder.getItem().useOn(context).consumesAction() && shelf.getStoredStack().isEmpty(),
                "Switching back to a cookery recipe failed to dispense wheat");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public void binderUsesOnlyTheSelectedRecipe(GameTestHelper helper) {
        Player player = GameTestPlayers.create(helper, GameType.SURVIVAL);
        ItemStack binder = new ItemStack(ModItems.RECIPE_BINDER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, binder);
        var items = RecipeBinderItem.getRecipes(binder);
        items.setStackInSlot(0, recipe(player, "First"));
        items.setStackInSlot(4, recipe(player, "Second"));
        RecipeBinderItem.setRecipes(binder, items);
        RecipeBinderItem.setSelectedIndex(binder, 4);
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        helper.assertValueEqual(binder.getItem().useOn(context), InteractionResult.PASS, "use on unrelated block");
        helper.assertTrue(helper.getLevel().isEmptyBlock(pos.above()), "Binder placed a recipe block");
        helper.getLevel().setBlockAndUpdate(pos, KHBlocks.WOODEN_PLATE.get().defaultBlockState());
        helper.assertValueEqual(binder.getItem().useOn(context), InteractionResult.FAIL, "wrong container");
        helper.getLevel().setBlockAndUpdate(pos, KHBlocks.PORCELAIN_PLATE.get().defaultBlockState());
        var feast = (HodgepodgeFeastBlockEntity) helper.getLevel().getBlockEntity(pos);
        helper.assertTrue(binder.getItem().useOn(context).consumesAction(), "Binder failed to lock plate");
        helper.assertValueEqual(feast.lockedRecipe(), HodgepodgeRecipeItem.get(items.getStackInSlot(4)), "locked recipe");
        RecipeBinderItem.setSelectedIndex(binder, 0);
        helper.assertValueEqual(binder.getItem().useOn(context), InteractionResult.FAIL, "unlock with different recipe");
        RecipeBinderItem.setSelectedIndex(binder, 4);
        helper.assertTrue(binder.getItem().useOn(context).consumesAction() && !feast.isRecipeLocked(), "Unlock failed");
        helper.assertTrue(binder.getItem().useOn(context).consumesAction(), "Relock failed");
        helper.assertTrue(feast.add(PackingIngredients.RED_BERRY, 8, 8).success(), "Guided placement failed");
        helper.assertValueEqual(feast.dishName().orElseThrow().getString(), "Second", "completed dish name");
        helper.assertTrue(!feast.isRecipeLocked() && binder.getCount() == 1, "Recipe did not finish cleanly");
        helper.assertValueEqual(binder.getItem().useOn(context), InteractionResult.FAIL, "lock nonempty plate");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public void binderRejectsMissingAndInvalidRecipes(GameTestHelper helper) {
        ItemStack recipe = new ItemStack(KHItems.HODGEPODGE_RECIPE.get());
        helper.assertTrue(!RecipeBinderItem.canAdd(recipe), "Blank recipe accepted");
        var owner = GameTestPlayers.create(helper, GameType.SURVIVAL).getUUID();
        for (String code : List.of("broken", "KHP:1|kaleidoscope_hodgepodge:porcelain_plate|d|n|0")) {
            recipe.set(KHDataComponents.HODGEPODGE_RECIPE.get(), new HodgepodgeRecipeData(code, owner));
            helper.assertTrue(!RecipeBinderItem.canAdd(recipe), "Invalid recipe accepted");
            helper.assertTrue(HodgepodgeRecipeItem.binderPreview(recipe) == null, "Invalid recipe has preview");
        }
        helper.succeed();
    }
}
