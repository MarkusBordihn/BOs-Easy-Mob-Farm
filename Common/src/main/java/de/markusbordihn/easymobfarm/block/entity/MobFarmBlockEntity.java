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

package de.markusbordihn.easymobfarm.block.entity;

import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.block.MobFarmBlock;
import de.markusbordihn.easymobfarm.capture.MobCaptureManager;
import de.markusbordihn.easymobfarm.component.DataComponents;
import de.markusbordihn.easymobfarm.config.MobFarmBonusConfig;
import de.markusbordihn.easymobfarm.config.MobFarmConfig;
import de.markusbordihn.easymobfarm.data.capture.MobCaptureData;
import de.markusbordihn.easymobfarm.data.capture.MobCaptureDataSupport;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmContainerData;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmData;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmDataEntry;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmSlot;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmSlots;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmStatus;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmTierLevel;
import de.markusbordihn.easymobfarm.data.mobfarm.MobFarmType;
import de.markusbordihn.easymobfarm.data.mobfarm.RedstoneMode;
import de.markusbordihn.easymobfarm.experience.ExperienceManager;
import de.markusbordihn.easymobfarm.item.mobcapturecard.MobCaptureCardItem;
import de.markusbordihn.easymobfarm.item.upgrade.EnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.FilterItem;
import de.markusbordihn.easymobfarm.item.upgrade.SlotUpgradeItem;
import de.markusbordihn.easymobfarm.item.upgrade.enhancement.SpeedEnhancementItem;
import de.markusbordihn.easymobfarm.item.upgrade.filter.NoFlowersFilterItem;
import de.markusbordihn.easymobfarm.item.upgrade.filter.NoMeatFilterItem;
import de.markusbordihn.easymobfarm.loot.LootManager;
import de.markusbordihn.easymobfarm.menu.MobFarmMenu;
import de.markusbordihn.easymobfarm.network.components.TextComponent;
import de.markusbordihn.easymobfarm.tags.ModItemTags;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobFarmBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

  public static final String ID = "mob_farm_entity";
  public static final int DEFAULT_PROCESSING_TICKS = 20;
  public static final int DEFAULT_RECHECK_TICKS = 200;
  public static final String TIER_LEVEL_TAG = "TierLevel";
  public static final String FARM_TYPE_TAG = "FarmType";
  public static final String OWNER_TAG = "Owner";
  public static final String CAPTURED_MOB_EXPERIENCE_TAG = "CapturedMobExperience";
  public static final String BUFFER_PROCESS_TICK_TAG = "BufferProcessTick";
  public static final String ITEM_BUFFER_TAG = "ItemBuffer";
  public static final String REDSTONE_MODE_TAG = "RedstoneMode";
  protected static final Logger log = LogManager.getLogger(Constants.LOG_NAME);
  private static final int MAX_BUFFERED_ITEMS_PER_TICK = 8;
  private static final int[] RESULT_SLOTS =
      MobFarmSlots.RESULT_SLOTS.stream().mapToInt(MobFarmSlot::index).toArray();
  private static final Random random = new Random();
  private static final UUID EMPTY_UUID = new UUID(0, 0);
  private final ContainerData data;
  private final int processingDelay;
  private final Queue<ItemStack> itemBuffer = new LinkedList<>();
  protected NonNullList<ItemStack> items =
      NonNullList.withSize(MobFarmMenu.CONTAINER_SIZE, ItemStack.EMPTY);
  private MobFarmType mobFarmType;
  private int farmTierLevel;
  private UUID owner;
  private int numberOfOutputSlots = MobFarmMenu.MIN_NUMBER_OF_OUTPUT_SLOTS;
  private int farmProgress = 0;
  private int farmProgressionSpeed = DEFAULT_PROCESSING_TICKS;
  private int farmStatus = MobFarmStatus.IDLE;
  private int capturedMobExperience = -1;
  private int bufferProcessTick = 0;
  private int lastResultItemCount = -1;
  private RedstoneMode redstoneMode = RedstoneMode.DEFAULT;

  public MobFarmBlockEntity(
      final BlockEntityType<?> blockEntityType,
      final BlockPos blockPos,
      final BlockState blockState) {
    this(
        blockEntityType,
        blockPos,
        blockState,
        MobFarmBlock.getTierLevel(blockState),
        MobFarmBlock.getFarmType(blockState));
  }

  public MobFarmBlockEntity(
      final BlockEntityType<?> blockEntityType,
      final BlockPos blockPos,
      final BlockState blockState,
      final int farmTierLevel,
      final MobFarmType mobFarmType) {
    super(blockEntityType, blockPos, blockState);
    this.data = new MobFarmContainerData(this);
    this.setFarmTierLevel(farmTierLevel);
    this.mobFarmType = mobFarmType;

    // Add random delay (0 - DEFAULT_PROCESSING_TICKS) to avoid processing at the same time.
    this.processingDelay =
        Math.min(
            Math.max(
                (Math.abs(blockPos.getX() * 31 + blockPos.getZ() * 17) % DEFAULT_PROCESSING_TICKS)
                    + new Random().nextInt(5),
                0),
            DEFAULT_PROCESSING_TICKS - 1);

    this.setChanged();
  }

  public static void serverTick(
      final Level level,
      final BlockPos blockPos,
      final BlockState blockState,
      final MobFarmBlockEntity blockEntity) {

    // Process buffered items every bufferProcessInterval ticks (default: 20)
    if (MobFarmConfig.enableItemBuffer
        && !blockEntity.itemBuffer.isEmpty()
        && level.getGameTime() % MobFarmConfig.bufferProcessInterval
            == blockEntity.bufferProcessTick) {
      blockEntity.processBufferedItems();
    }

    if (level.getGameTime() % DEFAULT_RECHECK_TICKS == blockEntity.processingDelay) {
      blockEntity.refreshStalledOutputCapabilities();
    }

    // Check if redstone power is active.
    if (!blockEntity.redstoneMode.allowsProcessing(blockState.getValue(MobFarmBlock.POWERED))) {
      if (blockEntity.farmStatus != MobFarmStatus.DISABLED) {
        blockEntity.farmStatus = MobFarmStatus.DISABLED;
      }
      return;
    }

    // Check if slot is filled.
    if (!blockEntity.hasCapturedMob() || blockEntity.farmStatus == MobFarmStatus.DISABLED) {
      if (blockEntity.farmStatus != MobFarmStatus.IDLE) {
        blockEntity.farmStatus = MobFarmStatus.IDLE;
      }
      return;
    }

    // If farm was full, check if it can process again normally after 200 ticks.
    if (blockEntity.farmStatus == MobFarmStatus.FULL) {
      if (level.getGameTime() % DEFAULT_RECHECK_TICKS == 0 && blockEntity.canProcessingResults()) {
        log.debug(
            "Mob farm block entity at {} is no longer full and can process results again",
            blockEntity.getBlockPos());
        blockEntity.farmStatus = MobFarmStatus.IDLE;
      } else {
        return;
      }
    }

    // Checks only run every 20 ticks, for performance reasons.
    if (level.getGameTime() % DEFAULT_PROCESSING_TICKS != blockEntity.processingDelay) {
      return;
    }

    if (!blockEntity.hasCapturedMobEntity()) {
      blockEntity.updateUnusableCapturedMobStatus();
      return;
    }

    // Compute enhancement items once to avoid redundant slot iterations this tick.
    List<EnhancementItem> enhancementItems = blockEntity.getEnchantmentItems();

    // Increase farm progress
    if (blockEntity.farmProgress < MobFarmConfig.farmProgressingTime) {
      // Calculate farm progression speed and increase farm progress
      int farmProgressionSpeed = getEffectiveFarmProgressionSpeed(blockEntity, enhancementItems);
      blockEntity.farmProgress =
          Math.min(
              blockEntity.farmProgress + farmProgressionSpeed, MobFarmConfig.farmProgressingTime);
      blockEntity.farmStatus = MobFarmStatus.WORKING;
      return;
    }

    // Check if owner is online for processing results.
    if (MobFarmConfig.processingRequiresOwnerToBeOnline
        && blockEntity.hasOwner()
        && level.getPlayerByUUID(blockEntity.getOwner()) == null) {
      return;
    }

    // Processing results
    if (blockEntity.canProcessingResults()) {
      blockEntity.processingResults(enhancementItems);
    } else {
      log.warn(
          "Mob farm block entity at {} is full and can't process results",
          blockEntity.getBlockPos());
      blockEntity.farmStatus = MobFarmStatus.FULL;
    }

    // Reset farm progress
    blockEntity.farmProgress = 0;
  }

  private static int getEffectiveFarmProgressionSpeed(
      MobFarmBlockEntity blockEntity, List<EnhancementItem> enhancementItems) {
    return blockEntity.getFarmProgressionSpeed()
        + blockEntity.getFarmProgressionSpeedBonus(enhancementItems);
  }

  public static float getProcessingSpeed(int tierLevel) {
    return getProcessingSpeed(tierLevel, 0);
  }

  public static float getProcessingSpeed(int tierLevel, int bonusSpeed) {
    int processingTicks =
        DEFAULT_PROCESSING_TICKS
            + switch (tierLevel) {
              case 0 -> MobFarmConfig.tier0progressionUpgradeSpeed;
              case 1 -> MobFarmConfig.tier1progressionUpgradeSpeed;
              case 2 -> MobFarmConfig.tier2progressionUpgradeSpeed;
              case 3 -> MobFarmConfig.tier3progressionUpgradeSpeed;
              default -> 0;
            }
            + bonusSpeed;
    return Math.round((float) MobFarmConfig.farmProgressingTime / processingTicks * 10) / 10.0f;
  }

  public int getFarmProgressionSpeed() {
    return this.farmProgressionSpeed;
  }

  public int getFarmProgressionSpeedBonus() {
    return getFarmProgressionSpeedBonus(this.getEnchantmentItems());
  }

  public int getFarmProgressionSpeedBonus(List<EnhancementItem> enhancementItems) {
    int farmProgressionSpeedBonus = 0;
    for (EnhancementItem enhancementItem :
        MobFarmConfig.getEffectiveEnhancements(enhancementItems, this.getFarmTierLevel())) {
      if (enhancementItem instanceof SpeedEnhancementItem speedEnhancementItem) {
        farmProgressionSpeedBonus += speedEnhancementItem.getUpgradeSpeed();
      }
    }
    return farmProgressionSpeedBonus;
  }

  public List<EnhancementItem> getEnchantmentItems() {
    return getEnchantmentItemsExcept(-1);
  }

  public List<EnhancementItem> getEnchantmentItemsExcept(int slotIndexToIgnore) {
    List<EnhancementItem> enchantmentItems = new ArrayList<>();
    for (MobFarmSlot upgradeSlot : MobFarmSlots.ENHANCEMENT_ITEM_SLOTS) {
      if (upgradeSlot.index() == slotIndexToIgnore) {
        continue;
      }
      ItemStack itemStack = this.getItem(upgradeSlot.index());
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof EnhancementItem enhancementItem) {
        enchantmentItems.add(enhancementItem);
      }
    }
    return enchantmentItems;
  }

  public Set<FilterItem> getFilterItems() {
    Set<FilterItem> filterItems = new HashSet<>();
    for (MobFarmSlot filterSlot : MobFarmSlots.FILTER_ITEM_SLOTS) {
      ItemStack itemStack = this.getItem(filterSlot.index());
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof FilterItem filterItem) {
        filterItems.add(filterItem);
      }
    }
    return filterItems;
  }

  public boolean canAddEnhancementItem(EnhancementItem enhancementItem) {
    return canAddEnhancementItem(enhancementItem, -1);
  }

  public boolean canAddEnhancementItem(EnhancementItem enhancementItem, int slotIndexToIgnore) {
    return MobFarmConfig.canAddEnhancement(
        enhancementItem,
        this.getEnchantmentItemsExcept(slotIndexToIgnore),
        this.getFarmTierLevel());
  }

  public void updateNumberOfOutputSlots() {
    int slots = MobFarmMenu.MIN_NUMBER_OF_OUTPUT_SLOTS;
    for (MobFarmSlot upgradeSlot : MobFarmSlots.SLOT_UPGRADE_ITEM_SLOTS) {
      ItemStack itemStack = this.getItem(upgradeSlot.index());
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof SlotUpgradeItem slotUpgradeItem) {
        slots += slotUpgradeItem.numberOfUpgradeSlots();
      }
    }
    slots =
        Math.min(
            Math.max(MobFarmMenu.MIN_NUMBER_OF_OUTPUT_SLOTS, slots),
            MobFarmMenu.MAX_NUMBER_OF_OUTPUT_SLOTS);
    if (this.numberOfOutputSlots != slots) {
      this.numberOfOutputSlots = slots;
    }
  }

  public boolean canProcessingResults() {
    int startSlotIndex = MobFarmSlots.RESULT_SLOTS.get(0).index();
    for (int slotIndex = startSlotIndex;
        slotIndex < startSlotIndex + this.numberOfOutputSlots;
        slotIndex++) {
      ItemStack slot = this.getItem(slotIndex);
      if (slot.isEmpty() || slot.getCount() < slot.getMaxStackSize()) {
        return true;
      }
    }

    return MobFarmConfig.enableItemBuffer && getBufferSize() < MobFarmConfig.maxBufferSize;
  }

  private boolean processingLuckyDrops(
      MobCaptureData mobCaptureData, NonNullList<ItemStack> lootDrops) {
    if (this.getFarmType() != MobFarmType.LUCKY_DROP_FARM) {
      return false;
    }

    int luckRoll = random.nextInt(100);
    if (luckRoll >= MobFarmConfig.luckyDropFarmLuckPercentage) {
      this.spawnEntity(mobCaptureData.entityType(), this.level, this.getBlockPos().above());
      this.removeItem(MobFarmSlot.CAPTURED_MOB.index(), 1);
      this.farmStatus = MobFarmStatus.IDLE;
      return true;
    }

    if (random.nextInt(2) == 0) {
      NonNullList<ItemStack> luckyDrop =
          LootManager.getLuckyLoot(mobCaptureData, this.getBlockPos(), level);
      if (!luckyDrop.isEmpty()) {
        lootDrops.addAll(luckyDrop);
      }
    }
    return false;
  }

  public void processingResults(List<EnhancementItem> enhancementItems) {
    List<EnhancementItem> effectiveEnhancementItems =
        MobFarmConfig.getEffectiveEnhancements(enhancementItems, this.getFarmTierLevel());
    MobCaptureData mobCaptureData = this.getMobCaptureData();
    if (mobCaptureData == null) {
      return;
    }

    // Verify if the captured mob is valid.
    EntityType<?> entityType = mobCaptureData.entityType();
    if (entityType == null) {
      this.updateUnusableCapturedMobStatus();
      return;
    }

    // Update farm status to processing for visual feedback and other mechanics.
    this.farmStatus = MobFarmStatus.PROCESSING;

    // Get loot drops for captured mob over loot manager and their loot tables.
    NonNullList<ItemStack> lootDrops =
        LootManager.getEntityLoot(mobCaptureData, effectiveEnhancementItems, level);

    // Check if lucky drop farm is active and add additional loot drops.
    if (processingLuckyDrops(mobCaptureData, lootDrops)) {
      return;
    }

    // Add optional bonus loot drops based on the mob farm, tier level and captured mob.
    List<ItemStack> bonusLootDrops =
        MobFarmBonusConfig.getBonusDrop(this.getFarmType(), this.getFarmTierLevel(), entityType);
    LootManager.addBonusDrops(
        lootDrops,
        bonusLootDrops,
        effectiveEnhancementItems,
        entityType,
        mobCaptureData.hasColor() ? mobCaptureData.color().getDyeColor() : null,
        mobCaptureData.variant());

    // Handle loot drops
    this.handleLootDrops(lootDrops);

    // Set farm status to working
    this.farmStatus = MobFarmStatus.IDLE;
  }

  private void handleLootDrops(NonNullList<ItemStack> lootDrops) {
    if (lootDrops == null || lootDrops.isEmpty()) {
      return;
    }

    Set<FilterItem> filterItems = this.getFilterItems();

    // Handle loot drops
    for (ItemStack lootDrop : lootDrops) {
      if (lootDrop.isEmpty()) {
        continue;
      }

      // Handle filter slots items.
      for (FilterItem filterItem : filterItems) {
        if (filterItem instanceof NoMeatFilterItem && lootDrop.is(ModItemTags.MEAT)) {
          lootDrop.setCount(0);
        }
        if (filterItem instanceof NoFlowersFilterItem && lootDrop.is(ModItemTags.FLOWERS)) {
          lootDrop.setCount(0);
        }
      }

      // Handle individual filter items.
      for (MobFarmSlot filterSlot : MobFarmSlots.FILTER_ITEM_SLOTS) {
        ItemStack filterItem = this.getItem(filterSlot.index());
        if (filterItem.isEmpty() || !filterItem.is(lootDrop.getItem())) {
          continue;
        }
        lootDrop.setCount(0);
        break;
      }

      // Handle output slots
      storeItemInOutputSlot(lootDrop);
    }

    this.syncChanges();
  }

  private void storeItemInOutputSlot(final ItemStack itemStack) {
    if (itemStack.isEmpty()) {
      return;
    }

    int startSlotIndex = MobFarmSlots.RESULT_SLOTS.get(0).index();
    for (int slotIndex = startSlotIndex;
        slotIndex < startSlotIndex + numberOfOutputSlots;
        slotIndex++) {
      ItemStack outputSlot = this.getItem(slotIndex);

      if (outputSlot.isEmpty()) {
        this.items.set(slotIndex, itemStack);
        return;
      }

      if (canGrowOutputSlot(outputSlot, itemStack)) {
        growOutputSlot(outputSlot, itemStack);
        if (itemStack.isEmpty()) {
          return;
        }
      }
    }

    // If item couldn't be placed and buffer is enabled, add to buffer
    if (MobFarmConfig.enableItemBuffer && !itemStack.isEmpty()) {
      if (getBufferSize() < MobFarmConfig.maxBufferSize) {
        log.debug(
            "Output slots full, adding {} to buffer at {} (buffer size: {}/{})",
            itemStack,
            this.getBlockPos(),
            getBufferSize() + 1,
            MobFarmConfig.maxBufferSize);
        itemBuffer.offer(itemStack.copy());
        itemStack.setCount(0);
      } else if (MobFarmConfig.dropItemsToWorldWhenBufferFull) {
        log.warn(
            "Buffer full at {} ({}/{}), dropping {} to world",
            this.getBlockPos(),
            getBufferSize(),
            MobFarmConfig.maxBufferSize,
            itemStack);
        if (this.level instanceof ServerLevel serverLevel) {
          Containers.dropItemStack(
              serverLevel,
              this.worldPosition.getX() + 0.5,
              this.worldPosition.getY() + 1.0,
              this.worldPosition.getZ() + 0.5,
              itemStack.copy());
        }
        itemStack.setCount(0);
      } else {
        log.warn(
            "Buffer full at {} ({}/{}), voiding {} (dropItemsToWorldWhenBufferFull=false)",
            this.getBlockPos(),
            getBufferSize(),
            MobFarmConfig.maxBufferSize,
            itemStack);
        itemStack.setCount(0);
      }
    } else if (!itemStack.isEmpty() && MobFarmConfig.dropItemsToWorldWhenBufferFull) {
      // Buffer disabled, drop to world if enabled
      log.warn(
          "Output slots full and buffer disabled at {}, dropping {} to world",
          this.getBlockPos(),
          itemStack);
      if (this.level instanceof ServerLevel serverLevel) {
        Containers.dropItemStack(
            serverLevel,
            this.worldPosition.getX() + 0.5,
            this.worldPosition.getY() + 1.0,
            this.worldPosition.getZ() + 0.5,
            itemStack.copy());
      }
      itemStack.setCount(0);
    } else if (!itemStack.isEmpty()) {
      // Buffer disabled and drop disabled, void items
      log.warn(
          "Output slots full, buffer disabled, voiding {} at {} (dropItemsToWorldWhenBufferFull=false)",
          itemStack,
          this.getBlockPos());
      itemStack.setCount(0);
    }
  }

  private boolean canGrowOutputSlot(ItemStack outputSlot, ItemStack itemStack) {
    return outputSlot.is(itemStack.getItem())
        && outputSlot.getCount() < outputSlot.getMaxStackSize();
  }

  private void growOutputSlot(ItemStack outputSlot, ItemStack itemStack) {
    int amountToGrow =
        Math.min(itemStack.getCount(), outputSlot.getMaxStackSize() - outputSlot.getCount());
    outputSlot.grow(amountToGrow);
    itemStack.shrink(amountToGrow);
  }

  public MobCaptureData getMobCaptureData() {
    return MobCaptureManager.getMobCaptureData(this.getItem(MobFarmSlot.CAPTURED_MOB), this.level);
  }

  public boolean hasCapturedMob() {
    return !this.getItem(MobFarmSlot.CAPTURED_MOB).isEmpty();
  }

  public boolean hasCapturedMobEntity() {
    return MobCaptureManager.getEntityType(this.getItem(MobFarmSlot.CAPTURED_MOB), this.level)
        != null;
  }

  private void updateUnusableCapturedMobStatus() {
    ItemStack capturedMob = this.getCapturedMob();
    int unusableStatus =
        MobCaptureManager.hasMobCaptureData(capturedMob) ? MobFarmStatus.ERROR : MobFarmStatus.IDLE;
    this.farmProgress = 0;
    if (this.farmStatus == unusableStatus) {
      return;
    }

    this.farmStatus = unusableStatus;
    if (unusableStatus == MobFarmStatus.ERROR) {
      log.warn(
          "Captured mob {} at {} has no valid entity type and will not be processed!",
          capturedMob,
          this.getBlockPos());
    }
  }

  public ItemStack takeItem(final int index) {
    if (index < 0 || index >= this.items.size()) {
      return ItemStack.EMPTY;
    }
    ItemStack itemStack = getItem(index);
    setItem(index, ItemStack.EMPTY);
    return itemStack;
  }

  public void giveMobCaptureItem(final Player player, final InteractionHand hand) {
    ItemStack capturedMob = getCapturedMob();
    if (capturedMob.isEmpty()) {
      return;
    }
    givePlayerItem(
        MobFarmSlot.CAPTURED_MOB.index(), player.level(), player, hand, player.blockPosition());
  }

  public void givePlayerItem(
      final int index,
      final Level level,
      final Player player,
      final InteractionHand hand,
      final BlockPos blockPos) {
    ItemStack itemStack = takeItem(index);
    if (itemStack.isEmpty()
        || (itemStack.isDamageableItem()
            && itemStack.getDamageValue() >= itemStack.getMaxDamage())) {
      return;
    }
    ItemStack handItemStack = player.getItemInHand(hand);
    if (handItemStack.isEmpty()) {
      player.setItemInHand(hand, itemStack);
    } else if (!player.getInventory().add(itemStack) && level != null) {
      level.addFreshEntity(
          new ItemEntity(
              level,
              blockPos.getX() + 0.5D,
              blockPos.getY() + 0.5D,
              blockPos.getZ() + 0.5D,
              itemStack));
    }
    this.syncChanges();
  }

  private boolean isInvalidHandItem(ItemStack handItemStack) {
    return handItemStack.isEmpty()
        || (handItemStack.isDamageableItem()
            && handItemStack.getDamageValue() >= handItemStack.getMaxDamage());
  }

  public boolean takeMobCaptureItem(final Player player, final InteractionHand hand) {
    ItemStack handItemStack = player.getItemInHand(hand);
    if (isInvalidHandItem(handItemStack)) {
      return false;
    }

    if ((MobCaptureDataSupport.isSupported(handItemStack)
            || handItemStack.getItem() instanceof MobCaptureCardItem)
        && this.getItem(MobFarmSlot.CAPTURED_MOB).isEmpty()) {
      return takePlayerItem(MobFarmSlot.CAPTURED_MOB.index(), player, hand);
    }

    return false;
  }

  public boolean takeEnhancementItem(final Player player, final InteractionHand hand) {
    ItemStack handItemStack = player.getItemInHand(hand);
    if (isInvalidHandItem(handItemStack)) {
      return false;
    }

    Item handItem = handItemStack.getItem();
    if (handItem instanceof EnhancementItem enhancementItem
        && canAddEnhancementItem(enhancementItem)) {
      for (MobFarmSlot upgradeSlot : MobFarmSlots.ENHANCEMENT_ITEM_SLOTS) {
        ItemStack itemStack = this.getItem(upgradeSlot.index());
        if (itemStack.isEmpty()) {
          return takePlayerItem(upgradeSlot.index(), player, hand);
        }
      }
    }
    return false;
  }

  public boolean takeSlotUpgradeItem(final Player player, final InteractionHand hand) {
    ItemStack handItemStack = player.getItemInHand(hand);
    if (isInvalidHandItem(handItemStack)) {
      return false;
    }

    Item handItem = handItemStack.getItem();
    if (handItem instanceof SlotUpgradeItem) {
      for (MobFarmSlot upgradeSlot : MobFarmSlots.SLOT_UPGRADE_ITEM_SLOTS) {
        ItemStack itemStack = this.getItem(upgradeSlot.index());
        if (itemStack.isEmpty()) {
          return takePlayerItem(upgradeSlot.index(), player, hand);
        }
      }
    }
    return false;
  }

  public boolean takeFilterItem(final Player player, final InteractionHand hand) {
    ItemStack handItemStack = player.getItemInHand(hand);
    if (isInvalidHandItem(handItemStack)) {
      return false;
    }

    Item handItem = handItemStack.getItem();
    if (handItem instanceof FilterItem) {
      for (MobFarmSlot filterSlot : MobFarmSlots.FILTER_ITEM_SLOTS) {
        ItemStack itemStack = this.getItem(filterSlot.index());
        if (itemStack.is(handItemStack.getItem())) {
          return false;
        }
        if (itemStack.isEmpty()) {
          return takePlayerItem(filterSlot.index(), player, hand);
        }
      }
    }
    return false;
  }

  public boolean takePlayerItem(final int index, final Player player, final InteractionHand hand) {
    ItemStack handItemStack = player.getItemInHand(hand);
    if (handItemStack.isEmpty()
        || (handItemStack.isDamageableItem()
            && handItemStack.getDamageValue() >= handItemStack.getMaxDamage())) {
      return false;
    }

    ItemStack itemStack = handItemStack.copy();
    itemStack.setCount(1);
    setItem(index, itemStack);
    if (!player.isCreative()) {
      handItemStack.shrink(1);
    }
    this.syncChanges();
    return true;
  }

  public int getNumberOfOutputSlots() {
    return this.numberOfOutputSlots;
  }

  public void setNumberOfOutputSlots(int numberOfOutputSlots) {
    this.numberOfOutputSlots = numberOfOutputSlots;
  }

  public int getFarmProgress() {
    return this.farmProgress;
  }

  public void setFarmProgress(int farmProgress) {
    this.farmProgress = farmProgress;
  }

  public int getFarmStatus() {
    return this.farmStatus;
  }

  public void setFarmStatus(int farmStatus) {
    this.farmStatus = farmStatus;
  }

  public RedstoneMode getRedstoneMode() {
    return this.redstoneMode;
  }

  public void setRedstoneMode(RedstoneMode redstoneMode) {
    if (redstoneMode == null || this.redstoneMode == redstoneMode) {
      return;
    }
    this.redstoneMode = redstoneMode;
    this.syncChanges();
  }

  public int getFarmTierLevel() {
    return this.farmTierLevel;
  }

  public void setFarmTierLevel(int farmTierLevel) {
    if (this.data.get(MobFarmDataEntry.FARM_TIER_LEVEL) == farmTierLevel) {
      return;
    }

    // Handle tier progression speed
    this.farmProgressionSpeed = DEFAULT_PROCESSING_TICKS;
    this.farmProgressionSpeed += MobFarmConfig.getFarmTierProgressionUpgradeSpeed(farmTierLevel);

    log.debug("Set mob farm tier level to {}", farmTierLevel);
    this.farmTierLevel = farmTierLevel;
  }

  public MobFarmType getFarmType() {
    return this.mobFarmType;
  }

  public ItemStack getCapturedMob() {
    return this.getItem(MobFarmSlot.CAPTURED_MOB);
  }

  public int getCapturedMobExperience() {
    return this.capturedMobExperience;
  }

  public ItemStack getItem(final MobFarmSlot mobFarmSlot) {
    return this.items.get(mobFarmSlot.index());
  }

  public void syncChanges() {
    this.setChanged();

    // Force block update
    if (this.level != null && !this.level.isClientSide()) {
      this.level.sendBlockUpdated(
          this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }
  }

  public UUID getOwner() {
    return this.owner;
  }

  public void setOwner(final Player player) {
    log.debug("Set owner for mob farm block entity to {}", player);
    this.owner = player.getUUID();
    this.setChanged();
  }

  public boolean hasOwner() {
    return this.owner != null && !this.owner.equals(EMPTY_UUID);
  }

  public ContainerData getContainerData() {
    return this.data;
  }

  public void dropInventoryContents() {
    if (this.level.isClientSide() || this.items.isEmpty()) {
      return;
    }
    for (ItemStack stack : this.items) {
      if (!stack.isEmpty()) {
        Containers.dropItemStack(
            this.level,
            this.worldPosition.getX(),
            this.worldPosition.getY(),
            this.worldPosition.getZ(),
            stack);
      }
    }
    for (ItemStack bufferedItem : this.itemBuffer) {
      if (!bufferedItem.isEmpty()) {
        Containers.dropItemStack(
            this.level,
            this.worldPosition.getX(),
            this.worldPosition.getY(),
            this.worldPosition.getZ(),
            bufferedItem);
      }
    }
    this.itemBuffer.clear();
  }

  private void spawnEntity(EntityType<?> entityType, Level level, BlockPos position) {
    if (entityType == null || level == null || position == null) {
      return;
    }
    Entity entity = entityType.create(level, EntitySpawnReason.EVENT);
    if (entity != null) {
      log.debug(
          "Spawn entity {} at position {} for mob farm block entity at {}",
          entity,
          position,
          this.getBlockPos());
      entity.setPos(position.getX() + 0.5, position.getY() + 1, position.getZ() + 0.5);
      level.addFreshEntity(entity);
    }
  }

  private void setsMobCaptureItem(ItemStack itemStack) {
    log.debug(
        "Sets mob capture item {} in mob farm block entity at {}", itemStack, this.getBlockPos());

    MobCaptureData mobCaptureData = this.getMobCaptureData();
    EntityType<?> entityType = mobCaptureData != null ? mobCaptureData.entityType() : null;
    Entity entity =
        entityType != null
            ? entityType.create(this.level, new EntitySpawnRequest(EntitySpawnReason.EVENT, true))
            : null;
    if (entity == null) {
      this.capturedMobExperience = 0;
      return;
    }

    try {
      if (entity instanceof LivingEntity livingEntity
          && this.level instanceof ServerLevel serverLevel) {
        this.capturedMobExperience =
            ExperienceManager.getExperienceReward(livingEntity, serverLevel);
      } else {
        this.capturedMobExperience = 0;
      }
    } finally {
      entity.discard();
    }
  }

  private void removedMobCaptureItem(ItemStack itemStack) {
    log.debug(
        "Removed mob capture item {} from mob farm block entity at {}",
        itemStack,
        this.getBlockPos());
    capturedMobExperience = -1;
  }

  @Override
  protected Component getDefaultName() {
    return TextComponent.getTranslatedTextRaw("container.easy_mob_farm.mob_farm");
  }

  @Override
  protected AbstractContainerMenu createMenu(final int windowId, final Inventory inventory) {
    return null;
  }

  @Override
  public int getContainerSize() {
    return this.items.size();
  }

  @Override
  public boolean isEmpty() {
    for (ItemStack itemStack : this.items) {
      if (!itemStack.isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(final int index) {
    return this.items.get(index);
  }

  @Override
  public ItemStack removeItem(final int index, final int count) {
    ItemStack itemStack = ContainerHelper.removeItem(this.items, index, count);
    if (index == MobFarmSlot.CAPTURED_MOB.index() && !itemStack.isEmpty()) {
      this.removedMobCaptureItem(itemStack);
      this.syncChanges();
    }
    return itemStack;
  }

  @Override
  public ItemStack removeItemNoUpdate(final int index) {
    ItemStack itemStack = ContainerHelper.takeItem(this.items, index);
    if (index == MobFarmSlot.CAPTURED_MOB.index() && !itemStack.isEmpty()) {
      this.removedMobCaptureItem(itemStack);
    }
    return itemStack;
  }

  @Override
  public void setItem(final int index, final ItemStack itemStack) {
    this.items.set(index, itemStack);
    if (itemStack.getCount() > this.getMaxStackSize()) {
      itemStack.setCount(this.getMaxStackSize());
    }
    if (index == MobFarmSlot.CAPTURED_MOB.index() && !itemStack.isEmpty()) {
      this.setsMobCaptureItem(itemStack.copy());
    }
    if (index == MobFarmSlot.SLOT_UPGRADE_ITEM_1.index()
        || index == MobFarmSlot.SLOT_UPGRADE_ITEM_2.index()
        || index == MobFarmSlot.SLOT_UPGRADE_ITEM_3.index()) {
      this.updateNumberOfOutputSlots();
    }
    this.syncChanges();
  }

  @Override
  protected NonNullList<ItemStack> getItems() {
    return this.items;
  }

  @Override
  protected void setItems(NonNullList<ItemStack> items) {
    this.items = items;
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
    TagValueOutput valueOutput =
        TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
    ContainerHelper.saveAllItems(valueOutput, this.items);
    return valueOutput.buildResult();
  }

  @Override
  protected void collectImplicitComponents(DataComponentMap.Builder components) {
    super.collectImplicitComponents(components);
    components.set(
        DataComponents.MOB_FARM_DATA,
        new MobFarmData(MobFarmTierLevel.getTierLevel(this.farmTierLevel)));
  }

  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public boolean stillValid(final Player player) {
    return Container.stillValidBlockEntity(this, player);
  }

  @Override
  public void clearContent() {
    this.items.clear();
  }

  @Override
  public int[] getSlotsForFace(final Direction direction) {
    if (direction == Direction.DOWN
        || direction == Direction.NORTH
        || direction == Direction.EAST
        || direction == Direction.SOUTH
        || direction == Direction.WEST) {
      return RESULT_SLOTS;
    } else if (direction == Direction.UP) {
      return new int[] {};
    } else {
      return new int[] {};
    }
  }

  @Override
  public boolean canPlaceItemThroughFace(
      final int slot, final ItemStack itemStack, final Direction direction) {
    return direction == Direction.UP;
  }

  @Override
  public boolean canTakeItemThroughFace(
      final int slot, final ItemStack itemStack, final Direction direction) {
    if (direction == Direction.UP) {
      return false;
    }

    for (int resultSlot : RESULT_SLOTS) {
      if (slot == resultSlot) {
        return true;
      }
    }
    return false;
  }

  public int getBufferSize() {
    return itemBuffer.size();
  }

  private void refreshStalledOutputCapabilities() {
    int resultItemCount = this.getResultItemCount();
    if (resultItemCount > 0 && resultItemCount >= this.lastResultItemCount) {
      this.refreshOutputCapabilities();
    }
    this.lastResultItemCount = resultItemCount;
  }

  private int getResultItemCount() {
    int resultItemCount = 0;
    int startSlotIndex = MobFarmSlots.RESULT_SLOTS.get(0).index();
    for (int slotIndex = startSlotIndex;
        slotIndex < startSlotIndex + numberOfOutputSlots;
        slotIndex++) {
      resultItemCount += this.getItem(slotIndex).getCount();
    }
    return resultItemCount;
  }

  protected void refreshOutputCapabilities() {}

  private void processBufferedItems() {
    if (!MobFarmConfig.enableItemBuffer || itemBuffer.isEmpty()) {
      return;
    }

    int itemsProcessed = 0;
    boolean transferredItems = false;
    while (!itemBuffer.isEmpty() && itemsProcessed < MAX_BUFFERED_ITEMS_PER_TICK) {
      ItemStack bufferedItem = itemBuffer.peek();
      if (bufferedItem == null || bufferedItem.isEmpty()) {
        itemBuffer.poll();
        continue;
      }

      int startSlotIndex = MobFarmSlots.RESULT_SLOTS.get(0).index();
      for (int slotIndex = startSlotIndex;
          slotIndex < startSlotIndex + numberOfOutputSlots;
          slotIndex++) {
        ItemStack outputSlot = this.getItem(slotIndex);

        if (outputSlot.isEmpty()) {
          this.items.set(slotIndex, bufferedItem.copy());
          bufferedItem.setCount(0);
          transferredItems = true;
          break;
        }

        if (canGrowOutputSlot(outputSlot, bufferedItem)) {
          growOutputSlot(outputSlot, bufferedItem);
          transferredItems = true;
          if (bufferedItem.isEmpty()) {
            break;
          }
        }
      }

      if (!bufferedItem.isEmpty()) {
        break;
      }

      itemBuffer.poll();
      itemsProcessed++;
    }

    if (transferredItems) {
      this.syncChanges();
    }
  }

  @Override
  public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
    BlockEntity blockEntity = level.getBlockEntity(blockPos);
    if (blockEntity instanceof MobFarmBlockEntity mobFarmBlockEntity) {
      mobFarmBlockEntity.dropInventoryContents();
    }
  }

  @Override
  public void loadAdditional(final ValueInput valueInput) {
    super.loadAdditional(valueInput);

    // Load items
    this.items.clear();
    ContainerHelper.loadAllItems(valueInput, this.items);
    this.updateNumberOfOutputSlots();

    // Load additional data
    this.farmTierLevel = valueInput.getIntOr(TIER_LEVEL_TAG, this.farmTierLevel);
    String farmTypeName = valueInput.getStringOr(FARM_TYPE_TAG, this.mobFarmType.name());
    try {
      this.mobFarmType = MobFarmType.valueOf(farmTypeName);
    } catch (IllegalArgumentException e) {
      log.error(
          "Unknown mob farm type {} for mob farm block entity at {}, using {} instead!",
          farmTypeName,
          this.getBlockPos(),
          this.mobFarmType);
    }
    this.capturedMobExperience = valueInput.getIntOr(CAPTURED_MOB_EXPERIENCE_TAG, -1);

    // Load owner
    String uuidString = valueInput.getStringOr(OWNER_TAG, null);
    if (uuidString != null) {
      try {
        this.owner = UUID.fromString(uuidString);
      } catch (Exception e) {
        this.owner = null;
      }
    }

    this.itemBuffer.clear();
    for (ItemStack bufferedItem : valueInput.listOrEmpty(ITEM_BUFFER_TAG, ItemStack.CODEC)) {
      if (!bufferedItem.isEmpty()) {
        this.itemBuffer.offer(bufferedItem);
      }
    }
    int bufferProcessTick = valueInput.getIntOr(BUFFER_PROCESS_TICK_TAG, -1);
    if (bufferProcessTick >= 0) {
      this.bufferProcessTick = bufferProcessTick;
    }

    this.redstoneMode =
        RedstoneMode.byName(valueInput.getStringOr(REDSTONE_MODE_TAG, this.redstoneMode.name()));
  }

  @Override
  public void saveAdditional(final ValueOutput valueOutput) {
    super.saveAdditional(valueOutput);

    // Save items
    ContainerHelper.saveAllItems(valueOutput, this.items);

    // Save additional data
    valueOutput.putInt(TIER_LEVEL_TAG, this.farmTierLevel);
    valueOutput.putString(FARM_TYPE_TAG, this.mobFarmType.name());
    if (this.capturedMobExperience >= 0) {
      valueOutput.putInt(CAPTURED_MOB_EXPERIENCE_TAG, this.capturedMobExperience);
    }

    // Save owner
    if (this.owner != null) {
      valueOutput.putString(OWNER_TAG, this.owner.toString());
    }

    ValueOutput.TypedOutputList<ItemStack> itemBufferOutput =
        valueOutput.list(ITEM_BUFFER_TAG, ItemStack.CODEC);
    for (ItemStack bufferedItem : this.itemBuffer) {
      if (!bufferedItem.isEmpty()) {
        itemBufferOutput.add(bufferedItem);
      }
    }

    valueOutput.putInt(BUFFER_PROCESS_TICK_TAG, this.bufferProcessTick);
    valueOutput.putString(REDSTONE_MODE_TAG, this.redstoneMode.name());
  }
}
