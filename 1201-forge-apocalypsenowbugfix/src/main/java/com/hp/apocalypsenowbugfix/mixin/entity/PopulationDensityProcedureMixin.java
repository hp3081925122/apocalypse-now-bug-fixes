package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.PopulationDensityProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 根治 PopulationDensityProcedure 指数级繁殖核爆、区块重载重复刷怪与客户端跨线程队列污染（MCR-15 / MCR-36）。
 */
@Mixin(PopulationDensityProcedure.class)
public class PopulationDensityProcedureMixin {
    @Inject(method = "onEntitySpawned", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardPopulationDensityEvent(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            return;
        }
        ci.cancel();
        if (event == null || event.loadedFromDisk() || event.getLevel().isClientSide()) {
            return;
        }
        ApocEntityHelper.handlePopulationDensity(event.getLevel(), event.getEntity());
    }

    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void apocbugfix$guardPopulationDensityDirect(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        if (!ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            return;
        }
        ci.cancel();
        ApocEntityHelper.handlePopulationDensity(world, entity);
    }
}
