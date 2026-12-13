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

package de.markusbordihn.easymobfarm.data.mobfarm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.markusbordihn.easymobfarm.block.entity.MobFarmBlockEntity;
import de.markusbordihn.easymobfarm.data.capture.MobCaptureData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringRepresentable;

public record MobFarmOverviewData(
    String capturedMobName,
    int status,
    int progress,
    int progressionSpeed,
    int progressionSpeedBonus,
    RedstoneMode redstoneMode) {

  public static final MobFarmOverviewData EMPTY =
      new MobFarmOverviewData("", MobFarmStatus.IDLE, 0, 0, 0, RedstoneMode.DEFAULT);

  public static final Codec<MobFarmOverviewData> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING
                          .optionalFieldOf("captured_mob_name", "")
                          .forGetter(MobFarmOverviewData::capturedMobName),
                      Codec.INT
                          .optionalFieldOf("status", MobFarmStatus.IDLE)
                          .forGetter(MobFarmOverviewData::status),
                      Codec.INT.optionalFieldOf("progress", 0).forGetter(MobFarmOverviewData::progress),
                      Codec.INT
                          .optionalFieldOf("progression_speed", 0)
                          .forGetter(MobFarmOverviewData::progressionSpeed),
                      Codec.INT
                          .optionalFieldOf("progression_speed_bonus", 0)
                          .forGetter(MobFarmOverviewData::progressionSpeedBonus),
                      StringRepresentable.fromEnum(RedstoneMode::values)
                          .optionalFieldOf("redstone_mode", RedstoneMode.DEFAULT)
                          .forGetter(MobFarmOverviewData::redstoneMode))
                  .apply(instance, MobFarmOverviewData::new));

  public static MobFarmOverviewData of(MobFarmBlockEntity mobFarmBlockEntity) {
    MobCaptureData mobCaptureData = mobFarmBlockEntity.getMobCaptureData();
    return new MobFarmOverviewData(
        mobCaptureData == null || mobCaptureData.name() == null ? "" : mobCaptureData.name(),
        mobFarmBlockEntity.getFarmStatus(),
        mobFarmBlockEntity.getFarmProgress(),
        mobFarmBlockEntity.getFarmProgressionSpeed(),
        mobFarmBlockEntity.getFarmProgressionSpeedBonus(),
        mobFarmBlockEntity.getRedstoneMode());
  }

  public static MobFarmOverviewData fromTag(CompoundTag compoundTag) {
    return CODEC.parse(NbtOps.INSTANCE, compoundTag).result().orElse(EMPTY);
  }

  public CompoundTag createTag() {
    Tag tag = CODEC.encodeStart(NbtOps.INSTANCE, this).result().orElse(null);
    return tag instanceof CompoundTag compoundTag ? compoundTag : new CompoundTag();
  }

  public boolean hasCapturedMob() {
    return !this.capturedMobName.isEmpty();
  }
}
