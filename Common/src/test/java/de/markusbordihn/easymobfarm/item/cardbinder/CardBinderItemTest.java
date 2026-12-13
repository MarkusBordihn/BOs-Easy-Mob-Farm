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

import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.Rarity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardBinderItemTest {

  private static CompoundTag storedCard(String rarityName) {
    CompoundTag mobCaptureData = new CompoundTag();
    if (rarityName != null) {
      mobCaptureData.putString("Rarity", rarityName);
    }
    CompoundTag cardTag = new CompoundTag();
    cardTag.put("MobCaptureData", mobCaptureData);
    CompoundTag storedItem = new CompoundTag();
    storedItem.putString("id", "easy_mob_farm:mob_capture_card");
    storedItem.put("tag", cardTag);
    return storedItem;
  }

  @Test
  void raritiesAreCountedPerStoredCard() {
    ListTag storedItems = new ListTag();
    storedItems.add(storedCard("COMMON"));
    storedItems.add(storedCard("COMMON"));
    storedItems.add(storedCard("RARE"));
    storedItems.add(storedCard("EPIC"));
    storedItems.add(storedCard("UNKNOWN"));
    storedItems.add(storedCard(null));
    CompoundTag binderTag = new CompoundTag();
    binderTag.put(CardBinderItem.NBT_ITEMS, storedItems);

    Assertions.assertEquals(
        Map.of(Rarity.COMMON, 2, Rarity.RARE, 1, Rarity.EPIC, 1),
        CardBinderItem.countRarities(binderTag));
  }

  @Test
  void emptyBinderHasNoRarities() {
    Assertions.assertTrue(CardBinderItem.countRarities(null).isEmpty());
    Assertions.assertTrue(CardBinderItem.countRarities(new CompoundTag()).isEmpty());
  }
}
