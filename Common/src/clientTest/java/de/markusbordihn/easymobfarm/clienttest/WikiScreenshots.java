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

import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.By;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.EnabledIfModLoaded;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.Until;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.EntitySpawn;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.Parameters;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.ScreenshotOptions;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.TestArea;
import de.markusbordihn.clientruntimeinterfacetoolkit.testrunner.data.api.Entity;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "EMF_WIKI_SCREENSHOTS", matches = "true")
@Timeout(value = 5, unit = TimeUnit.MINUTES)
class WikiScreenshots extends ClientTestBase {

  private static final ScreenshotOptions WINDOW =
      ScreenshotOptions.DEFAULT.withSpace(ScreenshotOptions.Space.WINDOW);
  private static final ScreenshotOptions WINDOW_PANEL =
      WINDOW.withCropToScreen().withParkedCursor(true);
  private static final String MOB_CAPTURE_CARD = MOD_NAMESPACE + "mob_capture_card";
  private static final By THEME_BUTTON = By.translationKey("tooltip.easy_mob_farm.farm.theme");
  private static final int MAXIMUM_THEME_CLICKS = 16;
  private static final int FIRST_MAIN_INVENTORY_SLOT = 9;
  private static final int FIRST_BINDER_PLAYER_INVENTORY_MENU_SLOT = 250;
  private static final int FIRST_CHEST_HOTBAR_MENU_SLOT = 54;
  private static final int CHEST_MENU_MAIN_INVENTORY_OFFSET = 18;
  private static final int FIRST_CRAFTING_MAIN_INVENTORY_MENU_SLOT = 10;
  private static final int CRAFTING_TABLE_CENTER_SLOT = 5;
  private static final int FIRST_MOB_FARM_RESULT_MENU_SLOT = 12;
  private static final int FIRST_MOB_FARM_ENHANCEMENT_MENU_SLOT = 1;
  private static final int CHEST_X = -2;
  private static final int CHEST_Z = 2;
  private static final int SETTLE_TICKS = 40;
  private static final Duration RESULT_TIMEOUT = Duration.ofSeconds(90);
  private static final int VANTAGE_Y = AutomationClientTestBase.GROUND_Y + 3;
  private static final int VANTAGE_Z = AutomationClientTestBase.STAGE_MIN_Z - 1;
  private static final double PLAYER_EYE_HEIGHT = 1.62;
  private static final float VANTAGE_PITCH =
      (float)
          Math.toDegrees(
              Math.atan2(
                  VANTAGE_Y + PLAYER_EYE_HEIGHT - (AutomationClientTestBase.GROUND_Y + 1.0),
                  AutomationClientTestBase.SCENE_Z - VANTAGE_Z));
  private static final String FISHING_BOBBER = "minecraft:fishing_bobber";
  private static final String LURE_FISHING_ROD =
      "minecraft:fishing_rod{Enchantments:[{id:\"minecraft:lure\",lvl:3s}]}";
  private static final int MAXIMUM_CASTS = 8;
  private static final Duration BITE_TIMEOUT = Duration.ofSeconds(45);
  private static final int SETTLED_BOBBER_POLLS = 10;
  private static final double SETTLED_BOBBER_MOTION = 0.05;
  private static final double BITE_DIP = 0.2;

  private static String mobCaptureCard(String mobName, String rarity) {
    return MOB_CAPTURE_CARD
        + "{MobCaptureData:{Name:\"entity.minecraft."
        + mobName
        + "\",Type:\"minecraft:"
        + mobName
        + "\",Rarity:\""
        + rarity
        + "\",Foil:0b},CardDataVersion:3}";
  }

  private static void fillContainerSlot(int x, int y, int z, int slot, String item, int count) {
    command(
        "item replace block "
            + x
            + " "
            + y
            + " "
            + z
            + " container."
            + slot
            + " with "
            + item
            + " "
            + count);
  }

  private static void rightClickSlot(int slot) {
    client
        .api()
        .gui()
        .click(Parameters.of().with("target", By.slot(slot).asTarget()).with("button", "right"));
  }

  private static void openChest() {
    client.setBlock(CHEST_X, FARM_Y, CHEST_Z, "minecraft:chest");
    client.openBlockScreen(CHEST_X, FARM_Y, CHEST_Z);
  }

  private static void hoverAndCapture(int menuSlot, String label) {
    client.hover(By.slot(menuSlot));
    client.await(Until.ticksElapsed(5));
    client.saveScreenshot(label, WINDOW);
  }

  private static void hideHandAndCrosshair() {
    client.renderSettings(Parameters.of().with("hand", false).with("crosshair", false));
  }

  private static void captureAutomationSetup(String label) {
    client.setBlock(0, VANTAGE_Y - 1, VANTAGE_Z, "minecraft:barrier");
    client.teleport(0.5, VANTAGE_Y, VANTAGE_Z + 0.5, 0f, VANTAGE_PITCH);
    hideHandAndCrosshair();
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot(label, WINDOW);
  }

  private static void captureSingleCowSetup(String stageName, int comparatorX) {
    AutomationClientTestBase.placeStageAtSavedOrigin(stageName);
    int farmY = AutomationClientTestBase.GROUND_Y + 1;
    int sceneZ = AutomationClientTestBase.SCENE_Z;
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "cow", 0, farmY, sceneZ);
    AutomationClientTestBase.awaitAllResults(
        "wiki_" + stageName,
        0,
        farmY,
        sceneZ,
        AutomationClientTestBase.comparatorPowered(
            comparatorX, AutomationClientTestBase.GROUND_Y, sceneZ));
    captureAutomationSetup("automation_" + stageName);
  }

  private static void openWorkingFarmScreen(String farmId, String mobName) {
    enterTestArea(0);
    placeFarm(farmId, 0, 2);
    fillContainerSlot(0, FARM_Y, 2, 0, mobCaptureCard(mobName, "COMMON"), 1);
    fillContainerSlot(0, FARM_Y, 2, 4, MOD_NAMESPACE + "speed_enhancement", 1);
    fillContainerSlot(0, FARM_Y, 2, 5, MOD_NAMESPACE + "speed_enhancement", 1);
    fillContainerSlot(0, FARM_Y, 2, 6, MOD_NAMESPACE + "loot_enhancement", 1);
    client.openBlockScreen(0, FARM_Y, 2, Until.screen(MOB_FARM_SCREEN_ID));
    client.awaitValue(
        "two result stacks in the farm output",
        () -> client.menuSlot(FIRST_MOB_FARM_RESULT_MENU_SLOT + 1).item().count(),
        count -> count > 0,
        RESULT_TIMEOUT);
  }

  private static void captureCardBinder(
      String binderId, int title, List<String> cards, String searchQuery) {
    enterTestArea(-90);
    for (int i = 0; i < cards.size(); i++) {
      String[] mobAndRarity = cards.get(i).split(":");
      client.setItemInSlot(
          FIRST_MAIN_INVENTORY_SLOT + i, mobCaptureCard(mobAndRarity[0], mobAndRarity[1]), 1);
    }
    int binderHotbarSlot =
        client.equip(MOD_NAMESPACE + binderId + "{CardBinderTitle:" + title + "}");
    client.useHeldItem();
    client.await(Until.screen(CARD_BINDER_SCREEN_ID));
    for (int i = 0; i < cards.size(); i++) {
      client
          .api()
          .gui()
          .click(
              Parameters.of()
                  .with("target", By.slot(FIRST_BINDER_PLAYER_INVENTORY_MENU_SLOT + i).asTarget())
                  .withStrings("modifiers", List.of("shift")));
    }
    client.await(Until.ticksElapsed(5));
    client.saveScreenshot(binderId + "_page", WINDOW_PANEL);

    By emptyInventorySlot = By.slot(FIRST_BINDER_PLAYER_INVENTORY_MENU_SLOT + cards.size());
    for (int i = 0; i < cards.size(); i++) {
      client.hover(By.slot(i));
      client.await(Until.ticksElapsed(5));
      client.hover(emptyInventorySlot);
      client.await(Until.ticksElapsed(5));
      client.saveScreenshot(binderId + "_preview_" + cards.get(i).split(":")[0], WINDOW_PANEL);
    }
    client.hover(By.slot(0));
    client.await(Until.ticksElapsed(5));
    client.saveScreenshot(binderId + "_hovered_card", WINDOW);

    client.click(By.role("editbox"));
    client.type(By.role("editbox"), searchQuery, true);
    client.await(Until.ticksElapsed(5));
    client.saveScreenshot(binderId + "_search", WINDOW_PANEL);

    client.closeScreen();
    client.await(Until.noScreen());
    openChest();
    hoverAndCapture(FIRST_CHEST_HOTBAR_MENU_SLOT + binderHotbarSlot, binderId + "_tooltip");
  }

  private static void craftCardBinder(String binderId, String sideIngredient) {
    enterTestArea(0);
    client.setItemInSlot(FIRST_MAIN_INVENTORY_SLOT, "minecraft:leather", 6);
    client.setItemInSlot(FIRST_MAIN_INVENTORY_SLOT + 1, sideIngredient, 2);
    client.setItemInSlot(FIRST_MAIN_INVENTORY_SLOT + 2, "minecraft:book", 1);
    client.setBlock(0, FARM_Y, 2, "minecraft:crafting_table");
    client.openBlockScreen(0, FARM_Y, 2);

    Map<Integer, List<Integer>> gridSlotsByInventoryMenuSlot =
        Map.of(
            FIRST_CRAFTING_MAIN_INVENTORY_MENU_SLOT, List.of(1, 3, 4, 6, 7, 9),
            FIRST_CRAFTING_MAIN_INVENTORY_MENU_SLOT + 1, List.of(2, 8),
            FIRST_CRAFTING_MAIN_INVENTORY_MENU_SLOT + 2, List.of(CRAFTING_TABLE_CENTER_SLOT));
    for (Map.Entry<Integer, List<Integer>> ingredient : gridSlotsByInventoryMenuSlot.entrySet()) {
      client.click(By.slot(ingredient.getKey()));
      for (int gridSlot : ingredient.getValue()) {
        rightClickSlot(gridSlot);
      }
    }
    client.await(Until.ticksElapsed(10));
    client.saveScreenshot(binderId + "_recipe", WINDOW_PANEL);
    client.closeScreen();
    client.await(Until.noScreen());
    client.clearInventory();
  }

  private static Optional<Entity> findBobber() {
    return client.state().entitiesGet(Parameters.of("type", FISHING_BOBBER)).entities().stream()
        .findFirst();
  }

  private static void awaitBite() {
    long deadline = System.nanoTime() + BITE_TIMEOUT.toNanos();
    double previousY = Double.NaN;
    int settledPolls = 0;
    double floatingY = Double.NEGATIVE_INFINITY;
    while (System.nanoTime() < deadline) {
      client.await(Until.ticksElapsed(1));
      Optional<Entity> bobber = findBobber();
      if (bobber.isEmpty()) {
        return;
      }

      double bobberY = bobber.get().position().y();
      if (settledPolls < SETTLED_BOBBER_POLLS) {
        if (Math.abs(bobberY - previousY) < SETTLED_BOBBER_MOTION) {
          settledPolls++;
        } else {
          settledPolls = 0;
        }
        previousY = bobberY;
        continue;
      }

      floatingY = Math.max(floatingY, bobberY);
      if (bobberY < floatingY - BITE_DIP) {
        return;
      }
    }
  }

  @Test
  void binderItems() {
    enterTestArea(0);
    for (String binderId : List.of("card_binder", "nether_card_binder", "end_card_binder")) {
      client.saveItemRender(binderId, MOD_NAMESPACE + binderId, 96);
    }
  }

  @Test
  void overworldCardBinder() {
    captureCardBinder(
        "card_binder",
        1,
        List.of(
            "chicken:COMMON",
            "cow:COMMON",
            "sheep:COMMON",
            "pig:COMMON",
            "drowned:COMMON",
            "zombie:COMMON",
            "skeleton:COMMON",
            "creeper:COMMON",
            "zombie_villager:COMMON",
            "fox:UNCOMMON",
            "axolotl:UNCOMMON",
            "goat:UNCOMMON",
            "ravager:RARE",
            "vindicator:RARE",
            "warden:EPIC"),
        "zombie");
  }

  @Test
  void netherCardBinder() {
    captureCardBinder(
        "nether_card_binder",
        3,
        List.of(
            "piglin:COMMON",
            "zombified_piglin:UNCOMMON",
            "hoglin:UNCOMMON",
            "blaze:RARE",
            "magma_cube:RARE",
            "strider:RARE",
            "ghast:RARE",
            "wither_skeleton:EPIC",
            "piglin_brute:EPIC"),
        "piglin");
  }

  @Test
  void endCardBinder() {
    captureCardBinder(
        "end_card_binder",
        0,
        List.of("enderman:UNCOMMON", "endermite:UNCOMMON", "shulker:RARE", "ender_dragon:EPIC"),
        "ender");
  }

  @Test
  void cardBinderRecipes() {
    craftCardBinder("card_binder", "minecraft:string");
    craftCardBinder("nether_card_binder", "minecraft:blaze_powder");
    craftCardBinder("end_card_binder", "minecraft:ender_pearl");
  }

  @Test
  void captureCardsInChest() {
    enterTestArea(0);
    client.setBlock(CHEST_X, FARM_Y, CHEST_Z, "minecraft:chest");
    List<String> cards =
        List.of("cow:COMMON", "enderman:UNCOMMON", "blaze:RARE", "wither_skeleton:EPIC");
    for (int i = 0; i < cards.size(); i++) {
      String[] mobAndRarity = cards.get(i).split(":");
      fillContainerSlot(
          CHEST_X, FARM_Y, CHEST_Z, 11 + i, mobCaptureCard(mobAndRarity[0], mobAndRarity[1]), 1);
    }
    fillContainerSlot(CHEST_X, FARM_Y, CHEST_Z, 15, mobCaptureCard("chicken", "COMMON"), 12);
    client.openBlockScreen(CHEST_X, FARM_Y, CHEST_Z);
    client.saveScreenshot("capture_cards_chest", WINDOW_PANEL);
    hoverAndCapture(13, "capture_card_tooltip");
    hoverAndCapture(15, "capture_card_stack_tooltip");
  }

  @Test
  void catchMobWithNet() {
    enterTestArea(0);
    UUID cow =
        client.spawnEntity(
            EntitySpawn.of("minecraft:cow", 0.5, FARM_Y, 3.5)
                .withRotation(150f, 0f)
                .withNoAi(true)
                .withNbt("{Health:4.0f}"));
    int netHotbarSlot = client.equip(MOD_NAMESPACE + "enduring_capture_net");
    client.renderSettings(
        Parameters.of()
            .with("gui", true)
            .with("hud", false)
            .with("hand", true)
            .with("crosshair", false));
    client.lookAtEntity(cow);
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot("catch_cow_before", WINDOW);

    client.useHeldItem();
    client.await(Until.entityAbsent(Parameters.of("uuid", cow.toString())));
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot("catch_cow_after", WINDOW);

    openChest();
    hoverAndCapture(FIRST_CHEST_HOTBAR_MENU_SLOT + netHotbarSlot, "caught_cow_tooltip");
    client.closeScreen();
    client.await(Until.noScreen());
    client.setBlock(CHEST_X, FARM_Y, CHEST_Z, "minecraft:air");

    placeFarm("animal_plains_farm", 0, 3);
    client.useOnBlock(0, FARM_Y, 3);
    client.teleport(0.5, FARM_Y, 1.0, 0f, 25f);
    hideHandAndCrosshair();
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot("farm_with_cow", WINDOW);

    client.lookAt(0, FARM_Y, 3);
    client.renderSettings(
        Parameters.of()
            .with("gui", true)
            .with("hud", false)
            .with("hand", false)
            .with("crosshair", false));
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot("jade_farm", WINDOW);

    client.openBlockScreen(0, FARM_Y, 3, Until.screen(MOB_FARM_SCREEN_ID));
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot("farm_screen_caught_cow", WINDOW_PANEL);
  }

  @Test
  void fishingCard() {
    enterTestArea(20);
    client.fill(TestArea.between(-4, PLATFORM_Y - 1, 2, 4, PLATFORM_Y - 1, 7), "minecraft:stone");
    client.fill(TestArea.between(-4, PLATFORM_Y, 2, 4, PLATFORM_Y, 7), "minecraft:water");
    client.equip(LURE_FISHING_ROD);
    for (int cast = 0; cast < MAXIMUM_CASTS && client.itemCount(MOB_CAPTURE_CARD) == 0; cast++) {
      client.useHeldItem();
      awaitBite();
      client.useHeldItem();
      client.await(Until.ticksElapsed(SETTLE_TICKS));
    }
    client.equip("minecraft:stick");
    client.setBlock(-2, FARM_Y, 0, "minecraft:chest");
    client.openBlockScreen(-2, FARM_Y, 0);
    client.saveScreenshot("fishing_result", WINDOW_PANEL);
    int cardSlot = client.slotOf(MOB_CAPTURE_CARD).orElseThrow();
    if (cardSlot < FIRST_MAIN_INVENTORY_SLOT) {
      hoverAndCapture(FIRST_CHEST_HOTBAR_MENU_SLOT + cardSlot, "fishing_card_tooltip");
    } else {
      hoverAndCapture(cardSlot + CHEST_MENU_MAIN_INVENTORY_OFFSET, "fishing_card_tooltip");
    }
  }

  @Test
  void farmScreenAndThemes() {
    openWorkingFarmScreen("animal_plains_farm", "cow");
    client.saveScreenshot("farm_screen_card", WINDOW_PANEL);

    client.hover(THEME_BUTTON);
    client.await(Until.ticksElapsed(5));
    client.saveScreenshot("theme_button_hover", WINDOW);

    Set<String> shownThemes = new LinkedHashSet<>();
    String shownTheme = client.widget(THEME_BUTTON).string(By.FIELD_TEXT);
    while (shownThemes.add(shownTheme) && shownThemes.size() <= MAXIMUM_THEME_CLICKS) {
      client.saveScreenshot("theme_" + shownThemes.size() + "_" + shownTheme, WINDOW_PANEL);
      client.click(THEME_BUTTON);
      shownTheme = client.widget(THEME_BUTTON).string(By.FIELD_TEXT);
    }
  }

  @Test
  void slotHints() {
    openFarm("animal_plains_farm");
    client.await(Until.ticksElapsed(SETTLE_TICKS));
    client.saveScreenshot("slot_hints", WINDOW_PANEL);
    hoverAndCapture(FIRST_MOB_FARM_ENHANCEMENT_MENU_SLOT, "slot_hint_tooltip");
    hoverAndCapture(0, "mob_slot_tooltip");
  }

  @Test
  @EnabledIfModLoaded("create")
  void createBeltSetup() {
    AutomationClientTestBase.placeStageAtSavedOrigin(AutomationClientTestBase.CREATE_BELT_STAGE);
    int farmY = AutomationClientTestBase.GROUND_Y + 2;
    int sceneZ = AutomationClientTestBase.SCENE_Z;
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "chicken", -2, farmY, sceneZ);
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "cow", 0, farmY, sceneZ);
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "sheep", 2, farmY, sceneZ);
    AutomationClientTestBase.awaitAllResults(
        "wiki_create_belt",
        0,
        farmY,
        sceneZ,
        AutomationClientTestBase.comparatorPowered(
            6, AutomationClientTestBase.GROUND_Y, sceneZ - 1));
    captureAutomationSetup("automation_create_belt");
  }

  @Test
  @EnabledIfModLoaded("create")
  void createChuteSetup() {
    AutomationClientTestBase.placeStageAtSavedOrigin(AutomationClientTestBase.CREATE_CHUTE_STAGE);
    int farmY = AutomationClientTestBase.GROUND_Y + 3;
    int sceneZ = AutomationClientTestBase.SCENE_Z;
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "chicken", 0, farmY, sceneZ);
    AutomationClientTestBase.awaitAllResults(
        "wiki_create_chute",
        0,
        farmY,
        sceneZ,
        AutomationClientTestBase.comparatorPowered(1, AutomationClientTestBase.GROUND_Y, sceneZ));
    captureAutomationSetup("automation_create_chute");
  }

  @Test
  @EnabledIfModLoaded("ae2")
  void appliedEnergisticsSetup() {
    captureSingleCowSetup(AutomationClientTestBase.APPLIED_ENERGISTICS_STAGE, 3);
  }

  @Test
  @EnabledIfModLoaded("pipez")
  void pipezSetup() {
    captureSingleCowSetup(AutomationClientTestBase.PIPEZ_STAGE, 3);
  }

  @Test
  @EnabledIfModLoaded("refinedstorage")
  void refinedStorageSetup() {
    captureSingleCowSetup(AutomationClientTestBase.REFINED_STORAGE_STAGE, 4);
  }

  @Test
  @EnabledIfModLoaded("sophisticatedstorage")
  void sophisticatedStorageSetup() {
    AutomationClientTestBase.placeStageAtSavedOrigin(
        AutomationClientTestBase.SOPHISTICATED_STORAGE_STAGE);
    int farmY = AutomationClientTestBase.GROUND_Y + 1;
    int sceneZ = AutomationClientTestBase.SCENE_Z;
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "chicken", -3, farmY, sceneZ);
    AutomationClientTestBase.placeWorkingFarm("ocean_farm", "salmon", 0, farmY, sceneZ);
    AutomationClientTestBase.placeWorkingFarm("iron_golem_farm", "iron_golem", 3, farmY, sceneZ);
    AutomationClientTestBase.awaitAllResults(
        "wiki_sophisticated_storage",
        0,
        farmY,
        sceneZ,
        AutomationClientTestBase.comparatorPowered(
            -3, AutomationClientTestBase.GROUND_Y, sceneZ + 1),
        AutomationClientTestBase.comparatorPowered(
            0, AutomationClientTestBase.GROUND_Y, sceneZ + 1),
        AutomationClientTestBase.comparatorPowered(
            3, AutomationClientTestBase.GROUND_Y, sceneZ + 1));
    captureAutomationSetup("automation_sophisticated_storage");
  }

  @Test
  @EnabledIfModLoaded("storagedrawers")
  void storageDrawersSetup() {
    AutomationClientTestBase.placeStageAtSavedOrigin(
        AutomationClientTestBase.STORAGE_DRAWERS_STAGE);
    int farmY = AutomationClientTestBase.GROUND_Y + 2;
    int sceneZ = AutomationClientTestBase.SCENE_Z;
    AutomationClientTestBase.placeWorkingFarm("animal_plains_farm", "chicken", 0, farmY, sceneZ);
    AutomationClientTestBase.awaitAllResults(
        "wiki_storage_drawers",
        0,
        farmY,
        sceneZ,
        AutomationClientTestBase.comparatorPowered(
            0, AutomationClientTestBase.GROUND_Y, sceneZ + 1));
    captureAutomationSetup("automation_storage_drawers");
  }
}
