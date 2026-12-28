package de.markusbordihn.glowsticks.gametest;

import de.markusbordihn.glowsticks.Constants;
import de.markusbordihn.glowsticks.item.GlowStickColor;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import de.markusbordihn.glowsticks.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

@SuppressWarnings("unused")
public class SmokeTest {

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testModRegistered(GameTestHelper helper) {
    GameTestHelpers.assertTrue(
        helper,
        "Mod " + Constants.MOD_ID + " is not available!",
        FabricLoader.getInstance().isModLoaded(Constants.MOD_ID));
    helper.succeed();
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickBreakDropsItem(GameTestHelper helper) {
    GlowStickTests.testGlowStickBreakDropsItem(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickDespawnScheduled(GameTestHelper helper) {
    GlowStickTests.testGlowStickDespawnScheduled(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", batch = "glowStickLifetimeVanish")
  public void testGlowStickAgesAndVanishes(GameTestHelper helper) {
    GlowStickTests.testGlowStickAgesAndVanishes(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", batch = "glowStickLifetimeZero")
  public void testGlowStickNeverDespawnsWithZeroLifetime(GameTestHelper helper) {
    GlowStickTests.testGlowStickNeverDespawnsWithZeroLifetime(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", batch = "glowStickLifetimeDrops")
  public void testGlowStickDropsOnDespawnWhenEnabled(GameTestHelper helper) {
    GlowStickTests.testGlowStickDropsOnDespawnWhenEnabled(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testCreativeGlowStickDropsCreativeItem(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickDropsCreativeItem(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testLightLevelFadesEvenly(GameTestHelper helper) {
    GlowStickTests.testLightLevelFadesEvenly(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickPickup(GameTestHelper helper) {
    GlowStickTests.testGlowStickPickup(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickPlacement(GameTestHelper helper) {
    GlowStickTests.testGlowStickPlacement(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickPlacedInWaterIsWaterlogged(GameTestHelper helper) {
    GlowStickTests.testGlowStickPlacedInWaterIsWaterlogged(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickLightsUpWithoutRedstone(GameTestHelper helper) {
    GlowStickTests.testGlowStickLightsUpWithoutRedstone(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickLightDimsWithAge(GameTestHelper helper) {
    GlowStickTests.testGlowStickLightDimsWithAge(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testRedstoneSignalLightsGlowStickFully(GameTestHelper helper) {
    GlowStickTests.testRedstoneSignalLightsGlowStickFully(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testUnpoweredRedstoneTurnsGlowStickOff(GameTestHelper helper) {
    GlowStickTests.testUnpoweredRedstoneTurnsGlowStickOff(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", timeoutTicks = 200)
  public void testGlowStickLightFollowsEverySignalStrength(GameTestHelper helper) {
    GlowStickTests.testGlowStickLightFollowsEverySignalStrength(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickKeepsBrightnessWhenRedstoneIsRemoved(GameTestHelper helper) {
    GlowStickTests.testGlowStickKeepsBrightnessWhenRedstoneIsRemoved(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testCreativeGlowStickFollowsRedstone(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickFollowsRedstone(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testRedstoneChainWithoutSignal(GameTestHelper helper) {
    GlowStickTests.testRedstoneChainWithoutSignal(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testRedstoneChainReleasedWhenSourceRemoved(GameTestHelper helper) {
    GlowStickTests.testRedstoneChainReleasedWhenSourceRemoved(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", batch = "glowStickRedstoneFreeze")
  public void testRedstoneFreezesLifetime(GameTestHelper helper) {
    GlowStickTests.testRedstoneFreezesLifetime(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", batch = "glowStickRedstoneRecharge")
  public void testRedstoneRechargesGlowStick(GameTestHelper helper) {
    GlowStickTests.testRedstoneRechargesGlowStick(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3", batch = "glowStickChainLimit")
  public void testChainLimitStopsPropagation(GameTestHelper helper) {
    GlowStickTests.testChainLimitStopsPropagation(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickStillFalls(GameTestHelper helper) {
    GlowStickTests.testGlowStickStillFalls(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testGlowStickKeepsAgeAfterFalling(GameTestHelper helper) {
    GlowStickTests.testGlowStickKeepsAgeAfterFalling(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testControlledGlowStickReleasedAfterFalling(GameTestHelper helper) {
    GlowStickTests.testControlledGlowStickReleasedAfterFalling(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testUsedGlowStickStacksWithUnusedOne(GameTestHelper helper) {
    GlowStickTests.testUsedGlowStickStacksWithUnusedOne(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testThrownGlowStickKeepsTorch(GameTestHelper helper) {
    GlowStickTests.testThrownGlowStickKeepsTorch(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testThrownGlowStickRespectsAdventureMode(GameTestHelper helper) {
    GlowStickTests.testThrownGlowStickRespectsAdventureMode(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testThrownGlowStickKeepsFacingAfterReload(GameTestHelper helper) {
    GlowStickTests.testThrownGlowStickKeepsFacingAfterReload(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testFallingLightTrailSkipsFlowingWater(GameTestHelper helper) {
    GlowStickTests.testFallingLightTrailSkipsFlowingWater(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testLegacyGlowStickTagsAreRemoved(GameTestHelper helper) {
    GlowStickTests.testLegacyGlowStickTagsAreRemoved(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testLightBlockCanBeBuiltInto(GameTestHelper helper) {
    GlowStickTests.testLightBlockCanBeBuiltInto(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testCreativeGlowStickReplacesGrass(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickReplacesGrass(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testCreativeGlowStickVariantChangeIsFree(GameTestHelper helper) {
    GlowStickTests.testCreativeGlowStickVariantChangeIsFree(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testReplacedGlowStickStaysWaterlogged(GameTestHelper helper) {
    GlowStickTests.testReplacedGlowStickStaysWaterlogged(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testRecoloredCreativeGlowStickStaysWaterlogged(GameTestHelper helper) {
    GlowStickTests.testRecoloredCreativeGlowStickStaysWaterlogged(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testArmorStandHoldsTwoGlowSticks(GameTestHelper helper) {
    GlowStickTests.testArmorStandHoldsTwoGlowSticks(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testArmorStandReturnsGlowSticks(GameTestHelper helper) {
    GlowStickTests.testArmorStandReturnsGlowSticks(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testBrokenArmorStandDropsGlowSticks(GameTestHelper helper) {
    GlowStickTests.testBrokenArmorStandDropsGlowSticks(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testKilledArmorStandDropsGlowSticks(GameTestHelper helper) {
    GlowStickTests.testKilledArmorStandDropsGlowSticks(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testArmorStandDancesOnlyToMusic(GameTestHelper helper) {
    GlowStickTests.testArmorStandDancesOnlyToMusic(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testArmorStandLightLastsWhileHoldingGlowSticks(GameTestHelper helper) {
    GlowStickTests.testArmorStandLightLastsWhileHoldingGlowSticks(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testMarkerArmorStandLightDoesNotFlicker(GameTestHelper helper) {
    GlowStickTests.testMarkerArmorStandLightDoesNotFlicker(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testArmorStandNeedsOnlyMusicAfterSecondGlowStick(GameTestHelper helper) {
    GlowStickTests.testArmorStandNeedsOnlyMusicAfterSecondGlowStick(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testLockedArmorStandSlotsKeepTheirGlowSticks(GameTestHelper helper) {
    GlowStickTests.testLockedArmorStandSlotsKeepTheirGlowSticks(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testLoaderEventGivesGlowStickToArmorStand(GameTestHelper helper) {
    GlowStickTests.testLoaderEventGivesGlowStickToArmorStand(
        helper,
        (player, armorStand) ->
            UseEntityCallback.EVENT
                .invoker()
                .interact(player, player.level(), InteractionHand.MAIN_HAND, armorStand, null));
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testFlowingLavaIsDetected(GameTestHelper helper) {
    GlowStickTests.testFlowingLavaIsDetected(helper);
  }

  @GameTest(template = "glow_sticks:gametest.3x3x3")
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

  @GameTest(template = "glow_sticks:gametest.3x3x3")
  public void testCreativeRecipeFollowsConfig(GameTestHelper helper) {
    GlowStickTests.testCreativeRecipeFollowsConfig(helper);
  }
}
