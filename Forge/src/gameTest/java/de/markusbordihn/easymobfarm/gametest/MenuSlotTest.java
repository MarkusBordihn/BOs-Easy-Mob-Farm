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
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTest;

@SuppressWarnings("unused")
public class MenuSlotTest {

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testQuickMoveCaptureCardFillsCapturedMobSlotOnce(GameTestHelper helper) {
    MobFarmMenuTestHelper.testQuickMoveCaptureCardFillsCapturedMobSlotOnce(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testQuickMoveNeverFillsOutputSlots(GameTestHelper helper) {
    MobFarmMenuTestHelper.testQuickMoveNeverFillsOutputSlots(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testQuickMoveTakesResultIntoPlayerInventory(GameTestHelper helper) {
    MobFarmMenuTestHelper.testQuickMoveTakesResultIntoPlayerInventory(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testQuickMoveSlotUpgradeAddsOutputSlots(GameTestHelper helper) {
    MobFarmMenuTestHelper.testQuickMoveSlotUpgradeAddsOutputSlots(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testHotbarSwapIntoOutputSlotIsRejected(GameTestHelper helper) {
    MobFarmMenuTestHelper.testHotbarSwapIntoOutputSlotIsRejected(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testHotbarSwapTakesResult(GameTestHelper helper) {
    MobFarmMenuTestHelper.testHotbarSwapTakesResult(helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testHotbarSwapCaptureCardFillsCapturedMobSlotOnce(GameTestHelper helper) {
    MobFarmMenuTestHelper.testHotbarSwapCaptureCardFillsCapturedMobSlotOnce(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testMousePlacementRespectsSlotRestrictions(GameTestHelper helper) {
    MobFarmMenuTestHelper.testMousePlacementRespectsSlotRestrictions(
        helper, ModBlocks.ANIMAL_PLAINS_FARM.get());
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderQuickMoveCardsFillOneBinderSlotEach(GameTestHelper helper) {
    CardBinderMenuTestHelper.testQuickMoveCardsFillOneBinderSlotEach(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderQuickMoveCardsNeverStackInBinderSlot(GameTestHelper helper) {
    CardBinderMenuTestHelper.testQuickMoveCardsNeverStackInBinderSlot(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderQuickMoveIgnoresNonCards(GameTestHelper helper) {
    CardBinderMenuTestHelper.testQuickMoveIgnoresNonCards(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderQuickMoveTakesCardOut(GameTestHelper helper) {
    CardBinderMenuTestHelper.testQuickMoveTakesCardOut(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderOpenBinderCannotBeMoved(GameTestHelper helper) {
    CardBinderMenuTestHelper.testOpenBinderCannotBeMoved(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderHotbarSwapCannotMoveOpenBinder(GameTestHelper helper) {
    CardBinderMenuTestHelper.testHotbarSwapCannotMoveOpenBinder(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderSwappedInBinderDoesNotReceiveCards(GameTestHelper helper) {
    CardBinderMenuTestHelper.testSwappedInBinderDoesNotReceiveCards(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderRecreatedBinderKeepsMenuOpen(GameTestHelper helper) {
    CardBinderMenuTestHelper.testRecreatedBinderKeepsMenuOpen(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderCardsAreSavedOnEveryClick(GameTestHelper helper) {
    CardBinderMenuTestHelper.testCardsAreSavedOnEveryClick(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderDroppedBinderIgnoresFurtherClicks(GameTestHelper helper) {
    CardBinderMenuTestHelper.testDroppedBinderIgnoresFurtherClicks(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCardBinderCraftedBindersGetRandomTitle(GameTestHelper helper) {
    CardBinderMenuTestHelper.testCraftedBindersGetRandomTitle(helper);
    helper.succeed();
  }
}
