/*
 * Copyright 2022 Markus Bordihn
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

package de.markusbordihn.easymobfarm.client.renderer;

import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.block.ModBlocks;
import de.markusbordihn.easymobfarm.client.renderer.blockentity.MobFarmBlockEntityRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientRenderer {

  public static final Logger log = LogManager.getLogger(Constants.LOG_NAME);
  private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERERS =
    DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Constants.MOD_ID);

  protected ClientRenderer() {
  }

  public static void registerBlockEntityRenderers(BusGroup modBusGroup) {
    log.info("{} Block Entity Renderers ...", Constants.LOG_REGISTER_PREFIX);

    registerRenderer(ModBlocks.CREATIVE_MOB_FARM_ENTITY, MobFarmBlockEntityRenderer::new);
    registerRenderer(ModBlocks.MOB_FARM_ENTITY, MobFarmBlockEntityRenderer::new);
    BLOCK_ENTITY_RENDERERS.register(modBusGroup);
  }

  private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(
    RegistryObject<? extends BlockEntityType<? extends T>> blockEntityType,
    BlockEntityRendererProvider<T, S> provider) {
    BLOCK_ENTITY_RENDERERS.register(blockEntityType.getId().getPath(), () -> provider);
  }
}
