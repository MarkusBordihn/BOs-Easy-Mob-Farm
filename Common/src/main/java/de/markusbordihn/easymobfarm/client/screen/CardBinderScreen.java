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

package de.markusbordihn.easymobfarm.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.capture.MobCaptureManager;
import de.markusbordihn.easymobfarm.client.renderer.manager.RendererManager;
import de.markusbordihn.easymobfarm.client.screen.components.Graphics;
import de.markusbordihn.easymobfarm.data.capture.MobCaptureData;
import de.markusbordihn.easymobfarm.item.cardbinder.CardBinderItem;
import de.markusbordihn.easymobfarm.item.cardbinder.CardBinderStyle;
import de.markusbordihn.easymobfarm.menu.CardBinderMenu;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;

public class CardBinderScreen<T extends CardBinderMenu> extends AbstractContainerScreen<T> {

  private static final Identifier CHEST_GUI_TEXTURE =
      Identifier.fromNamespaceAndPath(
          Constants.MINECRAFT_PREFIX, "textures/gui/container/generic_54.png");

  private static final int BOOK_WIDTH = 280;
  private static final int BOOK_HEIGHT = 160;
  private static final int RIGHT_PAGE_TEXT_X = 155;
  private static final int RIGHT_PAGE_TEXT_WIDTH = 110;
  private static final int PREVIEW_CENTER_X = 210;
  private static final int CARD_NAME_Y = 26;
  private static final int LINE_HEIGHT = 10;
  private static final int PAGE_TEXT_BOTTOM = BOOK_HEIGHT - 12;
  private static final float FLYING_MOB_VISUAL_HEIGHT_FACTOR = 2f;
  private static final float FLYING_MOB_ANCHOR_LIFT = 0.6f;

  private static final int COLOR_PAGE_TEXT = 0xFF4A3728;
  private static final int COLOR_SEARCH_MISMATCH_OVERLAY = 0xC0F5E6C8;
  private static final Component SEARCH_HINT =
      Component.translatable(Constants.TEXT_PREFIX + "card_binder.search");
  private static final String SEARCH_RESULTS_KEY =
      Constants.TEXT_PREFIX + "card_binder.search_results";
  private static final Component HOVER_HINT =
      Component.translatable(Constants.TEXT_PREFIX + "card_binder.hover_hint");

  private final boolean[] searchMatches = new boolean[CardBinderMenu.CONTAINER_SIZE];
  private final Identifier bookTexture;
  private EditBox searchBox;
  private String searchQuery = "";
  private int searchMatchCount;
  private int currentPage;
  private int selectedSlotIndex = -1;
  private Entity previewEntity;
  private int previewEntityHash;
  private Button prevPageButton;
  private Button nextPageButton;

  public CardBinderScreen(T menu, Inventory inventory, Component title) {
    super(menu, inventory, title, BOOK_WIDTH, 244);
    this.bookTexture =
        Identifier.fromNamespaceAndPath(
            Constants.MOD_ID, heldCardBinderStyle(inventory.player).guiTexturePath());
  }

  private static CardBinderStyle heldCardBinderStyle(Player player) {
    for (InteractionHand hand : InteractionHand.values()) {
      if (player.getItemInHand(hand).getItem() instanceof CardBinderItem cardBinderItem) {
        return cardBinderItem.style();
      }
    }
    return CardBinderStyle.OVERWORLD;
  }

  @Override
  protected void init() {
    super.init();
    this.currentPage = 0;
    this.menu.setCurrentPage(0);

    int navY = this.topPos + 130;
    prevPageButton =
        Button.builder(Component.literal("<"), b -> changePage(-1))
            .pos(this.leftPos + 15, navY)
            .size(20, 20)
            .build();
    nextPageButton =
        Button.builder(Component.literal(">"), b -> changePage(1))
            .pos(this.leftPos + 105, navY)
            .size(20, 20)
            .build();
    this.addRenderableWidget(prevPageButton);
    this.addRenderableWidget(nextPageButton);
    updatePageButtons();

    this.searchBox =
        new EditBox(this.font, this.leftPos + 152, this.topPos + 10, 116, 12, SEARCH_HINT);
    this.searchBox.setHint(SEARCH_HINT);
    this.searchBox.setValue(this.searchQuery);
    this.searchBox.setResponder(this::onSearchChanged);
    this.addRenderableWidget(this.searchBox);
    updateSearchMatches();
  }

  @Override
  protected void containerTick() {
    super.containerTick();
    updateSearchMatches();
  }

  @Override
  public boolean keyPressed(KeyEvent keyEvent) {
    if (keyEvent.key() != InputConstants.KEY_ESCAPE && this.searchBox.isFocused()) {
      this.searchBox.keyPressed(keyEvent);
      return true;
    }
    return super.keyPressed(keyEvent);
  }

  private void onSearchChanged(String value) {
    this.searchQuery = value.trim().toLowerCase(Locale.ROOT);
    updateSearchMatches();
    if (!isSearching() || this.searchMatchCount == 0 || hasSearchMatchOnPage(this.currentPage)) {
      return;
    }

    for (int i = 0; i < CardBinderMenu.CONTAINER_SIZE; i++) {
      if (this.searchMatches[i]) {
        setPage(i / CardBinderMenu.CARDS_PER_PAGE);
        return;
      }
    }
  }

  private boolean isSearching() {
    return !this.searchQuery.isEmpty();
  }

  private void updateSearchMatches() {
    this.searchMatchCount = 0;
    for (int i = 0; i < CardBinderMenu.CONTAINER_SIZE; i++) {
      this.searchMatches[i] = isSearching() && matchesSearch(this.menu.getSlot(i).getItem());
      if (this.searchMatches[i]) {
        this.searchMatchCount++;
      }
    }
  }

  private boolean matchesSearch(ItemStack cardStack) {
    MobCaptureData data = MobCaptureManager.getMobCaptureData(cardStack);
    if (data == null) {
      return false;
    }

    return containsSearchQuery(cardStack.getHoverName().getString())
        || containsSearchQuery(data.type())
        || (data.hasVariant() && containsSearchQuery(data.variant()))
        || (data.hasColor() && containsSearchQuery(data.color().getName()));
  }

  private boolean containsSearchQuery(String text) {
    return text != null && text.toLowerCase(Locale.ROOT).contains(this.searchQuery);
  }

  private boolean hasSearchMatchOnPage(int page) {
    int firstSlotIndex = page * CardBinderMenu.CARDS_PER_PAGE;
    int lastSlotIndex =
        Math.min(firstSlotIndex + CardBinderMenu.CARDS_PER_PAGE, CardBinderMenu.CONTAINER_SIZE);
    for (int i = firstSlotIndex; i < lastSlotIndex; i++) {
      if (this.searchMatches[i]) {
        return true;
      }
    }
    return false;
  }

  private void changePage(int delta) {
    int newPage = currentPage + delta;
    if (newPage >= 0 && newPage <= menu.getMaxPage()) {
      setPage(newPage);
    }
  }

  private void setPage(int page) {
    currentPage = page;
    selectedSlotIndex = -1;
    menu.setCurrentPage(currentPage);
    updatePageButtons();
  }

  private void updatePageButtons() {
    prevPageButton.active = currentPage > 0;
    nextPageButton.active = currentPage < menu.getMaxPage();
  }

  @Override
  public void extractRenderState(
      GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
    this.renderBg(guiGraphics, partialTicks, mouseX, mouseY);
    super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
    this.renderRightPagePreview(guiGraphics, mouseX, mouseY);
    this.extractTooltip(guiGraphics, mouseX, mouseY);
  }

  protected void renderBg(
      GuiGraphicsExtractor guiGraphics, float partialTicks, int mouseX, int mouseY) {
    int x = this.leftPos;
    int y = this.topPos;

    renderInventorySlotFrames(guiGraphics, x, y);

    Graphics.blit(
        guiGraphics, this.bookTexture, x, y, 0, 0, BOOK_WIDTH, BOOK_HEIGHT, BOOK_WIDTH, BOOK_HEIGHT);

    renderCardSlotPockets(guiGraphics, x, y);
    renderSelectedHighlight(guiGraphics, x, y);
  }

  private void renderCardSlotPockets(GuiGraphicsExtractor guiGraphics, int x, int y) {
    Minecraft mc = Minecraft.getInstance();
    for (int i = 0; i < CardBinderMenu.CONTAINER_SIZE; i++) {
      Slot slot = this.menu.getSlot(i);
      if (!slot.isActive()) {
        continue;
      }
      int sx = x + slot.x - 1;
      int sy = y + slot.y - 1;

      int bgColor = 0xFFE0D0B0;
      int borderColor = 0xFFA08060;
      if (slot.hasItem() && mc.level != null) {
        MobCaptureData data = MobCaptureManager.getMobCaptureData(slot.getItem(), mc.level);
        if (data != null && data.rarity() != null) {
          switch (data.rarity()) {
            case UNCOMMON -> {
              bgColor = 0xFFD0E8C0;
              borderColor = 0xFF5A9040;
            }
            case RARE -> {
              bgColor = 0xFFC0D0E8;
              borderColor = 0xFF4060A0;
            }
            case EPIC -> {
              bgColor = 0xFFD8C0E8;
              borderColor = 0xFF8040A0;
            }
            default -> {}
          }
        }
      }

      guiGraphics.fill(sx, sy, sx + 18, sy + 18, bgColor);
      guiGraphics.fill(sx - 1, sy + 3, sx, sy + 19, borderColor);
      guiGraphics.fill(sx + 18, sy + 3, sx + 19, sy + 19, borderColor);
      guiGraphics.fill(sx - 1, sy + 18, sx + 19, sy + 19, borderColor);
    }
  }

  private void renderSelectedHighlight(GuiGraphicsExtractor guiGraphics, int x, int y) {
    if (this.selectedSlotIndex < 0 || this.selectedSlotIndex >= CardBinderMenu.CONTAINER_SIZE) {
      return;
    }

    Slot slot = this.menu.getSlot(this.selectedSlotIndex);
    if (!slot.isActive() || !slot.hasItem()) {
      return;
    }

    guiGraphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0x6055FFFF);
  }

  private void renderInventorySlotFrames(GuiGraphicsExtractor guiGraphics, int x, int y) {
    Graphics.blit(
        guiGraphics,
        CHEST_GUI_TEXTURE,
        x + CardBinderMenu.PLAYER_INV_X - 8,
        y + CardBinderMenu.PLAYER_INV_Y - 15,
        0,
        125,
        176,
        96);
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
    int cardCount = 0;
    for (int i = 0; i < CardBinderMenu.CONTAINER_SIZE; i++) {
      if (this.menu.getSlot(i).hasItem()) {
        cardCount++;
      }
    }
    String countText;
    if (this.isSearching()) {
      countText = Component.translatable(SEARCH_RESULTS_KEY, this.searchMatchCount).getString();
    } else {
      countText = cardCount + "/" + CardBinderMenu.CONTAINER_SIZE;
    }
    String titleText = this.font.plainSubstrByWidth(this.title.getString(), 116);
    guiGraphics.text(this.font, titleText, 12, 12, COLOR_PAGE_TEXT, false);

    String pageText = (currentPage + 1) + "/" + (menu.getMaxPage() + 1);
    guiGraphics.text(
        this.font, pageText, 70 - this.font.width(pageText) / 2, 131, COLOR_PAGE_TEXT, false);
    guiGraphics.text(
        this.font, countText, 70 - this.font.width(countText) / 2, 142, 0xFF808080, false);

    renderCardInfo(guiGraphics);
  }

  @Override
  protected void extractSlots(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
    super.extractSlots(guiGraphics, mouseX, mouseY);
    renderSearchMismatchOverlays(guiGraphics);
  }

  private void renderSearchMismatchOverlays(GuiGraphicsExtractor guiGraphics) {
    if (!isSearching()) {
      return;
    }

    // GuiGraphicsExtractor#nextStratum: items are drawn after all fills of their own stratum.
    guiGraphics.nextStratum();
    for (int i = 0; i < CardBinderMenu.CONTAINER_SIZE; i++) {
      Slot slot = this.menu.getSlot(i);
      if (slot.isActive() && slot.hasItem() && !this.searchMatches[i]) {
        guiGraphics.fill(
            slot.x, slot.y, slot.x + 16, slot.y + 16, COLOR_SEARCH_MISMATCH_OVERLAY);
      }
    }
  }

  private void renderCardInfo(GuiGraphicsExtractor guiGraphics) {
    Minecraft mc = Minecraft.getInstance();
    if (this.selectedSlotIndex < 0 || this.selectedSlotIndex >= CardBinderMenu.CONTAINER_SIZE) {
      guiGraphics.text(
          this.font,
          HOVER_HINT,
          PREVIEW_CENTER_X - this.font.width(HOVER_HINT) / 2,
          75,
          0xFFA09080,
          false);
      return;
    }

    Slot slot = this.menu.getSlot(this.selectedSlotIndex);
    if (!slot.hasItem()) {
      return;
    }

    ItemStack cardStack = slot.getItem();
    if (mc.level == null) {
      return;
    }

    MobCaptureData data = MobCaptureManager.getMobCaptureData(cardStack, mc.level);
    if (data == null) {
      return;
    }

    int nameY = CARD_NAME_Y;
    for (FormattedCharSequence nameLine : cardNameLines(cardStack)) {
      guiGraphics.text(this.font, nameLine, RIGHT_PAGE_TEXT_X, nameY, COLOR_PAGE_TEXT, false);
      nameY += LINE_HEIGHT;
    }

    int infoY = infoTop(data);
    if (data.rarity() != null) {
      int color =
          switch (data.rarity()) {
            case UNCOMMON -> 0xFF2F7A2F;
            case RARE -> 0xFF3048B0;
            case EPIC -> 0xFF8A2BA8;
            default -> 0xFF707070;
          };
      Component rarityText =
          Component.translatable(
              Constants.TEXT_PREFIX + "rarity." + data.rarity().name().toLowerCase(Locale.ROOT));
      guiGraphics.text(this.font, rarityText, RIGHT_PAGE_TEXT_X, infoY, color, false);
    }
    String cardIdText = "#" + data.getCardId();
    guiGraphics.text(
        this.font,
        cardIdText,
        RIGHT_PAGE_TEXT_X + RIGHT_PAGE_TEXT_WIDTH - this.font.width(cardIdText),
        infoY,
        0xFF8C8070,
        false);
    infoY += LINE_HEIGHT;
    if (data.type() != null) {
      String typeText =
          data.type().length() > 20 ? data.type().substring(0, 20) + "..." : data.type();
      guiGraphics.text(this.font, typeText, RIGHT_PAGE_TEXT_X, infoY, 0xFF808080, false);
      infoY += LINE_HEIGHT;
    }
    if (data.hasVariant()) {
      guiGraphics.text(this.font, data.variant(), RIGHT_PAGE_TEXT_X, infoY, 0xFF808080, false);
      infoY += LINE_HEIGHT;
    }
    if (data.hasColor()) {
      guiGraphics.text(
          this.font, data.color().getName(), RIGHT_PAGE_TEXT_X, infoY, 0xFF808080, false);
    }
  }

  private List<FormattedCharSequence> cardNameLines(ItemStack cardStack) {
    return this.font.split(cardStack.getHoverName(), RIGHT_PAGE_TEXT_WIDTH);
  }

  private static int infoTop(MobCaptureData data) {
    int infoLineCount = 1;
    if (data.type() != null) {
      infoLineCount++;
    }
    if (data.hasVariant()) {
      infoLineCount++;
    }
    if (data.hasColor()) {
      infoLineCount++;
    }
    return PAGE_TEXT_BOTTOM - infoLineCount * LINE_HEIGHT;
  }

  private void renderRightPagePreview(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
    for (int i = 0; i < CardBinderMenu.CONTAINER_SIZE; i++) {
      Slot slot = this.menu.getSlot(i);
      if (slot.isActive() && slot.hasItem() && isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
        selectedSlotIndex = i;
        break;
      }
    }

    if (this.selectedSlotIndex < 0 || this.selectedSlotIndex >= CardBinderMenu.CONTAINER_SIZE) {
      return;
    }

    Slot slot = this.menu.getSlot(this.selectedSlotIndex);
    if (!slot.hasItem()) {
      this.selectedSlotIndex = -1;
      return;
    }

    ItemStack cardStack = slot.getItem();
    this.updatePreviewEntity(cardStack);
    Minecraft minecraft = Minecraft.getInstance();
    if (!(this.previewEntity instanceof LivingEntity livingEntity)
        || minecraft.level == null
        || livingEntity.getScale() <= 0f) {
      return;
    }

    MobCaptureData data = MobCaptureManager.getMobCaptureData(cardStack, minecraft.level);
    if (data == null) {
      return;
    }

    int previewTop = CARD_NAME_Y + cardNameLines(cardStack).size() * LINE_HEIGHT + 2;
    int previewBottom = infoTop(data) - 3;
    boolean isFlyingMob = livingEntity instanceof Ghast || livingEntity instanceof Phantom;
    float entityWidth = livingEntity.getBbWidth() / livingEntity.getScale();
    float entityHeight = livingEntity.getBbHeight() / livingEntity.getScale();
    float visualHeight =
        isFlyingMob ? entityHeight * FLYING_MOB_VISUAL_HEIGHT_FACTOR : entityHeight;
    int pixelsPerBlock =
        (int)
            EntityPreviewScale.fitPixelsPerBlock(
                entityWidth, visualHeight, RIGHT_PAGE_TEXT_WIDTH, previewBottom - previewTop);
    if (pixelsPerBlock <= 0) {
      return;
    }

    int anchorLift =
        isFlyingMob ? Math.round(entityHeight * FLYING_MOB_ANCHOR_LIFT * pixelsPerBlock) : 0;
    int previewBoxTop = this.topPos + previewTop;
    int previewBoxBottom = this.topPos + previewBottom + 2;
    float previewBoxCenterY = (previewBoxTop + previewBoxBottom) / 2f;
    float feetY = this.topPos + previewBottom - anchorLift;
    InventoryScreen.extractEntityInInventoryFollowsMouse(
        guiGraphics,
        this.leftPos + PREVIEW_CENTER_X - RIGHT_PAGE_TEXT_WIDTH / 2 - 6,
        previewBoxTop,
        this.leftPos + PREVIEW_CENTER_X + RIGHT_PAGE_TEXT_WIDTH / 2 + 6,
        previewBoxBottom,
        pixelsPerBlock,
        (feetY - previewBoxCenterY) / pixelsPerBlock - entityHeight / 2f,
        mouseX,
        mouseY,
        livingEntity);
  }

  private void updatePreviewEntity(ItemStack cardStack) {
    int hash =
        cardStack.isEmpty()
            ? 0
            : System.identityHashCode(cardStack.getItem()) + cardStack.getComponents().hashCode();
    if (hash == this.previewEntityHash && this.previewEntity != null) {
      return;
    }

    if (previewEntity != null) {
      previewEntity.discard();
      previewEntity = null;
    }
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null) {
      return;
    }

    MobCaptureData data = MobCaptureManager.getMobCaptureData(cardStack, mc.level);
    if (data != null && data.entityType() != null) {
      previewEntity =
          data.entityType().create(mc.level, new EntitySpawnRequest(EntitySpawnReason.EVENT, true));
      if (previewEntity != null) {
        RendererManager.assignRenderEntityId(previewEntity);
        if (data.hasData()) {
          try {
            previewEntity.load(
                TagValueInput.create(
                    ProblemReporter.DISCARDING, mc.level.registryAccess(), data.data()));
          } catch (Exception ignored) {
          }
        }
      }
    }
    previewEntityHash = hash;
  }

  @Override
  public void removed() {
    super.removed();
    if (previewEntity != null) {
      previewEntity.discard();
      previewEntity = null;
    }
  }
}
