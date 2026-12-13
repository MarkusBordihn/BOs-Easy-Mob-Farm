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

package de.markusbordihn.easymobfarm.client.screen;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EntityPreviewScaleTest {

  private static final int BOX_WIDTH = 110;
  private static final int BOX_HEIGHT = 60;

  @Test
  void tallAndWideMobsStayInsideThePreviewBox() {
    float[][] widthAndHeight = {{0.6f, 1.95f}, {1.95f, 2.2f}, {4f, 4f}, {16f, 8f}, {1.4f, 1.6f}};
    for (float[] size : widthAndHeight) {
      float pixelsPerBlock =
          EntityPreviewScale.fitPixelsPerBlock(size[0], size[1], BOX_WIDTH, BOX_HEIGHT);
      float overhang = EntityPreviewScale.MODEL_OVERHANG_FACTOR;
      Assertions.assertTrue(size[1] * overhang * pixelsPerBlock <= BOX_HEIGHT + 0.01f);
      Assertions.assertTrue(
          size[0] * EntityPreviewScale.ROTATED_WIDTH_FACTOR * overhang * pixelsPerBlock
              <= BOX_WIDTH + 0.01f);
    }
  }

  @Test
  void smallMobsAreCappedInsteadOfFillingTheBox() {
    Assertions.assertEquals(
        EntityPreviewScale.MAX_PIXELS_PER_BLOCK,
        EntityPreviewScale.fitPixelsPerBlock(0.4f, 0.3f, BOX_WIDTH, BOX_HEIGHT));
  }

  @Test
  void emptySizesRenderNothing() {
    Assertions.assertEquals(0f, EntityPreviewScale.fitPixelsPerBlock(0f, 1f, BOX_WIDTH, BOX_HEIGHT));
    Assertions.assertEquals(0f, EntityPreviewScale.fitPixelsPerBlock(1f, 1f, BOX_WIDTH, 0));
  }
}
