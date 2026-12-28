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

package de.markusbordihn.glowsticks.client.renderer;

import de.markusbordihn.glowsticks.Constants;
import de.markusbordihn.glowsticks.data.GlowStickData;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;

public class GlowStickItemProperties {

  public static final ResourceLocation STEP =
      ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, GlowStickData.STEP_TAG);
  public static final ResourceLocation ACTIVATED =
      ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, GlowStickData.ACTIVATED_TAG);

  private GlowStickItemProperties() {}

  public static float getStep(
      ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int seed) {
    return GlowStickItem.getStep(itemStack);
  }

  public static float getActivated(
      ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int seed) {
    boolean looksActivated =
        GlowStickItem.isActivated(itemStack) || livingEntity instanceof ArmorStand;
    return looksActivated ? 1.0F : 0.0F;
  }
}
