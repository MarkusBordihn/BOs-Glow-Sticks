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

package de.markusbordihn.glowsticks.clienttest;

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandDance;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Runs without any user input: {@code ./gradlew :<Loader>:runClientTest}. With {@code
 * -PclientTestGuest} the world is opened to the network and waits for a second client, started by
 * {@code ./gradlew :<Loader>:runClientTestGuest}.
 */
public abstract class ClientTest extends ClientTestScript {

  protected static final int PORT = 25599;
  protected static final BlockPos NO_STICK_POS = new BlockPos(0, -60, 0);
  protected static final BlockPos ONE_STICK_POS = new BlockPos(2, -60, 0);
  protected static final BlockPos TWO_STICKS_POS = new BlockPos(4, -60, 0);
  protected static final String FRONT_VIEW = "2.5 -60 4.5 180 10";
  protected static final String SIDE_VIEW = "7.5 -60 2.5 113 10";

  public static ClientTestScript create() {
    return Boolean.getBoolean("glowSticks.clientTest.guest")
        ? new GuestClientTest()
        : new HostClientTest();
  }

  protected void waitForMenu() {
    this.waitFor(
        "Menu",
        () ->
            this.minecraft.gui.overlay() == null
                && this.minecraft.gui.screen() != null
                && this.minecraft.level == null);
    this.run("Prepare options", this::prepareOptions);
  }

  protected void waitForWorld() {
    this.waitFor(
        "World",
        () ->
            this.minecraft.level != null
                && this.minecraft.player != null
                && this.minecraft.gui.screen() == null);
  }

  protected void setHudHidden(boolean hidden) {
    if (this.minecraft.gui.hud.isHidden() != hidden) {
      this.minecraft.gui.hud.toggle();
    }
  }

  // Hud has no getter for the action bar text.
  protected Component getOverlayMessage() {
    try {
      Field overlayMessage = Hud.class.getDeclaredField("overlayMessageString");
      overlayMessage.setAccessible(true);
      return (Component) overlayMessage.get(this.minecraft.gui.hud);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private void prepareOptions() {
    this.minecraft.options.pauseOnLostFocus = false;
    this.setHudHidden(true);
    this.minecraft.options.renderDistance().set(5);
    this.minecraft.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
    this.minecraft.getTutorial().setStep(TutorialSteps.NONE);
  }

  protected Path getWorldPath(String worldName) {
    return this.minecraft.getLevelSource().getBaseDir().resolve(worldName);
  }

  protected ArmorStand getArmorStand(BlockPos blockPos) {
    List<ArmorStand> armorStands =
        this.minecraft.level.getEntitiesOfClass(ArmorStand.class, new AABB(blockPos).inflate(0.4));
    return armorStands.isEmpty() ? null : armorStands.get(0);
  }

  protected boolean isDancing(BlockPos blockPos) {
    ArmorStand armorStand = this.getArmorStand(blockPos);
    return armorStand != null && ArmorStandDance.isDancing(armorStand);
  }

  protected boolean holds(BlockPos blockPos, String mainHandItem, String offhandItem) {
    ArmorStand armorStand = this.getArmorStand(blockPos);
    return armorStand != null
        && isItem(armorStand.getMainHandItem(), mainHandItem)
        && isItem(armorStand.getOffhandItem(), offhandItem);
  }

  protected boolean isPlayerHolding(String item, int count) {
    ItemStack itemStack = this.minecraft.player.getMainHandItem();
    return isItem(itemStack, item) && itemStack.getCount() == count;
  }

  protected int countDroppedItems(String item) {
    int count = 0;
    for (ItemEntity itemEntity :
        this.minecraft.level.getEntitiesOfClass(
            ItemEntity.class, new AABB(TWO_STICKS_POS).inflate(4.0))) {
      if (isItem(itemEntity.getItem(), item)) {
        count += itemEntity.getItem().getCount();
      }
    }

    return count;
  }

  protected boolean isWaterloggedBlock(BlockPos blockPos, String block) {
    BlockState blockState = this.minecraft.level.getBlockState(blockPos);
    return BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).toString().equals(block)
        && blockState.getFluidState().isSource();
  }

  private static boolean isItem(ItemStack itemStack, String item) {
    return item.isEmpty()
        ? itemStack.isEmpty()
        : BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString().equals(item);
  }
}
