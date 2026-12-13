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

public final class EntityPreviewScale {

  static final float MAX_PIXELS_PER_BLOCK = 60f;
  static final float ROTATED_WIDTH_FACTOR = 1.5f;
  static final float MODEL_OVERHANG_FACTOR = 1.15f;

  private EntityPreviewScale() {
  }

  public static float fitPixelsPerBlock(
    float entityWidth, float entityHeight, int boxWidth, int boxHeight) {
    if (entityWidth <= 0f || entityHeight <= 0f || boxWidth <= 0 || boxHeight <= 0) {
      return 0f;
    }

    float heightFit = boxHeight / (entityHeight * MODEL_OVERHANG_FACTOR);
    float widthFit = boxWidth / (entityWidth * ROTATED_WIDTH_FACTOR * MODEL_OVERHANG_FACTOR);
    return Math.min(MAX_PIXELS_PER_BLOCK, Math.min(heightFit, widthFit));
  }
}
