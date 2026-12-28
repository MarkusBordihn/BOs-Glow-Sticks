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

package de.markusbordihn.glowsticks.block;

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandLight;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GlowStickLightBlock extends Block {

  protected static final VoxelShape SHAPE = Block.box(7.5, 7.5, 7.5, 8.5, 8.5, 8.5);
  private static final int LIFETIME_TICKS = 12;

  public GlowStickLightBlock(Properties properties) {
    super(properties);
  }

  public static boolean isWaterSource(BlockState blockState) {
    return blockState.is(Blocks.WATER) && blockState.getFluidState().isSource();
  }

  public void scheduleTick(final Level level, final BlockPos blockPos) {
    this.scheduleTick(level, blockPos, 0);
  }

  public void scheduleTick(
      final Level level, final BlockPos blockPos, final int additionalLifetimeTicks) {
    if (!level.getBlockTicks().hasScheduledTick(blockPos, this)) {
      level.scheduleTick(blockPos, this, LIFETIME_TICKS + additionalLifetimeTicks);
    }
  }

  @Override
  public VoxelShape getShape(
      BlockState blockState,
      BlockGetter blockGetter,
      BlockPos blockPos,
      CollisionContext collisionContext) {
    return SHAPE;
  }

  @Override
  public void setPlacedBy(
      Level level,
      BlockPos blockPos,
      BlockState blockState,
      LivingEntity placer,
      ItemStack itemStack) {
    this.scheduleTick(level, blockPos);
  }

  @Override
  public void tick(
      BlockState blockState, ServerLevel level, BlockPos blockPos, RandomSource random) {
    if (ArmorStandLight.isLitByArmorStand(level, blockPos)) {
      this.scheduleTick(level, blockPos);
      return;
    }

    level.setBlockAndUpdate(blockPos, this.getExpiredState(blockState));
  }

  @Override
  public void randomTick(
      BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource random) {
    this.scheduleTick(serverLevel, blockPos);
  }

  protected BlockState getExpiredState(BlockState blockState) {
    return Blocks.AIR.defaultBlockState();
  }
}
