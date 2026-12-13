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

package de.markusbordihn.easymobfarm.data.capture;

import de.markusbordihn.easymobfarm.config.MobCaptureCardConfig;
import de.markusbordihn.easymobfarm.utils.UUIDUtils;
import java.util.Set;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityTypes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class MobEntityDataTest {

  @BeforeAll
  static void bootstrap() {
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
  }

  private static CompoundTag pig(int age, UUID uuid) {
    CompoundTag compoundTag = new CompoundTag();
    compoundTag.putString("id", "minecraft:pig");
    compoundTag.putInt("Age", age);
    UUIDUtils.writeUUID(compoundTag, "UUID", uuid);
    compoundTag.putFloat("Health", 10.0F);
    compoundTag.putShort("TicksFrozen", (short) 42);
    compoundTag.putBoolean("InLove", false);
    return compoundTag;
  }

  private static CompoundTag cleanPig(CompoundTag compoundTag) {
    return MobEntityData.removeSafeToRemoveMobCaptureCardTags(EntityTypes.PIG, compoundTag);
  }

  @AfterEach
  void resetConfig() {
    MobCaptureCardConfig.additionalCardTagsToRemove = Set.of();
  }

  @Test
  void adultPigsWithDifferentAgeAndUuidProduceIdenticalData() {
    CompoundTag firstPig = cleanPig(pig(0, UUID.randomUUID()));
    CompoundTag secondPig = cleanPig(pig(6000, UUID.randomUUID()));

    Assertions.assertEquals(firstPig, secondPig);
    Assertions.assertFalse(firstPig.contains("Age"));
    Assertions.assertFalse(firstPig.contains("UUID"));
  }

  @Test
  void babyPigsWithDifferentAgeProduceIdenticalData() {
    CompoundTag firstPiglet = cleanPig(pig(-24000, UUID.randomUUID()));
    CompoundTag secondPiglet = cleanPig(pig(-1200, UUID.randomUUID()));

    Assertions.assertEquals(firstPiglet, secondPiglet);
    Assertions.assertTrue(firstPiglet.getIntOr("Age", 0) < 0);
  }

  @Test
  void babyDataDiffersFromAdultData() {
    Assertions.assertNotEquals(
        cleanPig(pig(-1200, UUID.randomUUID())), cleanPig(pig(0, UUID.randomUUID())));
  }

  @Test
  void chickensWithDifferentEggLayTimeProduceIdenticalData() {
    CompoundTag firstChicken = pig(0, UUID.randomUUID());
    firstChicken.putInt("EggLayTime", 6000);
    CompoundTag secondChicken = pig(0, UUID.randomUUID());
    secondChicken.putInt("EggLayTime", 11999);

    Assertions.assertEquals(cleanPig(firstChicken), cleanPig(secondChicken));
  }

  @Test
  void customNameIsKept() {
    CompoundTag namedPig = pig(0, UUID.randomUUID());
    namedPig.putString("CustomName", "{\"text\":\"Rosi\"}");

    Assertions.assertTrue(cleanPig(namedPig).contains("CustomName"));
  }

  @Test
  void emptyInventoryIsRemovedAndFilledInventoryIsKept() {
    CompoundTag emptyInventory = pig(0, UUID.randomUUID());
    emptyInventory.put("Inventory", new ListTag());

    CompoundTag filledInventory = pig(0, UUID.randomUUID());
    ListTag items = new ListTag();
    items.add(new CompoundTag());
    filledInventory.put("Inventory", items);

    Assertions.assertFalse(cleanPig(emptyInventory).contains("Inventory"));
    Assertions.assertTrue(cleanPig(filledInventory).getList("Inventory").isPresent());
  }

  @Test
  void emptyLoaderDataIsRemovedAndFilledLoaderDataIsKept() {
    CompoundTag emptyLoaderData = pig(0, UUID.randomUUID());
    emptyLoaderData.put("neoforge:attachments", new CompoundTag());

    CompoundTag filledLoaderData = pig(0, UUID.randomUUID());
    CompoundTag modData = new CompoundTag();
    modData.putBoolean("SomeModFlag", true);
    filledLoaderData.put("neoforge:attachments", modData);

    Assertions.assertEquals(cleanPig(pig(0, UUID.randomUUID())), cleanPig(emptyLoaderData));
    Assertions.assertTrue(
        cleanPig(filledLoaderData).getCompound("neoforge:attachments").isPresent());
  }

  @Test
  void additionalConfiguredTagsAreRemoved() {
    MobCaptureCardConfig.additionalCardTagsToRemove = Set.of("SomeModTimer");
    CompoundTag moddedPig = pig(0, UUID.randomUUID());
    moddedPig.putInt("SomeModTimer", 17);

    Assertions.assertFalse(cleanPig(moddedPig).contains("SomeModTimer"));
  }

  @Test
  void armadilloStateIsRemovedButStateOfOtherMobsIsKept() {
    CompoundTag armadillo = pig(0, UUID.randomUUID());
    armadillo.putString("state", "scared");
    armadillo.putInt("scute_time", 6000);
    CompoundTag moddedMob = pig(0, UUID.randomUUID());
    moddedMob.putString("state", "awakened");
    moddedMob.putInt("scute_time", 6000);

    CompoundTag cleanedArmadillo =
        MobEntityData.removeSafeToRemoveMobCaptureCardTags(EntityTypes.ARMADILLO, armadillo);
    CompoundTag cleanedModdedMob = cleanPig(moddedMob);

    Assertions.assertFalse(cleanedArmadillo.contains("state"));
    Assertions.assertFalse(cleanedArmadillo.contains("scute_time"));
    Assertions.assertEquals("awakened", cleanedModdedMob.getStringOr("state", ""));
    Assertions.assertTrue(cleanedModdedMob.contains("scute_time"));
  }
}
