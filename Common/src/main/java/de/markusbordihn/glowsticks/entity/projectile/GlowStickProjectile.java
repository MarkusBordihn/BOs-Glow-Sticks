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

package de.markusbordihn.glowsticks.entity.projectile;

import de.markusbordihn.glowsticks.block.GlowStickBlock;
import de.markusbordihn.glowsticks.block.GlowStickLightBlock;
import de.markusbordihn.glowsticks.block.glowstick.BlockStateManager;
import de.markusbordihn.glowsticks.block.glowstick.LavaInteraction;
import de.markusbordihn.glowsticks.block.glowstick.PlacementSounds;
import de.markusbordihn.glowsticks.block.glowstick.RedstoneCapable;
import de.markusbordihn.glowsticks.item.GlowStickColor;
import de.markusbordihn.glowsticks.item.GlowStickItem;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class GlowStickProjectile extends ThrowableItemProjectile {

  private static final int LIFETIME_TICKS = 650;
  private static final String TAG_FACING = "Facing";
  protected final Supplier<Block> lightWaterBlock;
  protected final GlowStickColor glowStickColor;
  protected final Supplier<Item> defaultItem;
  protected final Supplier<Block> lightBlock;
  protected final Supplier<Block> defaultBlock;
  protected Direction defaultDirection = Direction.NORTH;
  private final DustParticleOptions trailParticle;
  private int ticks;

  public GlowStickProjectile(
    EntityType<? extends GlowStickProjectile> entityType,
    Level level,
    GlowStickColor glowStickColor,
    Supplier<Block> defaultBlock,
    Supplier<Item> defaultItem,
    Supplier<Block> lightBlock,
    Supplier<Block> lightWaterBlock) {
    super(entityType, level);
    this.glowStickColor = glowStickColor;
    this.defaultBlock = defaultBlock;
    this.defaultItem = defaultItem;
    this.lightBlock = lightBlock;
    this.lightWaterBlock = lightWaterBlock;
    this.trailParticle = createTrailParticle(glowStickColor);

    if (defaultItem != null && defaultItem.get() != null) {
      this.setItem(new ItemStack(defaultItem.get()));
    }
  }

  public GlowStickProjectile(
    EntityType<? extends GlowStickProjectile> entityType,
    Level level,
    LivingEntity thrower,
    GlowStickColor glowStickColor,
    Supplier<Block> defaultBlock,
    Supplier<Item> defaultItem,
    Supplier<Block> lightBlock,
    Supplier<Block> lightWaterBlock) {
    super(entityType, thrower, level, new ItemStack(defaultItem.get()));
    this.glowStickColor = glowStickColor;
    this.defaultBlock = defaultBlock;
    this.defaultDirection = thrower.getDirection().getOpposite();
    this.defaultItem = defaultItem;
    this.lightBlock = lightBlock;
    this.lightWaterBlock = lightWaterBlock;
    this.trailParticle = createTrailParticle(glowStickColor);
    this.setItem(new ItemStack(defaultItem.get()));
  }

  private static DustParticleOptions createTrailParticle(GlowStickColor glowStickColor) {
    return new DustParticleOptions(glowStickColor.getRgb(), 0.8F);
  }

  public GlowStickColor getGlowStickColor() {
    return this.glowStickColor;
  }

  @Override
  protected Item getDefaultItem() {
    return this.defaultItem == null ? Items.AIR : this.defaultItem.get();
  }

  @Override
  protected void addAdditionalSaveData(ValueOutput valueOutput) {
    super.addAdditionalSaveData(valueOutput);
    valueOutput.store(TAG_FACING, Direction.LEGACY_ID_CODEC_2D, this.defaultDirection);
  }

  @Override
  protected void readAdditionalSaveData(ValueInput valueInput) {
    super.readAdditionalSaveData(valueInput);
    valueInput
      .read(TAG_FACING, Direction.LEGACY_ID_CODEC_2D)
      .ifPresent(facing -> this.defaultDirection = facing);
  }

  private static boolean canPlaceBlock(final BlockState blockState) {
    return blockState.isAir()
      || blockState.canBeReplaced()
      || blockState.is(Blocks.SNOW)
      || blockState.is(Blocks.POWDER_SNOW);
  }

  private boolean mayPlaceAt(final BlockPos blockPos) {
    return !(this.getOwner() instanceof Player player)
      || (player.mayBuild() && this.level().mayInteract(player, blockPos));
  }

  private void dropDefaultItem(final Level level, final BlockPos blockPos) {
    ItemStack droppedStack = new ItemStack(this.getDefaultItem());
    GlowStickItem.setAge(droppedStack, GlowStickItem.getAge(this.getItem()));
    ItemEntity droppedItem =
      new ItemEntity(
        level,
        blockPos.getX() + 0.5,
        blockPos.getY() + 0.5,
        blockPos.getZ() + 0.5,
        droppedStack);

    droppedItem.setDeltaMovement(
      (level.getRandom().nextFloat() - 0.5F) * 0.3F,
      0.25F,
      (level.getRandom().nextFloat() - 0.5F) * 0.3F);
    droppedItem.setPickUpDelay(10);

    if (this.getOwner() != null) {
      droppedItem.setThrower(this.getOwner());
    }

    level.addFreshEntity(droppedItem);
  }

  @Override
  protected void onHit(HitResult hitResult) {
    super.onHit(hitResult);
    if (!this.level().isClientSide()) {
      this.level().broadcastEntityEvent(this, (byte) 3);
      this.discard();
    }
  }

  @Override
  protected void onHitEntity(EntityHitResult entityHitResult) {
    super.onHitEntity(entityHitResult);
    if (!this.level().isClientSide()) {
      this.dropDefaultItem(this.level(), BlockPos.containing(entityHitResult.getLocation()));
    }
    this.discard();
  }

  @Override
  protected void onHitBlock(BlockHitResult blockHitResult) {
    super.onHitBlock(blockHitResult);
    if (!this.level().isClientSide() && this.defaultBlock != null) {
      BlockPos placePos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
      BlockState targetState = this.level().getBlockState(placePos);
      BlockState belowState = this.level().getBlockState(placePos.below());

      if (RedstoneCapable.isGlowStick(targetState)
        || RedstoneCapable.isGlowStick(belowState)
        || !canPlaceBlock(targetState)
        || !this.mayPlaceAt(placePos)) {
        this.dropDefaultItem(this.level(), placePos);
      } else if (LavaInteraction.isLavaBlock(targetState)) {
        LavaInteraction.handleLavaDestruction(this.level(), placePos, this.getOwner());
      } else {
        this.placeGlowStick(placePos, targetState);
      }
    }
    this.discard();
  }

  private void placeGlowStick(BlockPos placePos, BlockState targetState) {
    PlacementSounds.playPlacementSound(this.level(), placePos, targetState, this.random);
    BlockState placedState =
      this.defaultBlock
        .get()
        .defaultBlockState()
        .setValue(HorizontalDirectionalBlock.FACING, this.defaultDirection)
        .setValue(
          GlowStickBlock.WATERLOGGED, targetState.getFluidState().isSourceOfType(Fluids.WATER));
    this.level()
      .setBlockAndUpdate(
        placePos, BlockStateManager.withAge(placedState, GlowStickItem.getAge(this.getItem())));
    RedstoneCapable.recomputeChain(this.level(), placePos);
  }

  @Override
  public void tick() {
    if (!this.isAlive()) {
      return;
    }

    super.tick();

    if (++this.ticks > LIFETIME_TICKS) {
      this.remove(RemovalReason.DISCARDED);
      return;
    }

    if (this.level().isClientSide()) {
      this.spawnTrailParticle();
    }

    if (!this.level().isClientSide()
      && this.ticks % 5 == 0
      && !this.placeLightBlock(this.blockPosition())) {
      this.placeLightBlock(this.blockPosition().above());
    }
  }

  private void spawnTrailParticle() {
    if (this.isInWater()) {
      if (this.ticks % 4 == 0) {
        this.level()
          .addParticle(
            ParticleTypes.BUBBLE,
            this.getX(),
            this.getY(),
            this.getZ(),
            this.getDeltaMovement().x * 0.1,
            this.getDeltaMovement().y * 0.1,
            this.getDeltaMovement().z * 0.1);
      }
      return;
    }

    if (this.ticks % 2 == 0) {
      this.level()
        .addParticle(
          this.trailParticle,
          this.getX() - this.getDeltaMovement().x * 0.5,
          this.getY() - this.getDeltaMovement().y * 0.5,
          this.getZ() - this.getDeltaMovement().z * 0.5,
          0.0,
          0.0,
          0.0);
    }
  }

  private boolean placeLightBlock(BlockPos lightBlockPosition) {
    BlockState currentBlockState = this.level().getBlockState(lightBlockPosition);
    if (currentBlockState.getBlock() instanceof GlowStickLightBlock existingLightBlock) {
      existingLightBlock.scheduleTick(this.level(), lightBlockPosition);
      return true;
    }

    boolean isWaterSource = GlowStickLightBlock.isWaterSource(currentBlockState);
    if (!currentBlockState.isAir() && !isWaterSource) {
      return false;
    }

    Block placedLightBlock = isWaterSource ? this.lightWaterBlock.get() : this.lightBlock.get();
    this.level().setBlockAndUpdate(lightBlockPosition, placedLightBlock.defaultBlockState());
    if (placedLightBlock instanceof GlowStickLightBlock glowStickLightBlock) {
      glowStickLightBlock.scheduleTick(this.level(), lightBlockPosition);
    }

    return true;
  }
}
