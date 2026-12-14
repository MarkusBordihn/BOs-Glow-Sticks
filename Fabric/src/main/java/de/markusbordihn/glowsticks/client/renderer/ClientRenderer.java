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
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientRenderer {

  public static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  protected ClientRenderer() {
  }

  public static void registerItemRenderer() {
    log.info("{} Client Setup ...", Constants.LOG_REGISTER_PREFIX);
  }

  public static void registerRenderers() {
    log.info("{} Client Renderer ...", Constants.LOG_REGISTER_PREFIX);

    EntityRendererProvider<GlowStickProjectile> glowStickRenderer =
      GlowStickProjectileRenderer::new;
    for (GlowStickColor glowStickColor : GlowStickColor.values()) {
      Registry.register(
        BuiltInClientRegistries.ENTITY_RENDERER,
        BuiltInRegistries.ENTITY_TYPE.getKey(ModEntity.getGlowStickEntity(glowStickColor)),
        glowStickRenderer);
    }
  }

  public static void registerColorHandlers() {
    for (GlowStickColor glowStickColor : GlowStickColor.values()) {
      BlockColorRegistry.register(
        List.of(BlockTintSources.constant(glowStickColor.getOpaqueArgb())),
        ModBlocks.getGlowStickBlock(glowStickColor),
        ModBlocks.getCreativeGlowStickBlock(glowStickColor));
    }
  }
}
