package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.CockroachEntity;
import net.mcreator.apocalypsenow.entity.RatEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 为老鼠与蟑螂的刷怪谓词补齐主世界维度限制、安全群系过滤（排除蘑菇岛/深暗之域）及非水中检查（MCR-15）。
 */
@Mixin({RatEntity.class, CockroachEntity.class})
public class AmbientSpawnPlacementMixin {
    @ModifyArg(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/SpawnPlacements;register(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/SpawnPlacements$Type;Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/world/entity/SpawnPlacements$SpawnPredicate;)V",
                    remap = true
            ),
            index = 3,
            remap = false
    )
    private static <T extends Mob> SpawnPlacements.SpawnPredicate<T> apocbugfix$wrapAmbientSpawnPredicate(
            SpawnPlacements.SpawnPredicate<T> original
    ) {
        return (entityType, world, reason, pos, random) -> {
            if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
                return ApocEntityHelper.canSpawnAmbientAt(world, pos);
            }
            return original.test(entityType, world, reason, pos, random);
        };
    }
}
