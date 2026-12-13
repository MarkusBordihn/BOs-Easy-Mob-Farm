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

package de.markusbordihn.easymobfarm.gametest;

import de.markusbordihn.easymobfarm.Constants;
import de.markusbordihn.easymobfarm.capture.MobCaptureManager;
import de.markusbordihn.easymobfarm.data.capture.MobCaptureData;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobCaptureCardDataStabilityTestHelper {

  public static final int TICKS_ALIVE = 100;
  public static final String BATCH = "mob_capture_card_data_stability";

  private static final Logger log = LogManager.getLogger(Constants.LOG_NAME);
  private static final BlockPos SPAWN_POSITION = new BlockPos(1, 2, 1);
  private static final Set<String> LOOT_RELEVANT_KEYS =
      Set.of(
          "ArmorDropChances",
          "ArmorItems",
          "HandDropChances",
          "HandItems",
          "Inventory",
          "carriedBlockState");

  private MobCaptureCardDataStabilityTestHelper() {}

  public static void testRecapturedMobKeepsCardData(GameTestHelper helper) {
    List<CapturedMob> capturedMobs = new ArrayList<>();
    for (EntityType<?> entityType : GameTestHelpers.definedMobCaptureCardEntityTypes(helper)) {
      LivingEntity livingEntity = spawnNaturally(helper, entityType);
      if (livingEntity != null) {
        capturedMobs.add(new CapturedMob(livingEntity, captureData(livingEntity)));
      }
    }

    helper.runAfterDelay(
        TICKS_ALIVE,
        () -> {
          List<String> driftingMobs = new ArrayList<>();
          for (CapturedMob capturedMob : capturedMobs) {
            if (!capturedMob.livingEntity.isAlive()) {
              continue;
            }

            CompoundTag recapturedData = captureData(capturedMob.livingEntity);
            Set<String> driftedKeys = differentKeys(capturedMob.cardData, recapturedData);
            if (!driftedKeys.isEmpty()) {
              EntityType<?> entityType = capturedMob.livingEntity.getType();
              String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();
              driftingMobs.add(entityId + " " + driftedKeys);
              for (String driftedKey : driftedKeys) {
                log.warn(
                    "{} {} changed from {} to {}",
                    entityId,
                    driftedKey,
                    capturedMob.cardData.get(driftedKey),
                    recapturedData.get(driftedKey));
              }
            }
          }
          // Slime#remove splits dying slimes even on discard, which fails on NeoForge.
          capturedMobs.stream()
              .map(CapturedMob::livingEntity)
              .filter(LivingEntity::isAlive)
              .forEach(Entity::discard);
          GameTestHelpers.assertTrue(
              helper,
              "Recaptured mobs should keep the same card data, drifted: " + driftingMobs,
              driftingMobs.isEmpty());
        });
  }

  private static LivingEntity spawnNaturally(GameTestHelper helper, EntityType<?> entityType) {
    Entity entity = helper.spawn(entityType, SPAWN_POSITION);
    if (!(entity instanceof LivingEntity livingEntity)) {
      entity.discard();
      return null;
    }

    if (livingEntity instanceof Mob mob) {
      mob.finalizeSpawn(
          helper.getLevel(),
          helper.getLevel().getCurrentDifficultyAt(mob.blockPosition()),
          MobSpawnType.NATURAL,
          null);
      mob.getPassengers().forEach(Entity::discard);
    }
    livingEntity.setInvulnerable(true);
    return livingEntity;
  }

  private static CompoundTag captureData(LivingEntity livingEntity) {
    ItemStack card = MobCaptureManager.getMobCaptureCardItem(livingEntity);
    MobCaptureData mobCaptureData = MobCaptureManager.getMobCaptureData(card);
    return mobCaptureData == null ? new CompoundTag() : mobCaptureData.data();
  }

  private static Set<String> differentKeys(CompoundTag firstData, CompoundTag secondData) {
    Set<String> keys = new TreeSet<>(firstData.getAllKeys());
    keys.addAll(secondData.getAllKeys());
    keys.removeIf(
        key ->
            LOOT_RELEVANT_KEYS.contains(key)
                || Objects.equals(firstData.get(key), secondData.get(key)));
    return keys;
  }

  private record CapturedMob(LivingEntity livingEntity, CompoundTag cardData) {}
}
