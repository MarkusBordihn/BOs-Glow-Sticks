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
package de.markusbordihn.glowsticks.mixin;

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandDance;
import de.markusbordihn.glowsticks.entity.decoration.ArmorStandGlowSticks;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.core.Rotations;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// BuiltInClientRegistries.ENTITY_RENDERER rejects a second renderer for the vanilla armor stand.
@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandRendererMixin {

  @Inject(
      method =
          "extractRenderState(Lnet/minecraft/world/entity/decoration/ArmorStand;"
              + "Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;F)V",
      at = @At("TAIL"))
  private void swingArmsWhileDancing(
      ArmorStand armorStand,
      ArmorStandRenderState renderState,
      float partialTick,
      CallbackInfo callbackInfo) {
    if (!ArmorStandDance.isDancing(armorStand)) {
      return;
    }

    float swingDegrees =
        ArmorStandDance.getSwingDegrees(armorStand.level().getGameTime(), partialTick);
    if (ArmorStandGlowSticks.isHoldingGlowStick(armorStand, EquipmentSlot.MAINHAND)) {
      renderState.rightArmPose = swing(renderState.rightArmPose, swingDegrees);
    }
    if (ArmorStandGlowSticks.isHoldingGlowStick(armorStand, EquipmentSlot.OFFHAND)) {
      renderState.leftArmPose = swing(renderState.leftArmPose, -swingDegrees);
    }
  }

  private static Rotations swing(Rotations armPose, float swingDegrees) {
    return new Rotations(armPose.x() + swingDegrees, armPose.y(), armPose.z());
  }
}
