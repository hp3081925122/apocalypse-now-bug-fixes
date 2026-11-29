package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.CannibalarmorandmeleeProcedure;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为 CannibalarmorandmeleeProcedure 补齐磁盘重载跳过与客户端守卫，防止区块重载反复随机换装与双端不同步（MCR-36）。
 */
@Mixin(CannibalarmorandmeleeProcedure.class)
public class CannibalArmorProcedureMixin {
    @Inject(method = "onEntitySpawned", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$skipReloadAndClient(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()
                && (event == null || event.loadedFromDisk() || event.getLevel().isClientSide())) {
            ci.cancel();
        }
    }
}
