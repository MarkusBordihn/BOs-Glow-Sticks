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
import de.markusbordihn.glowsticks.block.ModBlocks;
import de.markusbordihn.glowsticks.entity.ModEntity;
import de.markusbordihn.glowsticks.entity.projectile.GlowStickProjectile;
import de.markusbordihn.glowsticks.item.GlowStickColor;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientRenderer {

  public static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  protected ClientRenderer() {
  }

  public static void registerItemRenderer(final FMLClientSetupEvent event) {
    log.info("{} Client Setup ...", Constants.LOG_REGISTER_PREFIX);

    event.enqueueWork(
      () -> {
        for (GlowStickColor glowStickColor : GlowStickColor.values()) {
          DeferredBlock<Block> glowStickBlock = ModBlocks.getGlowStickBlock(glowStickColor);
          if (glowStickBlock != null) {
            ItemBlockRenderTypes.setRenderLayer(
              glowStickBlock.get(), ChunkSectionLayer.TRANSLUCENT);
          }
          DeferredBlock<Block> creativeGlowStickBlock =
            ModBlocks.getCreativeGlowStickBlock(glowStickColor);
          if (creativeGlowStickBlock != null) {
            ItemBlockRenderTypes.setRenderLayer(
              creativeGlowStickBlock.get(), ChunkSectionLayer.TRANSLUCENT);
          }
        }

        ItemBlockRenderTypes.setRenderLayer(
          ModBlocks.GLOW_STICK_LIGHT.get(), ChunkSectionLayer.CUTOUT);
        ItemBlockRenderTypes.setRenderLayer(
          ModBlocks.GLOW_STICK_LIGHT_WATER.get(), ChunkSectionLayer.CUTOUT);
      });
  }

  public static void registerBlockColors(final RegisterColorHandlersEvent.Block event) {
    for (GlowStickColor glowStickColor : GlowStickColor.values()) {
      int rgb = glowStickColor.getRgb();
      DeferredBlock<Block> glowStickBlock = ModBlocks.getGlowStickBlock(glowStickColor);
      DeferredBlock<Block> creativeGlowStickBlock =
        ModBlocks.getCreativeGlowStickBlock(glowStickColor);
      if (glowStickBlock != null && creativeGlowStickBlock != null) {
        event.register(
          (blockState, blockAndTintGetter, blockPos, tintIndex) -> rgb,
          glowStickBlock.get(),
          creativeGlowStickBlock.get());
      }
    }
  }

  public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
    log.info("{} Client Renderer ...", Constants.LOG_REGISTER_PREFIX);

    for (GlowStickColor glowStickColor : GlowStickColor.values()) {
      DeferredHolder<EntityType<?>, EntityType<GlowStickProjectile>> glowStickEntity =
        ModEntity.getGlowStickEntity(glowStickColor);
      if (glowStickEntity != null) {
        event.registerEntityRenderer(glowStickEntity.get(), GlowStickProjectileRenderer::new);
      }
    }
    event.registerEntityRenderer(EntityType.ARMOR_STAND, DancingArmorStandRenderer::new);
  }
}
