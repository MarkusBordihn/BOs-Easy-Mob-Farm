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

package de.markusbordihn.easymobfarm.clienttest;

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.EnabledIfModLoaded;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@EnabledIfModLoaded("pipez")
class PipezAutomationClientTest extends AutomationClientTestBase {

  private static final StageStyle WORKSHOP =
      new StageStyle(
          "minecraft:smooth_stone",
          "minecraft:polished_andesite",
          "minecraft:polished_andesite",
          "minecraft:stone_bricks",
          "minecraft:stone_brick_wall",
          "minecraft:lantern",
          "minecraft:oak_sign");
  private static final String ITEM_PIPE_EXTRACTING_UP =
      "pipez:item_pipe[east=true,has_data=true]{ExtractingSides:[0b,1b,0b,0b,0b,0b]}";
  private static final int CHEST_X = 2;
  private static final int COMPARATOR_X = 3;

  @Test
  @DisplayName("Pipez item pipe extracts farm results into a chest")
  void itemPipeExtractsResultsIntoChest() {
    buildStage(WORKSHOP, "Pipez", "Pipe to Chest");
    setBlockWithData(0, GROUND_Y, SCENE_Z, ITEM_PIPE_EXTRACTING_UP);
    client.setBlock(1, GROUND_Y, SCENE_Z, "pipez:item_pipe[east=true,west=true]");
    client.setBlock(CHEST_X, GROUND_Y, SCENE_Z, "minecraft:chest[facing=north]");
    client.setBlock(COMPARATOR_X, GROUND_Y, SCENE_Z, "minecraft:comparator[facing=west]");
    client.setBlock(COMPARATOR_X + 1, GROUND_Y, SCENE_Z, "minecraft:redstone_lamp");
    placeWorkingFarm("animal_plains_farm", "cow", 0, GROUND_Y + 1, SCENE_Z);

    awaitAllResults(
        "automation_pipez",
        0,
        GROUND_Y + 1,
        SCENE_Z,
        comparatorPowered(COMPARATOR_X, GROUND_Y, SCENE_Z));
    captureShowcase("automation_pipez");
  }
}
