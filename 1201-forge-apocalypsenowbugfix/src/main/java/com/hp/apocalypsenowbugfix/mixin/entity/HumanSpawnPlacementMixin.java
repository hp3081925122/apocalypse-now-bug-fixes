package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.CannibalEntity;
import net.mcreator.apocalypsenow.entity.HunterEntity;
import net.mcreator.apocalypsenow.entity.Military01Entity;
import net.mcreator.apocalypsenow.entity.Military02Entity;
import net.mcreator.apocalypsenow.entity.MilitaryMedicEntity;
import net.mcreator.apocalypsenow.entity.Soldiers02Entity;
import net.mcreator.apocalypsenow.entity.SoldiersEntity;
import net.mcreator.apocalypsenow.entity.Survivor10Entity;
import net.mcreator.apocalypsenow.entity.Survivor1Entity;
import net.mcreator.apocalypsenow.entity.Survivor2Entity;
import net.mcreator.apocalypsenow.entity.Survivor3Entity;
import net.mcreator.apocalypsenow.entity.Survivor4Entity;
import net.mcreator.apocalypsenow.entity.Survivor5Entity;
import net.mcreator.apocalypsenow.entity.Survivor6Entity;
import net.mcreator.apocalypsenow.entity.Survivor7Entity;
import net.mcreator.apocalypsenow.entity.Survivor8Entity;
import net.mcreator.apocalypsenow.entity.Survivor9Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 为 17 个人类实体的刷怪谓词补齐主世界限制、安全群系过滤（排除蘑菇岛/深暗之域）与地表可见天空校验（MCR-15）。
 */
@Mixin({
        CannibalEntity.class, HunterEntity.class,
        Military01Entity.class, Military02Entity.class, MilitaryMedicEntity.class,
        SoldiersEntity.class, Soldiers02Entity.class,
        Survivor1Entity.class, Survivor2Entity.class, Survivor3Entity.class, Survivor4Entity.class, Survivor5Entity.class,
        Survivor6Entity.class, Survivor7Entity.class, Survivor8Entity.class, Survivor9Entity.class, Survivor10Entity.class
})
public class HumanSpawnPlacementMixin {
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
    private static <T extends Mob> SpawnPlacements.SpawnPredicate<T> apocbugfix$wrapHumanSpawnPredicate(
            SpawnPlacements.SpawnPredicate<T> original
    ) {
        return (entityType, world, reason, pos, random) -> {
            if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
                return ApocEntityHelper.canSpawnHumanAt(entityType, world, pos);
            }
            return original.test(entityType, world, reason, pos, random);
        };
    }
}
