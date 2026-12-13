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

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;

public class MobFarmItem extends Item {

  public MobFarmItem(Properties properties) {
    super(properties);
  }

  public void addTooltip(Consumer<Component> tooltipConsumer, final Component component) {
    addTooltip(tooltipConsumer, component, ChatFormatting.GRAY);
  }

  public void addTooltip(
    Consumer<Component> tooltipConsumer,
    final Component component,
    final ChatFormatting formatting) {
    if (RenderSystem.isOnRenderThread()) {
      List<FormattedText> lines =
        Minecraft.getInstance().font.getSplitter().splitLines(component, 200, Style.EMPTY);
      for (FormattedText line : lines) {
        tooltipConsumer.accept(
          Component.literal(line.getString(FormattedText.DEFAULT_MAX_ITERATION))
            .withStyle(formatting));
      }
    } else {
      tooltipConsumer.accept(component.copy().withStyle(formatting));
    }
  }
}
