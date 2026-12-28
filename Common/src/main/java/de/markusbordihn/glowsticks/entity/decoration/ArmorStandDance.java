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

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public class ArmorStandDance {

  private static final int JUKEBOX_RANGE = 10;
  public static final int SWING_TICKS = 20;

  // The arms pass their normal pose twice per swing. Starting and stopping only at these ticks
  // keeps the arms from jumping, without having to send a start time.
  private static final int UPDATE_INTERVAL_TICKS = SWING_TICKS / 2;
  private static final float MAX_SWING_ANGLE = 60.0F * Mth.DEG_TO_RAD;

  // Vanilla 1.21.1 only uses the bits 1, 4, 8 and 16 and saves each of them on its own, so this bit
  // is synchronized to all clients, but never written to the world.
  private static final byte DANCING_CLIENT_FLAG = 32;

  private ArmorStandDance() {}

  public static void tick(ServerLevel level) {
    if (level.getGameTime() % UPDATE_INTERVAL_TICKS != 0) {
      return;
    }

    for (ArmorStand armorStand : level.getEntities(EntityType.ARMOR_STAND, Entity::isAlive)) {
      boolean holdsGlowStick = ArmorStandGlowSticks.isHoldingGlowStick(armorStand);
      if (holdsGlowStick) {
        ArmorStandLight.placeLight(level, armorStand);
      } else {
        ArmorStandGlowSticks.removeAddedArms(armorStand);
      }
      setDancing(
          armorStand, holdsGlowStick && isMusicPlayingNearby(level, armorStand.blockPosition()));
    }
  }

  public static boolean isDancing(ArmorStand armorStand) {
    return (armorStand.getEntityData().get(ArmorStand.DATA_CLIENT_FLAGS) & DANCING_CLIENT_FLAG)
        != 0;
  }

  public static float getSwingAngle(long gameTime, float partialTick) {
    return Mth.sin((gameTime % SWING_TICKS + partialTick) * Mth.TWO_PI / SWING_TICKS)
        * MAX_SWING_ANGLE;
  }

  public static void setDancing(ArmorStand armorStand, boolean dancing) {
    if (dancing != isDancing(armorStand)) {
      byte clientFlags = armorStand.getEntityData().get(ArmorStand.DATA_CLIENT_FLAGS);
      armorStand
          .getEntityData()
          .set(ArmorStand.DATA_CLIENT_FLAGS, (byte) (clientFlags ^ DANCING_CLIENT_FLAG));
    }
  }

  private static boolean isMusicPlayingNearby(ServerLevel level, BlockPos blockPos) {
    int minChunkX = SectionPos.blockToSectionCoord(blockPos.getX() - JUKEBOX_RANGE);
    int maxChunkX = SectionPos.blockToSectionCoord(blockPos.getX() + JUKEBOX_RANGE);
    int minChunkZ = SectionPos.blockToSectionCoord(blockPos.getZ() - JUKEBOX_RANGE);
    int maxChunkZ = SectionPos.blockToSectionCoord(blockPos.getZ() + JUKEBOX_RANGE);
    for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
      for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk != null && hasPlayingJukebox(chunk, blockPos)) {
          return true;
        }
      }
    }

    return false;
  }

  private static boolean hasPlayingJukebox(LevelChunk chunk, BlockPos blockPos) {
    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
      if (blockEntity instanceof JukeboxBlockEntity jukebox
          && jukebox.getSongPlayer().isPlaying()
          && jukebox.getBlockPos().distSqr(blockPos) <= JUKEBOX_RANGE * JUKEBOX_RANGE) {
        return true;
      }
    }

    return false;
  }
}
