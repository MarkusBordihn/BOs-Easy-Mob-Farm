/*
 * Copyright 2024 Markus Bordihn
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

package de.markusbordihn.easymobfarm.item;

import de.markusbordihn.easymobfarm.data.enhancement.FrogCatalystType;
import de.markusbordihn.easymobfarm.item.cardbinder.CardBinderItem;
import de.markusbordihn.easymobfarm.item.cardbinder.CardBinderStyle;
import de.markusbordihn.easymobfarm.item.consumables.MilkBottleItem;
import de.markusbordihn.easymobfarm.item.mobcapturecard.BlankMobCaptureCardItem;
import de.markusbordihn.easymobfarm.item.mobcapturecard.CreativeBlankMobCaptureCardItem;
import de.markusbordihn.easymobfarm.item.mobcapturecard.MobCaptureCardItem;
import de.markusbordihn.easymobfarm.item.mobcatcher.CreativeMobCatcherItem;
import de.markusbordihn.easymobfarm.item.mobcatcher.EnduringCaptureNetItem;
import de.markusbordihn.easymobfarm.item.mobcatcher.IronboundContainmentCageItem;
import de.markusbordihn.easymobfarm.item.mobcatcher.MysticBindingCrystalItem;
import de.markusbordihn.easymobfarm.item.mobcatcher.VoidBindingChainItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.CreativeSpeedEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.EggCollectorEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.ExperienceEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.FrogCatalystEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.HoneyExtractorEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.HoneyHarvesterFrameEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.KnifeEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.LootEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.LuckEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.MilkExtractorEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.PollenTrapEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.SheepEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.SpeedEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.SwordEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.filter.NoFlowersFilterItem;
import de.markusbordihn.easymobfarm.item.upgrade.filter.NoMeatFilterItem;
import de.markusbordihn.easymobfarm.item.upgrade.slot.BigSlotUpgradeItem;
import de.markusbordihn.easymobfarm.item.upgrade.slot.SmallSlotUpgradeItem;
import net.minecraft.world.item.Item;

public class Items {

  public static final Item BLANK_MOB_CAPTURE_CARD = new BlankMobCaptureCardItem();
  public static final Item CREATIVE_MOB_CAPTURE_CARD = new CreativeBlankMobCaptureCardItem();
  public static final Item MOB_CAPTURE_CARD = new MobCaptureCardItem();

  public static final Item CREATIVE_SPEED_ENHANCEMENT = new CreativeSpeedEnhancementItem();
  public static final Item EGG_COLLECTOR_ENHANCEMENT = new EggCollectorEnhancementItem();
  public static final Item EXPERIENCE_ENHANCEMENT = new ExperienceEnhancementItem();
  public static final Item FROG_CATALYST_COLD_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.COLD);
  public static final Item FROG_CATALYST_TEMPERATE_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.TEMPERATE);
  public static final Item FROG_CATALYST_WARM_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.WARM);
  public static final Item FROG_CATALYST_WHITE_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.WHITE);
  public static final Item FROG_CATALYST_ORANGE_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.ORANGE);
  public static final Item FROG_CATALYST_MAGENTA_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.MAGENTA);
  public static final Item FROG_CATALYST_LIGHT_BLUE_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.LIGHT_BLUE);
  public static final Item FROG_CATALYST_YELLOW_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.YELLOW);
  public static final Item FROG_CATALYST_LIME_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.LIME);
  public static final Item FROG_CATALYST_PINK_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.PINK);
  public static final Item FROG_CATALYST_GRAY_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.GRAY);
  public static final Item FROG_CATALYST_LIGHT_GRAY_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.LIGHT_GRAY);
  public static final Item FROG_CATALYST_CYAN_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.CYAN);
  public static final Item FROG_CATALYST_PURPLE_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.PURPLE);
  public static final Item FROG_CATALYST_BLUE_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.BLUE);
  public static final Item FROG_CATALYST_BROWN_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.BROWN);
  public static final Item FROG_CATALYST_GREEN_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.GREEN);
  public static final Item FROG_CATALYST_RED_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.RED);
  public static final Item FROG_CATALYST_BLACK_ENHANCEMENT =
      new FrogCatalystEnhancementItem(FrogCatalystType.BLACK);

  public static final Item HONEY_EXTRACTOR_ENHANCEMENT = new HoneyExtractorEnhancementItem();
  public static final Item HONEY_HARVESTER_FRAME_ENHANCEMENT =
      new HoneyHarvesterFrameEnhancementItem();
  public static final Item KNIFE_ENHANCEMENT = new KnifeEnhancementItem();
  public static final Item LOOT_ENHANCEMENT = new LootEnhancementItem();
  public static final Item LUCK_ENHANCEMENT = new LuckEnhancementItem();
  public static final Item MILK_EXTRACTOR_ENHANCEMENT = new MilkExtractorEnhancementItem();
  public static final Item POLLEN_TRAP_ENHANCEMENT = new PollenTrapEnhancementItem();
  public static final Item SHEEP_ENHANCEMENT = new SheepEnhancementItem();
  public static final Item SPEED_ENHANCEMENT = new SpeedEnhancementItem();
  public static final Item SWORD_ENHANCEMENT = new SwordEnhancementItem();

  public static final Item NO_FLOWERS_FILTER = new NoFlowersFilterItem();
  public static final Item NO_MEAT_FILTER = new NoMeatFilterItem();

  public static final Item BIG_SLOT_UPGRADE = new BigSlotUpgradeItem();
  public static final Item SMALL_SLOT_UPGRADE = new SmallSlotUpgradeItem();

  public static final Item CREATIVE_MOB_CATCHER = new CreativeMobCatcherItem();
  public static final Item ENDURING_CAPTURE_NET = new EnduringCaptureNetItem();
  public static final Item IRONBOUND_CONTAINMENT_CAGE = new IronboundContainmentCageItem();
  public static final Item MYSTIC_BINDING_CRYSTAL = new MysticBindingCrystalItem();
  public static final Item VOID_BINDING_CHAIN = new VoidBindingChainItem();

  public static final Item MILK_BOTTLE = new MilkBottleItem();

  public static final Item CARD_BINDER = new CardBinderItem(CardBinderStyle.OVERWORLD);
  public static final Item NETHER_CARD_BINDER = new CardBinderItem(CardBinderStyle.NETHER);
  public static final Item END_CARD_BINDER = new CardBinderItem(CardBinderStyle.END);

  private Items() {}
}
