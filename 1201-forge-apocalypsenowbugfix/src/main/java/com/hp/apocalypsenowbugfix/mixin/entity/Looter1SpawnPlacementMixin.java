package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.entity.Looter1Entity;
import net.minecraft.world.entity.SpawnPlacements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 修复 Looter1 错设 SpawnPlacements.Type.NO_RESTRICTIONS 导致的半空/水中刷新问题（MCR-14 / MCR-15）。
 */
@Mixin(Looter1Entity.class)
public class Looter1SpawnPlacementMixin {
    @ModifyArg(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/SpawnPlacements;register(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/SpawnPlacements$Type;Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/world/entity/SpawnPlacements$SpawnPredicate;)V",
                    remap = true
            ),
            index = 1,
            remap = false
    )
    private static SpawnPlacements.Type apocbugfix$fixLooter1PlacementType(SpawnPlacements.Type original) {
        return ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()
                ? SpawnPlacements.Type.ON_GROUND
                : original;
    }
}
