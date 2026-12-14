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
import de.markusbordihn.glowsticks.entity.ModEntity;
import de.markusbordihn.glowsticks.entity.projectile.GlowStickProjectile;
import de.markusbordihn.glowsticks.item.GlowStickColor;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityRenderer {

  public static final Logger log = LogManager.getLogger(Constants.LOG_NAME);

  private static final DeferredRegister<EntityRendererProvider<?>> ENTITY_RENDERERS =
    DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, Constants.MOD_ID);

  protected EntityRenderer() {
  }

  public static void registerRenderers(BusGroup modBusGroup) {
    log.info("{} Entity Renderer ...", Constants.LOG_REGISTER_PREFIX);

    EntityRendererProvider<GlowStickProjectile> glowStickRenderer =
      GlowStickProjectileRenderer::new;
    for (GlowStickColor glowStickColor : GlowStickColor.values()) {
      RegistryObject<EntityType<GlowStickProjectile>> glowStickEntity =
        ModEntity.getGlowStickEntity(glowStickColor);
      if (glowStickEntity != null) {
        ENTITY_RENDERERS.register(glowStickEntity.getId().getPath(), () -> glowStickRenderer);
      }
    }
    ENTITY_RENDERERS.register(modBusGroup);
  }
}
