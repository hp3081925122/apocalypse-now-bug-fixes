package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.Horde1OnInitialEntitySpawnProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为 1 级尸潮增加单次刷出总量上限、已加载区块检查与空间净空校验（MCR-15）。
 */
@Mixin(Horde1OnInitialEntitySpawnProcedure.class)
public class Horde1SpawnMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$capHorde1Spawn(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.spawnCappedHorde(world, x, y, z, 1);
        }
    }
}
