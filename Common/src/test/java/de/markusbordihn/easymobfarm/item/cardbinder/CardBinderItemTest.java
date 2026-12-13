/*
 * Copyright 2026 Markus Bordihn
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

package de.markusbordihn.easymobfarm.item.cardbinder;

import de.markusbordihn.easymobfarm.TestBootstrap;
import de.markusbordihn.easymobfarm.capture.MobCaptureManager;
import de.markusbordihn.easymobfarm.component.DataComponents;
import de.markusbordihn.easymobfarm.data.capture.MobCaptureData;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemContainerContents;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CardBinderItemTest {

  @BeforeAll
  static void bootstrap() {
    TestBootstrap.bootstrapWithBoundItemComponents();
    if (DataComponents.MOB_CAPTURE_DATA == null) {
      DataComponents.registerMobCaptureData(
          () ->
              DataComponentType.<MobCaptureData>builder()
                  .persistent(MobCaptureData.CODEC)
                  .build());
    }
  }

  private static ItemStack storedCard(Rarity rarity) {
    ItemStack cardStack = new ItemStack(Items.PAPER);
    MobCaptureManager.writeMobCaptureData(
        cardStack, new MobCaptureData(EntityTypes.PIG).withRarity(rarity));
    return cardStack;
  }

  @Test
  void raritiesAreCountedPerStoredCard() {
    ItemContainerContents storedCards =
        ItemContainerContents.fromItems(
            List.of(
                storedCard(Rarity.COMMON),
                ItemStack.EMPTY,
                storedCard(Rarity.COMMON),
                storedCard(Rarity.RARE),
                storedCard(Rarity.EPIC),
                storedCard(null),
                new ItemStack(Items.PAPER)));

    Assertions.assertEquals(
        Map.of(Rarity.COMMON, 2, Rarity.RARE, 1, Rarity.EPIC, 1),
        CardBinderItem.countRarities(storedCards));
  }

  @Test
  void emptyBinderHasNoRarities() {
    Assertions.assertTrue(CardBinderItem.countRarities(ItemContainerContents.EMPTY).isEmpty());
  }
}
