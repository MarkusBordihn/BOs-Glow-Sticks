/*
 * Copyright 2021 Markus Bordihn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package de.markusbordihn.glowsticks.gametest;

import de.markusbordihn.glowsticks.Constants;
import de.markusbordihn.glowsticks.block.GlowStickBlock;
import de.markusbordihn.glowsticks.block.glowstick.BlockStateManager;
import de.markusbordihn.glowsticks.block.glowstick.FallingLightTrail;
import de.markusbordihn.glowsticks.block.glowstick.LavaInteraction;
import de.markusbordihn.glowsticks.block.glowstick.RedstoneCapable;
import de.markusbordihn.glowsticks.component.DataComponents;
import de.markusbordihn.glowsticks.config.GlowSticksConfig;
import de.markusbordihn.glowsticks.data.GlowStickData;
import de.markusbordihn.glowsticks.entity.decoration.ArmorStandDance;
import de.markusbordihn.glowsticks.entity.decoration.ArmorStandGlowSticks;
import de.markusbordihn.glowsticks.entity.projectile.GlowStickProjectile;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class GlowStickTests {

  private static final BlockPos SUPPORT_POS = new BlockPos(1, 0, 1);
  private static final BlockPos GLOW_STICK_POS = new BlockPos(1, 1, 1);
  private static final BlockPos UPPER_GLOW_STICK_POS = new BlockPos(1, 2, 1);
  private static final BlockPos NEIGHBOR_SUPPORT_POS = new BlockPos(2, 0, 1);
  private static final BlockPos NEIGHBOR_GLOW_STICK_POS = new BlockPos(2, 1, 1);
  private static final BlockPos REDSTONE_POS = new BlockPos(0, 1, 1);
  private static final BlockPos LAMP_POS = new BlockPos(1, 1, 2);
  private static final BlockPos JUKEBOX_POS = new BlockPos(1, 1, 2);
  private static final BlockPos CHAIN_SOURCE_POS = new BlockPos(2, 1, 0);
  private static final BlockPos CHAIN_START_POS = new BlockPos(1, 1, 0);
  private static final BlockPos CHAIN_MIDDLE_POS = new BlockPos(1, 1, 1);
  private static final BlockPos CHAIN_END_POS = new BlockPos(1, 1, 2);
  private static final BlockPos[] GLOW_STICK_CHAMBER_WALLS = {
    new BlockPos(1, 0, 1),
    new BlockPos(1, 2, 1),
    new BlockPos(0, 1, 1),
    new BlockPos(2, 1, 1),
    new BlockPos(1, 1, 0),
    new BlockPos(1, 1, 2)
  };
  private static final int AGE_BEFORE_PICKUP = 5;
  private static final int ARMOR_STAND_LIGHT_CHECK_TICKS = 30;
  private static final Duration LIGHT_UPDATE_TIMEOUT = Duration.ofSeconds(5);

  protected GlowStickTests() {}

  public static void testGlowStickBreakDropsItem(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    placeSupportedGlowStick(
        helper,
        GLOW_STICK_POS,
        BlockStateManager.withAge(glowStickBlock.defaultBlockState(), AGE_BEFORE_PICKUP));

    BlockPos absolutePos = helper.absolutePos(GLOW_STICK_POS);
    List<ItemStack> drops =
        Block.getDrops(helper.getBlockState(GLOW_STICK_POS), helper.getLevel(), absolutePos, null);

    GameTestHelpers.assertTrue(
        helper,
        "Broken glow stick did not drop its item with its remaining lifetime!",
        drops.size() == 1
            && drops.get(0).is(glowStickBlock.asItem())
            && GlowStickItem.getAge(drops.get(0)) == AGE_BEFORE_PICKUP);
  }

  public static void testGlowStickDespawnScheduled(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    placeGlowStick(helper, glowStickBlock);

    GameTestHelpers.assertCondition(
        helper,
        "Placed glow stick has no scheduled tick!",
        helper
            .getLevel()
            .getBlockTicks()
            .hasScheduledTick(helper.absolutePos(GLOW_STICK_POS), glowStickBlock));

    helper.runAfterDelay(
        10,
        () ->
            GameTestHelpers.assertTrue(
                helper,
                "A freshly placed glow stick lost a lifetime step right after placement!",
                BlockStateManager.getAge(helper.getBlockState(GLOW_STICK_POS)) == 0));
  }

  public static void testGlowStickAgesAndVanishes(GameTestHelper helper) {
    int configuredLifetimeSeconds = GlowSticksConfig.glowStickLifetimeSeconds;
    GlowSticksConfig.glowStickLifetimeSeconds = 1;
    Block glowStickBlock = getGlowStickBlock();
    placeGlowStick(helper, glowStickBlock);

    helper.runAfterDelay(
        60,
        () -> {
          GlowSticksConfig.glowStickLifetimeSeconds = configuredLifetimeSeconds;
          GameTestHelpers.assertCondition(
              helper,
              "Glow stick did not fade away!",
              helper.getBlockState(GLOW_STICK_POS).isAir());
          GameTestHelpers.assertTrue(
              helper,
              "Faded glow stick dropped its item although drops are disabled!",
              countDroppedItems(helper, glowStickBlock.asItem()) == 0);
        });
  }

  public static void testGlowStickNeverDespawnsWithZeroLifetime(GameTestHelper helper) {
    int configuredLifetimeSeconds = GlowSticksConfig.glowStickLifetimeSeconds;
    GlowSticksConfig.glowStickLifetimeSeconds = 0;
    Block glowStickBlock = getGlowStickBlock();
    placeGlowStick(helper, glowStickBlock);

    helper.runAfterDelay(
        20,
        () -> {
          GlowSticksConfig.glowStickLifetimeSeconds = configuredLifetimeSeconds;
          BlockState blockState = helper.getBlockState(GLOW_STICK_POS);
          GameTestHelpers.assertCondition(
              helper,
              "Glow stick aged although its lifetime is disabled!",
              blockState.is(glowStickBlock) && BlockStateManager.getAge(blockState) == 0);
          GameTestHelpers.assertTrue(
              helper,
              "Glow stick still has a despawn tick scheduled!",
              !helper
                  .getLevel()
                  .getBlockTicks()
                  .hasScheduledTick(helper.absolutePos(GLOW_STICK_POS), glowStickBlock));
        });
  }

  public static void testGlowStickDropsOnDespawnWhenEnabled(GameTestHelper helper) {
    int configuredLifetimeSeconds = GlowSticksConfig.glowStickLifetimeSeconds;
    boolean configuredDropsOnDespawn = GlowSticksConfig.glowStickDropsOnDespawn;
    GlowSticksConfig.glowStickLifetimeSeconds = 1;
    GlowSticksConfig.glowStickDropsOnDespawn = true;
    Block glowStickBlock = getGlowStickBlock();
    placeGlowStick(helper, glowStickBlock);

    helper.runAfterDelay(
        60,
        () -> {
          GlowSticksConfig.glowStickLifetimeSeconds = configuredLifetimeSeconds;
          GlowSticksConfig.glowStickDropsOnDespawn = configuredDropsOnDespawn;
          GameTestHelpers.assertCondition(
              helper,
              "Glow stick did not fade away!",
              helper.getBlockState(GLOW_STICK_POS).isAir());
          GameTestHelpers.assertTrue(
              helper,
              "Faded glow stick did not drop a fresh item although drops are enabled!",
              findDroppedAge(helper, glowStickBlock.asItem()) == 0);
        });
  }

  public static void testCreativeGlowStickDropsCreativeItem(GameTestHelper helper) {
    Block creativeGlowStickBlock = getBlock("creative_glow_stick_white");
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, creativeGlowStickBlock);

    List<ItemStack> drops =
        Block.getDrops(
            helper.getBlockState(GLOW_STICK_POS),
            helper.getLevel(),
            helper.absolutePos(GLOW_STICK_POS),
            null);

    GameTestHelpers.assertTrue(
        helper,
        "Broken creative glow stick did not drop the creative item!",
        drops.size() == 1 && drops.get(0).is(creativeGlowStickBlock.asItem()));
  }

  public static void testLightLevelFadesEvenly(GameTestHelper helper) {
    BlockState freshState = getGlowStickBlock().defaultBlockState();

    GameTestHelpers.assertCondition(
        helper,
        "A fresh glow stick does not emit full light!",
        freshState.getLightEmission() == 15);
    GameTestHelpers.assertCondition(
        helper,
        "The light level does not fade in even steps!",
        BlockStateManager.withAge(freshState, 7).getLightEmission() == 8
            && BlockStateManager.withAge(freshState, 14).getLightEmission() == 1);
    GameTestHelpers.assertCondition(
        helper,
        "A fully faded glow stick is not dimmed to the lowest light level!",
        BlockStateManager.withAge(freshState, 15).getLightEmission() == 1);
    GameTestHelpers.assertTrue(
        helper,
        "A controlled glow stick does not follow its redstone power!",
        RedstoneCapable.withControlValue(freshState, RedstoneCapable.encodeControlState(true, 9))
                .getLightEmission()
            == 9);
  }

  public static void testGlowStickLightsUpWithoutRedstone(GameTestHelper helper) {
    sealGlowStickChamber(helper);
    helper.setBlock(GLOW_STICK_POS, getGlowStickBlock());

    helper
        .startSequence()
        .thenWaitUntil(
            () -> {
              BlockState blockState = helper.getBlockState(GLOW_STICK_POS);
              GameTestHelpers.assertCondition(
                  helper,
                  "A glow stick without any redstone reported itself as controlled!",
                  !RedstoneCapable.isControlled(blockState)
                      && BlockStateManager.getAge(blockState) == 0);
              assertBlockLight(helper, 15, "A fresh glow stick");
            })
        .thenSucceed();
  }

  public static void testGlowStickLightDimsWithAge(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    sealGlowStickChamber(helper);
    helper.setBlock(
        GLOW_STICK_POS, BlockStateManager.withAge(glowStickBlock.defaultBlockState(), 10));

    helper
        .startSequence()
        .thenWaitUntil(() -> assertBlockLight(helper, 5, "An aged glow stick"))
        .thenSucceed();
  }

  public static void testRedstoneSignalLightsGlowStickFully(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    sealGlowStickChamber(helper);
    helper.setBlock(
        GLOW_STICK_POS, BlockStateManager.withAge(glowStickBlock.defaultBlockState(), 12));
    helper.setBlock(REDSTONE_POS, Blocks.REDSTONE_BLOCK);

    helper
        .startSequence()
        .thenWaitUntil(
            () -> {
              BlockState blockState = helper.getBlockState(GLOW_STICK_POS);
              GameTestHelpers.assertCondition(
                  helper,
                  "A glow stick next to a redstone block did not receive its signal!",
                  RedstoneCapable.isControlled(blockState)
                      && RedstoneCapable.getPower(blockState) == 15);
              assertBlockLight(helper, 15, "A fully powered glow stick");
            })
        .thenSucceed();
  }

  public static void testUnpoweredRedstoneTurnsGlowStickOff(GameTestHelper helper) {
    sealGlowStickChamber(helper);
    helper.setBlock(GLOW_STICK_POS, getGlowStickBlock());
    helper.setBlock(REDSTONE_POS, Blocks.TARGET);

    helper
        .startSequence()
        .thenWaitUntil(
            () -> {
              BlockState blockState = helper.getBlockState(GLOW_STICK_POS);
              GameTestHelpers.assertCondition(
                  helper,
                  "A glow stick next to an unpowered redstone source was not controlled by it!",
                  RedstoneCapable.isControlled(blockState)
                      && !RedstoneCapable.isPowered(blockState));
              assertBlockLight(helper, 0, "An unpowered glow stick");
            })
        .thenSucceed();
  }

  public static void testGlowStickLightFollowsEverySignalStrength(GameTestHelper helper) {
    sealGlowStickChamber(helper);
    helper.setBlock(GLOW_STICK_POS, getGlowStickBlock());

    GameTestSequence sequence = helper.startSequence();
    for (int signal = 0; signal <= RedstoneCapable.MAX_SIGNAL; signal++) {
      int expectedSignal = signal;
      sequence
          .thenExecute(() -> setControlledBySignal(helper, expectedSignal))
          .thenWaitUntil(
              () ->
                  assertBlockLight(
                      helper,
                      expectedSignal,
                      "A glow stick controlled with signal " + expectedSignal));
    }

    sequence.thenSucceed();
  }

  public static void testGlowStickKeepsBrightnessWhenRedstoneIsRemoved(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    sealGlowStickChamber(helper);
    helper.setBlock(
        GLOW_STICK_POS, BlockStateManager.withAge(glowStickBlock.defaultBlockState(), 14));
    helper.setBlock(REDSTONE_POS, Blocks.REDSTONE_BLOCK);

    helper
        .startSequence()
        .thenExecute(
            () ->
                GameTestHelpers.assertCondition(
                    helper,
                    "A glow stick next to a redstone block did not receive its signal!",
                    RedstoneCapable.getPower(helper.getBlockState(GLOW_STICK_POS)) == 15))
        .thenExecute(() -> helper.setBlock(REDSTONE_POS, Blocks.STONE))
        .thenWaitUntil(
            () -> {
              BlockState blockState = helper.getBlockState(GLOW_STICK_POS);
              GameTestHelpers.assertCondition(
                  helper,
                  "A glow stick stayed controlled after its redstone source was removed!",
                  !RedstoneCapable.isControlled(blockState)
                      && BlockStateManager.getAge(blockState) == 0);
              assertBlockLight(helper, 15, "A released glow stick");
            })
        .thenSucceed();
  }

  public static void testCreativeGlowStickFollowsRedstone(GameTestHelper helper) {
    sealGlowStickChamber(helper);
    helper.setBlock(GLOW_STICK_POS, getBlock("creative_glow_stick_white"));

    helper
        .startSequence()
        .thenWaitUntil(() -> assertBlockLight(helper, 15, "A creative glow stick without redstone"))
        .thenExecute(() -> helper.setBlock(REDSTONE_POS, Blocks.TARGET))
        .thenWaitUntil(
            () ->
                assertBlockLight(
                    helper, 0, "A creative glow stick next to an unpowered redstone source"))
        .thenExecute(() -> helper.setBlock(REDSTONE_POS, Blocks.REDSTONE_BLOCK))
        .thenWaitUntil(
            () -> {
              GameTestHelpers.assertCondition(
                  helper,
                  "A creative glow stick did not receive the full redstone signal!",
                  RedstoneCapable.getPower(helper.getBlockState(GLOW_STICK_POS)) == 15);
              assertBlockLight(helper, 15, "A fully powered creative glow stick");
            })
        .thenSucceed();
  }

  public static void testRedstoneChainReleasedWhenSourceRemoved(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    placeSupportedGlowStick(helper, CHAIN_START_POS, glowStickBlock.defaultBlockState());
    placeSupportedGlowStick(helper, CHAIN_MIDDLE_POS, glowStickBlock.defaultBlockState());
    helper.setBlock(CHAIN_SOURCE_POS, Blocks.REDSTONE_BLOCK);

    GameTestHelpers.assertCondition(
        helper,
        "The glow stick chain was not controlled by the redstone block!",
        RedstoneCapable.isControlled(helper.getBlockState(CHAIN_MIDDLE_POS)));

    helper.setBlock(CHAIN_SOURCE_POS, Blocks.AIR);

    BlockState startState = helper.getBlockState(CHAIN_START_POS);
    BlockState middleState = helper.getBlockState(CHAIN_MIDDLE_POS);
    GameTestHelpers.assertTrue(
        helper,
        "The glow stick chain stayed controlled after the redstone source was removed!",
        !RedstoneCapable.isControlled(startState) && !RedstoneCapable.isControlled(middleState));
  }

  public static void testRedstoneFreezesLifetime(GameTestHelper helper) {
    int configuredLifetimeSeconds = GlowSticksConfig.glowStickLifetimeSeconds;
    GlowSticksConfig.glowStickLifetimeSeconds = 1;
    Block glowStickBlock = getGlowStickBlock();
    placeSupportedGlowStick(
        helper,
        CHAIN_START_POS,
        BlockStateManager.withAge(glowStickBlock.defaultBlockState(), AGE_BEFORE_PICKUP));
    helper.setBlock(CHAIN_SOURCE_POS, Blocks.LEVER);

    helper.runAfterDelay(
        60,
        () -> {
          GlowSticksConfig.glowStickLifetimeSeconds = configuredLifetimeSeconds;
          BlockState blockState = helper.getBlockState(CHAIN_START_POS);
          GameTestHelpers.assertTrue(
              helper,
              "A wired but unpowered glow stick kept aging!",
              blockState.is(glowStickBlock)
                  && RedstoneCapable.isControlled(blockState)
                  && !RedstoneCapable.isPowered(blockState));
        });
  }

  public static void testRedstoneRechargesGlowStick(GameTestHelper helper) {
    int configuredLifetimeSeconds = GlowSticksConfig.glowStickLifetimeSeconds;
    GlowSticksConfig.glowStickLifetimeSeconds = 1;
    Block glowStickBlock = getGlowStickBlock();
    placeSupportedGlowStick(
        helper, CHAIN_START_POS, BlockStateManager.withAge(glowStickBlock.defaultBlockState(), 10));
    helper.setBlock(CHAIN_SOURCE_POS, Blocks.REDSTONE_BLOCK);

    helper.runAfterDelay(
        60,
        () -> {
          GlowSticksConfig.glowStickLifetimeSeconds = configuredLifetimeSeconds;
          GameTestHelpers.assertTrue(
              helper,
              "A powered glow stick did not recharge back to full brightness!",
              BlockStateManager.getAge(helper.getBlockState(CHAIN_START_POS)) == 0);
        });
  }

  public static void testChainLimitStopsPropagation(GameTestHelper helper) {
    int configuredChainLimit = GlowSticksConfig.glowStickChainLimit;
    GlowSticksConfig.glowStickChainLimit = 2;
    Block glowStickBlock = getGlowStickBlock();
    placeSupportedGlowStick(helper, CHAIN_START_POS, glowStickBlock.defaultBlockState());
    placeSupportedGlowStick(helper, CHAIN_MIDDLE_POS, glowStickBlock.defaultBlockState());
    placeSupportedGlowStick(helper, CHAIN_END_POS, glowStickBlock.defaultBlockState());
    helper.setBlock(CHAIN_SOURCE_POS, Blocks.REDSTONE_BLOCK);
    GlowSticksConfig.glowStickChainLimit = configuredChainLimit;

    GameTestHelpers.assertTrue(
        helper,
        "The redstone signal was not limited to the configured chain size!",
        RedstoneCapable.isControlled(helper.getBlockState(CHAIN_START_POS))
            && RedstoneCapable.isControlled(helper.getBlockState(CHAIN_MIDDLE_POS))
            && !RedstoneCapable.isControlled(helper.getBlockState(CHAIN_END_POS)));
  }

  public static void testGlowStickPlacement(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);

    ItemStack itemStack = new ItemStack(glowStickBlock.asItem(), 2);
    GlowStickItem.setAge(itemStack, AGE_BEFORE_PICKUP);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
    useOnBlock(helper, player, SUPPORT_POS);

    BlockState placedState = helper.getBlockState(GLOW_STICK_POS);
    GameTestHelpers.assertTrue(
        helper,
        "Using a glow stick on a block did not place it with its remaining lifetime!",
        placedState.is(glowStickBlock)
            && BlockStateManager.getAge(placedState) == AGE_BEFORE_PICKUP
            && itemStack.getCount() == 1);
  }

  public static void testGlowStickPlacedInWaterIsWaterlogged(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, Blocks.WATER);

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(glowStickBlock.asItem()));
    useOnBlock(helper, player, SUPPORT_POS);

    BlockState placedState = helper.getBlockState(GLOW_STICK_POS);
    GameTestHelpers.assertTrue(
        helper,
        "A glow stick placed in water was not waterlogged!",
        placedState.is(glowStickBlock)
            && Boolean.TRUE.equals(placedState.getValue(GlowStickBlock.WATERLOGGED))
            && placedState.getFluidState().getType() == Fluids.WATER);
  }

  public static void testGlowStickKeepsAgeAfterFalling(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, Blocks.STONE);
    helper.setBlock(
        UPPER_GLOW_STICK_POS,
        BlockStateManager.withAge(glowStickBlock.defaultBlockState(), AGE_BEFORE_PICKUP));
    helper.setBlock(GLOW_STICK_POS, Blocks.AIR);

    helper.runAfterDelay(
        20,
        () -> {
          BlockState landedState = helper.getBlockState(GLOW_STICK_POS);
          GameTestHelpers.assertTrue(
              helper,
              "A fallen glow stick did not keep its remaining lifetime!",
              landedState.is(glowStickBlock)
                  && BlockStateManager.getAge(landedState) == AGE_BEFORE_PICKUP);
        });
  }

  public static void testControlledGlowStickReleasedAfterFalling(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, Blocks.STONE);
    helper.setBlock(
        UPPER_GLOW_STICK_POS,
        RedstoneCapable.withControlValue(
            glowStickBlock.defaultBlockState(),
            RedstoneCapable.encodeControlState(true, RedstoneCapable.MAX_SIGNAL)));
    helper.setBlock(GLOW_STICK_POS, Blocks.AIR);

    helper.runAfterDelay(
        20,
        () -> {
          BlockState landedState = helper.getBlockState(GLOW_STICK_POS);
          GameTestHelpers.assertTrue(
              helper,
              "A glow stick that fell away from redstone stayed redstone controlled!",
              landedState.is(glowStickBlock) && !RedstoneCapable.isControlled(landedState));
        });
  }

  public static void testUsedGlowStickStacksWithUnusedOne(GameTestHelper helper) {
    Item glowStickItem = getGlowStickBlock().asItem();
    ItemStack usedStack = new ItemStack(glowStickItem);
    GlowStickItem.setStep(usedStack, GlowStickItem.ANIMATION_STEPS);
    GlowStickItem.setActivated(usedStack, true);
    GlowStickItem.setActivated(usedStack, false);
    GlowStickItem.setStep(usedStack, 0);

    GameTestHelpers.assertTrue(
        helper,
        "A used glow stick no longer stacks with an unused one!",
        ItemStack.isSameItemSameComponents(usedStack, new ItemStack(glowStickItem)));
  }

  public static void testThrownGlowStickKeepsTorch(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, Blocks.TORCH);
    spawnFallingGlowStickProjectile(helper).setItem(createAgedGlowStick());

    helper.runAfterDelay(
        20,
        () ->
            GameTestHelpers.assertTrue(
                helper,
                "A thrown glow stick did not drop next to a torch with its remaining lifetime!",
                helper.getBlockState(GLOW_STICK_POS).is(Blocks.TORCH)
                    && countDroppedItems(helper, glowStickBlock.asItem()) == 1
                    && findDroppedAge(helper, glowStickBlock.asItem()) == AGE_BEFORE_PICKUP));
  }

  public static void testThrownGlowStickRespectsAdventureMode(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    Player adventurePlayer = helper.makeMockPlayer(GameType.ADVENTURE);
    adventurePlayer.getAbilities().mayBuild = false;
    spawnFallingGlowStickProjectile(helper).setOwner(adventurePlayer);

    helper.runAfterDelay(
        20,
        () ->
            GameTestHelpers.assertTrue(
                helper,
                "A glow stick thrown by a player who may not build was placed as a block!",
                !helper.getBlockState(GLOW_STICK_POS).is(glowStickBlock)
                    && countDroppedItems(helper, glowStickBlock.asItem()) == 1));
  }

  public static void testThrownGlowStickKeepsFacingAfterReload(GameTestHelper helper) {
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    Player thrower = helper.makeMockPlayer(GameType.SURVIVAL);
    thrower.setYRot(90.0F);
    GlowStickProjectile thrownProjectile =
        ((GlowStickItem) getGlowStickBlock().asItem())
            .getGlowStickEntity(helper.getLevel(), thrower);
    CompoundTag savedProjectile = new CompoundTag();
    thrownProjectile.setItem(createAgedGlowStick());
    thrownProjectile.saveWithoutId(savedProjectile);

    Entity reloadedProjectile = getGlowStickProjectileType().create(helper.getLevel());
    reloadedProjectile.load(savedProjectile);
    Vec3 spawnPosition = Vec3.atBottomCenterOf(helper.absolutePos(UPPER_GLOW_STICK_POS));
    reloadedProjectile.moveTo(spawnPosition.x, spawnPosition.y, spawnPosition.z);
    reloadedProjectile.setDeltaMovement(0.0, -0.5, 0.0);
    helper.getLevel().addFreshEntity(reloadedProjectile);

    helper.runAfterDelay(
        20,
        () -> {
          BlockState landedState = helper.getBlockState(GLOW_STICK_POS);
          GameTestHelpers.assertTrue(
              helper,
              "A reloaded glow stick projectile lost its facing or its remaining lifetime!",
              landedState.is(getGlowStickBlock())
                  && BlockStateManager.getAge(landedState) == AGE_BEFORE_PICKUP
                  && landedState.getValue(GlowStickBlock.FACING)
                      == thrower.getDirection().getOpposite());
        });
  }

  public static void testFallingLightTrailSkipsFlowingWater(GameTestHelper helper) {
    helper.setBlock(SUPPORT_POS, Blocks.AIR);
    helper.setBlock(GLOW_STICK_POS, Blocks.AIR);
    helper.setBlock(
        UPPER_GLOW_STICK_POS, Fluids.FLOWING_WATER.getFlowing(7, false).createLegacyBlock());

    FallingLightTrail.placeTrail(helper.getLevel(), helper.absolutePos(UPPER_GLOW_STICK_POS));

    BlockState trailState = helper.getBlockState(UPPER_GLOW_STICK_POS);
    GameTestHelpers.assertTrue(
        helper,
        "A light trail replaced flowing water, which turns it into a water source later!",
        trailState.is(Blocks.WATER) && !trailState.getFluidState().isSource());
  }

  public static void testLegacyGlowStickTagsAreRemoved(GameTestHelper helper) {
    Item glowStickItem = getGlowStickBlock().asItem();
    ItemStack legacyStack = new ItemStack(glowStickItem);
    legacyStack.set(DataComponents.GLOW_STICK_DATA, GlowStickData.DEFAULT);

    legacyStack.inventoryTick(
        helper.getLevel(), helper.makeMockPlayer(GameType.SURVIVAL), 0, false);

    GameTestHelpers.assertTrue(
        helper,
        "Unused glow sticks from older versions still carry data that prevents stacking!",
        ItemStack.isSameItemSameComponents(legacyStack, new ItemStack(glowStickItem)));
  }

  public static void testLightBlockCanBeBuiltInto(GameTestHelper helper) {
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, getBlock("glow_stick_light"));

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
    useOnBlock(helper, player, SUPPORT_POS);

    GameTestHelpers.assertTrue(
        helper,
        "A block could not be placed into the short light of a thrown glow stick!",
        helper.getBlockState(GLOW_STICK_POS).is(Blocks.STONE));
  }

  public static void testCreativeGlowStickReplacesGrass(GameTestHelper helper) {
    Block creativeGlowStickBlock = getBlock("creative_glow_stick_white");
    helper.setBlock(SUPPORT_POS, Blocks.GRASS_BLOCK);
    helper.setBlock(GLOW_STICK_POS, Blocks.SHORT_GRASS);

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(creativeGlowStickBlock));
    useOnBlock(helper, player, GLOW_STICK_POS);

    GameTestHelpers.assertTrue(
        helper,
        "A permanent glow stick placed on grass did not replace the grass!",
        helper.getBlockState(GLOW_STICK_POS).is(creativeGlowStickBlock));
  }

  public static void testCreativeGlowStickVariantChangeIsFree(GameTestHelper helper) {
    Block creativeGlowStickBlock = getBlock("creative_glow_stick_white");
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, creativeGlowStickBlock);
    int initialVariant = BlockStateManager.getVariant(helper.getBlockState(GLOW_STICK_POS));

    ItemStack itemStack = new ItemStack(creativeGlowStickBlock, 2);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
    useOnBlock(helper, player, GLOW_STICK_POS);

    GameTestHelpers.assertTrue(
        helper,
        "Switching the variant of a permanent glow stick did not work or used up an item!",
        BlockStateManager.getVariant(helper.getBlockState(GLOW_STICK_POS)) != initialVariant
            && itemStack.getCount() == 2);
  }

  public static void testReplacedGlowStickStaysWaterlogged(GameTestHelper helper) {
    assertReplacementStaysWaterlogged(helper, getGlowStickBlock());
  }

  public static void testRecoloredCreativeGlowStickStaysWaterlogged(GameTestHelper helper) {
    assertReplacementStaysWaterlogged(helper, getBlock("creative_glow_stick_red"));
  }

  public static void testArmorStandHoldsTwoGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStand(helper);
    ItemStack itemStack = new ItemStack(getGlowStickBlock().asItem(), 3);
    GlowStickItem.setAge(itemStack, AGE_BEFORE_PICKUP);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);

    useOnArmorStand(player, armorStand);
    GameTestHelpers.assertCondition(
        helper,
        "An armor stand did not take the first glow stick into its main hand!",
        armorStand.isShowArms()
            && armorStand.getMainHandItem().is(itemStack.getItem())
            && armorStand.getOffhandItem().isEmpty());

    useOnArmorStand(player, armorStand);
    useOnArmorStand(player, armorStand);
    GameTestHelpers.assertTrue(
        helper,
        "An armor stand does not hold exactly two of the three glow sticks!",
        GlowStickItem.getAge(armorStand.getMainHandItem()) == AGE_BEFORE_PICKUP
            && armorStand.getMainHandItem().getCount() == 1
            && armorStand.getOffhandItem().getCount() == 1
            && itemStack.getCount() == 1);
  }

  public static void testArmorStandReturnsGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStandWithGlowSticks(helper);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setShiftKeyDown(true);

    useOnArmorStand(player, armorStand);
    GameTestHelpers.assertCondition(
        helper,
        "An armor stand did not return exactly one glow stick!",
        player.getMainHandItem().is(getBlock("glow_stick_red").asItem())
            && player.getMainHandItem().getCount() == 1
            && armorStand.getOffhandItem().isEmpty()
            && armorStand.isShowArms());

    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    useOnArmorStand(player, armorStand);
    GameTestHelpers.assertTrue(
        helper,
        "An armor stand without glow sticks did not turn back into a normal one!",
        player.getMainHandItem().is(getGlowStickBlock().asItem())
            && armorStand.getMainHandItem().isEmpty()
            && !armorStand.isShowArms());
  }

  public static void testBrokenArmorStandDropsGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStandWithGlowSticks(helper);
    DamageSource damageSource =
        helper.getLevel().damageSources().playerAttack(helper.makeMockPlayer(GameType.SURVIVAL));
    armorStand.hurt(damageSource, 1.0F);
    armorStand.hurt(damageSource, 1.0F);

    assertArmorStandDroppedGlowSticks(helper, armorStand);
  }

  public static void testKilledArmorStandDropsGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStandWithGlowSticks(helper);
    armorStand.kill();

    assertArmorStandDroppedGlowSticks(helper, armorStand);
  }

  public static void testArmorStandDancesOnlyToMusic(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStandWithGlowSticks(helper);
    ArmorStand emptyArmorStand =
        (ArmorStand) helper.spawn(EntityType.ARMOR_STAND, NEIGHBOR_GLOW_STICK_POS);
    JukeboxBlockEntity jukebox = placeJukebox(helper);

    helper
        .startSequence()
        .thenExecute(() -> jukebox.setTheItem(new ItemStack(Items.MUSIC_DISC_CAT)))
        .thenWaitUntil(() -> assertDancing(helper, armorStand, true))
        .thenExecute(() -> assertDancing(helper, emptyArmorStand, false))
        .thenExecute(jukebox::popOutTheItem)
        .thenWaitUntil(() -> assertDancing(helper, armorStand, false))
        .thenExecute(() -> jukebox.setTheItem(new ItemStack(Items.MUSIC_DISC_CAT)))
        .thenWaitUntil(() -> assertDancing(helper, armorStand, true))
        .thenExecute(() -> helper.setBlock(JUKEBOX_POS, Blocks.AIR))
        .thenWaitUntil(() -> assertDancing(helper, armorStand, false))
        .thenSucceed();
  }

  public static void testArmorStandLightLastsWhileHoldingGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStandWithGlowSticks(helper);

    helper
        .startSequence()
        .thenWaitUntil(() -> assertArmorStandLight(helper, UPPER_GLOW_STICK_POS, true))
        .thenExecuteFor(
            ARMOR_STAND_LIGHT_CHECK_TICKS,
            () -> assertArmorStandLight(helper, UPPER_GLOW_STICK_POS, true))
        .thenExecute(
            () -> {
              armorStand.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
              armorStand.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            })
        .thenWaitUntil(() -> assertArmorStandLight(helper, UPPER_GLOW_STICK_POS, false))
        .thenSucceed();
  }

  public static void testMarkerArmorStandLightDoesNotFlicker(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStandWithGlowSticks(helper);
    CompoundTag entityTag = armorStand.saveWithoutId(new CompoundTag());
    entityTag.putBoolean("Marker", true);
    armorStand.load(entityTag);

    helper
        .startSequence()
        .thenWaitUntil(() -> assertArmorStandLight(helper, GLOW_STICK_POS, true))
        .thenExecuteFor(
            ARMOR_STAND_LIGHT_CHECK_TICKS,
            () -> assertArmorStandLight(helper, GLOW_STICK_POS, true))
        .thenSucceed();
  }

  public static void testArmorStandNeedsOnlyMusicAfterSecondGlowStick(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStand(helper);
    GameTestHelpers.assertCondition(
        helper,
        "An empty armor stand already asks for music!",
        !ArmorStandGlowSticks.needsOnlyMusicAfterNextGlowStick(armorStand));

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(getGlowStickBlock().asItem()));
    useOnArmorStand(player, armorStand);
    GameTestHelpers.assertCondition(
        helper,
        "An armor stand with one glow stick does not ask for music!",
        ArmorStandGlowSticks.needsOnlyMusicAfterNextGlowStick(armorStand));

    ArmorStandDance.setDancing(armorStand, true);
    GameTestHelpers.assertTrue(
        helper,
        "A dancing armor stand still asks for music!",
        !ArmorStandGlowSticks.needsOnlyMusicAfterNextGlowStick(armorStand));
  }

  public static void testLockedArmorStandSlotsKeepTheirGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStand(helper);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(
        InteractionHand.MAIN_HAND, new ItemStack(getGlowStickBlock().asItem(), 2));
    setDisabledSlots(armorStand, 1 << EquipmentSlot.HEAD.getFilterFlag());
    useOnArmorStand(player, armorStand);

    setDisabledSlots(
        armorStand,
        1 << (EquipmentSlot.MAINHAND.getFilterFlag() + 8)
            | 1 << (EquipmentSlot.OFFHAND.getFilterFlag() + 16));
    useOnArmorStand(player, armorStand);
    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    player.setShiftKeyDown(true);
    useOnArmorStand(player, armorStand);

    GameTestHelpers.assertTrue(
        helper,
        "An armor stand ignored which of its slots are locked!",
        armorStand.getMainHandItem().is(getGlowStickBlock().asItem())
            && armorStand.getOffhandItem().isEmpty()
            && player.getMainHandItem().isEmpty());
  }

  public static void testLoaderEventGivesGlowStickToArmorStand(
      GameTestHelper helper, BiConsumer<Player, ArmorStand> loaderInteraction) {
    ArmorStand armorStand = spawnArmorStand(helper);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(getGlowStickBlock().asItem()));

    loaderInteraction.accept(player, armorStand);
    GameTestHelpers.assertTrue(
        helper,
        "The loader interaction event does not reach the armor stand glow sticks!",
        armorStand.getMainHandItem().is(getGlowStickBlock().asItem())
            && player.getMainHandItem().isEmpty());
  }

  public static void testCreativeRecipeFollowsConfig(GameTestHelper helper) {
    boolean recipeLoaded =
        helper
            .getLevel()
            .getServer()
            .getRecipeManager()
            .byKey(
                ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID, "creative_glow_stick_white"))
            .isPresent();

    GameTestHelpers.assertTrue(
        helper,
        "The creative glow stick recipe does not follow enableCreativeGlowStickRecipe!",
        recipeLoaded == GlowSticksConfig.enableCreativeGlowStickRecipe);
  }

  public static void testGlowStickPickup(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(
        GLOW_STICK_POS,
        BlockStateManager.withAge(glowStickBlock.defaultBlockState(), AGE_BEFORE_PICKUP));

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setShiftKeyDown(true);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(glowStickBlock.asItem()));

    BlockPos absolutePos = helper.absolutePos(GLOW_STICK_POS);
    glowStickBlock
        .asItem()
        .useOn(
            new UseOnContext(
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(
                    Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false)));

    GameTestHelpers.assertTrue(
        helper,
        "Glow stick was not picked up with its remaining lifetime!",
        helper.getBlockState(GLOW_STICK_POS).isAir()
            && findPickedUpAge(player) == AGE_BEFORE_PICKUP);
  }

  public static void testRedstoneChainWithoutSignal(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(NEIGHBOR_SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, glowStickBlock);
    helper.setBlock(NEIGHBOR_GLOW_STICK_POS, glowStickBlock);
    helper.setBlock(LAMP_POS, Blocks.REDSTONE_LAMP);
    helper.setBlock(REDSTONE_POS, Blocks.REDSTONE_BLOCK);

    BlockState neighborState = helper.getBlockState(NEIGHBOR_GLOW_STICK_POS);
    GameTestHelpers.assertTrue(
        helper,
        "Powered glow stick chain did not light up or leaked a redstone signal!",
        RedstoneCapable.isPowered(neighborState)
            && Boolean.FALSE.equals(
                helper.getBlockState(LAMP_POS).getValue(BlockStateProperties.LIT)));
  }

  public static void testGlowStickStillFalls(GameTestHelper helper) {
    Block glowStickBlock = getGlowStickBlock();
    placeGlowStick(helper, glowStickBlock);
    helper.setBlock(SUPPORT_POS, Blocks.AIR);

    helper.runAfterDelay(
        5,
        () -> {
          BlockState formerState = helper.getBlockState(GLOW_STICK_POS);
          GameTestHelpers.assertTrue(
              helper,
              "Glow stick did not fall down, found " + formerState + "!",
              !formerState.is(glowStickBlock));
        });
  }

  public static void testFlowingLavaIsDetected(GameTestHelper helper) {
    GameTestHelpers.assertTrue(
        helper,
        "Flowing lava is not detected as lava!",
        LavaInteraction.isLavaBlock(Fluids.FLOWING_LAVA.getFlowing(7, false).createLegacyBlock()));
  }

  private static void placeGlowStick(GameTestHelper helper, Block glowStickBlock) {
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(GLOW_STICK_POS, glowStickBlock);
  }

  private static void sealGlowStickChamber(GameTestHelper helper) {
    for (BlockPos chamberWallPos : GLOW_STICK_CHAMBER_WALLS) {
      helper.setBlock(chamberWallPos, Blocks.STONE);
    }
  }

  private static void placeSupportedGlowStick(
      GameTestHelper helper, BlockPos blockPos, BlockState blockState) {
    helper.setBlock(blockPos.below(), Blocks.STONE);
    helper.setBlock(blockPos, blockState);
  }

  private static void setControlledBySignal(GameTestHelper helper, int signal) {
    helper.setBlock(
        GLOW_STICK_POS,
        RedstoneCapable.withControlValue(
            helper.getBlockState(GLOW_STICK_POS),
            RedstoneCapable.encodeControlState(true, signal)));
  }

  private static int getBlockLight(GameTestHelper helper, BlockPos blockPos) {
    BlockPos absolutePos = helper.absolutePos(blockPos);
    awaitPendingLightUpdates(helper.getLevel().getChunkSource().getLightEngine(), absolutePos);
    return helper.getLevel().getBrightness(LightLayer.BLOCK, absolutePos);
  }

  // The game test server ticks unthrottled while the light engine runs on its own thread, so under
  // machine load the tick based test timeout ran out before the light thread caught up. Blocking
  // on the future would deadlock: only tryScheduleUpdate() on the server thread lets it run.
  private static void awaitPendingLightUpdates(
      ThreadedLevelLightEngine lightEngine, BlockPos blockPos) {
    CompletableFuture<?> pendingLightUpdates =
        lightEngine.waitForPendingTasks(
            SectionPos.blockToSectionCoord(blockPos.getX()),
            SectionPos.blockToSectionCoord(blockPos.getZ()));
    long deadline = System.nanoTime() + LIGHT_UPDATE_TIMEOUT.toNanos();
    while (!pendingLightUpdates.isDone() && System.nanoTime() < deadline) {
      lightEngine.tryScheduleUpdate();
      Thread.onSpinWait();
    }
  }

  private static void assertBlockLight(
      GameTestHelper helper, int expectedBlockLight, String glowStickDescription) {
    int blockLight = getBlockLight(helper, GLOW_STICK_POS);
    GameTestHelpers.assertCondition(
        helper,
        glowStickDescription
            + " lights up with "
            + blockLight
            + " instead of "
            + expectedBlockLight
            + "!",
        blockLight == expectedBlockLight);
  }

  private static void useOnBlock(GameTestHelper helper, Player player, BlockPos blockPos) {
    BlockPos absolutePos = helper.absolutePos(blockPos);
    player
        .getMainHandItem()
        .getItem()
        .useOn(
            new UseOnContext(
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(
                    Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false)));
  }

  private static void assertReplacementStaysWaterlogged(GameTestHelper helper, Block placedBlock) {
    Block creativeGlowStickBlock = getBlock("creative_glow_stick_white");
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    helper.setBlock(
        GLOW_STICK_POS,
        placedBlock.defaultBlockState().setValue(GlowStickBlock.WATERLOGGED, true));

    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(creativeGlowStickBlock));
    useOnBlock(helper, player, GLOW_STICK_POS);

    BlockState replacedState = helper.getBlockState(GLOW_STICK_POS);
    GameTestHelpers.assertTrue(
        helper,
        "Replacing a glow stick under water removed the water!",
        replacedState.is(creativeGlowStickBlock)
            && replacedState.getFluidState().getType() == Fluids.WATER);
  }

  private static ArmorStand spawnArmorStand(GameTestHelper helper) {
    helper.setBlock(SUPPORT_POS, Blocks.STONE);
    return (ArmorStand) helper.spawn(EntityType.ARMOR_STAND, GLOW_STICK_POS);
  }

  private static ArmorStand spawnArmorStandWithGlowSticks(GameTestHelper helper) {
    ArmorStand armorStand = spawnArmorStand(helper);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    for (Block glowStickBlock : List.of(getGlowStickBlock(), getBlock("glow_stick_red"))) {
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(glowStickBlock.asItem()));
      useOnArmorStand(player, armorStand);
    }

    return armorStand;
  }

  private static void useOnArmorStand(Player player, ArmorStand armorStand) {
    ArmorStandGlowSticks.interact(player, armorStand, InteractionHand.MAIN_HAND);
  }

  private static void setDisabledSlots(ArmorStand armorStand, int disabledSlots) {
    CompoundTag entityTag = armorStand.saveWithoutId(new CompoundTag());
    entityTag.putInt("DisabledSlots", disabledSlots);
    armorStand.load(entityTag);
  }

  private static JukeboxBlockEntity placeJukebox(GameTestHelper helper) {
    helper.setBlock(JUKEBOX_POS, Blocks.JUKEBOX);
    return (JukeboxBlockEntity) helper.getBlockEntity(JUKEBOX_POS);
  }

  private static void assertArmorStandDroppedGlowSticks(
      GameTestHelper helper, ArmorStand armorStand) {
    GameTestHelpers.assertTrue(
        helper,
        "A destroyed armor stand did not drop exactly the held glow sticks!",
        armorStand.isRemoved()
            && countDroppedItems(helper, getGlowStickBlock().asItem()) == 1
            && countDroppedItems(helper, getBlock("glow_stick_red").asItem()) == 1);
  }

  private static void assertDancing(
      GameTestHelper helper, ArmorStand armorStand, boolean expectedDancing) {
    GameTestHelpers.assertCondition(
        helper,
        expectedDancing
            ? "An armor stand with glow sticks does not dance to the music!"
            : "An armor stand dances without glow sticks or music!",
        ArmorStandDance.isDancing(armorStand) == expectedDancing);
  }

  private static void assertArmorStandLight(
      GameTestHelper helper, BlockPos lightPos, boolean expectedLight) {
    GameTestHelpers.assertCondition(
        helper,
        expectedLight
            ? "An armor stand with glow sticks does not light up its surroundings!"
            : "An armor stand without glow sticks leaves its light behind!",
        helper.getBlockState(lightPos).is(getBlock("glow_stick_light")) == expectedLight);
  }

  private static int countDroppedItems(GameTestHelper helper, Item item) {
    AABB searchArea = new AABB(helper.absolutePos(GLOW_STICK_POS)).inflate(3.0);
    int count = 0;
    for (ItemEntity itemEntity :
        helper.getLevel().getEntitiesOfClass(ItemEntity.class, searchArea)) {
      if (itemEntity.getItem().is(item)) {
        count += itemEntity.getItem().getCount();
      }
    }

    return count;
  }

  private static int findDroppedAge(GameTestHelper helper, Item item) {
    AABB searchArea = new AABB(helper.absolutePos(GLOW_STICK_POS)).inflate(3.0);
    return helper.getLevel().getEntitiesOfClass(ItemEntity.class, searchArea).stream()
        .map(ItemEntity::getItem)
        .filter(itemStack -> itemStack.is(item))
        .mapToInt(GlowStickItem::getAge)
        .findFirst()
        .orElse(-1);
  }

  private static ItemStack createAgedGlowStick() {
    ItemStack itemStack = new ItemStack(getGlowStickBlock().asItem());
    GlowStickItem.setAge(itemStack, AGE_BEFORE_PICKUP);
    return itemStack;
  }

  private static Block getBlock(String name) {
    return BuiltInRegistries.BLOCK.get(
        ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name));
  }

  private static Block getGlowStickBlock() {
    return getBlock("glow_stick_white");
  }

  private static EntityType<?> getGlowStickProjectileType() {
    return BuiltInRegistries.ENTITY_TYPE.get(
        ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "glow_stick_white"));
  }

  private static GlowStickProjectile spawnFallingGlowStickProjectile(GameTestHelper helper) {
    GlowStickProjectile glowStickProjectile =
        (GlowStickProjectile) helper.spawn(getGlowStickProjectileType(), UPPER_GLOW_STICK_POS);
    glowStickProjectile.setDeltaMovement(0.0, -0.5, 0.0);
    return glowStickProjectile;
  }

  private static int findPickedUpAge(Player player) {
    for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
      int age = GlowStickItem.getAge(player.getInventory().getItem(slot));
      if (age > 0) {
        return age;
      }
    }

    return 0;
  }
}
