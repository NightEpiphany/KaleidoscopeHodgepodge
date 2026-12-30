package com.moigferdsrte.kaleidoscopehodgepodge.gametest;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.PlateBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteOneByTwoBlock;
import com.moigferdsrte.kaleidoscopehodgepodge.compat.Compat;
import com.moigferdsrte.kaleidoscopehodgepodge.core.IngredientFoodData;
import com.moigferdsrte.kaleidoscopehodgepodge.core.PackingBagContents;
import com.moigferdsrte.kaleidoscopehodgepodge.core.PackingBagService;
import com.moigferdsrte.kaleidoscopehodgepodge.core.PackingIngredientRegistry;
import com.moigferdsrte.kaleidoscopehodgepodge.init.KHItems;
import com.moigferdsrte.kaleidoscopehodgepodge.init.PackingIngredients;
import com.moigferdsrte.kaleidoscopehodgepodge.item.WrappingBagItem;
import com.moigferdsrte.kaleidoscopehodgepodge.mixin.accessor.PlateBlockAccessor;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public final class FoodStructurePackingGameTests {
    private static final Identifier SOURCE = Identifier.fromNamespaceAndPath(
            KaleidoscopeCookery.MOD_ID, "braised_pork_ribs");
    private static final Identifier PLATE_SOURCE = Identifier.fromNamespaceAndPath(
            KaleidoscopeCookery.MOD_ID, "shengjian_mantou_plate");

    @GameTest
    public void eitherOneByTwoPartPacksWithoutDuplicatingDish(GameTestHelper helper) {
        checkBothHalves(helper, SOURCE, Map.of(PackingIngredients.BRAISED_PORK_RIBS.getId(), 4));
        helper.succeed();
    }

    @GameTest
    public void siftSlabberPacksAllRollsAndSlicesFromEitherHalf(GameTestHelper helper) {
        if (FabricLoader.getInstance().isModLoaded(Compat.KS)) {
            checkBothHalves(helper, siftId("chard_wrapped_slabber"), Map.of(
                    PackingIngredients.SLABBER_ROLL_ON_CHARD.getId(), 1,
                    PackingIngredients.SLABBER_ROLL.getId(), 2,
                    PackingIngredients.SEARED_SLABBER_SLICE.getId(), 6));
        }
        helper.succeed();
    }

    private static void checkBothHalves(GameTestHelper helper, Identifier source, Map<Identifier, Integer> expected) {
        var block = BuiltInRegistries.BLOCK.getValue(source);
        helper.assertTrue(block instanceof FoodBiteOneByTwoBlock, "Expected 1x2 food block: " + source);
        FoodBiteOneByTwoBlock food = (FoodBiteOneByTwoBlock) block;
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        for (int iteration = 0; iteration < 2; iteration++) {
            BlockPos rightPos = helper.absolutePos(new BlockPos(3 + iteration * 4, 1, 3));
            BlockState rightState = food.defaultBlockState()
                    .setValue(FoodBiteOneByTwoBlock.POSITION, FoodBiteOneByTwoBlock.RIGHT)
                    .setValue(FoodBiteOneByTwoBlock.FACING, Direction.SOUTH)
                    .setValue(BlockStateProperties.WATERLOGGED, false);
            helper.getLevel().setBlockAndUpdate(rightPos, rightState);
            food.setPlacedBy(helper.getLevel(), rightPos, rightState, player, food.asItem().getDefaultInstance());
            BlockPos leftPos = rightPos.relative(Direction.SOUTH.getClockWise());
            BlockPos clickedPos = iteration == 0 ? rightPos : leftPos;

            ItemStack bag = KHItems.WRAPPING_BAG.getDefaultInstance();
            player.setItemInHand(InteractionHand.MAIN_HAND, bag);
            int bowlsBefore = player.getInventory().countItem(Items.BOWL);
            var result = ((WrappingBagItem) KHItems.WRAPPING_BAG).useOn(new UseOnContext(
                    helper.getLevel(), player, InteractionHand.MAIN_HAND, bag,
                    new BlockHitResult(Vec3.atCenterOf(clickedPos), Direction.UP, clickedPos, false)));

            helper.assertTrue(result.consumesAction(), "Packing did not consume the interaction");
            assertIngredients(helper, PackingBagService.get(player.getMainHandItem()), expected);
            helper.assertTrue(!helper.getLevel().getBlockState(leftPos).is(food)
                            && !helper.getLevel().getBlockState(rightPos).is(food),
                    "Packing left part of the dish structure behind");
            helper.assertValueEqual(player.getInventory().countItem(Items.BOWL), bowlsBefore + 1,
                    "Packing did not return exactly one bowl");
            long duplicateDrops = helper.getLevel().getEntities(EntityTypes.ITEM,
                            new AABB(rightPos).inflate(2.0), Entity::isAlive).stream()
                    .filter(entity -> entity.getItem().is(food.asItem()))
                    .count();
            helper.assertValueEqual(duplicateDrops, 0L,
                    "Packing the secondary part duplicated the source dish");
        }
    }

    @GameTest
    public void plateBlockPacksOnlyWhenWhole(GameTestHelper helper) {
        checkPlate(helper, PLATE_SOURCE, PackingIngredients.SHENGJIAN_MANTOU);
        helper.succeed();
    }

    @GameTest
    public void siftPlatesKeepServingNutritionAndEffects(GameTestHelper helper) {
        if (FabricLoader.getInstance().isModLoaded(Compat.KS)) {
            var cake = checkPlate(helper, siftId("coral_shortcake_plate"), PackingIngredients.CORAL_SHORTCAKE);
            var roll = checkPlate(helper, siftId("steamed_chard_roll_plate"), PackingIngredients.STEAMED_CHARD_ROLL);
            helper.assertValueEqual(cake.nutrition(), 4, "Shortcake serving nutrition");
            helper.assertValueEqual(roll.nutrition(), 6, "Steamed roll serving nutrition");
            helper.assertTrue(!roll.effects().isEmpty(), "Steamed roll lost its effect");
        }
        helper.succeed();
    }

    private static IngredientFoodData checkPlate(GameTestHelper helper, Identifier source, PackingIngredients ingredient) {
        var block = BuiltInRegistries.BLOCK.getValue(source);
        helper.assertTrue(block instanceof PlateBlock, "Expected PlateBlock: " + source);
        PlateBlock plate = (PlateBlock) block;
        var servings = ((PlateBlockAccessor) plate).kaleidoscopeHodgepodge$getServings();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult fullHit = hit(helper, new BlockPos(3, 1, 3));
        BlockPos fullPos = fullHit.getBlockPos();

        helper.getLevel().setBlockAndUpdate(fullPos, plate.defaultBlockState());
        ItemStack fullBag = KHItems.WRAPPING_BAG.getDefaultInstance();
        player.setItemInHand(InteractionHand.MAIN_HAND, fullBag);
        int bowlsBefore = player.getInventory().countItem(Items.BOWL);
        InteractionResult packed = plate.useItemOn(fullBag, helper.getLevel().getBlockState(fullPos),
                helper.getLevel(), fullPos, player, InteractionHand.MAIN_HAND, fullHit);

        var contents = PackingBagService.get(player.getMainHandItem());
        helper.assertTrue(packed.consumesAction(), "PlateBlock packing did not consume the interaction");
        assertIngredients(helper, contents, Map.of(ingredient.getId(), 4));
        helper.assertTrue(!helper.getLevel().getBlockState(fullPos).is(plate),
                "Packed PlateBlock remained in the world");
        helper.assertValueEqual(player.getInventory().countItem(Items.BOWL), bowlsBefore + 1,
                "Packing PlateBlock did not return exactly one bowl");
        helper.assertTrue(helper.getLevel().getEntities(EntityTypes.ITEM,
                        new AABB(fullPos).inflate(2.0), Entity::isAlive).isEmpty(),
                "Packing PlateBlock produced an extra serving drop");

        BlockHitResult partialHit = hit(helper, new BlockPos(7, 1, 3));
        BlockPos partialPos = partialHit.getBlockPos();
        int partialCount = plate.getMaxCount() - 1;
        helper.getLevel().setBlockAndUpdate(partialPos,
                plate.defaultBlockState().setValue(servings, partialCount));
        ItemStack emptyBag = KHItems.WRAPPING_BAG.getDefaultInstance();
        player.setItemInHand(InteractionHand.MAIN_HAND, emptyBag);
        InteractionResult rejected = plate.useItemOn(emptyBag, helper.getLevel().getBlockState(partialPos),
                helper.getLevel(), partialPos, player, InteractionHand.MAIN_HAND, partialHit);

        helper.assertTrue(rejected == InteractionResult.FAIL, "Partial PlateBlock was packed");
        helper.assertTrue(PackingBagService.get(player.getMainHandItem()).isEmpty(),
                "Rejected PlateBlock packing filled the bag");
        helper.assertValueEqual(helper.getLevel().getBlockState(partialPos).getValue(servings), partialCount,
                "Rejected PlateBlock packing removed a serving");
        return contents.first().orElseThrow().food();
    }

    @GameTest
    public void siftSteakAndPancakesPackOnlyWhenWhole(GameTestHelper helper) {
        if (FabricLoader.getInstance().isModLoaded(Compat.KS)) {
            checkDish(helper, siftId("rift_snow_steak"), Map.of(
                    PackingIngredients.RIFT_STEAK.getId(), 1, PackingIngredients.ICHOR_SNOW.getId(), 5,
                    PackingIngredients.BLUBBY_BERRY_CLUSTER.getId(), 1,
                    PackingIngredients.LEAFY_BLUBBY_BERRY.getId(), 1, PackingIngredients.BLUBBY_BERRY.getId(), 1));
            checkDish(helper, siftId("saucer_berry_pancakes"), Map.of(
                    PackingIngredients.SAUCER_PANCAKE.getId(), 1, PackingIngredients.BERRY_PANCAKE.getId(), 1,
                    PackingIngredients.BERRY_JAM_PANCAKE.getId(), 1, PackingIngredients.RED_BLUBBY_BERRY.getId(), 3,
                    PackingIngredients.BLUE_BLUBBY_BERRY.getId(), 2, PackingIngredients.SAUCER_BLOSSOM.getId(), 1));
        }
        helper.succeed();
    }

    @GameTest
    public void siftPackingSourcesFollowModAvailability(GameTestHelper helper) {
        boolean installed = FabricLoader.getInstance().isModLoaded(Compat.KS);
        var sources = PackingIngredientRegistry.all().values().stream()
                .flatMap(ingredient -> ingredient.getSrcFoodIds().stream())
                .filter(id -> id.getNamespace().equals(Compat.KS))
                .distinct().toList();
        helper.assertValueEqual(sources.size(), installed ? 5 : 0, "Available Sift packing sources");
        helper.assertTrue(PackingIngredientRegistry.byId(PackingIngredients.SHENGJIAN_MANTOU.getId()).isPresent(),
                "Base Cookery ingredient is unavailable");
        helper.succeed();
    }

    private static void checkDish(GameTestHelper helper, Identifier source, Map<Identifier, Integer> expected) {
        var block = BuiltInRegistries.BLOCK.getValue(source);
        helper.assertTrue(block instanceof FoodBiteBlock, "Expected FoodBiteBlock: " + source);
        var food = (FoodBiteBlock) block;
        var level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bag = KHItems.WRAPPING_BAG.getDefaultInstance();
        player.setItemInHand(InteractionHand.MAIN_HAND, bag);
        BlockHitResult hit = hit(helper, new BlockPos(3, 1, 3));
        BlockPos pos = hit.getBlockPos();
        BlockState partial = food.defaultBlockState().setValue(food.getBites(), 1);
        level.setBlockAndUpdate(pos, partial);
        helper.assertTrue(food.useWithoutItem(partial, level, pos, player, hit) == InteractionResult.FAIL,
                "Partial dish was packed: " + source);
        helper.assertTrue(PackingBagService.get(bag).isEmpty() && level.getBlockState(pos).equals(partial),
                "Rejected packing changed the bag or dish: " + source);

        level.setBlockAndUpdate(pos, food.defaultBlockState());
        var result = food.useWithoutItem(level.getBlockState(pos), level, pos, player, hit);
        helper.assertTrue(result.consumesAction() && !level.getBlockState(pos).is(food),
                "Whole dish was not packed: " + source);
        assertIngredients(helper, PackingBagService.get(bag), expected);
    }

    private static void assertIngredients(GameTestHelper helper, PackingBagContents contents,
                                          Map<Identifier, Integer> expected) {
        Map<Identifier, Integer> counts = HashMap.newHashMap(contents.ingredients().size());
        contents.ingredients().forEach(ingredient -> counts.merge(ingredient.id(), 1, Integer::sum));
        helper.assertValueEqual(counts, expected, "Packed ingredients");
    }

    private static Identifier siftId(String path) {
        return Identifier.fromNamespaceAndPath(Compat.KS, path);
    }

    private static BlockHitResult hit(GameTestHelper helper, BlockPos relativePos) {
        BlockPos absolutePos = helper.absolutePos(relativePos);
        return new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false);
    }
}
