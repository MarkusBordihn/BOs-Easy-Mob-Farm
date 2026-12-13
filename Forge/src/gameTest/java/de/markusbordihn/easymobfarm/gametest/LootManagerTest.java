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

import de.markusbordihn.easymobfarm.config.Config;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTest;

@SuppressWarnings("unused")
public class LootManagerTest {

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3")
  public void testHoneyExtractorConvertsBonusHoneycomb(GameTestHelper helper) {
    LootManagerTestHelper.testHoneyExtractorConvertsBonusHoneycomb(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3")
  public void testBonusHoneycombPassesThroughWithoutExtractor(GameTestHelper helper) {
    LootManagerTestHelper.testBonusHoneycombPassesThroughWithoutExtractor(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3")
  public void testHoneyExtractorDoesNotConvertForNonBee(GameTestHelper helper) {
    LootManagerTestHelper.testHoneyExtractorDoesNotConvertForNonBee(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3")
  public void testWitherSpecialDropsAreNotMultiplied(GameTestHelper helper) {
    LootManagerTestHelper.testWitherSpecialDropsAreNotMultiplied(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3")
  public void testMalformedCaptureDataDoesNotThrow(GameTestHelper helper) {
    LootManagerTestHelper.testMalformedCaptureDataDoesNotThrow(helper);
    helper.succeed();
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCapturedMobsDropTheirKeyItems(GameTestHelper helper) {
    LootManagerTestHelper.testCapturedMobsDropTheirKeyItems(helper);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testEveryDefinedMobProducesFarmLoot(GameTestHelper helper) {
    LootManagerTestHelper.testEveryDefinedMobProducesFarmLoot(helper);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCapturedMagmaCubeKeepsSizeForMagmaCream(GameTestHelper helper) {
    LootManagerTestHelper.testCapturedMagmaCubeKeepsSizeForMagmaCream(helper);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testCapturedRedSheepDropsRedWool(GameTestHelper helper) {
    // Forge 1.21.1 GameTestServer fires no ServerStartingEvent, which loads the bonus config.
    Config.registerDeferred(true);
    LootManagerTestHelper.testCapturedRedSheepDropsRedWool(helper);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testExperienceEnhancementDropsExperienceBottles(GameTestHelper helper) {
    LootManagerTestHelper.testExperienceEnhancementDropsExperienceBottles(helper);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testHostileMobLootOnPeaceful(GameTestHelper helper) {
    LootManagerTestHelper.testHostileMobLootOnPeaceful(helper);
  }

  @GameTest(structure = "easy_mob_farm:gametest.3x3x3", maxTicks = 100)
  public void testAllEnhancementsWorkForProblemMobs(GameTestHelper helper) {
    LootManagerTestHelper.testAllEnhancementsWorkForProblemMobs(helper);
  }
}
