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

package de.markusbordihn.glowsticks.item;

import de.markusbordihn.glowsticks.block.ModBlocks;
import de.markusbordihn.glowsticks.entity.ModEntity;
import de.markusbordihn.glowsticks.entity.projectile.GlowStickProjectile;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GlowStickItemWrapper extends GlowStickItem {

  public GlowStickItemWrapper(Properties properties, GlowStickColor glowStickColor) {
    super(properties, () -> ModBlocks.getGlowStickBlock(glowStickColor), glowStickColor);
  }

  @Override
  public GlowStickProjectile getGlowStickEntity(Level level, LivingEntity entity) {
    return new GlowStickProjectile(
      ModEntity.getGlowStickEntity(this.getGlowStickColor()),
      level,
      entity,
      this.getGlowStickColor(),
      () -> ModBlocks.getGlowStickBlock(this.getGlowStickColor()),
      () -> ModItems.getGlowStickItem(this.getGlowStickColor()),
      () -> ModBlocks.GLOW_STICK_LIGHT,
      () -> ModBlocks.GLOW_STICK_LIGHT_WATER);
  }

  @Override
  public boolean allowComponentsUpdateAnimation(
    Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
    return false;
  }
}
