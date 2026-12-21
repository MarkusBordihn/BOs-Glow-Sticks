package de.markusbordihn.glowsticks.gametest;

import de.markusbordihn.glowsticks.Constants;
import de.markusbordihn.glowsticks.item.GlowStickColor;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import de.markusbordihn.glowsticks.item.ModItems;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class SmokeTest {

  private SmokeTest() {
  }

  public static void testModRegistered(GameTestHelper helper) {
    GameTestHelpers.assertTrue(
      helper,
      "Mod " + Constants.MOD_ID + " is not available!",
      ModList.get().isLoaded(Constants.MOD_ID));
  }

  public static void testCrackingGlowStickKeepsHandSteady(GameTestHelper helper) {
    Item glowStickItem = ModItems.getGlowStickItem(GlowStickColor.WHITE).get();
    ItemStack crackingStack = new ItemStack(glowStickItem);
    GlowStickItem.setStep(crackingStack, 1);
    GameTestHelpers.assertTrue(
      helper,
      "Cracking a glow stick replays the equip animation on every step!",
      !glowStickItem.shouldCauseReequipAnimation(
        new ItemStack(glowStickItem), crackingStack, false));
  }

  public static void testLoaderEventGivesGlowStickToArmorStand(GameTestHelper helper) {
    GlowStickTests.testLoaderEventGivesGlowStickToArmorStand(
        helper,
        (player, armorStand) ->
            NeoForge.EVENT_BUS.post(
                new PlayerInteractEvent.EntityInteractSpecific(
                    player, InteractionHand.MAIN_HAND, armorStand, armorStand.position())));
  }
}
