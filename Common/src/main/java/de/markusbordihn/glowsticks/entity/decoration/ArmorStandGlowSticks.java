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

package de.markusbordihn.glowsticks.entity.decoration;

import de.markusbordihn.glowsticks.Constants;
import de.markusbordihn.glowsticks.item.CreativeGlowStickItem;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.TagValueOutput;

public class ArmorStandGlowSticks {

  private static final String ADDED_ARMS_TAG = Constants.MOD_ID + ".added_arms";
  private static final String DISABLED_SLOTS_TAG = "DisabledSlots";
  public static final String NEEDS_MUSIC_MESSAGE = "text.glow_sticks.armor_stand.needs_music";
  private static final double MAIN_HAND_NOTE_COLOR = 6 / 24.0;
  private static final double OFF_HAND_NOTE_COLOR = 18 / 24.0;
  private static final double NOTE_HEIGHT_ABOVE_HEAD = 0.3;
  private static final int TAKE_LOCK_BIT_OFFSET = 8;
  private static final int PLACE_LOCK_BIT_OFFSET = 16;

  private ArmorStandGlowSticks() {}

  /**
   * Has to be called before {@link ArmorStand#interactAt}, which rejects hand items without arms
   * and never reaches the item. The client always falls through, so that vanilla sends the packet.
   */
  public static InteractionResult interact(Player player, Entity entity, InteractionHand hand) {
    if (player.isSpectator()
        || !(entity instanceof ArmorStand armorStand)
        || armorStand.isMarker()) {
      return InteractionResult.PASS;
    }

    ItemStack itemStack = player.getItemInHand(hand);
    if (player.level().isClientSide()) {
      if (isGlowStick(itemStack)) {
        showGlowStickFeedback(player, armorStand);
      }
      return InteractionResult.PASS;
    }

    if (isGlowStick(itemStack)) {
      return giveGlowStick(player, armorStand, itemStack);
    }

    if (itemStack.isEmpty() && player.isShiftKeyDown()) {
      return takeGlowStick(player, armorStand, hand);
    }

    return InteractionResult.PASS;
  }

  private static InteractionResult giveGlowStick(
      Player player, ArmorStand armorStand, ItemStack itemStack) {
    EquipmentSlot freeSlot = getFreeHandSlot(armorStand);
    if (freeSlot == null || isHandSlotLocked(armorStand, freeSlot, PLACE_LOCK_BIT_OFFSET)) {
      return InteractionResult.PASS;
    }

    if (!armorStand.showArms()) {
      armorStand.setShowArms(true);
      armorStand.addTag(ADDED_ARMS_TAG);
    }
    ItemStack glowStick;
    if (player.getAbilities().instabuild) {
      glowStick = itemStack.copyWithCount(1);
    } else {
      glowStick = itemStack.split(1);
    }
    armorStand.setItemSlot(freeSlot, glowStick);
    if (armorStand.level() instanceof ServerLevel serverLevel) {
      ArmorStandLight.placeLight(serverLevel, armorStand);
    }
    return InteractionResult.SUCCESS_SERVER;
  }

  private static void showGlowStickFeedback(Player player, ArmorStand armorStand) {
    EquipmentSlot freeSlot = getFreeHandSlot(armorStand);
    if (freeSlot == null) {
      return;
    }

    boolean isMainHand = freeSlot == EquipmentSlot.MAINHAND;
    armorStand
        .level()
        .addParticle(
            ParticleTypes.NOTE,
            armorStand.getX(),
            armorStand.getY() + armorStand.getBbHeight() + NOTE_HEIGHT_ABOVE_HEAD,
            armorStand.getZ(),
            isMainHand ? MAIN_HAND_NOTE_COLOR : OFF_HAND_NOTE_COLOR,
            0.0,
            0.0);
    if (needsOnlyMusicAfterNextGlowStick(armorStand)) {
      player.displayClientMessage(Component.translatable(NEEDS_MUSIC_MESSAGE), true);
    }
  }

  public static boolean needsOnlyMusicAfterNextGlowStick(ArmorStand armorStand) {
    return getFreeHandSlot(armorStand) != null
        && isHoldingGlowStick(armorStand)
        && !ArmorStandDance.isDancing(armorStand);
  }

  private static InteractionResult takeGlowStick(
      Player player, ArmorStand armorStand, InteractionHand hand) {
    EquipmentSlot glowStickSlot =
        isHoldingGlowStick(armorStand, EquipmentSlot.OFFHAND)
            ? EquipmentSlot.OFFHAND
            : EquipmentSlot.MAINHAND;
    if (!isHoldingGlowStick(armorStand, glowStickSlot)
        || isHandSlotLocked(armorStand, glowStickSlot, TAKE_LOCK_BIT_OFFSET)) {
      return InteractionResult.PASS;
    }

    ItemStack glowStick = armorStand.getItemBySlot(glowStickSlot);
    armorStand.setItemSlot(glowStickSlot, ItemStack.EMPTY);
    player.setItemInHand(hand, glowStick);
    removeAddedArms(armorStand);
    return InteractionResult.SUCCESS_SERVER;
  }

  public static void removeAddedArms(ArmorStand armorStand) {
    if (armorStand.getTags().contains(ADDED_ARMS_TAG)
        && armorStand.getMainHandItem().isEmpty()
        && armorStand.getOffhandItem().isEmpty()) {
      armorStand.setShowArms(false);
      armorStand.removeTag(ADDED_ARMS_TAG);
    }
  }

  /**
   * Vanilla drops and clears the held items itself, except when the armor stand is broken in
   * creative mode or removed by a command.
   */
  public static void dropRemainingGlowSticks(Entity entity) {
    if (entity.level().isClientSide()
        || entity.getRemovalReason() != Entity.RemovalReason.KILLED
        || !(entity instanceof ArmorStand armorStand)) {
      return;
    }

    for (InteractionHand hand : InteractionHand.values()) {
      ItemStack itemStack = armorStand.getItemInHand(hand);
      if (isGlowStick(itemStack)) {
        armorStand.setItemInHand(hand, ItemStack.EMPTY);
        Block.popResource(armorStand.level(), armorStand.blockPosition().above(), itemStack);
      }
    }
  }

  public static boolean isHoldingGlowStick(ArmorStand armorStand) {
    return isHoldingGlowStick(armorStand, EquipmentSlot.MAINHAND)
        || isHoldingGlowStick(armorStand, EquipmentSlot.OFFHAND);
  }

  public static boolean isHoldingGlowStick(ArmorStand armorStand, EquipmentSlot handSlot) {
    return isGlowStick(armorStand.getItemBySlot(handSlot));
  }

  private static boolean isGlowStick(ItemStack itemStack) {
    return itemStack.getItem() instanceof GlowStickItem
        || itemStack.getItem() instanceof CreativeGlowStickItem;
  }

  private static EquipmentSlot getFreeHandSlot(ArmorStand armorStand) {
    if (armorStand.getMainHandItem().isEmpty()) {
      return EquipmentSlot.MAINHAND;
    }

    return armorStand.getOffhandItem().isEmpty() ? EquipmentSlot.OFFHAND : null;
  }

  // Same bits as the private ArmorStand#isDisabled and ArmorStand#swapItem in vanilla 1.21.11.
  private static boolean isHandSlotLocked(
      ArmorStand armorStand, EquipmentSlot handSlot, int lockBitOffset) {
    TagValueOutput valueOutput = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
    armorStand.saveWithoutId(valueOutput);
    int disabledSlots = valueOutput.buildResult().getIntOr(DISABLED_SLOTS_TAG, 0);
    return (disabledSlots
            & (1 << handSlot.getFilterBit(0) | 1 << handSlot.getFilterBit(lockBitOffset)))
        != 0;
  }
}
