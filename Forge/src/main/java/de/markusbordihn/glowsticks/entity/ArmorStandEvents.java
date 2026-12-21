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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class ArmorStandEvents {

  private ArmorStandEvents() {}

  @SubscribeEvent
  public static void handleEntityInteract(final PlayerInteractEvent.EntityInteractSpecific event) {
    InteractionResult interactionResult =
        ArmorStandGlowSticks.interact(event.getEntity(), event.getTarget(), event.getHand());
    if (interactionResult != InteractionResult.PASS) {
      event.setCancellationResult(interactionResult);
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void handleEntityLeaveLevel(final EntityLeaveLevelEvent event) {
    ArmorStandGlowSticks.dropRemainingGlowSticks(event.getEntity());
  }

  @SubscribeEvent
  public static void handleLevelTick(final TickEvent.LevelTickEvent event) {
    if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel serverLevel) {
      ArmorStandDance.tick(serverLevel);
    }
  }
}
