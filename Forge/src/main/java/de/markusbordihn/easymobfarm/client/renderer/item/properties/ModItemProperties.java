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

package de.markusbordihn.easymobfarm.client.renderer.item.properties;

import com.mojang.serialization.MapCodec;
import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.client.renderer.item.properties.conditional.MobCatcherHasMobCaptureData;
import de.markusbordihn.easymobfarm.client.renderer.item.properties.numeric.MobFarmBlockItemTierLevel;
import de.markusbordihn.easymobfarm.client.renderer.item.properties.select.MobCaptureCardEntityColor;
import de.markusbordihn.easymobfarm.client.renderer.item.properties.select.MobCaptureCardEntityType;
import de.markusbordihn.easymobfarm.client.renderer.item.properties.select.MobCaptureCardEntityVariant;
import de.markusbordihn.easymobfarm.client.renderer.item.properties.select.MobCaptureCardRarity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

public class ModItemProperties {

  private static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>>
    CONDITIONAL_PROPERTIES =
    DeferredRegister.create(
      ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, Constants.MOD_ID);
  private static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>>
    RANGE_SELECT_PROPERTIES =
    DeferredRegister.create(
      ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Constants.MOD_ID);
  private static final DeferredRegister<SelectItemModelProperty.Type<?, ?>> SELECT_PROPERTIES =
    DeferredRegister.create(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Constants.MOD_ID);

  private ModItemProperties() {
  }

  public static void registerItemProperties(BusGroup modBusGroup) {
    CONDITIONAL_PROPERTIES.register(
      "has_mob_capture_data", () -> MobCatcherHasMobCaptureData.MAP_CODEC);

    RANGE_SELECT_PROPERTIES.register(
      "mob_farm_block_item_tier_level", () -> MobFarmBlockItemTierLevel.MAP_CODEC);

    SELECT_PROPERTIES.register(
      "mob_capture_card_entity_color", () -> MobCaptureCardEntityColor.TYPE);
    SELECT_PROPERTIES.register("mob_capture_card_entity_type", () -> MobCaptureCardEntityType.TYPE);
    SELECT_PROPERTIES.register(
      "mob_capture_card_entity_variant", () -> MobCaptureCardEntityVariant.TYPE);
    SELECT_PROPERTIES.register("mob_capture_card_rarity", () -> MobCaptureCardRarity.TYPE);

    CONDITIONAL_PROPERTIES.register(modBusGroup);
    RANGE_SELECT_PROPERTIES.register(modBusGroup);
    SELECT_PROPERTIES.register(modBusGroup);
  }
}
