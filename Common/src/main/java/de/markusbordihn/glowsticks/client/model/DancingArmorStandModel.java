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

package de.markusbordihn.glowsticks.client.model;

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandDance;
import de.markusbordihn.glowsticks.entity.decoration.ArmorStandGlowSticks;
import net.minecraft.client.model.ArmorStandModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;

public class DancingArmorStandModel extends ArmorStandModel {

  public DancingArmorStandModel(ModelPart modelPart) {
    super(modelPart);
  }

  @Override
  public void setupAnim(
      ArmorStand armorStand,
      float limbSwing,
      float limbSwingAmount,
      float ageInTicks,
      float headYaw,
      float headPitch) {
    super.setupAnim(armorStand, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch);
    if (!ArmorStandDance.isDancing(armorStand)) {
      return;
    }

    float swingAngle =
        ArmorStandDance.getSwingAngle(
            armorStand.level().getGameTime(), ageInTicks - armorStand.tickCount);
    if (ArmorStandGlowSticks.isHoldingGlowStick(armorStand, EquipmentSlot.MAINHAND)) {
      this.rightArm.xRot += swingAngle;
    }
    if (ArmorStandGlowSticks.isHoldingGlowStick(armorStand, EquipmentSlot.OFFHAND)) {
      this.leftArm.xRot -= swingAngle;
    }
  }
}
