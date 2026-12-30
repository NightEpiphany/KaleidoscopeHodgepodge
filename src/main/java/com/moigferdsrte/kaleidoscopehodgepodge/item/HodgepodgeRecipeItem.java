package com.moigferdsrte.kaleidoscopehodgepodge.item;

import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.moigferdsrte.kaleidoscopehodgepodge.blockentity.HodgepodgeFeastBlockEntity;
import com.moigferdsrte.kaleidoscopehodgepodge.core.CustomFeastData;
import com.moigferdsrte.kaleidoscopehodgepodge.core.DishName;
import com.moigferdsrte.kaleidoscopehodgepodge.core.FeastCodec;
import com.moigferdsrte.kaleidoscopehodgepodge.core.HodgepodgeRecipeData;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHDataComponents;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHItems;
import com.moigferdsrte.kaleidoscopehodgepodge.inventory.tooltip.HodgepodgeRecipeTooltip;
import com.moigferdsrte.kaleidoscopehodgepodge.util.CrashDiagnostics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public final class HodgepodgeRecipeItem extends BlockItem {
    // 菜谱夹每帧检查选中项。只缓存解码结果，菜名和物品栈按每张菜谱单独生成。
    private static final LoadingCache<String, Optional<RecordedDish>> DISHES = CacheBuilder.newBuilder()
            .maximumSize(64).build(CacheLoader.from(HodgepodgeRecipeItem::decodeDish));

    public HodgepodgeRecipeItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static HodgepodgeRecipeData get(ItemStack stack) { return stack.get(KHDataComponents.HODGEPODGE_RECIPE.get()); }

    public static boolean has(ItemStack stack) { return stack.has(KHDataComponents.HODGEPODGE_RECIPE.get()); }

    private record RecordedDish(CustomFeastBlockItem container, CustomFeastData feast) {
        ItemStack createStack(HodgepodgeRecipeData data) {
            ItemStack preview = new ItemStack(container);
            preview.set(KHDataComponents.CUSTOM_FEAST.get(), feast);
            DishName.set(preview, data.dishName());
            return preview;
        }
    }

    private static Optional<RecordedDish> decodeDish(String code) {
        try {
            FeastCodec.Decoded decoded = FeastCodec.decode(code);
            Item container = BuiltInRegistries.ITEM.get(ResourceLocation.parse(decoded.containerPath()));
            if (!(container instanceof CustomFeastBlockItem item) || decoded.feast().ingredients().isEmpty()
                    || item.isSoup != (decoded.feast().kind() == CustomFeastData.ContainerKind.SOUP)) {
                return Optional.empty();
            }
            return Optional.of(new RecordedDish(item, decoded.feast()));
        } catch (FeastCodec.FormatException | RuntimeException e) {
            CrashDiagnostics.record(e.getMessage());
            return Optional.empty();
        }
    }

    public static boolean canBind(ItemStack stack) {
        if (!(stack.getItem() instanceof HodgepodgeRecipeItem)) return false;
        HodgepodgeRecipeData data = get(stack);
        return data != null && DISHES.getUnchecked(data.feastCode()).isPresent();
    }

    // 仅供菜谱夹的提示框和翻页界面读取成品，不向原菜谱写入烹饪配方组件。
    public static @Nullable RecipeItem.RecipeRecord binderPreview(ItemStack stack) {
        HodgepodgeRecipeData data = get(stack);
        if (data == null) return null;
        return DISHES.getUnchecked(data.feastCode()).map(dish -> new RecipeItem.RecipeRecord(
                List.of(), dish.createStack(data), KHItems.HODGEPODGE_RECIPE.getId(), false)).orElse(null);
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(@NotNull ItemStack stack) {
        HodgepodgeRecipeData data = get(stack);
        if (data == null) return Optional.empty();
        return DISHES.getUnchecked(data.feastCode()).map(dish -> new HodgepodgeRecipeTooltip(
                dish.createStack(data), dish.feast().ingredients(), data.owner(), data.ownerProfile(), data.dishName()));
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        HodgepodgeRecipeData data = get(stack);
        if (data == null) return super.getName(stack);
        var name = Component.translatable("item.kaleidoscope_hodgepodge.hodgepodge_recipe.recorded");
        data.dishName().ifPresent(dish -> name.append(" · ").append(dish));
        return name;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        InteractionResult result = useRecipeOn(context, context.getItemInHand());
        return result == InteractionResult.PASS ? super.useOn(context) : result;
    }

    // 菜谱夹只借用菜谱的锁定操作，不能走 BlockItem 的放置逻辑。
    public static InteractionResult useRecipeOn(UseOnContext context, ItemStack recipe) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof HodgepodgeFeastBlockEntity feast))
            return InteractionResult.PASS;
        HodgepodgeRecipeData data = get(recipe);
        if (data == null) return InteractionResult.PASS;
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        if (feast.isRecipeLocked()) {
            if (feast.lockedRecipe().equals(data)) {
                feast.clearLockedRecipe();
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }
        RecordedDish dish = DISHES.getUnchecked(data.feastCode()).orElse(null);
        if (dish == null) return InteractionResult.FAIL;
        if (feast.getBlockState().getBlock().asItem() != dish.container()) {
            fail(context, "tooltip.kaleidoscope_hodgepodge.recipe_container_mismatch");
            return InteractionResult.FAIL;
        }
        if (dish.feast().kind() != feast.kind() || !feast.recipeSnapshot().ingredients().isEmpty()) {
            return InteractionResult.FAIL;
        }
        feast.setLockedRecipe(data);
        return InteractionResult.SUCCESS;
    }

    private static void fail(UseOnContext context, String key) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable(key)));
        }
    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack stack,
            @NotNull TooltipContext context,
            @NotNull List<Component> tooltip,
            @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        HodgepodgeRecipeData data = get(stack);
        if (data == null) return;
        DISHES.getUnchecked(data.feastCode()).ifPresent(dish -> tooltip.add(Component.translatable(
                "tooltip.kaleidoscope_hodgepodge.recipe_models", dish.feast().ingredients().size())));
    }
}
