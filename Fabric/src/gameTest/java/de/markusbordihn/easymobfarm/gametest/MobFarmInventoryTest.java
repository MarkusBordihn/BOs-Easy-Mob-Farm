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

package de.markusbordihn.easymobfarm.gametest;

import de.markusbordihn.easymobfarm.block.ModBlocks;
import de.markusbordihn.easymobfarm.block.entity.MobFarmBlockEntity;
import de.markusbordihn.easymobfarm.capture.MobCaptureManager;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmSlot;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmSlots;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@SuppressWarnings("unused")
public class MobFarmInventoryTest {

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testSaveAndLoadKeepsFarmState(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testSaveAndLoadKeepsFarmState(helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testFullOutputBuffersLootWithoutLoss(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testFullOutputBuffersLootWithoutLoss(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testPartialBufferTransferDoesNotDuplicate(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testPartialBufferTransferDoesNotDuplicate(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testBreakingFarmDropsBufferedItems(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testBreakingFarmDropsBufferedItems(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testBreakingFarmDropsCardAndEnhancements(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testBreakingFarmDropsCardAndEnhancements(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testAutomationReachesOnlyResultSlots(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testAutomationReachesOnlyResultSlots(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testItemStorageReachesOnlyResultSlots(GameTestHelper helper) {
    BlockPos farmPosition = new BlockPos(1, 2, 1);
    helper.setBlock(farmPosition, ModBlocks.ANIMAL_PLAINS_FARM);
    MobFarmBlockEntity mobFarmBlockEntity =
        helper.getBlockEntity(farmPosition, MobFarmBlockEntity.class);
    mobFarmBlockEntity.setItem(
        MobFarmSlot.CAPTURED_MOB.index(),
        MobCaptureManager.getMobCaptureCardItem(EntityTypes.CHICKEN, helper.getLevel()));
    mobFarmBlockEntity.setItem(
        MobFarmSlots.ENHANCEMENT_ITEM_SLOTS.get(0).index(),
        new ItemStack(de.markusbordihn.easymobfarm.item.Items.LOOT_ENHANCEMENT));
    List<Direction> sides = new ArrayList<>(Arrays.asList(Direction.values()));
    sides.add(null);

    for (Direction side : sides) {
      Storage<ItemVariant> itemStorage =
          ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(farmPosition), side);
      if (itemStorage == null) {
        continue;
      }

      try (Transaction transaction = Transaction.openOuter()) {
        for (StorageView<ItemVariant> view : itemStorage.nonEmptyViews()) {
          ItemVariant resource = view.getResource();
          long extracted = view.extract(resource, 64, transaction);
          helper.assertTrue(
              extracted == 0, "Side " + side + " extracts " + extracted + " " + resource.getItem());
        }
        long inserted = itemStorage.insert(ItemVariant.of(Items.FEATHER), 1, transaction);
        helper.assertTrue(inserted == 0, "Side " + side + " accepts items");
      }
    }
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testBrokenFarmKeepsTierLevel(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testBrokenFarmKeepsTierLevel(helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testRightClickInsertsSingleItems(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testRightClickInsertsSingleItems(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testHopperBelowPullsOnlyResults(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testHopperBelowPullsOnlyResults(
        helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testHopperAboveCannotInsert(GameTestHelper helper) {
    MobFarmInventoryTestHelper.testHopperAboveCannotInsert(helper, ModBlocks.ANIMAL_PLAINS_FARM);
  }
}
