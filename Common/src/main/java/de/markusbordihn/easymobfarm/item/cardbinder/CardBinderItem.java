/*
 * Copyright 2025 Markus Bordihn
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

import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.capture.MobCaptureManager;
import de.markusbordihn.easymobfarm.data.capture.MobRarityData;
import de.markusbordihn.easymobfarm.item.MobFarmItem;
import de.markusbordihn.easymobfarm.menu.CardBinderMenu;
import de.markusbordihn.easymobfarm.network.components.TextComponent;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class CardBinderItem extends MobFarmItem {

  public static final String ID = "card_binder";
  public static final String NBT_ITEMS = "CardBinderItems";
  public static final String NBT_TITLE = "CardBinderTitle";
  public static final int CONTAINER_SIZE = 250;
  private static final String NBT_ITEM_TAG = "tag";

  private final CardBinderStyle style;

  public CardBinderItem(CardBinderStyle style) {
    super(new Properties().stacksTo(1));
    this.style = style;
  }

  public CardBinderStyle style() {
    return this.style;
  }

  public static Map<Rarity, Integer> countRarities(CompoundTag binderTag) {
    Map<Rarity, Integer> rarityCounts = new EnumMap<>(Rarity.class);
    if (binderTag == null || !binderTag.contains(NBT_ITEMS, Tag.TAG_LIST)) {
      return rarityCounts;
    }

    for (Tag itemTag : binderTag.getList(NBT_ITEMS, Tag.TAG_COMPOUND)) {
      String rarityName =
          ((CompoundTag) itemTag)
              .getCompound(NBT_ITEM_TAG)
              .getCompound(MobCaptureManager.MOB_CAPTURE_DATA_TAG)
              .getString(MobRarityData.RARITY_TAG);
      for (Rarity rarity : Rarity.values()) {
        if (rarity.name().equals(rarityName)) {
          rarityCounts.merge(rarity, 1, Integer::sum);
        }
      }
    }
    return rarityCounts;
  }

  public static SimpleContainer loadCards(ItemStack binderStack) {
    SimpleContainer container = new SimpleContainer(CONTAINER_SIZE);
    CompoundTag tag = binderStack.getTag();
    if (tag != null && tag.contains(NBT_ITEMS, Tag.TAG_LIST)) {
      ListTag listTag = tag.getList(NBT_ITEMS, Tag.TAG_COMPOUND);
      for (int i = 0; i < listTag.size(); i++) {
        CompoundTag itemTag = listTag.getCompound(i);
        int slot = itemTag.getByte("Slot") & 255;
        if (slot < CONTAINER_SIZE) {
          container.setItem(slot, ItemStack.of(itemTag));
        }
      }
    }
    return container;
  }

  public static void saveCards(ItemStack binderStack, SimpleContainer container) {
    binderStack.getOrCreateTag().put(NBT_ITEMS, createItemsTag(container));
  }

  public static boolean holdsSameCards(ItemStack binderStack, SimpleContainer container) {
    CompoundTag tag = binderStack.getTag();
    ListTag savedItems =
        tag != null && tag.contains(NBT_ITEMS, Tag.TAG_LIST)
            ? tag.getList(NBT_ITEMS, Tag.TAG_COMPOUND)
            : new ListTag();
    return savedItems.equals(createItemsTag(container));
  }

  private static ListTag createItemsTag(SimpleContainer container) {
    ListTag listTag = new ListTag();
    for (int i = 0; i < container.getContainerSize(); i++) {
      ItemStack stack = container.getItem(i);
      if (!stack.isEmpty()) {
        CompoundTag itemTag = new CompoundTag();
        itemTag.putByte("Slot", (byte) i);
        stack.save(itemTag);
        listTag.add(itemTag);
      }
    }
    return listTag;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    ItemStack itemStack = player.getItemInHand(hand);
    if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
      serverPlayer.openMenu(new CardBinderMenuProvider(itemStack));
    }
    return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
  }

  @Override
  public void onCraftedBy(ItemStack itemStack, Level level, Player player) {
    super.onCraftedBy(itemStack, level, player);
    if (level.isClientSide) {
      return;
    }

    CompoundTag tag = itemStack.getOrCreateTag();
    if (!tag.contains(NBT_TITLE, Tag.TAG_INT)) {
      tag.putInt(NBT_TITLE, level.getRandom().nextInt(CardBinderStyle.TITLE_COUNT));
    }
  }

  @Override
  public Component getName(ItemStack itemStack) {
    CompoundTag tag = itemStack.getTag();
    if (tag == null || !tag.contains(NBT_TITLE, Tag.TAG_INT)) {
      return super.getName(itemStack);
    }

    return Component.translatable(
        this.getDescriptionId()
            + ".title."
            + Math.floorMod(tag.getInt(NBT_TITLE), CardBinderStyle.TITLE_COUNT));
  }

  @Override
  public void appendHoverText(
      ItemStack itemStack, Level level, List<Component> tooltip, TooltipFlag flag) {
    CompoundTag tag = itemStack.getTag();
    int cardCount = 0;
    if (tag != null && tag.contains(NBT_ITEMS, Tag.TAG_LIST)) {
      cardCount = tag.getList(NBT_ITEMS, Tag.TAG_COMPOUND).size();
    }
    addTooltip(
        tooltip,
        TextComponent.getTranslatedTextRaw(
            Constants.TOOLTIP_PREFIX + ID, new Object[] {cardCount, CONTAINER_SIZE}));

    for (Map.Entry<Rarity, Integer> rarityCount : countRarities(tag).entrySet()) {
      tooltip.add(
          Component.translatable(
                  Constants.TOOLTIP_PREFIX + ID + ".rarity_count",
                  rarityCount.getValue(),
                  Component.translatable(
                      Constants.TEXT_PREFIX
                          + "rarity."
                          + rarityCount.getKey().name().toLowerCase(Locale.ROOT)))
              .withStyle(rarityCount.getKey().color));
    }
  }

  private record CardBinderMenuProvider(ItemStack binderStack) implements MenuProvider {

    @Override
    public Component getDisplayName() {
      return this.binderStack.getHoverName();
    }

    @Override
    public AbstractContainerMenu createMenu(
        int containerId, Inventory playerInventory, Player player) {
      return new CardBinderMenu(
          CardBinderMenu.MENU_TYPE_SUPPLIER.get(), containerId, playerInventory, binderStack);
    }
  }
}
