package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.ZombiesArmorProcedure;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为 ZombiesArmorProcedure 补齐磁盘重载跳过与客户端守卫，防止区块重载覆盖僵尸捡起的玩家装备（MCR-36）。
 */
@Mixin(ZombiesArmorProcedure.class)
public class ZombiesArmorProcedureMixin {
    @Inject(method = "onEntitySpawned", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$skipReloadAndClient(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()
                && (event == null || event.loadedFromDisk() || event.getLevel().isClientSide())) {
            ci.cancel();
        }
    }
}
