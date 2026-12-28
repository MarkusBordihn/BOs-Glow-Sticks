package de.markusbordihn.glowsticks.gametest;

import de.markusbordihn.glowsticks.Constants;
import de.markusbordihn.glowsticks.item.GlowStickColor;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import de.markusbordihn.glowsticks.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

@SuppressWarnings("unused")
public class SmokeTest {

  private static final String STRUCTURE = "glow_sticks:gametest.3x3x3";
  private static final int MAX_TICKS = 100;
  private static final int EXTENDED_MAX_TICKS = 200;

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testModRegistered(GameTestHelper helper) {
    GameTestHelpers.assertTrue(
      helper,
      "Mod " + Constants.MOD_ID + " is not available!",
      FabricLoader.getInstance().isModLoaded(Constants.MOD_ID));
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickBreakDropsItem(GameTestHelper helper) {
    GlowStickTests.testGlowStickBreakDropsItem(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickDespawnScheduled(GameTestHelper helper) {
    GlowStickTests.testGlowStickDespawnScheduled(helper);
  }

  @GameTest(
    structure = STRUCTURE,
    maxTicks = MAX_TICKS,
    environment = TestEnvironments.GLOW_STICK_LIFETIME_VANISH)
  public void testGlowStickAgesAndVanishes(GameTestHelper helper) {
    GlowStickTests.testGlowStickAgesAndVanishes(helper);
  }

  @GameTest(
    structure = STRUCTURE,
    maxTicks = MAX_TICKS,
    environment = TestEnvironments.GLOW_STICK_LIFETIME_ZERO)
  public void testGlowStickNeverDespawnsWithZeroLifetime(GameTestHelper helper) {
    GlowStickTests.testGlowStickNeverDespawnsWithZeroLifetime(helper);
  }

  @GameTest(
    structure = STRUCTURE,
    maxTicks = MAX_TICKS,
    environment = TestEnvironments.GLOW_STICK_LIFETIME_DROPS)
  public void testGlowStickDropsOnDespawnWhenEnabled(GameTestHelper helper) {
    GlowStickTests.testGlowStickDropsOnDespawnWhenEnabled(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testCreativeGlowStickDropsCreativeItem(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickDropsCreativeItem(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testLightLevelFadesEvenly(GameTestHelper helper) {
    GlowStickTests.testLightLevelFadesEvenly(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickPickup(GameTestHelper helper) {
    GlowStickTests.testGlowStickPickup(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickPlacement(GameTestHelper helper) {
    GlowStickTests.testGlowStickPlacement(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickPlacedInWaterIsWaterlogged(GameTestHelper helper) {
    GlowStickTests.testGlowStickPlacedInWaterIsWaterlogged(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickLightsUpWithoutRedstone(GameTestHelper helper) {
    GlowStickTests.testGlowStickLightsUpWithoutRedstone(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickLightDimsWithAge(GameTestHelper helper) {
    GlowStickTests.testGlowStickLightDimsWithAge(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testRedstoneSignalLightsGlowStickFully(GameTestHelper helper) {
    GlowStickTests.testRedstoneSignalLightsGlowStickFully(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testUnpoweredRedstoneTurnsGlowStickOff(GameTestHelper helper) {
    GlowStickTests.testUnpoweredRedstoneTurnsGlowStickOff(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = EXTENDED_MAX_TICKS)
  public void testGlowStickLightFollowsEverySignalStrength(GameTestHelper helper) {
    GlowStickTests.testGlowStickLightFollowsEverySignalStrength(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickKeepsBrightnessWhenRedstoneIsRemoved(GameTestHelper helper) {
    GlowStickTests.testGlowStickKeepsBrightnessWhenRedstoneIsRemoved(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testCreativeGlowStickFollowsRedstone(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickFollowsRedstone(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testRedstoneChainWithoutSignal(GameTestHelper helper) {
    GlowStickTests.testRedstoneChainWithoutSignal(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testRedstoneChainReleasedWhenSourceRemoved(GameTestHelper helper) {
    GlowStickTests.testRedstoneChainReleasedWhenSourceRemoved(helper);
  }

  @GameTest(
    structure = STRUCTURE,
    maxTicks = MAX_TICKS,
    environment = TestEnvironments.GLOW_STICK_REDSTONE_FREEZE)
  public void testRedstoneFreezesLifetime(GameTestHelper helper) {
    GlowStickTests.testRedstoneFreezesLifetime(helper);
  }

  @GameTest(
    structure = STRUCTURE,
    maxTicks = MAX_TICKS,
    environment = TestEnvironments.GLOW_STICK_REDSTONE_RECHARGE)
  public void testRedstoneRechargesGlowStick(GameTestHelper helper) {
    GlowStickTests.testRedstoneRechargesGlowStick(helper);
  }

  @GameTest(
    structure = STRUCTURE,
    maxTicks = MAX_TICKS,
    environment = TestEnvironments.GLOW_STICK_CHAIN_LIMIT)
  public void testChainLimitStopsPropagation(GameTestHelper helper) {
    GlowStickTests.testChainLimitStopsPropagation(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickStillFalls(GameTestHelper helper) {
    GlowStickTests.testGlowStickStillFalls(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testGlowStickKeepsAgeAfterFalling(GameTestHelper helper) {
    GlowStickTests.testGlowStickKeepsAgeAfterFalling(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testControlledGlowStickReleasedAfterFalling(GameTestHelper helper) {
    GlowStickTests.testControlledGlowStickReleasedAfterFalling(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testUsedGlowStickStacksWithUnusedOne(GameTestHelper helper) {
    GlowStickTests.testUsedGlowStickStacksWithUnusedOne(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testThrownGlowStickKeepsTorch(GameTestHelper helper) {
    GlowStickTests.testThrownGlowStickKeepsTorch(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testThrownGlowStickRespectsAdventureMode(GameTestHelper helper) {
    GlowStickTests.testThrownGlowStickRespectsAdventureMode(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testThrownGlowStickKeepsFacingAfterReload(GameTestHelper helper) {
    GlowStickTests.testThrownGlowStickKeepsFacingAfterReload(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testFallingLightTrailSkipsFlowingWater(GameTestHelper helper) {
    GlowStickTests.testFallingLightTrailSkipsFlowingWater(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testFlowingLavaIsDetected(GameTestHelper helper) {
    GlowStickTests.testFlowingLavaIsDetected(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testLegacyGlowStickTagsAreRemoved(GameTestHelper helper) {
    GlowStickTests.testLegacyGlowStickTagsAreRemoved(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testLightBlockCanBeBuiltInto(GameTestHelper helper) {
    GlowStickTests.testLightBlockCanBeBuiltInto(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testCreativeGlowStickReplacesGrass(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickReplacesGrass(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testCreativeGlowStickVariantChangeIsFree(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickVariantChangeIsFree(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testCrackingGlowStickKeepsHandSteady(GameTestHelper helper) {
    Item glowStickItem = ModItems.getGlowStickItem(GlowStickColor.WHITE);
    ItemStack crackingStack = new ItemStack(glowStickItem);
    GlowStickItem.setStep(crackingStack, 1);
    GameTestHelpers.assertTrue(
      helper,
      "Cracking a glow stick replays the equip animation on every step!",
      !glowStickItem.allowComponentsUpdateAnimation(
        helper.makeMockPlayer(GameType.SURVIVAL),
        InteractionHand.MAIN_HAND,
        new ItemStack(glowStickItem),
        crackingStack));
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testReplacedGlowStickStaysWaterlogged(GameTestHelper helper) {
    GlowStickTests.testReplacedGlowStickStaysWaterlogged(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testRecoloredCreativeGlowStickStaysWaterlogged(GameTestHelper helper) {
    GlowStickTests.testRecoloredCreativeGlowStickStaysWaterlogged(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testArmorStandHoldsTwoGlowSticks(GameTestHelper helper) {
    GlowStickTests.testArmorStandHoldsTwoGlowSticks(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testArmorStandReturnsGlowSticks(GameTestHelper helper) {
    GlowStickTests.testArmorStandReturnsGlowSticks(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testBrokenArmorStandDropsGlowSticks(GameTestHelper helper) {
    GlowStickTests.testBrokenArmorStandDropsGlowSticks(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testKilledArmorStandDropsGlowSticks(GameTestHelper helper) {
    GlowStickTests.testKilledArmorStandDropsGlowSticks(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testArmorStandDancesOnlyToMusic(GameTestHelper helper) {
    GlowStickTests.testArmorStandDancesOnlyToMusic(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testArmorStandLightLastsWhileHoldingGlowSticks(GameTestHelper helper) {
    GlowStickTests.testArmorStandLightLastsWhileHoldingGlowSticks(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testMarkerArmorStandLightDoesNotFlicker(GameTestHelper helper) {
    GlowStickTests.testMarkerArmorStandLightDoesNotFlicker(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testArmorStandNeedsOnlyMusicAfterSecondGlowStick(GameTestHelper helper) {
    GlowStickTests.testArmorStandNeedsOnlyMusicAfterSecondGlowStick(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testLockedArmorStandSlotsKeepTheirGlowSticks(GameTestHelper helper) {
    GlowStickTests.testLockedArmorStandSlotsKeepTheirGlowSticks(helper);
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testLoaderEventGivesGlowStickToArmorStand(GameTestHelper helper) {
    GlowStickTests.testLoaderEventGivesGlowStickToArmorStand(
        helper,
        (player, armorStand) ->
            UseEntityCallback.EVENT
                .invoker()
                .interact(player, player.level(), InteractionHand.MAIN_HAND, armorStand, null));
  }

  @GameTest(structure = STRUCTURE, maxTicks = MAX_TICKS)
  public void testCreativeRecipeFollowsConfig(GameTestHelper helper) {
    GlowStickTests.testCreativeRecipeFollowsConfig(helper);
  }
}
