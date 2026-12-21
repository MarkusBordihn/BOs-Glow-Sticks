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

package de.markusbordihn.glowsticks.entity;

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandDance;
import de.markusbordihn.glowsticks.entity.decoration.ArmorStandGlowSticks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;

public class ArmorStandEvents {

  private ArmorStandEvents() {}

  public static void registerEvents() {
    UseEntityCallback.EVENT.register(
        (player, level, hand, entity, hitResult) -> handleUseEntity(player, hand, entity));
    ServerEntityEvents.ENTITY_UNLOAD.register(
        (entity, level) -> ArmorStandGlowSticks.dropRemainingGlowSticks(entity));
    ServerTickEvents.END_LEVEL_TICK.register(ArmorStandDance::tick);
  }

  private static InteractionResult handleUseEntity(
      Player player, InteractionHand hand, Entity entity) {
    SwingAnimation swingAnimation = player.getItemInHand(hand).getInteractAnimation();
    InteractionResult interactionResult = ArmorStandGlowSticks.interact(player, entity, hand);
    if (interactionResult.consumesAction()) {
      // Fabric API 0.169.3 skips the vanilla swing when the callback handles the interaction.
      player.swingAndResetAttackStrength(hand, swingAnimation, true);
    }

    return interactionResult;
  }
}
